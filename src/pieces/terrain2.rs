//! terrain/*.java, Mud to WoodPiling: water and swamps, pits and plates,
//! pylons, rafts, reflectors, shooters, signs, stairs, switches, teleporters,
//! turnstiles, urns, vending machines, walls and wishing wells.

use std::rc::Rc;

use crate::color::*;
use crate::dir::Dir;
use crate::flags::*;
use crate::game::{Game, Layer};
use crate::piece::*;
use crate::player::MAX_HEALTH;
use crate::registry::{self, esc, unesc_item, unesc_terrain};
use crate::state::State;
use crate::symbol::Symbol;
use crate::terrainutils;

// ---------------------------------------------------------------------------
// Plain terrain: no behaviour beyond AbstractTerrain's.

/// A terrain with only AbstractTerrain's behaviour (Pier, Sand, Sky, Wall,
/// Water, Weeds, WoodPiling, TrashPile, ShallowWater, Surf, PyramidWall and
/// the grasses). `parents` are its Java superclasses, for is_a.
pub struct Plain {
    pub base: Base,
    pub tn: &'static str,
    pub key: String,
    pub parents: &'static [&'static str],
}

impl Plain {
    pub fn new(tn: &'static str, name: &str, flags: u32, symbol: Symbol) -> Plain {
        Plain { base: Base::nc(name, flags, symbol), tn, key: tn.to_string(), parents: &[] }
    }
}

impl Piece for Plain {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.tn
    }
    fn is_a(&self, class: &str) -> bool {
        self.tn == class || self.parents.contains(&class)
    }
    fn key(&self) -> String {
        self.key.clone()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Terrain for Plain {}

fn plain(p: Plain) -> PieceRef {
    PieceRef::T(Rc::new(p))
}

// ---------------------------------------------------------------------------
// Mud, Swamp, ShallowSwamp: you get stuck

/// Mud.onExit, Swamp.onExit and ShallowSwamp.onExit: a chance of being
/// stuck, more likely in the middle (where the apparent terrain is `middle`).
fn stuck_on_exit(g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir, middle: &str, msg: &str) {
    if dir.is_vertical() {
        ev.cancel();
        return;
    }
    let chance = if g.apparent_terrain(cell).is_a(middle) { 70 } else { 30 };
    if (g.rand(100) as i32) < chance {
        g.cancel_msg(ev, msg);
    }
}

pub struct Sticky {
    pub base: Base,
    pub tn: &'static str,
    pub middle: &'static str,
    pub msg: &'static str,
}

impl Piece for Sticky {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.tn
    }
    fn key(&self) -> String {
        self.tn.to_string()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Terrain for Sticky {
    fn on_exit(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        stuck_on_exit(g, ev, cell, dir, self.middle, self.msg);
    }
}

// ---------------------------------------------------------------------------
// Ocean

pub struct Ocean {
    pub base: Base,
}
crate::piece!(Ocean, "Ocean");

impl Terrain for Ocean {
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        ev.cancel();
        if g.selected().is_a("BlueRing") {
            g.message(
                cell,
                "You can breathe underwater with the ring on, but the cold, the dark and the pressure are too much to continue",
            );
        } else if g.player_is(WATER_RESISTANT) {
            g.message(cell, "The cold, the dark, and the pressure are too much for you.");
        }
    }
}

// ---------------------------------------------------------------------------
// OpeningMarker (Rubble; EmptyChest and Boards extend it too)

/// OpeningMarker's symbol: the entity (and its fancy form) on the floor.
pub fn opening_marker_symbol(entity: &str, fancy: &str) -> Symbol {
    Symbol::adv_io(entity, fancy, NEARBLACK, None, BARELY_BUILDING_WALL, Some(BUILDING_FLOOR))
}

/// A terrain that stays closed while a chest or crate opens on it
/// (OpeningMarker and its subclasses).
pub struct OpeningMarker {
    pub base: Base,
    pub tn: &'static str,
}

impl OpeningMarker {
    pub fn new(tn: &'static str, name: &str, entity: &str, fancy: &str) -> OpeningMarker {
        OpeningMarker { base: Base::nc(name, PENETRABLE | TRAVERSABLE, opening_marker_symbol(entity, fancy)), tn }
    }
}

impl Piece for OpeningMarker {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.tn
    }
    fn is_a(&self, class: &str) -> bool {
        class == self.tn || class == "OpeningMarker"
    }
    fn key(&self) -> String {
        self.tn.to_string()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Terrain for OpeningMarker {
    fn can_enter(&self, _me: &TRef, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        abstract_can_enter(self, g, agent, cell, dir) && !g.has_opening_effect(cell)
    }
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        abstract_on_enter(self, g, ev, cell);
        if g.has_opening_effect(cell) {
            ev.cancel();
        }
    }
    fn on_agent_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        if !self.can_enter(me, g, agent, cell, dir) {
            ev.cancel();
        }
        if g.has_opening_effect(cell) {
            ev.cancel();
        }
    }
}

// ---------------------------------------------------------------------------
// Pit

pub struct Pit {
    pub base: Base,
}
crate::piece!(Pit, "Pit");

impl Terrain for Pit {
    fn can_enter(&self, _me: &TRef, _g: &Game, agent: &ARef, _cell: Pos, _dir: Dir) -> bool {
        agent.is_a("Boulder")
    }
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        g.cancel_at(ev, cell, "You'd fall into the pit");
    }
    fn on_agent_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        let from = g.adjacent(cell, dir.reverse());
        if agent.is_a("Boulder") {
            if let Some(from) = from {
                g.remove_agent(from, agent);
            }
            g.set_terrain(cell, registry::terrain("Floor"));
            g.message(cell, "The pit is filled by the boulder");
        } else if agent.is_a("Slider") || agent.is_a("Pusher") {
            if let Some(from) = from {
                g.remove_agent(from, agent);
            }
            let s = format!("The {} falls through the pit", agent.name().to_lowercase());
            g.message(cell, &s);
        } else {
            ev.cancel();
        }
    }
    fn on_drop(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, item: &IRef) {
        if !item.is_a("Grenade") {
            let s = item.definite_noun("{0} falls into the pit");
            g.cancel_at(ev, cell, &s);
        }
    }
}

// ---------------------------------------------------------------------------
// PressurePlate

pub struct PressurePlate {
    pub base: Base,
    pub plate: Col,
}
crate::piece!(PressurePlate, "PressurePlate", |s| format!("PressurePlate|{}", s.plate.name()));

impl Terrain for PressurePlate {
    fn on_agent_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        if !self.can_enter(me, g, agent, cell, dir) {
            ev.cancel();
        }
        if !ev.is_cancelled() {
            g.fire_color_event(self.plate, cell);
        }
    }
    fn on_agent_exit(&self, me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        if !self.can_exit(me, g, agent, cell, dir) {
            ev.cancel();
        }
        if !ev.is_cancelled() {
            g.fire_color_event(self.plate, cell);
        }
    }
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        abstract_on_enter(self, g, ev, cell);
        if !ev.is_cancelled() {
            g.fire_color_event(self.plate, cell);
        }
    }
    fn on_exit(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        abstract_on_exit(self, g, ev, dir);
        if !ev.is_cancelled() {
            g.fire_color_event(self.plate, cell);
        }
    }
}

// ---------------------------------------------------------------------------
// Pylon

pub struct Pylon {
    pub base: Base,
    pub state: State,
    pub board_id: String,
    pub x: i32,
    pub y: i32,
}
crate::piece!(Pylon, "Pylon", |s| format!(
    "Pylon|{}|{}|{}|{}|{}",
    s.base.color.name(),
    s.state.name(),
    s.board_id,
    s.x,
    s.y
));

impl Terrain for Pylon {
    fn on_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        if self.state.is_off() {
            ev.cancel();
            let item = g.selected();
            if item.is_a("Key") && item.color() == self.base.color {
                g.cancel_msg(ev, "Pylons cannot be activated with keys.");
            } else if item.is_a("Crystal") && item.color() == self.base.color {
                g.bag_remove_player(&item);
                terrainutils::toggle_cell_state(g, cell, me, self.state);
            } else {
                g.cancel_msg(ev, "The pylon must be activated.");
            }
        } else if dir != Dir::None {
            // no teleporting when landing on the pylon
            let b = self.board_id.clone();
            g.player_teleport(ev, dir, &b, self.x, self.y);
        }
    }
    fn on_exit(&self, _me: &TRef, g: &mut Game, _ev: &mut Event, cell: Pos, _dir: Dir) {
        if self.state.is_off() {
            let t = g.terrain(cell);
            let other = terrainutils::terrain_other_state(&t, State::Off);
            g.set_terrain_force(cell, other, false);
            log::debug!("{}", self.key());
        }
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, _me: &TRef, g: &mut Game, cell: Pos, frame: i32) {
        if self.state.is_on() {
            let outside = g.is_outside();
            let bg = g.terrain(cell).symbol().get_background(outside);
            let color = self.base.color;
            let nfg = oscillate(Some(color), None, 15, frame);
            let nbg = oscillate(bg, Some(color), 15, frame);
            let s = Symbol::bg(self.base.symbol.adjusted(), nfg, Some(nbg));
            g.rerender(cell, Layer::Terrain, &s);
        }
    }
}

// ---------------------------------------------------------------------------
// Raft

pub struct Raft {
    pub base: Base,
}
crate::piece!(Raft, "Raft");

impl Raft {
    /// moveTheRaft: the raft goes with whoever leaves it over deep water.
    fn move_the_raft(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        let Some(next) = g.adjacent(cell, dir) else { return };
        let nt = g.terrain(next);
        if nt.is_a("Water") {
            g.set_terrain(next, me.clone());
            g.set_terrain(cell, registry::terrain("Water"));
        } else if nt.is_a("Ocean") {
            g.set_terrain(next, me.clone());
            g.set_terrain(cell, registry::terrain("Ocean"));
        } else if nt.is_a("Waterfall") {
            g.cancel_at(ev, cell, "The water is too turbulent for a raft");
        } else if nt.is_a("ShallowWater") || nt.is_a("Surf") {
            g.cancel_at(ev, cell, "It's too shallow for the raft here.");
        }
    }
}

impl Terrain for Raft {
    fn on_exit(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        self.move_the_raft(me, g, ev, cell, dir);
        abstract_on_exit(self, g, ev, dir);
    }
    fn on_agent_exit(&self, me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        self.move_the_raft(me, g, ev, cell, dir);
        if !self.can_exit(me, g, agent, cell, dir) {
            ev.cancel();
        }
    }
}

// ---------------------------------------------------------------------------
// Reflector

const REFLECTOR_DIRS: [Dir; 4] = [Dir::North, Dir::NorthEast, Dir::East, Dir::SouthEast];

pub struct Reflector {
    pub base: Base,
    pub direction: Dir,
}
crate::piece!(Reflector, "Reflector", |s| format!("Reflector|{}|{}", s.direction.name(), s.base.color.name()));

impl Reflector {
    pub fn new(direction: Dir, color: Col) -> Reflector {
        let entity = match direction {
            Dir::North => "|",
            Dir::NorthEast => "/",
            Dir::East => "&#151;",
            _ => "\\",
        };
        if !REFLECTOR_DIRS.contains(&direction) {
            panic!("Reflector takes N/NE/E/SE directions only");
        }
        Reflector {
            base: Base::new(&format!("{} Reflector", color.name()), ETHEREAL | AMMO_ENLIVENER, color, Symbol::bg(entity, color, Some(SILVER))),
            direction,
        }
    }
    pub fn reflected_direction(&self, incoming: Dir) -> Dir {
        use Dir::*;
        match (self.direction, incoming) {
            (North, SouthEast) => SouthWest,
            (North, SouthWest) => SouthEast,
            (North, NorthEast) => NorthWest,
            (North, NorthWest) => NorthEast,
            (NorthEast, South) => West,
            (NorthEast, West) => South,
            (NorthEast, North) => East,
            (NorthEast, East) => North,
            (East, SouthEast) => NorthEast,
            (East, NorthEast) => SouthEast,
            (East, SouthWest) => NorthWest,
            (East, NorthWest) => SouthWest,
            (SouthEast, East) => South,
            (SouthEast, South) => East,
            (SouthEast, North) => West,
            (SouthEast, West) => North,
            _ => incoming.reverse(),
        }
    }
    fn rotate(&self, g: &mut Game, cell: Pos) {
        let i = REFLECTOR_DIRS.iter().position(|d| *d == self.direction).unwrap_or(0);
        let d = REFLECTOR_DIRS[(i + 1) % REFLECTOR_DIRS.len()];
        let r = registry::terrain(&format!("Reflector|{}|{}", d.name(), self.base.color.name()));
        g.set_terrain(cell, r);
    }
}

impl Terrain for Reflector {
    fn is_color_listener(&self) -> bool {
        true
    }
    fn on_color_event(&self, _me: &TRef, g: &mut Game, cell: Pos, _origin: Pos) {
        self.rotate(g, cell);
    }
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        ev.cancel();
        self.rotate(g, cell);
    }
    fn on_fly_over(&self, me: &TRef, _g: &mut Game, _ev: &mut Event, _cell: Pos, flier: &InFlight) {
        flier.set_direction(self.reflected_direction(flier.direction()));
        flier.set_originator(PieceRef::T(me.clone()));
    }
}

// ---------------------------------------------------------------------------
// RustyGate

pub struct RustyGate {
    pub base: Base,
}
crate::piece!(RustyGate, "RustyGate");

impl Terrain for RustyGate {
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, _cell: Pos, _dir: Dir) {
        g.cancel_msg(ev, "The gate is too rusty to open");
    }
    fn on_fly_over(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, flier: &InFlight) {
        if flier.direction().is_diagonal() {
            ev.cancel();
        }
    }
}

// ---------------------------------------------------------------------------
// Shooter

pub struct Shooter {
    pub base: Base,
    pub direction: Dir,
    pub state: State,
    pub ammo: IRef,
}
crate::piece!(Shooter, "Shooter", |s| format!(
    "Shooter|{}|{}|{}|{}",
    esc(&s.ammo.key()),
    s.direction.name(),
    s.base.color.name(),
    s.state.name()
));

impl Terrain for Shooter {
    fn is_color_listener(&self) -> bool {
        true
    }
    fn on_color_event(&self, me: &TRef, g: &mut Game, cell: Pos, _origin: Pos) {
        terrainutils::toggle_cell_state(g, cell, me, self.state);
    }
    fn on_fly_over(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, flier: &InFlight) {
        // so its own shots can leave
        if !Rc::ptr_eq(&flier.item(), &self.ammo) {
            ev.cancel();
        }
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, me: &TRef, g: &mut Game, cell: Pos, frame: i32) {
        if frame % 5 == 0 && self.state.is_on() {
            let dir = if self.direction == Dir::None { terrainutils::random_direction(g) } else { self.direction };
            let mut ev = Event::new();
            g.shoot_dir(&mut ev, cell, PieceRef::T(me.clone()), self.ammo.clone(), dir);
        }
    }
}

// ---------------------------------------------------------------------------
// Sign (a Decorator)

pub struct Sign {
    pub base: Base,
    pub terrain: TRef,
    pub message: String,
}

impl Sign {
    pub fn new(terrain: TRef, message: &str) -> Sign {
        let ts = terrain.symbol();
        let sym = Symbol::io("&#8962;", WHITE, ts.get_background(false), BLACK, ts.get_background(true));
        Sign { base: Base::new("Sign", 0, NONE, sym), terrain, message: message.to_string() }
    }
}

impl Piece for Sign {
    fn base(&self) -> &Base {
        &self.base
    }
    fn is(&self, f: u32) -> bool {
        self.terrain.is(f)
    }
    fn type_name(&self) -> &'static str {
        "Sign"
    }
    fn is_a(&self, class: &str) -> bool {
        matches!(class, "Sign" | "Decorator" | "TerrainProxy")
    }
    fn key(&self) -> String {
        format!("Sign|{}|{}", esc(&self.terrain.key()), self.message)
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Terrain for Sign {
    fn can_enter(&self, _me: &TRef, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        self.terrain.can_enter(&self.terrain, g, agent, cell, dir)
    }
    fn can_exit(&self, _me: &TRef, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        self.terrain.can_exit(&self.terrain, g, agent, cell, dir)
    }
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        self.terrain.on_enter(&self.terrain, g, ev, cell, dir);
        g.message(cell, &self.message);
    }
    fn on_exit(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        self.terrain.on_exit(&self.terrain, g, ev, cell, dir);
    }
    fn on_agent_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        self.terrain.on_agent_enter(&self.terrain, g, ev, agent, cell, dir);
    }
    fn on_agent_exit(&self, _me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        self.terrain.on_agent_exit(&self.terrain, g, ev, agent, cell, dir);
    }
    fn on_fly_over(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, flier: &InFlight) {
        self.terrain.on_fly_over(&self.terrain, g, ev, cell, flier);
    }
    fn on_drop(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, item: &IRef) {
        self.terrain.on_drop(&self.terrain, g, ev, cell, item);
    }
    fn on_pickup(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, agent: &ARef, item: &IRef) {
        self.terrain.on_pickup(&self.terrain, g, ev, cell, agent, item);
    }
    fn on_adjacent_to(&self, _me: &TRef, g: &mut Game, cell: Pos) {
        self.terrain.on_adjacent_to(&self.terrain, g, cell);
    }
    fn on_not_adjacent_to(&self, _me: &TRef, g: &mut Game, cell: Pos) {
        self.terrain.on_not_adjacent_to(&self.terrain, g, cell);
    }
    fn is_color_listener(&self) -> bool {
        true
    }
    fn on_color_event(&self, _me: &TRef, g: &mut Game, cell: Pos, origin: Pos) {
        if self.terrain.is_color_listener() {
            self.terrain.on_color_event(&self.terrain, g, cell, origin);
        }
    }
    fn proxied(&self) -> Option<TRef> {
        Some(self.terrain.clone())
    }
    fn proxy(&self, t: TRef) -> TRef {
        Rc::new(Sign::new(t, &self.message))
    }
}

// ---------------------------------------------------------------------------
// Stairs

pub struct Stairs {
    pub base: Base,
    pub up: bool,
}

impl Piece for Stairs {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        if self.up { "StairsUp" } else { "StairsDown" }
    }
    fn key(&self) -> String {
        self.type_name().to_string()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Terrain for Stairs {
    fn on_enter(&self, _me: &TRef, g: &mut Game, _ev: &mut Event, cell: Pos, _dir: Dir) {
        g.message(cell, if self.up { "Use 'z' to go up" } else { "Use 'z' to go down" });
    }
    fn on_exit(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, dir: Dir) {
        if (self.up && dir == Dir::Down) || (!self.up && dir == Dir::Up) {
            ev.cancel();
        }
    }
}

// ---------------------------------------------------------------------------
// Switch

pub struct Switch {
    pub base: Base,
    pub state: State,
}
crate::piece!(Switch, "Switch", |s| format!("Switch|{}|{}", s.base.color.name(), s.state.name()));

impl Terrain for Switch {
    fn on_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        ev.cancel();
        if dir.is_diagonal() {
            g.message(cell, "You must use it square on");
            return;
        }
        terrainutils::toggle_cell_state(g, cell, me, self.state);
        g.fire_color_event(self.base.color, cell);
    }
    fn on_fly_over(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, flier: &InFlight) {
        ev.cancel();
        if flier.item().not(AMMUNITION) {
            terrainutils::toggle_cell_state(g, cell, me, self.state);
            g.fire_color_event(self.base.color, cell);
        }
    }
}

// ---------------------------------------------------------------------------
// Teleporter

fn teleporter_symbols() -> [Symbol; 4] {
    [
        Symbol::io("&#8734;", RED, None, RED, Some(BUILDING_FLOOR)),
        Symbol::io("&#8734;", SALMON, None, SALMON, Some(BUILDING_FLOOR)),
        Symbol::io("&#8734;", ORANGE, None, ORANGE, Some(BUILDING_FLOOR)),
        Symbol::io("&#8734;", WHITE, None, WHITE, Some(BUILDING_FLOOR)),
    ]
}

pub struct Teleporter {
    pub base: Base,
    pub board_id: String,
    pub x: i32,
    pub y: i32,
}
crate::piece!(Teleporter, "Teleporter", |s| format!("Teleporter|{}|{}|{}", s.board_id, s.x, s.y));

impl Terrain for Teleporter {
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, _cell: Pos, dir: Dir) {
        let b = self.board_id.clone();
        g.player_teleport(ev, dir, &b, self.x, self.y);
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, _me: &TRef, g: &mut Game, cell: Pos, frame: i32) {
        g.rerender(cell, Layer::Terrain, &teleporter_symbols()[(frame % 4) as usize]);
    }
}

// ---------------------------------------------------------------------------
// Throne

pub struct Throne {
    pub base: Base,
    pub direction: Dir,
}
crate::piece!(Throne, "Throne", |s| format!("Throne|{}", s.direction.name()));

impl Terrain for Throne {
    fn on_enter(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, dir: Dir) {
        if (self.direction == Dir::North && dir != Dir::South) || (self.direction == Dir::South && dir != Dir::North) {
            ev.cancel();
        }
    }
    fn on_exit(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, dir: Dir) {
        if self.direction != dir {
            ev.cancel();
        }
    }
}

// ---------------------------------------------------------------------------
// Turnstile

pub struct Turnstile {
    pub base: Base,
    pub direction: Dir,
    pub colored: Symbol,
}
crate::piece!(Turnstile, "Turnstile", |s| format!("Turnstile|{}|{}", s.direction.name(), s.base.color.name()));

impl Turnstile {
    pub fn new(direction: Dir, color: Col) -> Turnstile {
        if direction != Dir::West && direction != Dir::East {
            panic!("Turnstiles must specify west/east travel");
        }
        let e = if direction == Dir::West { "&#171;" } else { "&#187;" };
        Turnstile {
            base: Base::new("Turnstile", 0, color, Symbol::io(e, WHITE, Some(BLACK), BLACK, Some(BUILDING_FLOOR))),
            direction,
            colored: Symbol::io(e, color, None, color, Some(BUILDING_FLOOR)),
        }
    }
}

impl Terrain for Turnstile {
    fn is_color_listener(&self) -> bool {
        true
    }
    fn on_color_event(&self, _me: &TRef, g: &mut Game, cell: Pos, _origin: Pos) {
        let t = terrainutils::terrain_with_reverse_direction(g, cell, self.direction);
        g.set_terrain(cell, t);
    }
    fn can_enter(&self, _me: &TRef, _g: &Game, _agent: &ARef, _cell: Pos, dir: Dir) -> bool {
        self.direction == dir
    }
    fn can_exit(&self, _me: &TRef, _g: &Game, _agent: &ARef, _cell: Pos, dir: Dir) -> bool {
        self.direction == dir
    }
    fn on_enter(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, dir: Dir) {
        if self.direction != dir {
            ev.cancel();
        }
    }
    fn on_exit(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, dir: Dir) {
        if self.direction != dir {
            ev.cancel();
        }
    }
    fn on_agent_enter(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _agent: &ARef, _cell: Pos, dir: Dir) {
        if self.direction != dir {
            ev.cancel();
        }
    }
    fn on_agent_exit(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _agent: &ARef, _cell: Pos, dir: Dir) {
        if self.direction != dir {
            ev.cancel();
        }
    }
    fn on_fly_over(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, flier: &InFlight) {
        if self.direction != flier.direction() {
            ev.cancel();
        }
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, _me: &TRef, g: &mut Game, cell: Pos, frame: i32) {
        if frame % 30 == 0 {
            g.rerender(cell, Layer::Terrain, &self.base.symbol);
        } else if frame % 15 == 0 {
            g.rerender(cell, Layer::Terrain, &self.colored);
        }
    }
}

// ---------------------------------------------------------------------------
// Urn

pub struct Urn {
    pub base: Base,
    pub item: Option<IRef>,
}
crate::piece!(Urn, "Urn", |s| match &s.item {
    None => "Urn".to_string(),
    Some(i) => format!("Urn|{}", esc(&i.key())),
});

impl Urn {
    fn smash(&self, g: &mut Game, cell: Pos) {
        if let Some(i) = &self.item {
            g.bag_add(cell, i.clone());
        }
        g.effect_add(cell, Rc::new(crate::pieces::effects::Smash::new()));
        g.set_terrain(cell, registry::terrain("Rubble"));
    }
}

impl Terrain for Urn {
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        if g.bag_empty(cell) {
            if g.selected().is(MELEE_WEAPON) {
                g.message(cell, "You smash open the urn");
                self.smash(g, cell);
            } else {
                g.message(cell, "The urn is too large");
            }
        }
        abstract_on_enter(self, g, ev, cell);
    }
    fn on_fly_over(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, flier: &InFlight) {
        let i = flier.item();
        if i.is_a("Bullet") || i.is_a("Arrow") {
            ev.cancel();
            self.smash(g, cell);
        }
        // otherwise things fly over it
    }
}

// ---------------------------------------------------------------------------
// VendingMachine

pub struct VendingMachine {
    pub base: Base,
    pub cost: i32,
}
crate::piece!(VendingMachine, "VendingMachine", |s| format!("VendingMachine|{}", s.cost));

impl Terrain for VendingMachine {
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        ev.cancel();
        if dir.is_diagonal() {
            return;
        }
        let Some(other) = g.adjacent(cell, dir) else { return };
        let gold = registry::item("GoldCoin");
        let other_item = g.cell(other).bag.last();
        let purse = g.player.bag.bag.count(&gold);
        match other_item {
            None => g.message(cell, "The vending machine is empty"),
            Some(_) if purse < self.cost => g.message(cell, &format!("You need {} gold coins", self.cost)),
            Some(item) => {
                for _ in 0..self.cost {
                    g.bag_remove_player(&gold);
                }
                g.bag_remove(other, &item);
                g.bag_add_player(item.clone());
                let s = item.definite_noun("You purchase {0}");
                g.message(cell, &s);
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Waterfall

fn waterfall_symbols() -> [Symbol; 5] {
    [
        Symbol::bg("&uml;", SURF, Some(OCEAN)),
        Symbol::bg("&uml;", WAVES, Some(OCEAN)),
        Symbol::bg("&asymp;", SURF, Some(OCEAN)),
        Symbol::bg("&hellip;", SURF, Some(OCEAN)),
        Symbol::bg("&hellip;", WAVES, Some(OCEAN)),
    ]
}

pub struct Waterfall {
    pub base: Base,
}
crate::piece!(Waterfall, "Waterfall");

impl Terrain for Waterfall {
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, _me: &TRef, g: &mut Game, cell: Pos, frame: i32) {
        if frame % 3 == 0 {
            g.rerender(cell, Layer::Terrain, &waterfall_symbols()[((frame % 15) / 3) as usize]);
        }
    }
}

// ---------------------------------------------------------------------------
// WishingWell

pub struct WishingWell {
    pub base: Base,
    pub terrain: TRef,
    pub state: State,
}
crate::piece!(WishingWell, "WishingWell", |s| format!("WishingWell|{}|{}", esc(&s.terrain.key()), s.state.name()));

impl WishingWell {
    pub fn new(terrain: TRef, state: State) -> WishingWell {
        let ts = terrain.symbol();
        WishingWell {
            base: Base::nc("Well", PENETRABLE, Symbol::io("&#1060;", OCEAN, ts.get_background(false), OCEAN, ts.get_background(true))),
            terrain,
            state,
        }
    }
    fn something_good_happens(g: &mut Game, cell: Pos) -> bool {
        let cur = g.player_change_health(0);
        if g.player_is(POISONED) {
            g.player_remove(POISONED);
            g.message(cell, "You are no longer poisoned.");
            return true;
        } else if g.player_is(WEAK) {
            g.player_remove(WEAK);
            g.message(cell, "You no longer feel weak.");
            return true;
        } else if cur < MAX_HEALTH {
            let h = g.player_change_health(0);
            let new = g.player_change_health(h - MAX_HEALTH);
            g.message(cell, &format!("You're healed {} points.", new - cur));
            return true;
        }
        g.message(cell, "Nothing happens.");
        false
    }
}

impl Terrain for WishingWell {
    fn on_drop(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, item: &IRef) {
        if !item.is_a("Grenade") {
            let s = item.definite_noun("{0} falls into the well");
            g.cancel_at(ev, cell, &s);
        }
    }
    fn on_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        ev.cancel();
        let sel = g.selected();
        if sel.is_a("GoldCoin") {
            g.bag_remove_player(&sel);
            g.message(cell, "You toss a coin into the well. ");
            if self.state == State::On {
                if WishingWell::something_good_happens(g, cell) {
                    let ww = terrainutils::terrain_other_state(me, self.state);
                    g.set_terrain(cell, ww);
                }
            } else {
                g.message(cell, "Nothing happens.");
            }
        } else if sel.is_a("Rock") {
            g.message(cell, "You toss a rock into the well. It's calming, isn't it?");
        } else if !sel.is_a("EmptyHanded") {
            g.message(cell, "Try a coin...");
        }
    }
}

// ---------------------------------------------------------------------------

pub fn register() {
    registry::register("Mud", |_| {
        PieceRef::T(Rc::new(Sticky {
            base: Base::nc("Mud", TRAVERSABLE | PENETRABLE | ETHEREAL, Symbol::bg("&emsp;", NONE, Some(MUD))),
            tn: "Mud",
            middle: "Mud",
            msg: "You're stuck in the mud",
        }))
    });
    registry::register("Swamp", |_| {
        PieceRef::T(Rc::new(Sticky {
            base: Base::nc("Swamp", TRAVERSABLE | PENETRABLE | ETHEREAL, Symbol::bg("&#8230;", BUSHES, Some(OCEAN))),
            tn: "Swamp",
            middle: "Swamp",
            msg: "You're stuck in the swamp",
        }))
    });
    registry::register("ShallowSwamp", |_| {
        PieceRef::T(Rc::new(Sticky {
            base: Base::nc("Swamp", TRAVERSABLE | PENETRABLE | ETHEREAL, Symbol::bg("&#8230;", BUSHES, Some(SURF))),
            tn: "ShallowSwamp",
            // the Java tests for Swamp here too
            middle: "Swamp",
            msg: "You're stuck in the swamp",
        }))
    });
    registry::register("Ocean", |_| PieceRef::T(Rc::new(Ocean { base: Base::nc("Ocean", AQUATIC, Symbol::bg("&emsp;", NONE, Some(OCEAN))) })));
    registry::register("Pier", |_| plain(Plain::new("Pier", "Pier", TRAVERSABLE | PENETRABLE, Symbol::bg("&emsp;", NONE, Some(PIER)))));
    registry::register("Pit", |_| {
        PieceRef::T(Rc::new(Pit { base: Base::nc("Pit", PENETRABLE, Symbol::io("U", NEARBLACK, Some(BLACK), BLACK, Some(BUILDING_FLOOR))) }))
    });
    registry::register("PressurePlate", |a| {
        PieceRef::T(Rc::new(PressurePlate {
            base: Base::nc(
                "Pressure Plate",
                TRAVERSABLE | PENETRABLE,
                Symbol::io("&Xi;", NEARBLACK, Some(BLACK), BARELY_BUILDING_WALL, Some(BUILDING_FLOOR)),
            ),
            plate: col(&a[1]),
        }))
    });
    registry::register("Pylon", |a| {
        let color = col(&a[1]);
        PieceRef::T(Rc::new(Pylon {
            base: Base::new(
                &format!("{} Pylon", color.name()),
                0,
                color,
                Symbol::adv_io("&Delta;", "&and;", color, None, color, Some(BUILDING_FLOOR)),
            ),
            state: State::by_name(&a[2]),
            board_id: a[3].clone(),
            x: a[4].parse().unwrap(),
            y: a[5].parse().unwrap(),
        }))
    });
    registry::register("PyramidWall", |a| {
        let color = col(&a[1]);
        let mut p = Plain::new("PyramidWall", "Wall", 0, Symbol::io("&emsp;", NONE, Some(color), NONE, Some(color)));
        p.key = format!("PyramidWall|{}", color.name());
        plain(p)
    });
    registry::register("Raft", |_| {
        // the Java fetches Water and Ocean in the constructor
        let _ = (registry::terrain("Water"), registry::terrain("Ocean"));
        PieceRef::T(Rc::new(Raft { base: Base::nc("Raft", TRAVERSABLE | PENETRABLE, Symbol::adv_bg("&equiv;", "&#8803;", SIENNA, Some(DARKKHAKI))) }))
    });
    registry::register("Reflector", |a| {
        PieceRef::T(Rc::new(Reflector::new(Dir::by_name(&a[1]).expect("direction"), col(&a[2]))))
    });
    registry::register("Rubble", |_| PieceRef::T(Rc::new(OpeningMarker::new("Rubble", "Rubble-Strewn Floor", "&#4347;", "&there4;"))));
    registry::register("RustyGate", |_| {
        PieceRef::T(Rc::new(RustyGate {
            base: Base::nc("Rusty Gate", PENETRABLE, Symbol::io("#", SANDYBROWN, None, SADDLEBROWN, Some(BUILDING_FLOOR))),
        }))
    });
    registry::register("Sand", |_| plain(Plain::new("Sand", "Sand", TRAVERSABLE | PENETRABLE, Symbol::bg("&emsp;", NONE, Some(SAND)))));
    registry::register("ShallowWater", |_| {
        plain(Plain::new("ShallowWater", "Shallow Water", TRAVERSABLE | PENETRABLE, Symbol::bg("&emsp;", NONE, Some(SURF))))
    });
    registry::register("Surf", |_| {
        let mut p = Plain::new("Surf", "Surf", TRAVERSABLE | PENETRABLE, Symbol::bg("&emsp;", NONE, Some(SURF)));
        p.parents = &["ShallowWater"];
        plain(p)
    });
    registry::register("Shooter", |a| {
        PieceRef::T(Rc::new(Shooter {
            base: Base::new("Shooter", 0, col(&a[3]), Symbol::adv_io("&#1078;", "&#8903;", SALMON, Some(NEARBLACK), SALMON, Some(BUILDING_WALL))),
            ammo: unesc_item(&a[1]),
            direction: Dir::by_name(&a[2]).expect("direction"),
            state: State::by_name(&a[4]),
        }))
    });
    registry::register("Sign", |a| PieceRef::T(Rc::new(Sign::new(unesc_terrain(&a[1]), &a[2]))));
    registry::register("Sky", |_| plain(Plain::new("Sky", "Sky", ETHEREAL | PENETRABLE, Symbol::bg("&emsp;", NONE, Some(SKYBLUE)))));
    registry::register("StairsDown", |_| {
        PieceRef::T(Rc::new(Stairs {
            base: Base::nc("Stairs Down", TRAVERSABLE | PENETRABLE | VERTICAL, Symbol::io("&gt;", WHITE, None, BLACK, Some(BUILDING_FLOOR))),
            up: false,
        }))
    });
    registry::register("StairsUp", |_| {
        PieceRef::T(Rc::new(Stairs {
            base: Base::nc("Stairs Up", TRAVERSABLE | PENETRABLE | VERTICAL, Symbol::io("&lt;", WHITE, None, BLACK, Some(BUILDING_FLOOR))),
            up: true,
        }))
    });
    registry::register("Switch", |a| {
        let color = col(&a[1]);
        let state = State::by_name(&a[2]);
        let sym = if state.is_on() { Symbol::bg("!", BLACK, Some(color)) } else { Symbol::bg("&#161;", BLACK, Some(color)) };
        PieceRef::T(Rc::new(Switch { base: Base::new(&format!("{} Switch", color.name()), 0, color, sym), state }))
    });
    registry::register("Teleporter", |a| {
        PieceRef::T(Rc::new(Teleporter {
            base: Base::nc("Teleporter", PENETRABLE, teleporter_symbols()[3].clone()),
            board_id: a[1].clone(),
            x: a[2].parse().unwrap(),
            y: a[3].parse().unwrap(),
        }))
    });
    registry::register("Throne", |a| {
        let d = Dir::by_name(&a[1]).expect("direction");
        if d != Dir::North && d != Dir::South {
            panic!("Throne must be north/south");
        }
        let adv = if d == Dir::North { "&#9691;" } else { "&#9690;" };
        PieceRef::T(Rc::new(Throne {
            base: Base::nc("Throne", TRAVERSABLE | PENETRABLE, Symbol::adv_io("&plusmn;", adv, SILVER, Some(BLACK), BUILDING_WALL, Some(BUILDING_FLOOR))),
            direction: d,
        }))
    });
    registry::register("TrashPile", |_| {
        plain(Plain::new(
            "TrashPile",
            "Trash Pile",
            TRAVERSABLE | PENETRABLE | HIDES_ITEMS,
            Symbol::io("%", SIENNA, Some(BLACK), SIENNA, Some(BUILDING_FLOOR)),
        ))
    });
    registry::register("Turnstile", |a| PieceRef::T(Rc::new(Turnstile::new(Dir::by_name(&a[1]).expect("direction"), col(&a[2])))));
    registry::register("Urn", |a| {
        PieceRef::T(Rc::new(Urn {
            base: Base::nc("Urn", 0, Symbol::io("u", DARKGOLDENROD, Some(BLACK), DARKGOLDENROD, Some(BUILDING_FLOOR))),
            item: if a.len() == 1 { None } else { Some(unesc_item(&a[1])) },
        }))
    });
    registry::register("VendingMachine", |a| {
        let cost: i32 = a[1].parse().unwrap();
        let _ = registry::item("GoldCoin");
        PieceRef::T(Rc::new(VendingMachine {
            // the Java name shows a gold bullet in HTML
            base: Base::nc(
                &format!("Vending Machine ({cost}\u{2022} apiece)"),
                0,
                Symbol::io("&#247;", GOLD, Some(NEARBLACK), GOLDENROD, Some(BUILDING_WALL)),
            ),
            cost,
        }))
    });
    registry::register("Wall", |_| plain(Plain::new("Wall", "Wall", 0, Symbol::io("&emsp;", NONE, Some(NEARBLACK), NONE, Some(BUILDING_WALL)))));
    registry::register("Water", |_| plain(Plain::new("Water", "Water", AQUATIC, Symbol::bg("&emsp;", NONE, Some(OCEAN)))));
    registry::register("Waterfall", |_| PieceRef::T(Rc::new(Waterfall { base: Base::nc("Waterfall", 0, waterfall_symbols()[0].clone()) })));
    registry::register("Weeds", |_| plain(Plain::new("Weeds", "Weeds", TRAVERSABLE | PENETRABLE, Symbol::bg("&#8230;", GRASS, Some(TAN)))));
    registry::register("WishingWell", |a| PieceRef::T(Rc::new(WishingWell::new(unesc_terrain(&a[1]), State::by_name(&a[2])))));
    registry::register("WoodPiling", |_| plain(Plain::new("WoodPiling", "Wood Piling", 0, Symbol::bg("&emsp;", NONE, Some(WOOD_PILING)))));
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::io::read_board;

    /// A 40x25 board of one terrain key, with a legend of extra tokens.
    pub fn board(fill: &str, extra: &[(&str, &str)], rows: &[(usize, &str)]) -> String {
        let mut diagram: Vec<String> = (0..25).map(|_| ".".repeat(40)).collect();
        for (y, r) in rows {
            let mut row: Vec<char> = diagram[*y].chars().collect();
            for (i, c) in r.chars().enumerate() {
                row[i] = c;
            }
            diagram[*y] = row.into_iter().collect();
        }
        let mut legend = serde_json::Map::new();
        legend.insert(".".into(), serde_json::json!(fill));
        for (t, k) in extra {
            legend.insert(t.to_string(), serde_json::json!(k));
        }
        serde_json::json!({"outside": false, "startX": 1, "startY": 1, "diagram": diagram, "terrain": legend}).to_string()
    }

    fn game(json: &str) -> Game {
        let mut g = Game::new(42);
        g.log_events = false;
        g.in_progress = true;
        read_board(&mut g, json, true).unwrap();
        g
    }

    #[test]
    fn walls_stop_the_player() {
        let mut g = game(&board("Floor", &[("#", "Wall")], &[(1, "...#")]));
        assert_eq!(g.current(), Pos::new(1, 1));
        g.move_player(Dir::East);
        assert_eq!(g.current(), Pos::new(2, 1));
        g.move_player(Dir::East);
        assert_eq!(g.current(), Pos::new(2, 1));
    }

    #[test]
    fn switch_toggles_and_opens_doors() {
        let mut g = game(&board("Floor", &[("s", "Switch|Red|off")], &[(1, "..s")]));
        g.move_player(Dir::East);
        assert_eq!(g.current(), Pos::new(1, 1));
        assert_eq!(g.terrain(Pos::new(2, 1)).key(), "Switch|Red|on");
        g.move_player(Dir::SouthEast);
        assert_eq!(g.current(), Pos::new(2, 2));
        assert_eq!(g.terrain(Pos::new(2, 1)).key(), "Switch|Red|on");
    }

    #[test]
    fn reflector_turns_shots_and_rotates() {
        let r = Reflector::new(Dir::NorthEast, RED);
        assert_eq!(r.reflected_direction(Dir::East), Dir::North);
        assert_eq!(r.reflected_direction(Dir::NorthEast), Dir::SouthWest);
        let mut g = game(&board("Floor", &[("r", "Reflector|northeast|Red")], &[(1, "..r")]));
        g.move_player(Dir::East);
        assert_eq!(g.terrain(Pos::new(2, 1)).key(), "Reflector|east|Red");
    }

    #[test]
    fn turnstile_one_way() {
        let mut g = game(&board("Floor", &[("t", "Turnstile|east|Red")], &[(1, "..t")]));
        g.move_player(Dir::East);
        assert_eq!(g.current(), Pos::new(2, 1));
        g.move_player(Dir::West);
        assert_eq!(g.current(), Pos::new(2, 1));
        g.move_player(Dir::East);
        assert_eq!(g.current(), Pos::new(3, 1));
    }

    #[test]
    fn sign_says_its_message_and_keeps_its_terrain() {
        let mut g = game(&board("Floor", &[("s", "Sign|Floor|Hello there")], &[(1, "..s")]));
        let t = g.terrain(Pos::new(2, 1));
        assert!(t.is(TRAVERSABLE));
        assert!(t.is_a("TerrainProxy"));
        g.move_player(Dir::East);
        assert_eq!(g.current(), Pos::new(2, 1));
        assert!(g.msgs.iter().any(|m| m.shown.iter().any(|s| s == "Hello there")));
        assert_eq!(t.key(), "Sign|Floor|Hello there");
    }

    #[test]
    fn pit_blocks_and_stairs_tell() {
        let mut g = game(&board("Floor", &[("p", "Pit"), ("<", "StairsUp")], &[(1, "..p"), (2, ".<")]));
        g.move_player(Dir::East);
        assert_eq!(g.current(), Pos::new(1, 1));
        g.move_player(Dir::South);
        assert_eq!(g.current(), Pos::new(1, 2));
        assert!(g.msgs.iter().any(|m| m.shown.iter().any(|s| s == "Use 'z' to go up")));
    }

    #[test]
    fn grasses_and_water_keys() {
        for k in ["Grass", "TallGrass", "BeachGrass", "BunchGrass", "Scrub", "SwampGrass", "Surf", "Water", "Ocean", "Sky", "Mud"] {
            assert_eq!(registry::terrain(k).key(), k);
        }
        assert!(registry::terrain("TallGrass").is_a("Grass"));
        assert!(registry::terrain("Surf").is_a("ShallowWater"));
        assert_eq!(registry::terrain("PyramidWall|Red").key(), "PyramidWall|Red");
        assert_eq!(registry::terrain("Pylon|Red|off|island.x|3|4").key(), "Pylon|Red|off|island.x|3|4");
    }
}
