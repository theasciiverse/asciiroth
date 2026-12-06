//! A player that plays by itself: walks to places by the shortest way,
//! fights what comes near, picks things up and uses them. The scripted
//! routes in the tests use it, and `--demo` plays the tutorial with it at a
//! person's pace (the catalog preview is recorded that way).

use std::collections::{HashMap, VecDeque};

use crate::board::Board;
use crate::dir::{Dir, ADJ};
use crate::flags::*;
use crate::game::{Game, Key};
use crate::piece::*;

pub fn dir_key(d: Dir) -> Key {
    match d {
        Dir::North => Key::Up,
        Dir::South => Key::Down,
        Dir::East => Key::Right,
        Dir::West => Key::Left,
        Dir::NorthEast => Key::Char('u'),
        Dir::NorthWest => Key::Char('y'),
        Dir::SouthEast => Key::Char('n'),
        Dir::SouthWest => Key::Char('b'),
        _ => Key::Char('z'),
    }
}

/// A shortest walk over cells the player can enter that hold no agent (the
/// target may hold one: walking into it is an attack).
pub fn path(g: &Game, to: Pos) -> Option<Vec<Dir>> {
    let from = g.current();
    let me = g.player_ref.clone();
    let mut prev: HashMap<Pos, (Pos, Dir)> = HashMap::new();
    let mut q = VecDeque::new();
    q.push_back(from);
    prev.insert(from, (from, Dir::None));
    while let Some(c) = q.pop_front() {
        if c == to {
            let mut v = Vec::new();
            let mut p = to;
            while p != from {
                let (pp, d) = prev[&p];
                v.push(d);
                p = pp;
            }
            v.reverse();
            return Some(v);
        }
        for d in ADJ {
            let Some(n) = g.adjacent(c, d) else { continue };
            if prev.contains_key(&n) {
                continue;
            }
            let t = g.terrain(n);
            let resist = (t.is(LAVITIC) && g.player_is(FIRE_RESISTANT)) || (t.is(AQUATIC) && g.player_is(WATER_RESISTANT));
            let ok = (resist || (t.is(TRAVERSABLE) && !d.is_diagonal()) || t.can_enter(&t, g, &me, n, d))
                && !t.is_a("Pit")
                && (g.agent(n).is_none() || n == to);
            let ct = g.terrain(c);
            let exit_ok = !d.is_diagonal() || ct.can_exit(&ct, g, &me, c, d);
            if ok && exit_ok {
                prev.insert(n, (c, d));
                q.push_back(n);
            }
        }
    }
    None
}

/// The nearest hostile agent within `radius` that can be reached, and the
/// first step towards it.
pub fn foe_step(g: &Game, radius: i32) -> Option<Option<Dir>> {
    let cur = g.current();
    let mut foes = Vec::new();
    for y in cur.y - radius..=cur.y + radius {
        for x in cur.x - radius..=cur.x + radius {
            let p = Pos::new(x, y);
            if p != cur && Board::in_bounds(p) {
                if let Some(a) = g.agent(p) {
                    if !a.is_a("ImmobileAgent") && !a.is(PUSHABLE) && !a.is_a("NPC") {
                        foes.push(p);
                    }
                }
            }
        }
    }
    if foes.is_empty() {
        return None;
    }
    let best = foes.iter().filter_map(|f| path(g, *f)).filter(|p| !p.is_empty()).min_by_key(|p| p.len());
    Some(best.map(|p| p[0]))
}

#[derive(Clone, Debug)]
pub enum Goal {
    Walk(i32, i32),
    Press(Key),
    Select(&'static str),
    Fight(i32, u32),
    Wait(u32),
}

/// The tutorial, start to finish.
pub fn tutorial() -> Vec<Goal> {
    use Goal::*;
    vec![
        Wait(4),
        Walk(25, 5),
        Press(Key::Char('p')),
        Walk(21, 6),
        Select("Slate Blue Key"),
        Press(Key::Left),
        Walk(12, 5),
        Press(Key::Char('p')),
        Select("Sword"),
        Walk(9, 6),
        Fight(4, 200),
        Walk(7, 13),
        Press(Key::Char('p')),
        Walk(8, 19),
        Press(Key::Char('p')),
        Select("Red Ring"),
        Walk(16, 18),
        Select("Sword"),
        Fight(6, 300),
        Walk(18, 22),
        Press(Key::Char('p')),
        Walk(32, 17),
        Press(Key::Right),
        Walk(31, 14),
        Press(Key::Char('u')),
        Press(Key::Char('u')),
        Press(Key::Right),
        Press(Key::Up),
        Walk(29, 2),
        Press(Key::Char('p')),
        Walk(34, 4),
        Select("The Chalice"),
        Press(Key::Char('d')),
        Wait(40),
    ]
}

/// Works through goals, one key at a time.
pub struct Bot {
    pub goals: Vec<Goal>,
    pub i: usize,
    pub waited: u32,
    pub tries: u32,
}

impl Bot {
    pub fn new(goals: Vec<Goal>) -> Bot {
        Bot { goals, i: 0, waited: 0, tries: 0 }
    }
    pub fn done(&self) -> bool {
        self.i >= self.goals.len()
    }
    /// The next key to press, or None to let a frame pass.
    pub fn next_key(&mut self, g: &Game) -> Option<Key> {
        loop {
            let goal = self.goals.get(self.i)?.clone();
            self.tries += 1;
            if self.tries > 400 {
                log::warn!("bot gave up on {:?}", goal);
                self.advance();
                continue;
            }
            match goal {
                Goal::Walk(x, y) => {
                    let to = Pos::new(x, y);
                    if g.current() == to {
                        self.advance();
                        continue;
                    }
                    return path(g, to).and_then(|p| p.first().copied()).map(dir_key);
                }
                Goal::Press(k) => {
                    self.advance();
                    return Some(k);
                }
                Goal::Select(name) => {
                    if g.selected().name() == name {
                        self.advance();
                        continue;
                    }
                    if g.player.bag.by_name(name).is_none() {
                        self.advance();
                        continue;
                    }
                    return Some(Key::Char('s'));
                }
                Goal::Fight(r, max) => {
                    if self.waited >= max {
                        self.advance();
                        continue;
                    }
                    self.waited += 1;
                    match foe_step(g, r) {
                        None => {
                            self.advance();
                            continue;
                        }
                        Some(Some(d)) => return Some(dir_key(d)),
                        Some(None) => return None,
                    }
                }
                Goal::Wait(n) => {
                    if self.waited >= n {
                        self.advance();
                        continue;
                    }
                    self.waited += 1;
                    return None;
                }
            }
        }
    }
    fn advance(&mut self) {
        self.i += 1;
        self.waited = 0;
        self.tries = 0;
    }
}
