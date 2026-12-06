//! terrain/*.java, Altar to LowRocks (the rest is in terrain2.rs), with
//! OpeningMarker for Boards and EmptyChest, the Cliff decorator, and the
//! Fence, which the Java keeps here although it is an immobile agent.

use std::rc::Rc;

use crate::color::*;
use crate::combat;
use crate::dir::Dir;
use crate::flags::*;
use crate::game::{Game, Layer};
use crate::piece::*;
use crate::registry::{self, esc, unesc_item, unesc_terrain};
use crate::state::State;
use crate::symbol::Symbol;
use crate::terrainutils::{random_cell, terrain_other_state, toggle_cell_state};

fn t<T: Terrain + 'static>(x: T) -> PieceRef {
    PieceRef::T(Rc::new(x))
}

fn simple(name: &str, flags: u32, sym: Symbol) -> Base {
    Base::nc(name, flags, sym)
}

// ---------------------------------------------------------------------------
// Plain terrains

pub struct Floor {
    pub base: Base,
}
crate::piece!(Floor, "Floor");
impl Terrain for Floor {}

pub struct Bushes {
    pub base: Base,
}
crate::piece!(Bushes, "Bushes");
impl Terrain for Bushes {}

pub struct ChalkedFloor {
    pub base: Base,
}
crate::piece!(ChalkedFloor, "ChalkedFloor");
impl Terrain for ChalkedFloor {}

pub struct Dirt {
    pub base: Base,
}
crate::piece!(Dirt, "Dirt");
impl Terrain for Dirt {}

pub struct Field {
    pub base: Base,
}
crate::piece!(Field, "Field");
impl Terrain for Field {}

pub struct Forest {
    pub base: Base,
}
crate::piece!(Forest, "Forest");
impl Terrain for Forest {}

pub struct Haystack {
    pub base: Base,
}
crate::piece!(Haystack, "Haystack");
impl Terrain for Haystack {}

pub struct Lava {
    pub base: Base,
}
crate::piece!(Lava, "Lava");
impl Terrain for Lava {}

pub struct LowRocks {
    pub base: Base,
}
crate::piece!(LowRocks, "LowRocks");
impl Terrain for LowRocks {}

/// High rocks stop anything flying over them.
pub struct HighRocks {
    pub base: Base,
}
crate::piece!(HighRocks, "HighRocks");
impl Terrain for HighRocks {
    fn on_fly_over(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, _flier: &InFlight) {
        ev.cancel();
    }
}

pub struct ImpassableCliffs {
    pub base: Base,
}
crate::piece!(ImpassableCliffs, "ImpassableCliffs");
impl Terrain for ImpassableCliffs {
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        g.cancel_at(ev, cell, "The rocks are too steep to climb here.");
    }
}

/// Items dropped on a cloud fall through it.
pub struct Cloud {
    pub base: Base,
}
crate::piece!(Cloud, "Cloud");
impl Terrain for Cloud {
    fn on_drop(&self, _me: &TRef, g: &mut Game, ev: &mut Event, _cell: Pos, item: &IRef) {
        g.cancel_msg(ev, &format!("The {} falls through the clouds...", item.name()));
    }
}

pub struct Altar {
    pub base: Base,
    pub direction: Dir,
}
crate::piece!(Altar, "Altar", |s| format!("Altar|{}", s.direction.name()));
impl Terrain for Altar {}

pub struct Flowers {
    pub base: Base,
}
crate::piece!(Flowers, "Flowers", |s| format!("Flowers|{}", s.base.color.name()));
impl Terrain for Flowers {}

// ---------------------------------------------------------------------------
// OpeningMarker: Boards and EmptyChest, closed while their Open effect plays.

pub struct OpeningMarker {
    pub base: Base,
    pub type_name: &'static str,
}

impl Piece for OpeningMarker {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.type_name
    }
    fn is_a(&self, c: &str) -> bool {
        c == self.type_name || c == "OpeningMarker"
    }
    fn key(&self) -> String {
        self.type_name.to_string()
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

fn opening_marker(type_name: &'static str, name: &str, entity: &str, fancy: &str) -> OpeningMarker {
    OpeningMarker {
        base: simple(
            name,
            PENETRABLE | TRAVERSABLE,
            Symbol::adv_io(entity, fancy, NEARBLACK, None, BARELY_BUILDING_WALL, Some(BUILDING_FLOOR)),
        ),
        type_name,
    }
}

// ---------------------------------------------------------------------------
// BeeHive

pub struct BeeHive {
    pub base: Base,
    pub state: State,
}
crate::piece!(BeeHive, "BeeHive", |s| format!("BeeHive|{}|{}", s.base.color.name(), s.state.name()));

impl BeeHive {
    fn bee(&self) -> ARef {
        registry::agent(&format!("KillerBee|{}", self.base.color.name()))
    }
    fn annoy_hive(&self, me: &TRef, g: &mut Game, to: Pos) {
        if self.state.is_off() {
            let bee = self.bee();
            let cells = g.adjacent_cells_with(to, |g, c, d| g.can_enter_cell(c, to, &bee, d, false));
            for c in cells {
                g.set_agent(c, bee.clone());
            }
            toggle_cell_state(g, to, me, self.state);
        }
    }
}

impl Terrain for BeeHive {
    fn can_exit(&self, _me: &TRef, _g: &Game, agent: &ARef, _cell: Pos, _dir: Dir) -> bool {
        agent.is_a("KillerBee")
    }
    fn on_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        ev.cancel();
        self.annoy_hive(me, g, cell);
    }
    fn on_fly_over(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _flier: &InFlight) {
        ev.cancel();
        self.annoy_hive(me, g, cell);
    }
    fn on_agent_exit(&self, _me: &TRef, _g: &mut Game, _ev: &mut Event, _agent: &ARef, _cell: Pos, _dir: Dir) {}
    fn is_color_listener(&self) -> bool {
        true
    }
    fn on_color_event(&self, _me: &TRef, g: &mut Game, cell: Pos, _origin: Pos) {
        if g.agent(cell).is_none() {
            g.set_agent(cell, self.bee());
        }
    }
}

// ---------------------------------------------------------------------------
// Bookshelf

pub struct Bookshelf {
    pub base: Base,
    pub item: Option<IRef>,
}
crate::piece!(Bookshelf, "Bookshelf", |s| match &s.item {
    Some(i) => format!("Bookshelf|{}", esc(&i.key())),
    None => "Bookshelf".to_string(),
});

fn bookshelf_marked() -> Symbol {
    Symbol::adv_io("&equiv;", "&#8803;", LIMEGREEN, Some(BLACK), LIMEGREEN, Some(BUILDING_FLOOR))
}

impl Terrain for Bookshelf {
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        if dir.is_diagonal() {
            g.cancel_msg(ev, "It's a little too far to reach.");
            return;
        }
        abstract_on_enter(self, g, ev, cell);
        if let Some(item) = &self.item {
            g.modal_message(&item.indefinite_noun("Searching the bookshelf, you find {0}"));
            g.bag_add_player(item.clone());
            g.set_terrain(cell, registry::terrain("Bookshelf"));
        } else {
            g.message(cell, "You find nothing on the bookshelf.");
        }
    }
    fn on_adjacent_to(&self, _me: &TRef, g: &mut Game, cell: Pos) {
        if self.item.is_some() && g.player_is(DETECT_HIDDEN) {
            g.rerender(cell, Layer::Terrain, &bookshelf_marked());
        }
    }
    fn on_not_adjacent_to(&self, _me: &TRef, g: &mut Game, cell: Pos) {
        let s = self.base.symbol.clone();
        g.rerender(cell, Layer::Terrain, &s);
    }
}

// ---------------------------------------------------------------------------
// Bridge

pub struct Bridge {
    pub base: Base,
    pub terrain: TRef,
}
crate::piece!(Bridge, "Bridge", |s| format!("Bridge|{}", esc(&s.terrain.key())));

impl Terrain for Bridge {
    fn can_enter(&self, _me: &TRef, _g: &Game, _agent: &ARef, _cell: Pos, dir: Dir) -> bool {
        !dir.is_diagonal()
    }
    fn can_exit(&self, _me: &TRef, _g: &Game, _agent: &ARef, _cell: Pos, dir: Dir) -> bool {
        !dir.is_diagonal()
    }
    fn on_enter(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, dir: Dir) {
        if dir.is_diagonal() || dir.is_vertical() {
            ev.cancel();
        }
    }
    fn on_exit(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, dir: Dir) {
        if dir.is_diagonal() || dir.is_vertical() {
            ev.cancel();
        }
    }
}

// ---------------------------------------------------------------------------
// BubblingLava

pub struct BubblingLava {
    pub base: Base,
}
crate::piece!(BubblingLava, "BubblingLava");

fn bubbling_symbols() -> [Symbol; 8] {
    [
        Symbol::bg(".", LIGHTPINK, Some(LAVA)),
        Symbol::bg(":", LIGHTPINK, Some(LAVA)),
        Symbol::bg("&#39;", LIGHTPINK, Some(LAVA)),
        Symbol::bg("&#957;", LIGHTPINK, Some(LAVA)),
        Symbol::bg("&#8756;", LIGHTPINK, Some(LAVA)),
        Symbol::bg("&#8901;", LIGHTPINK, Some(LAVA)),
        Symbol::bg(".", LIGHTPINK, Some(LAVA)),
        Symbol::bg("&emsp;", NONE, Some(LAVA)),
    ]
}

impl BubblingLava {
    fn find_adjacent_lava(g: &Game, cell: Option<Pos>, lava: &TRef) -> Option<Pos> {
        let cell = cell?;
        let cells = g.adjacent_cells_with(cell, |g, c, _| Rc::ptr_eq(&g.terrain(c), lava));
        random_cell(g, &cells)
    }
}

impl Terrain for BubblingLava {
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, me: &TRef, g: &mut Game, cell: Pos, frame: i32) {
        if frame % 4 == 0 {
            let t = (frame % 36) / 4;
            if t < 8 {
                g.rerender(cell, Layer::Terrain, &bubbling_symbols()[t as usize]);
            } else {
                let lava = registry::terrain("Lava");
                let to = Self::find_adjacent_lava(g, Some(cell), &lava);
                let to = Self::find_adjacent_lava(g, to, &lava);
                if let Some(to) = to {
                    g.set_terrain(cell, lava);
                    g.set_terrain(to, me.clone());
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// CaveEntrance

pub struct CaveEntrance {
    pub base: Base,
}
crate::piece!(CaveEntrance, "CaveEntrance");

impl Terrain for CaveEntrance {
    fn on_exit(&self, _me: &TRef, g: &mut Game, ev: &mut Event, _cell: Pos, dir: Dir) {
        if (g.is_outside() && dir == Dir::Up) || (!g.is_outside() && dir == Dir::Down) {
            ev.cancel();
        }
    }
    fn on_enter(&self, _me: &TRef, g: &mut Game, _ev: &mut Event, cell: Pos, _dir: Dir) {
        if g.is_outside() {
            g.message(cell, "Use 'z' to enter the cave");
        } else {
            g.message(cell, "Use 'z' to exit the cave");
        }
    }
}

// ---------------------------------------------------------------------------
// Chest and Crate

pub struct Chest {
    pub base: Base,
    pub item: Option<IRef>,
    pub count: i32,
}
crate::piece!(Chest, "Chest", |s| match &s.item {
    None => format!("Chest|{}", s.base.color.name()),
    Some(i) => format!("Chest|{}|{}|{}", esc(&i.key()), s.count, s.base.color.name()),
});

impl Chest {
    fn new(item: Option<IRef>, count: i32, color: Col) -> Chest {
        if color == NONE {
            panic!("Chest must have a color");
        }
        Chest {
            base: Base::new(
                &format!("{} Chest", color.name()),
                PENETRABLE,
                color,
                Symbol::adv_io("x", "&#8864;", color, None, color, Some(BUILDING_FLOOR)),
            ),
            item,
            count,
        }
    }
}

impl Terrain for Chest {
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        if g.bag_empty(cell) {
            let sel = g.selected();
            if sel.is_a("Key") {
                if sel.color() == self.base.color {
                    g.open_container(cell, "chest", self.item.clone(), self.count, "EmptyChest");
                    g.bag_remove_player(&sel);
                } else {
                    g.message(cell, "The key is not the right color");
                }
            } else {
                g.message(cell, "A large locked chest blocks your way");
            }
        }
        abstract_on_enter(self, g, ev, cell);
    }
}

pub struct Crate {
    pub base: Base,
    pub item: Option<IRef>,
    pub count: i32,
}
crate::piece!(Crate, "Crate", |s| match &s.item {
    None => "Crate".to_string(),
    Some(i) => format!("Crate|{}|{}", esc(&i.key()), s.count),
});

impl Crate {
    fn new(item: Option<IRef>, count: i32) -> Crate {
        Crate {
            base: simple("Crate", PENETRABLE, Symbol::adv_io("x", "&#8864;", WHITE, None, BLACK, Some(BUILDING_FLOOR))),
            item,
            count,
        }
    }
}

impl Terrain for Crate {
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        if g.bag_empty(cell) {
            let sel = g.selected();
            if sel.is_a("Crowbar") {
                g.open_container(cell, "crate", self.item.clone(), self.count, "Boards");
            } else {
                g.message(cell, "A large crate. It can't be moved, but try prying it open");
            }
        }
        abstract_on_enter(self, g, ev, cell);
    }
}

// ---------------------------------------------------------------------------
// Cliff: a decorator; you can only walk on and off it from the terrain it
// sits on.

pub struct Cliff {
    pub base: Base,
    pub terrain: TRef,
}

impl Cliff {
    pub fn new(terrain: TRef) -> Cliff {
        Cliff { base: Base::new(&terrain.name(), 0, NONE, terrain.symbol()), terrain }
    }
    fn differs(&self, g: &Game, cell: Pos, dir: Dir) -> bool {
        match g.adjacent(cell, dir) {
            Some(c) => !Rc::ptr_eq(&g.apparent_terrain(c), &self.terrain),
            None => false,
        }
    }
}

impl Piece for Cliff {
    fn base(&self) -> &Base {
        &self.base
    }
    fn is(&self, f: u32) -> bool {
        self.terrain.is(f)
    }
    fn type_name(&self) -> &'static str {
        "Cliff"
    }
    fn is_a(&self, c: &str) -> bool {
        matches!(c, "Cliff" | "Decorator" | "TerrainProxy")
    }
    fn key(&self) -> String {
        format!("Cliff|{}", esc(&self.terrain.key()))
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Terrain for Cliff {
    fn can_enter(&self, _me: &TRef, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        self.terrain.can_enter(&self.terrain, g, agent, cell, dir) && !self.same_behind(g, cell, dir.reverse())
    }
    fn can_exit(&self, _me: &TRef, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        self.terrain.can_exit(&self.terrain, g, agent, cell, dir) && !self.same_behind(g, cell, dir)
    }
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        self.terrain.on_enter(&self.terrain, g, ev, cell, dir);
        if self.differs(g, cell, dir.reverse()) {
            g.cancel_msg(ev, "It's too steep to climb up here.");
        }
    }
    fn on_exit(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        self.terrain.on_exit(&self.terrain, g, ev, cell, dir);
        if self.differs(g, cell, dir) {
            g.cancel_msg(ev, "It's too steep to climb down here.");
        }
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
        Rc::new(Cliff::new(t))
    }
}

impl Cliff {
    /// The neighbour in `dir` shows the same terrain this cliff sits on
    /// (the Java's `getApparentTerrain() != terrain`, negated).
    fn same_behind(&self, g: &Game, cell: Pos, dir: Dir) -> bool {
        match g.adjacent(cell, dir) {
            Some(c) => Rc::ptr_eq(&g.apparent_terrain(c), &self.terrain),
            None => false,
        }
    }
}

// ---------------------------------------------------------------------------
// Crevasse: invisible until you are next to it.

pub struct Crevasse {
    pub base: Base,
}
crate::piece!(Crevasse, "Crevasse");

impl Terrain for Crevasse {
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        abstract_on_enter(self, g, ev, cell);
        if ev.is_cancelled() {
            g.cancel_msg(ev, "A deep crevasse spans before you");
        }
    }
    fn on_adjacent_to(&self, _me: &TRef, g: &mut Game, cell: Pos) {
        g.rerender(cell, Layer::Terrain, &Symbol::bg("&asymp;", BLACK, Some(VERYBLACK)));
    }
    fn on_not_adjacent_to(&self, _me: &TRef, g: &mut Game, cell: Pos) {
        g.rerender(cell, Layer::Terrain, &Symbol::bg("&emsp;", NONE, Some(BLACK)));
    }
}

// ---------------------------------------------------------------------------
// Door

pub struct Door {
    pub base: Base,
    pub state: State,
}
crate::piece!(Door, "Door", |s| format!("Door|{}|{}", s.base.color.name(), s.state.name()));

impl Door {
    fn new(color: Col, state: State) -> Door {
        let sym = if state.is_on() {
            Symbol::io("&middot;", color, None, color, Some(BUILDING_FLOOR))
        } else {
            Symbol::io("&middot;", WHITE, Some(color), BUILDING_FLOOR, Some(color))
        };
        Door { base: Base::new(&format!("{} Door", color.name()), 0, color, sym), state }
    }
}

impl Terrain for Door {
    fn can_enter(&self, _me: &TRef, _g: &Game, _agent: &ARef, _cell: Pos, dir: Dir) -> bool {
        self.state.is_on() && !dir.is_diagonal()
    }
    fn can_exit(&self, _me: &TRef, _g: &Game, _agent: &ARef, _cell: Pos, dir: Dir) -> bool {
        !dir.is_diagonal()
    }
    fn on_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        if dir.is_diagonal() || dir.is_vertical() {
            ev.cancel();
            return;
        }
        let item = g.selected();
        let key_fits = item.is_a("Key") && item.color() == self.base.color && g.agent(cell).is_none();
        if self.state.is_off() {
            if key_fits {
                self.on_color_event(me, g, cell, cell);
                g.bag_remove_player(&item);
                g.cancel_at(ev, cell, "Door unlocks.");
            } else {
                g.cancel_at(ev, cell, "The door is locked.");
            }
        } else if key_fits {
            self.on_color_event(me, g, cell, cell);
            g.bag_remove_player(&item);
            g.cancel_at(ev, cell, "You lock the door.");
        }
    }
    fn on_exit(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, dir: Dir) {
        if dir.is_diagonal() || dir.is_vertical() {
            ev.cancel();
        }
    }
    fn on_agent_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        if agent.is_a("Boulder") {
            g.cancel_at(ev, cell, "It's too big.");
        } else if dir.is_diagonal() || dir.is_vertical() || self.state == State::Off {
            ev.cancel();
        }
    }
    fn on_agent_exit(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _agent: &ARef, _cell: Pos, dir: Dir) {
        if dir.is_diagonal() || dir.is_vertical() {
            ev.cancel();
        }
    }
    fn on_fly_over(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, flier: &InFlight) {
        if self.state.is_off() || flier.direction().is_diagonal() {
            ev.cancel();
        }
    }
    fn is_color_listener(&self) -> bool {
        true
    }
    fn on_color_event(&self, me: &TRef, g: &mut Game, cell: Pos, _origin: Pos) {
        toggle_cell_state(g, cell, me, self.state);
    }
}

// ---------------------------------------------------------------------------
// The Euclidean engines and transporter

pub struct EuclideanEngine {
    pub base: Base,
    pub state: State,
}
crate::piece!(EuclideanEngine, "EuclideanEngine", |s| format!(
    "EuclideanEngine|{}|{}",
    s.base.color.name(),
    s.state.name()
));

impl EuclideanEngine {
    fn symbols(&self) -> [Symbol; 3] {
        let c = self.base.color;
        [
            Symbol::io("&loz;", c, None, c, Some(BUILDING_FLOOR)),
            Symbol::io("&loz;", BLACK, Some(c), BUILDING_FLOOR, Some(c)),
            Symbol::io("&diams;", c, None, c, Some(BUILDING_FLOOR)),
        ]
    }
    fn power_euclidean_transporter(g: &mut Game, last: Pos) {
        let mut count = 0;
        g.visit_all(|g, p| {
            let t = g.apparent_terrain(p);
            if let Some(ee) = t.as_any().downcast_ref::<EuclideanEngine>() {
                if ee.state == State::On {
                    count += 1;
                }
            }
        });
        if count == 4 {
            let cell = g.find(|g, p| g.apparent_terrain(p).is_a("EuclideanTransporter"));
            g.message(last, "As the last engine starts, the Euclidean Transporter also powers up.");
            if let Some(cell) = cell {
                let t = g.terrain(cell);
                toggle_cell_state(g, cell, &t, State::Off);
            }
        }
    }
}

impl Terrain for EuclideanEngine {
    fn on_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        ev.cancel();
        if self.state.is_off() {
            let item = g.selected();
            if item.is_a("EuclideanShard") {
                if item.color() == self.base.color {
                    g.bag_remove_player(&item);
                    toggle_cell_state(g, cell, me, self.state);
                    Self::power_euclidean_transporter(g, cell);
                } else {
                    g.message(cell, "The shard is not the right color for this engine");
                }
            } else if !item.is_a("EmptyHanded") {
                g.message(cell, &format!("It isn't working, and the {} doesn't seem to help", item.name()));
            }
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
            g.rerender(cell, Layer::Terrain, &self.symbols()[(frame % 3) as usize]);
        }
    }
}

pub struct EuclideanTransporter {
    pub base: Base,
    pub board_id: String,
    pub x: i32,
    pub y: i32,
    pub state: State,
}
crate::piece!(EuclideanTransporter, "EuclideanTransporter", |s| format!(
    "EuclideanTransporter|{}|{}|{}|{}",
    s.board_id,
    s.x,
    s.y,
    s.state.name()
));

fn transporter_symbols() -> [Symbol; 4] {
    [
        Symbol::io("&Theta;", RED, None, RED, Some(BUILDING_FLOOR)),
        Symbol::io("O", BLUE, None, BLUE, Some(BUILDING_FLOOR)),
        Symbol::io("&Theta;", RED, None, RED, Some(BUILDING_FLOOR)),
        Symbol::io("O", BLUE, None, BLUE, Some(BUILDING_FLOOR)),
    ]
}

impl Terrain for EuclideanTransporter {
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        if self.state.is_on() {
            let board = self.board_id.clone();
            g.player_teleport(ev, dir, &board, self.x, self.y);
        } else {
            g.message(cell, "You're standing on a complex device");
        }
    }
    fn on_agent_enter(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _agent: &ARef, _cell: Pos, _dir: Dir) {
        if self.state.is_on() {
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
        if self.state.is_on() && frame % 3 == 0 {
            g.rerender(cell, Layer::Terrain, &transporter_symbols()[(frame % 4) as usize]);
        }
    }
}

// ---------------------------------------------------------------------------
// Exchanger: swaps what you hold for the item on the far side.

pub struct Exchanger {
    pub base: Base,
}
crate::piece!(Exchanger, "Exchanger");

impl Terrain for Exchanger {
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        ev.cancel();
        if !dir.is_diagonal() {
            let Some(other) = g.adjacent(cell, dir) else { return };
            let other_item = g.cell(other).bag.last();
            let selected = g.selected();
            if selected.is_a("Rock") {
                g.message(cell, "The exchanger does not accept rocks");
            } else if !selected.is_a("EmptyHanded") {
                if let Some(oi) = other_item {
                    g.bag_remove(other, &oi);
                    g.bag_add(other, selected);
                    g.bag_exchange(oi);
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// FarthapodNest

pub struct FarthapodNest {
    pub base: Base,
}
crate::piece!(FarthapodNest, "FarthapodNest", |s| format!("FarthapodNest|{}", s.base.color.name()));

impl Terrain for FarthapodNest {
    fn can_exit(&self, _me: &TRef, _g: &Game, agent: &ARef, _cell: Pos, _dir: Dir) -> bool {
        agent.is_a("Farthapod")
    }
    fn on_agent_exit(&self, _me: &TRef, _g: &mut Game, _ev: &mut Event, _agent: &ARef, _cell: Pos, _dir: Dir) {}
    fn is_color_listener(&self) -> bool {
        true
    }
    fn on_color_event(&self, _me: &TRef, g: &mut Game, cell: Pos, _origin: Pos) {
        if g.agent(cell).is_none() {
            g.set_agent(cell, registry::agent(&format!("Farthapod|{}", self.base.color.name())));
        }
    }
}

// ---------------------------------------------------------------------------
// Fence: an immobile agent.

pub struct Fence {
    pub base: Base,
    pub direction: Dir,
}
crate::piece!(Fence, "Fence", |s| format!("Fence|{}", s.direction.name()), {
    fn is_a(&self, c: &str) -> bool {
        matches!(c, "Fence" | "ImmobileAgent" | "AbstractAgent")
    }
});

impl Agent for Fence {
    fn chance_to_hit(&self) -> i32 {
        combat::INDESTRUCTIBLE
    }
    fn change_health(&self, _me: &ARef, _g: &mut Game, _delta: i32) -> i32 {
        100
    }
}

// ---------------------------------------------------------------------------
// FishPool: fish that come and go; catch one with a fishing pole.

pub struct FishPool {
    pub base: Base,
    pub terrain: TRef,
    pub state: State,
}
crate::piece!(FishPool, "FishPool", |s| format!("FishPool|{}|{}", esc(&s.terrain.key()), s.state.name()));

const CHANCE_TO_GO_ON: u32 = 20;
const CHANCE_TO_GO_OFF: u32 = 40;
const CHANCE_TO_REPLENISH: u32 = 80;

impl FishPool {
    fn turn_off(&self, me: &TRef, g: &mut Game, cell: Pos) {
        let terrain = self.terrain.clone();
        let cells = g.adjacent_cells_with(cell, |g, c, _| Rc::ptr_eq(&g.terrain(c), &terrain));
        if let Some(to) = random_cell(g, &cells) {
            g.set_terrain(cell, terrain);
            let off = terrain_other_state(me, self.state);
            g.set_terrain(to, off);
        }
    }
}

impl Terrain for FishPool {
    fn on_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, _dir: Dir) {
        let item = g.selected();
        if self.state.is_on() && item.is_a("FishingPole") {
            g.bag_add_player(registry::item("Fish"));
            g.message(cell, "You caught a fish!");
            if g.rand(100) < CHANCE_TO_REPLENISH {
                self.turn_off(me, g, cell);
            } else {
                g.set_terrain(cell, self.terrain.clone());
            }
        }
        abstract_on_enter(self, g, ev, cell);
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, me: &TRef, g: &mut Game, cell: Pos, frame: i32) {
        if frame % 8 != 0 {
            return;
        }
        let change = if self.state.is_on() { g.rand(100) < CHANCE_TO_GO_OFF } else { g.rand(100) < CHANCE_TO_GO_ON };
        if !change {
            return;
        }
        if self.state.is_on() {
            self.turn_off(me, g, cell);
        } else {
            toggle_cell_state(g, cell, me, self.state);
        }
    }
}

// ---------------------------------------------------------------------------
// ForceField: strips you of everything you carry.

pub struct ForceField {
    pub base: Base,
    pub direction: Dir,
    pub state: State,
    pub terrain: TRef,
}
crate::piece!(ForceField, "ForceField", |s| format!(
    "ForceField|{}|{}|{}|{}",
    esc(&s.terrain.key()),
    s.direction.name(),
    s.base.color.name(),
    s.state.name()
));

const FORCE_COLORS: [Col; 4] = [RED, YELLOW, ORANGE, VIOLET];

impl ForceField {
    fn new(terrain: TRef, direction: Dir, color: Col, state: State) -> ForceField {
        let ts = terrain.symbol();
        let sym = if state.is_off() {
            ts
        } else {
            let e = if direction == Dir::North { "|" } else { "&mdash;" };
            Symbol::io(e, RED, ts.get_background(false), RED, ts.get_background(true))
        };
        ForceField { base: Base::new("Force Field", TRAVERSABLE | PENETRABLE, color, sym), direction, state, terrain }
    }
}

impl Terrain for ForceField {
    fn is_color_listener(&self) -> bool {
        true
    }
    fn on_color_event(&self, me: &TRef, g: &mut Game, cell: Pos, _origin: Pos) {
        toggle_cell_state(g, cell, me, self.state);
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, _me: &TRef, g: &mut Game, cell: Pos, frame: i32) {
        if self.state.is_off() {
            return;
        }
        let outside = g.is_outside();
        let e = if self.direction == Dir::North { "|" } else { "&mdash;" };
        let s = Symbol::bg(e, FORCE_COLORS[(frame % 4) as usize], self.terrain.symbol().get_background(outside));
        g.rerender(cell, Layer::Terrain, &s);
    }
    fn on_enter(&self, _me: &TRef, g: &mut Game, _ev: &mut Event, cell: Pos, dir: Dir) {
        if self.state.is_off() || g.player.bag.bag.size() == 1 {
            return;
        }
        let back = g.adjacent(cell, dir.reverse());
        let n = g.player.bag.bag.size() as i32;
        for i in (0..n).rev() {
            let Some(item) = g.player.bag.bag.get(i) else { continue };
            if !item.is_a("EmptyHanded") {
                let count = g.player.bag.bag.count(&item);
                for _ in 0..count {
                    if let Some(b) = back {
                        g.bag_add(b, item.clone());
                    }
                    g.bag_remove_player(&item);
                }
            }
        }
        g.modal_message("All your stuff gets flung from your body. It's kind of embarassing");
    }
    fn on_fly_over(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, _flier: &InFlight) {
        if self.state.is_on() {
            ev.cancel();
        }
    }
}

// ---------------------------------------------------------------------------
// Fountain

pub struct Fountain {
    pub base: Base,
}
crate::piece!(Fountain, "Fountain");

fn fountain_symbols() -> [Symbol; 5] {
    [
        Symbol::bg("&#183;", SURF, Some(OCEAN)),
        Symbol::bg("&#8226;", SURF, Some(OCEAN)),
        Symbol::bg("&#111;", SURF, Some(OCEAN)),
        Symbol::bg("&#79;", SURF, Some(OCEAN)),
        Symbol::bg("&#169;", SURF, Some(OCEAN)),
    ]
}

impl Terrain for Fountain {
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, _me: &TRef, g: &mut Game, cell: Pos, frame: i32) {
        if frame % 3 == 0 {
            g.rerender(cell, Layer::Terrain, &fountain_symbols()[((frame % 15) / 3) as usize]);
        }
    }
}

// ---------------------------------------------------------------------------
// Gate: opens as you walk in and closes behind you.

pub struct Gate {
    pub base: Base,
    pub state: State,
}
crate::piece!(Gate, "Gate", |s| format!("Gate|{}", s.state.name()));

impl Terrain for Gate {
    fn can_enter(&self, _me: &TRef, _g: &Game, _agent: &ARef, _cell: Pos, dir: Dir) -> bool {
        !dir.is_diagonal()
    }
    fn can_exit(&self, _me: &TRef, _g: &Game, _agent: &ARef, _cell: Pos, dir: Dir) -> bool {
        !dir.is_diagonal()
    }
    fn on_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        if dir.is_diagonal() {
            ev.cancel();
        }
        if !ev.is_cancelled() && self.state == State::Off {
            g.set_terrain(cell, terrain_other_state(me, self.state));
            ev.cancel();
            g.message(cell, "You open the gate");
        }
    }
    fn on_exit(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        if dir.is_diagonal() {
            ev.cancel();
        }
        if !ev.is_cancelled() {
            g.set_terrain(cell, terrain_other_state(me, self.state));
        }
    }
    fn on_agent_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, _dir: Dir) {
        if agent.is_a("Boulder") {
            g.cancel_at(ev, cell, "It's too big.");
        } else if self.state == State::Off {
            g.set_terrain(cell, terrain_other_state(me, self.state));
            ev.cancel();
        }
    }
    fn on_agent_exit(&self, me: &TRef, g: &mut Game, _ev: &mut Event, _agent: &ARef, cell: Pos, _dir: Dir) {
        g.set_terrain(cell, terrain_other_state(me, self.state));
    }
    fn on_fly_over(&self, _me: &TRef, _g: &mut Game, ev: &mut Event, _cell: Pos, flier: &InFlight) {
        if flier.direction().is_diagonal() {
            ev.cancel();
        }
    }
}

// ---------------------------------------------------------------------------
// KeySwitch

pub struct KeySwitch {
    pub base: Base,
    pub state: State,
}
crate::piece!(KeySwitch, "KeySwitch", |s| format!("KeySwitch|{}|{}", s.base.color.name(), s.state.name()));

impl Terrain for KeySwitch {
    fn on_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        ev.cancel();
        if dir.is_diagonal() {
            g.message(cell, "You must use it square on");
            return;
        }
        let item = g.selected();
        if item.is_a("Key") {
            if item.color() == self.base.color {
                toggle_cell_state(g, cell, me, self.state);
                g.fire_color_event(self.base.color, cell);
                g.bag_remove_player(&item);
            } else {
                g.message(cell, "That key is the wrong color");
            }
        } else {
            g.message(cell, "This switch requires a key to operate");
        }
    }
}

// ---------------------------------------------------------------------------

fn arg(a: &[String], i: usize) -> &str {
    a.get(i).map(|s| s.as_str()).unwrap_or("")
}

pub fn register() {
    registry::register("Floor", |_| {
        t(Floor {
            base: simple(
                "Floor",
                TRAVERSABLE | PENETRABLE,
                Symbol::io("&#183;", VERYBLACK, Some(BLACK), BUILDING_FLOOR, Some(BUILDING_FLOOR)),
            ),
        })
    });
    registry::register("Altar", |a| {
        let d = Dir::by_name(arg(a, 1)).expect("Altar direction");
        let sym = match d {
            Dir::West => Symbol::bg("[", DARKGRAY, Some(DARKSLATEGRAY)),
            Dir::East => Symbol::bg("]", DARKGRAY, Some(DARKSLATEGRAY)),
            Dir::None => Symbol::bg("&pi;", LIGHTSLATEGRAY, Some(DARKSLATEGRAY)),
            _ => panic!("Piece must have symbol"),
        };
        t(Altar { base: simple("Altar", PENETRABLE | TRAVERSABLE, sym), direction: d })
    });
    registry::register("BeeHive", |a| {
        let color = col(arg(a, 1));
        let state = if a.len() == 3 { State::by_name(&a[2]) } else { State::Off };
        t(BeeHive {
            base: Base::new("Bee Hive", 0, color, Symbol::adv_bg("&#8962;", "&#8780;", DARKGOLDENROD, Some(GOLD))),
            state,
        })
    });
    registry::register("Boards", |_| t(opening_marker("Boards", "Board-Strewn Floor", "&ne;", "&ne;")));
    registry::register("EmptyChest", |_| t(opening_marker("EmptyChest", "Empty Chest", "x", "&#8852;")));
    registry::register("Bookshelf", |a| {
        let item = if a.len() == 2 { Some(unesc_item(&a[1])) } else { None };
        t(Bookshelf {
            base: simple(
                "Bookshelf",
                0,
                Symbol::adv_io("&equiv;", "&#8803;", BURLYWOOD, Some(BLACK), BURNTWOOD, Some(BUILDING_FLOOR)),
            ),
            item,
        })
    });
    registry::register("Bridge", |a| {
        let terrain = unesc_terrain(arg(a, 1));
        let ts = terrain.symbol();
        t(Bridge {
            base: simple(
                "Bridge",
                TRAVERSABLE | PENETRABLE,
                Symbol::adv_io("&equiv;", "&#8803;", DARK_PIER, ts.get_background(false), PIER, ts.get_background(true)),
            ),
            terrain,
        })
    });
    registry::register("BubblingLava", |_| t(BubblingLava { base: simple("Lava", LAVITIC, bubbling_symbols()[0].clone()) }));
    registry::register("Bushes", |_| {
        t(Bushes { base: simple("Bushes", PENETRABLE | TRAVERSABLE, Symbol::bg("&emsp;", NONE, Some(BUSHES))) })
    });
    registry::register("CaveEntrance", |_| {
        t(CaveEntrance {
            base: simple(
                "Cave Entrance",
                PENETRABLE | TRAVERSABLE | VERTICAL,
                Symbol::io("&#8745;", SILVER, None, NEARBLACK, Some(LOW_ROCKS)),
            ),
        })
    });
    registry::register("ChalkedFloor", |_| {
        t(ChalkedFloor {
            base: simple("Chalked Floor", PENETRABLE | TRAVERSABLE, Symbol::io("&#183;", WHITE, Some(BLACK), BLACK, Some(BUILDING_FLOOR))),
        })
    });
    registry::register("Chest", |a| match a.len() {
        2 => t(Chest::new(None, 1, col(&a[1]))),
        3 => t(Chest::new(Some(unesc_item(&a[1])), 1, col(&a[2]))),
        _ => t(Chest::new(Some(unesc_item(&a[1])), a[2].parse().expect("Chest count"), col(arg(a, 3)))),
    });
    registry::register("Cliff", |a| t(Cliff::new(unesc_terrain(arg(a, 1)))));
    registry::register("Cloud", |_| {
        t(Cloud { base: simple("Cloud", PENETRABLE | TRAVERSABLE, Symbol::bg("&emsp;", NONE, Some(GHOSTWHITE))) })
    });
    registry::register("Crate", |a| match a.len() {
        1 => t(Crate::new(None, 1)),
        2 => t(Crate::new(Some(unesc_item(&a[1])), 1)),
        _ => t(Crate::new(Some(unesc_item(&a[1])), a[2].parse().expect("Crate count"))),
    });
    registry::register("Crevasse", |_| {
        t(Crevasse { base: simple("Crevasse", ETHEREAL | PENETRABLE, Symbol::bg("&emsp;", NONE, Some(BLACK))) })
    });
    registry::register("Dirt", |_| t(Dirt { base: simple("Dirt", TRAVERSABLE | PENETRABLE, Symbol::bg("&emsp;", NONE, Some(TAN))) }));
    registry::register("Door", |a| t(Door::new(col(arg(a, 1)), State::by_name(arg(a, 2)))));
    registry::register("EuclideanEngine", |a| {
        let color = col(arg(a, 1));
        t(EuclideanEngine {
            base: Base::new(
                &format!("{} Euclidean Engine", color.name()),
                0,
                color,
                Symbol::io("&loz;", color, None, color, Some(BUILDING_FLOOR)),
            ),
            state: State::by_name(arg(a, 2)),
        })
    });
    registry::register("EuclideanTransporter", |a| {
        t(EuclideanTransporter {
            base: simple("Euclidean Transporter", TRAVERSABLE | PENETRABLE, transporter_symbols()[0].clone()),
            board_id: arg(a, 1).to_string(),
            x: arg(a, 2).parse().expect("x"),
            y: arg(a, 3).parse().expect("y"),
            state: State::by_name(arg(a, 4)),
        })
    });
    registry::register("Exchanger", |_| {
        t(Exchanger {
            base: simple("Exchanger", 0, Symbol::io("&#247;", LIGHTSLATEGRAY, Some(NEARBLACK), DARKSLATEGRAY, Some(BUILDING_WALL))),
        })
    });
    registry::register("FarthapodNest", |a| {
        let color = col(arg(a, 1));
        t(FarthapodNest {
            base: Base::new(
                "Farthapod Nest",
                0,
                color,
                Symbol::adv_io("&equiv;", "&#8779;", LIGHTSTEELBLUE, Some(BLACK), DARKSLATEBLUE, Some(GRASS)),
            ),
        })
    });
    registry::register("Fence", |a| {
        let d = Dir::by_name(arg(a, 1)).expect("Fence direction");
        if d != Dir::North && d != Dir::East && d != Dir::None {
            panic!("Fence direction must be north, east or none.");
        }
        let e = match d {
            Dir::East => "=",
            Dir::North => "I",
            _ => "&Dagger;",
        };
        PieceRef::A(Rc::new(Fence {
            base: Base::new("Fence", PENETRABLE, NONE, Symbol::io(e, BURLYWOOD, None, BURNTWOOD, None)),
            direction: d,
        }))
    });
    registry::register("Field", |_| {
        t(Field { base: simple("Field", TRAVERSABLE | PENETRABLE, Symbol::bg("&#8222;", FORESTGREEN, Some(TAN))) })
    });
    registry::register("FishPool", |a| {
        let terrain = unesc_terrain(arg(a, 1));
        let state = State::by_name(arg(a, 2));
        let bg = terrain.symbol().get_background(false);
        let (name, sym) = if state.is_on() {
            (format!("{} with Fish", terrain.name()), Symbol::adv_bg("&alpha;", "&prop;", SURF, bg))
        } else {
            (terrain.name(), Symbol::bg("&emsp;", SURF, bg))
        };
        t(FishPool { base: simple(&name, AQUATIC, sym), terrain, state })
    });
    registry::register("Flowers", |a| {
        let color = col(arg(a, 1));
        t(Flowers {
            base: Base::new("Flowers", TRAVERSABLE | PENETRABLE, color, Symbol::adv_bg("&#970;", "&#10049;", color, Some(GRASS))),
        })
    });
    registry::register("ForceField", |a| {
        if a.len() == 4 {
            t(ForceField::new(registry::terrain("Floor"), Dir::by_name(&a[1]).expect("direction"), col(&a[2]), State::by_name(&a[3])))
        } else {
            t(ForceField::new(
                unesc_terrain(arg(a, 1)),
                Dir::by_name(arg(a, 2)).expect("direction"),
                col(arg(a, 3)),
                State::by_name(arg(a, 4)),
            ))
        }
    });
    registry::register("Forest", |_| {
        t(Forest { base: simple("Forest", TRAVERSABLE | PENETRABLE, Symbol::bg("&emsp;", NONE, Some(FOREST))) })
    });
    registry::register("Fountain", |_| t(Fountain { base: simple("Fountain", 0, fountain_symbols()[4].clone()) }));
    registry::register("Gate", |a| {
        let state = State::by_name(arg(a, 1));
        let sym = if state.is_off() {
            Symbol::io("#", WHITE, None, BLACK, Some(BUILDING_FLOOR))
        } else {
            Symbol::io("#", NEARBLACK, None, BUILDING_WALL, Some(BUILDING_FLOOR))
        };
        t(Gate { base: simple("Gate", TRAVERSABLE | PENETRABLE, sym), state })
    });
    registry::register("Haystack", |_| {
        t(Haystack {
            base: simple(
                "Haystack",
                TRAVERSABLE | PENETRABLE | HIDES_ITEMS,
                Symbol::adv_io("&#955;", "&#1002;", GOLDENROD, Some(BLACK), DARKGOLDENROD, Some(TAN)),
            ),
        })
    });
    registry::register("HighRocks", |_| {
        t(HighRocks { base: simple("High Rocks", TRAVERSABLE | PENETRABLE, Symbol::bg("^", HIGH_ROCKS, Some(LOW_ROCKS))) })
    });
    registry::register("ImpassableCliffs", |_| {
        t(ImpassableCliffs { base: simple("Impassable Cliffs", 0, Symbol::adv_bg("&Delta;", "&and;", BLACK, Some(HIGH_ROCKS))) })
    });
    registry::register("KeySwitch", |a| {
        let color = col(arg(a, 1));
        let state = State::by_name(arg(a, 2));
        let sym = if state.is_on() { Symbol::bg("?", BLACK, Some(color)) } else { Symbol::bg("&#191;", BLACK, Some(color)) };
        t(KeySwitch { base: Base::new(&format!("{} Key Switch", color.name()), 0, color, sym), state })
    });
    registry::register("Lava", |_| t(Lava { base: simple("Lava", LAVITIC, Symbol::bg("&emsp;", NONE, Some(LAVA))) }));
    registry::register("LowRocks", |_| {
        t(LowRocks { base: simple("Low Rocks", TRAVERSABLE | PENETRABLE, Symbol::bg("&emsp;", NONE, Some(LOW_ROCKS))) })
    });
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::io::read_board;

    /// A 40x25 board of floor with one row of extra pieces and legend entries.
    fn board(g: &mut Game, row2: &str, legend: &[(&str, &str)]) {
        let mut rows: Vec<String> = (0..25).map(|_| ".".repeat(40)).collect();
        rows[2] = format!("{}{}", row2, ".".repeat(40 - row2.chars().count()));
        let mut lg = serde_json::Map::new();
        lg.insert(".".into(), serde_json::json!("Floor"));
        for (k, v) in legend {
            lg.insert((*k).into(), serde_json::json!(v));
        }
        let v = serde_json::json!({"outside": false, "startX": 0, "startY": 2, "diagram": rows, "terrain": lg});
        g.player.start_x = -1;
        g.player.start_y = -1;
        read_board(g, &v.to_string(), true).unwrap();
    }

    #[test]
    fn keys_round_trip() {
        for k in [
            "Door|Steel Blue|off",
            "Chest|Red",
            "Gate|on",
            "ForceField|Floor|north|Red|on",
            "Altar|none",
            "KeySwitch|Gold|off",
            "Cliff|Floor",
            "EuclideanTransporter|start|3|4|off",
            "Crate",
        ] {
            assert_eq!(registry::get(k).key(), k);
        }
        assert_eq!(registry::get("ForceField|north|Red|on").key(), "ForceField|Floor|north|Red|on");
    }

    #[test]
    fn locked_door_stays_shut() {
        let mut g = Game::new(3);
        board(&mut g, ".D", &[("D", "Door|Steel Blue|off")]);
        g.move_player(Dir::East);
        assert_eq!(g.current(), Pos::new(0, 2));
        assert_eq!(g.terrain(Pos::new(1, 2)).key(), "Door|Steel Blue|off");
        assert!(g.msgs.iter().any(|m| m.shown.iter().any(|s| s == "The door is locked.")));
    }

    #[test]
    fn gate_opens_then_closes_behind() {
        let mut g = Game::new(3);
        board(&mut g, ".G", &[("G", "Gate|off")]);
        g.move_player(Dir::East); // opens
        assert_eq!(g.terrain(Pos::new(1, 2)).key(), "Gate|on");
        assert_eq!(g.current(), Pos::new(0, 2));
        g.move_player(Dir::East); // walks in
        assert_eq!(g.current(), Pos::new(1, 2));
        g.move_player(Dir::East); // walks out, it closes
        assert_eq!(g.current(), Pos::new(2, 2));
        assert_eq!(g.terrain(Pos::new(1, 2)).key(), "Gate|off");
    }

    #[test]
    fn gate_blocks_diagonals() {
        let mut g = Game::new(3);
        board(&mut g, "", &[]);
        let mut rows: Vec<String> = (0..25).map(|_| ".".repeat(40)).collect();
        rows[3] = format!(".G{}", ".".repeat(38));
        let v = serde_json::json!({"startX": 0, "startY": 2, "diagram": rows, "terrain": {".": "Floor", "G": "Gate|on"}});
        g.player.start_x = -1;
        g.player.start_y = -1;
        read_board(&mut g, &v.to_string(), true).unwrap();
        g.move_player(Dir::SouthEast);
        assert_eq!(g.current(), Pos::new(0, 2));
    }

    #[test]
    fn impassable_cliffs_say_why() {
        let mut g = Game::new(3);
        board(&mut g, ".X", &[("X", "ImpassableCliffs")]);
        g.move_player(Dir::East);
        assert_eq!(g.current(), Pos::new(0, 2));
        assert!(g.msgs.iter().any(|m| m.shown.iter().any(|s| s == "The rocks are too steep to climb here.")));
    }

    #[test]
    fn cliff_only_from_its_own_terrain() {
        let mut g = Game::new(3);
        board(&mut g, ".c", &[("c", "Cliff|Dirt")]);
        g.move_player(Dir::East);
        assert_eq!(g.current(), Pos::new(0, 2), "floor to a cliff on dirt is too steep");
        assert!(g.msgs.iter().any(|m| m.shown.iter().any(|s| s == "It's too steep to climb up here.")));
        let mut g = Game::new(3);
        board(&mut g, "dc", &[("d", "Dirt"), ("c", "Cliff|Dirt")]);
        g.move_player(Dir::East);
        assert_eq!(g.current(), Pos::new(1, 2), "dirt to a cliff on dirt is fine");
    }
}
