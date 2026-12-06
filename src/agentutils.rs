//! agents/AgentUtils.java, Targeting.java and TargetingVisitor.java: how
//! agents find the player (or meat), keep their distance, dodge the line of
//! fire, track the player's trail, and wander.

use crate::dir::{Dir, ADJ};
use crate::flags::*;
use crate::game::Game;
use crate::piece::*;
use crate::state::State;

#[derive(Clone, Copy, Debug, Default)]
pub struct Targeting {
    pub range: i32,
    pub distance: i32,
    pub dodge_bullets: i32,
    pub flee_player: bool,
    pub attack_player: bool,
    pub move_randomly: bool,
    pub track_player: bool,
}

impl Targeting {
    pub const fn new() -> Targeting {
        Targeting {
            range: 1,
            distance: -1,
            dodge_bullets: 0,
            flee_player: false,
            attack_player: false,
            move_randomly: false,
            track_player: false,
        }
    }
    pub const fn flee_player(mut self, range: i32) -> Targeting {
        self.flee_player = true;
        self.range = range;
        self
    }
    pub const fn attack_player(mut self, range: i32) -> Targeting {
        self.attack_player = true;
        self.range = range;
        self
    }
    pub const fn dodge_bullets(mut self, pct: i32) -> Targeting {
        self.dodge_bullets = pct;
        self
    }
    pub const fn track_player(mut self) -> Targeting {
        self.track_player = true;
        self
    }
    pub const fn keep_distance(mut self, d: i32) -> Targeting {
        self.distance = d;
        self
    }
    pub const fn move_randomly(mut self) -> Targeting {
        self.move_randomly = true;
        self
    }
    pub fn targets_player_directly(&self, agent: &ARef) -> bool {
        self.attack_player && agent.not(CARNIVORE) && !self.track_player
    }
}

const LEFT_FIRST: [i32; 6] = [-1, 1, -2, 2, -3, 3];
const RIGHT_FIRST: [i32; 6] = [1, -1, 2, -2, 3, -3];

pub fn distance(a: Pos, b: Pos) -> f64 {
    let dx = (b.x - a.x) as f64;
    let dy = (b.y - a.y) as f64;
    (dx * dx + dy * dy).sqrt()
}

/// AgentUtils.getDirectionToCell
pub fn direction_to_cell(o: Pos, t: Option<Pos>) -> Option<Dir> {
    let t = t?;
    let (x1, y1, x2, y2) = (o.x, o.y, t.x, t.y);
    Some(if x1 == x2 && y1 < y2 {
        Dir::South
    } else if x1 == x2 && y1 > y2 {
        Dir::North
    } else if x1 < x2 && y1 == y2 {
        Dir::East
    } else if x1 > x2 && y1 == y2 {
        Dir::West
    } else if x1 > x2 && y1 > y2 {
        Dir::NorthWest
    } else if x1 < x2 && y1 < y2 {
        Dir::SouthEast
    } else if x1 < x2 && y1 > y2 {
        Dir::NorthEast
    } else {
        Dir::SouthWest
    })
}

pub fn direction_to_cell_range_limited(o: Pos, t: Pos, tg: &Targeting) -> Option<Dir> {
    if distance(o, t) <= tg.range as f64 { direction_to_cell(o, Some(t)) } else { None }
}

fn is_straight_path(a: Pos, b: Pos) -> bool {
    if distance(a, b) > 1.0 {
        return a.x == b.x || a.y == b.y || (a.x - b.x) == (a.y - b.y);
    }
    false
}

fn direction_to_side(dir: Dir, step: i32) -> Dir {
    let index = dir.adj_index().unwrap_or(0) as i32;
    let mut side = index + step;
    if side < 0 {
        side += 8;
    } else if side > 7 {
        side -= 8;
    }
    ADJ[side as usize]
}

fn is_move_viable(g: &Game, from: Pos, agent: &ARef, target: Option<Pos>, dir: Dir, tg: &Targeting) -> bool {
    let Some(next) = g.adjacent(from, dir) else { return false };
    let ft = g.terrain(from);
    if !ft.can_exit(&ft, g, agent, from, dir) {
        return false;
    }
    if !g.can_enter_cell(next, next, agent, dir, tg.attack_player) {
        return false;
    }
    if let Some(t) = target {
        if let Some(a) = g.agent(t) {
            if a.is_a("Player") && (g.rand(100) as i32) < tg.dodge_bullets {
                let sel = g.selected();
                if (sel.is(RANGED_WEAPON) || sel.is_a("Grenade")) && is_straight_path(next, t) {
                    return false;
                }
            }
        }
    }
    if g.cell(next).effects.entries.iter().any(|e| e.piece.is(AMMUNITION)) {
        return false;
    }
    true
}

/// AgentUtils.findPathInDirection: straight on, or the nearest way round.
pub fn find_path_in_direction(g: &Game, loc: Pos, agent: &ARef, target: Option<Pos>, dir: Dir, tg: &Targeting) -> Option<Dir> {
    if is_move_viable(g, loc, agent, target, dir, tg) {
        return Some(dir);
    }
    let ways = if g.rand(2) == 0 { LEFT_FIRST } else { RIGHT_FIRST };
    for w in ways {
        let side = direction_to_side(dir, w);
        if is_move_viable(g, loc, agent, target, side, tg) {
            return Some(side);
        }
    }
    None
}

struct Visitor {
    targeted: Option<Pos>,
    recent: Option<Pos>,
    distance: i32,
}

/// AgentUtils.findPathToTarget
pub fn find_path_to_target(g: &mut Game, loc: Pos, agent: &ARef, tg: &Targeting) -> Option<Dir> {
    let mut dir;
    let target;
    let actual;
    let mut v = Visitor { targeted: None, recent: None, distance: 0 };
    if tg.targets_player_directly(agent) {
        let t = g.current();
        target = Some(t);
        dir = direction_to_cell_range_limited(loc, t, tg);
        actual = distance(loc, t);
    } else {
        let carnivore = agent.is(CARNIVORE);
        g.visit_range(loc, tg.range, false, |g, cell, range| {
            if v.targeted.is_some() {
                return false;
            }
            if carnivore && g.contains_meat(cell) {
                v.targeted = Some(cell);
                v.distance = range;
                return false;
            } else if (tg.flee_player || tg.attack_player) && g.agent(cell).map(|a| a.is(PLAYER)).unwrap_or(false) {
                v.targeted = Some(cell);
                v.distance = range;
                return false;
            } else if tg.track_player && range == 1 && g.visited(cell) != 0 {
                if v.recent.is_none() || g.visited(cell) > g.visited(v.recent.unwrap()) {
                    v.recent = Some(cell);
                    v.distance = range;
                    return true;
                }
            }
            true
        });
        dir = direction_to_cell(loc, v.targeted);
        target = v.targeted;
        actual = v.distance as f64;
    }
    if let Some(d) = dir {
        let mut d = d;
        if tg.flee_player || actual <= tg.distance as f64 {
            d = d.reverse();
        }
        dir = find_path_in_direction(g, loc, agent, target, d, tg);
        if dir.is_some() {
            return dir;
        }
    }
    if tg.track_player {
        if let Some(d) = direction_to_cell(loc, v.recent) {
            if is_move_viable(g, loc, agent, target, d, tg) {
                return Some(d);
            }
        }
    }
    if tg.move_randomly {
        let d = crate::terrainutils::random_direction(g);
        if is_move_viable(g, loc, agent, target, d, tg) {
            return Some(d);
        }
    }
    None
}

/// AgentUtils.updateAdjacent
pub fn update_adjacent(g: &mut Game, range: i32) {
    let c = g.current();
    g.visit_range(c, range, true, |g, cell, _| {
        let t = g.terrain(cell);
        t.on_not_adjacent_to(&t, g, cell);
        let t = g.terrain(cell);
        t.on_adjacent_to(&t, g, cell);
        true
    });
}

/// AgentUtils.turnToStone
pub fn turn_to_stone(g: &mut Game, loc: Pos, agent: &ARef, color: crate::color::Col) {
    if agent.is(ORGANIC) && !agent.is_a("AgentProxy") {
        if agent.is(PLAYER) {
            if g.test_resistance(PARALYSIS_RESISTANT) || g.test_resistance(STONING_RESISTANT) {
                return;
            }
            g.player_add(TURNED_TO_STONE);
        }
        let s: ARef = std::rc::Rc::new(crate::pieces::agents::Statue::new(agent.clone(), color));
        g.set_agent(loc, s);
    }
}

/// AgentUtils.getAgentOtherState: the same agent with on and off swapped.
pub fn agent_other_state(agent: &ARef, state: State) -> ARef {
    let key = agent.key();
    let key = if state.is_on() {
        crate::registry::replace_word(&key, "on", "off")
    } else {
        crate::registry::replace_word(&key, "off", "on")
    };
    crate::registry::agent(&key)
}
