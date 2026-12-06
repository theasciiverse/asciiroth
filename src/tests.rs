//! Scripted routes through the scenarios: the game is played frame by frame
//! with keys, as a player would, and the board is checked along the way.

use std::collections::{HashMap, VecDeque};

use crate::board::Board;
use crate::dir::{Dir, ADJ};
use crate::game::{Dialog, Game, Key};
use crate::piece::*;

pub fn start(scenario: &str, seed: u64) -> Game {
    let mut g = Game::new(seed);
    g.log_events = false;
    g.new_game("Tester", &format!("scenarios/{scenario}/"));
    assert!(g.in_progress, "the game started");
    g
}

/// Runs one frame and anything waiting on it; modal messages are read and
/// closed at once. Returns the texts of modal messages closed.
pub fn step(g: &mut Game) -> Vec<String> {
    let mut seen = Vec::new();
    if g.dialogs.is_empty() {
        g.running = true;
        g.frame();
    }
    g.check_pending();
    while let Some(d) = g.dialogs.last().cloned() {
        match d {
            Dialog::Modal(lines) => {
                seen.extend(lines);
                g.pop_dialog();
            }
            _ => break,
        }
    }
    g.now += crate::game::FRAME_MS;
    g.expire_messages();
    seen
}

pub fn frames(g: &mut Game, n: usize) -> Vec<String> {
    let mut v = Vec::new();
    for _ in 0..n {
        v.extend(step(g));
    }
    v
}

/// A key, taken on the player's next frame.
pub fn press(g: &mut Game, key: Key) -> Vec<String> {
    g.key_down(key, false);
    let mut v = step(g);
    // a board change completes on the following check
    while g.pending.is_some() {
        v.extend(step(g));
    }
    v
}

pub fn fire(g: &mut Game, key: Key) -> Vec<String> {
    g.key_down(key, true);
    step(g)
}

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

/// Every message shown beside a cell right now.
pub fn messages(g: &Game) -> String {
    g.msgs.iter().flat_map(|m| m.shown.clone()).collect::<Vec<_>>().join("\n")
}

/// A shortest walk over cells the player can enter and that hold no agent.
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
            let resist = (t.is(crate::flags::LAVITIC) && g.player_is(crate::flags::FIRE_RESISTANT)) || (t.is(crate::flags::AQUATIC) && g.player_is(crate::flags::WATER_RESISTANT));
            let ok = (resist || (t.is(crate::flags::TRAVERSABLE) && !d.is_diagonal()) || t.can_enter(&t, g, &me, n, d)) && !t.is_a("Pit") && (g.agent(n).is_none() || n == to);
            let ct = g.terrain(c);
            let exit_ok = !d.is_diagonal() || (ct.can_exit(&ct, g, &me, c, d));
            if ok && exit_ok {
                prev.insert(n, (c, d));
                q.push_back(n);
            }
        }
    }
    None
}

/// Walks to a cell, one key a frame, letting the world move between.
pub fn walk_to(g: &mut Game, to: Pos) -> Vec<String> {
    let mut seen = Vec::new();
    for _ in 0..200 {
        if g.current() == to {
            return seen;
        }
        let p = path(g, to).unwrap_or_else(|| panic!("no path from {:?} to {:?} on {}\n{}", g.current(), to, g.player.board_id, screen(g)));
        seen.extend(press(g, dir_key(p[0])));
    }
    panic!("could not reach {:?}, at {:?}", to, g.current());
}

pub fn holding(g: &Game) -> String {
    g.selected().name()
}

pub fn select(g: &mut Game, name: &str) {
    for _ in 0..g.player.bag.bag.size() + 1 {
        if g.selected().name() == name {
            return;
        }
        press(g, Key::Char('s'));
    }
    panic!("not carrying {name}");
}

pub fn carrying(g: &Game, name: &str) -> bool {
    g.player.bag.by_name(name).is_some()
}

#[test]
fn every_map_loads() {
    for s in crate::scenario::SCENARIOS {
        for (path, _) in crate::scenario::FILES {
            if let Some(id) = path.strip_prefix(s.url).and_then(|p| p.strip_suffix(".js")) {
                if id.contains('/') {
                    continue;
                }
                let mut g = Game::new(1);
                g.log_events = false;
                g.reset_player("T", s.url, id, -1, -1);
                crate::io::load_board(&mut g).unwrap_or_else(|e| panic!("{path}: {e}"));
                // and a written board reads back the same
                let json = crate::io::write_board(&g);
                let before: Vec<String> = (0..1000).map(|i| g.board.cells[i].terrain.key()).collect();
                crate::io::read_board(&mut g, &json, false).unwrap_or_else(|e| panic!("{path} rewritten: {e}"));
                let after: Vec<String> = (0..1000).map(|i| g.board.cells[i].terrain.key()).collect();
                assert_eq!(before, after, "{path} round trip");
            }
        }
    }
}

#[test]
fn every_start_board_has_a_player() {
    for s in crate::scenario::SCENARIOS {
        let g = start(s.url.trim_start_matches("scenarios/").trim_end_matches('/'), 3);
        assert!(Board::in_bounds(g.current()), "{} start", s.name);
        assert!(g.agent(g.current()).map(|a| a.is(crate::flags::PLAYER)).unwrap_or(false));
    }
}

/// The board as characters, for failure messages.
pub fn screen(g: &Game) -> String {
    let mut s = String::new();
    for y in 0..25 {
        for x in 0..40 {
            let d = &g.display[Board::idx(Pos::new(x, y))];
            let c = d.ch.chars().next().unwrap_or(' ');
            s.push(if c == '\u{2003}' { ' ' } else { c });
        }
        s.push('\n');
    }
    s
}

/// Hunts and fights hostile agents within `radius` until none are left
/// (or the rounds run out).
pub fn fight(g: &mut Game, radius: i32, rounds: usize) {
    for _ in 0..rounds {
        let cur = g.current();
        let mut foes: Vec<Pos> = Vec::new();
        for y in cur.y - radius..=cur.y + radius {
            for x in cur.x - radius..=cur.x + radius {
                let p = Pos::new(x, y);
                if p != cur && Board::in_bounds(p) {
                    if let Some(a) = g.agent(p) {
                        if !a.is_a("ImmobileAgent") && !a.is(crate::flags::PUSHABLE) && !a.is_a("NPC") {
                            foes.push(p);
                        }
                    }
                }
            }
        }
        let best = foes.iter().filter_map(|f| path(g, *f).map(|p| p)).min_by_key(|p| p.len());
        match best {
            Some(p) if !p.is_empty() => {
                press(g, dir_key(p[0]));
            }
            _ => {
                if foes.is_empty() {
                    return;
                }
                frames(g, 1);
            }
        }
    }
}

#[test]
fn tutorial_route() {
    let mut g = start("tutorial", 7);
    let p = |x, y| Pos::new(x, y);
    // the checkerboard, diagonally, to the key room
    walk_to(&mut g, p(25, 5));
    press(&mut g, Key::Char('p'));
    assert!(carrying(&g, "Slate Blue Key"), "{}", screen(&g));
    walk_to(&mut g, p(21, 6));
    select(&mut g, "Slate Blue Key");
    press(&mut g, Key::Left);
    assert!(g.terrain(p(20, 6)).key().ends_with("on"), "door open: {}", g.terrain(p(20, 6)).key());
    walk_to(&mut g, p(12, 5));
    press(&mut g, Key::Char('p'));
    assert!(carrying(&g, "Sword"));
    select(&mut g, "Sword");
    walk_to(&mut g, p(9, 6));
    fight(&mut g, 4, 200);
    walk_to(&mut g, p(7, 13));
    press(&mut g, Key::Char('p'));
    assert!(carrying(&g, "Healer"));
    walk_to(&mut g, p(8, 19));
    press(&mut g, Key::Char('p'));
    assert!(carrying(&g, "Red Ring"), "{}", screen(&g));
    select(&mut g, "Red Ring");
    assert!(g.player_is(crate::flags::FIRE_RESISTANT));
    walk_to(&mut g, p(16, 18));
    select(&mut g, "Sword");
    fight(&mut g, 6, 300);
    walk_to(&mut g, p(18, 22));
    press(&mut g, Key::Char('p'));
    assert!(carrying(&g, "Bow"), "{}", screen(&g));
    // the switch opens the green door
    walk_to(&mut g, p(32, 17));
    press(&mut g, Key::Right);
    assert!(g.terrain(p(31, 16)).key().ends_with("on"), "{}", screen(&g));
    // the boulder into the pit
    walk_to(&mut g, p(31, 14));
    press(&mut g, Key::Char('u'));
    press(&mut g, Key::Char('u'));
    assert_eq!(g.current(), p(33, 12), "{}", screen(&g));
    press(&mut g, Key::Right);
    press(&mut g, Key::Up);
    // the chalice onto the altar
    walk_to(&mut g, p(29, 2));
    press(&mut g, Key::Char('p'));
    assert!(carrying(&g, "The Chalice"), "{}", screen(&g));
    walk_to(&mut g, p(34, 4));
    select(&mut g, "The Chalice");
    press(&mut g, Key::Char('d'));
    frames(&mut g, 30);
    assert!(!g.in_progress, "the tutorial is won: {}", screen(&g));
}
