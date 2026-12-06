//! terrain/decorators/*.java: terrains that wrap another terrain and add a
//! behaviour to it (a message, a gate, a trap, a timer...). Every call goes
//! to the terrain inside first, then to the decorator's own hook, as in
//! Decorator.java. DualTerrain is not a decorator in the Java but a proxy of
//! two terrains, and is here too.

use std::rc::Rc;

use crate::color::*;
use crate::dir::Dir;
use crate::flags::*;
use crate::game::{Game, Layer};
use crate::piece::*;
use crate::pieces::effects::{Command, Open};
use crate::registry::{self, esc, unesc_item, unesc_piece, unesc_terrain};
use crate::state::State;
use crate::symbol::Symbol;

/// Decorator's fields: the AbstractPiece base and the terrain inside.
pub struct Dec {
    pub base: Base,
    pub terrain: TRef,
}

impl Dec {
    /// Decorator(terrain, flags, color): the inner terrain's name and symbol.
    pub fn new(terrain: TRef, color: Col) -> Dec {
        Dec { base: Base::new(&terrain.name(), 0, color, terrain.symbol()), terrain }
    }
}

/// Java's String.split drops trailing empty fields; the keys rely on it.
pub fn java_split(args: &[String]) -> &[String] {
    let mut n = args.len();
    while n > 1 && args[n - 1].is_empty() {
        n -= 1;
    }
    &args[..n]
}

/// Decorator.java's behaviour. The `*_h` methods are the Terrain methods
/// (inner terrain first, then the hook); the `*_internal` methods are the
/// hooks. A decorator overrides either, as its Java class does.
#[allow(unused_variables)]
pub trait Hooks: Piece {
    fn dec(&self) -> &Dec;
    fn inner(&self) -> TRef {
        self.dec().terrain.clone()
    }
    fn proxy_h(&self, t: TRef) -> TRef;
    fn proxied_h(&self) -> TRef {
        self.inner()
    }
    fn symbol_h(&self) -> Symbol {
        self.dec().base.symbol.clone()
    }
    fn equals_h(&self, other: &TRef) -> bool {
        self.key() == other.key()
    }
    fn animated_h(&self) -> bool {
        false
    }
    /// Further class names for is_a (a superclass that depends on a field).
    fn is_a_extra(&self, class: &str) -> bool {
        false
    }
    fn on_frame_h(&self, me: &TRef, g: &mut Game, cell: Pos, frame: i32) {}

    fn can_enter_h(&self, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        let t = self.inner();
        t.can_enter(&t, g, agent, cell, dir)
    }
    fn can_exit_h(&self, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        let t = self.inner();
        t.can_exit(&t, g, agent, cell, dir)
    }
    fn on_enter_h(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        let t = self.inner();
        t.on_enter(&t, g, ev, cell, dir);
        self.on_enter_internal(me, g, ev, cell, dir);
    }
    fn on_exit_h(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        let t = self.inner();
        t.on_exit(&t, g, ev, cell, dir);
        self.on_exit_internal(me, g, ev, cell, dir);
    }
    fn on_agent_enter_h(&self, me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        let t = self.inner();
        t.on_agent_enter(&t, g, ev, agent, cell, dir);
        self.on_agent_enter_internal(me, g, ev, agent, cell, dir);
    }
    fn on_agent_exit_h(&self, me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        let t = self.inner();
        t.on_agent_exit(&t, g, ev, agent, cell, dir);
        self.on_agent_exit_internal(me, g, ev, agent, cell, dir);
    }
    fn on_fly_over_h(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, flier: &InFlight) {
        let t = self.inner();
        t.on_fly_over(&t, g, ev, cell, flier);
        self.on_fly_over_internal(me, g, ev, cell, flier);
    }
    fn on_drop_h(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, item: &IRef) {
        let t = self.inner();
        t.on_drop(&t, g, ev, cell, item);
        self.on_drop_internal(me, g, ev, cell, item);
    }
    fn on_pickup_h(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, agent: &ARef, item: &IRef) {
        let t = self.inner();
        t.on_pickup(&t, g, ev, cell, agent, item);
        self.on_pickup_internal(me, g, ev, cell, agent, item);
    }
    fn on_adjacent_to_h(&self, me: &TRef, g: &mut Game, cell: Pos) {
        let t = self.inner();
        t.on_adjacent_to(&t, g, cell);
        self.on_adjacent_to_internal(me, g, cell);
    }
    fn on_not_adjacent_to_h(&self, me: &TRef, g: &mut Game, cell: Pos) {
        let t = self.inner();
        t.on_not_adjacent_to(&t, g, cell);
        self.on_not_adjacent_to_internal(me, g, cell);
    }
    /// Decorator.onColorEvent: the terrain inside hears it first.
    fn on_color_event_h(&self, me: &TRef, g: &mut Game, cell: Pos, origin: Pos) {
        let t = self.inner();
        if t.is_color_listener() {
            t.on_color_event(&t, g, cell, origin);
        }
        self.on_color_event_internal(me, g, cell, origin);
    }

    fn on_enter_internal(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {}
    fn on_exit_internal(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {}
    fn on_agent_enter_internal(&self, me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {}
    fn on_agent_exit_internal(&self, me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {}
    fn on_fly_over_internal(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, flier: &InFlight) {}
    fn on_drop_internal(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, item: &IRef) {}
    fn on_pickup_internal(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, agent: &ARef, item: &IRef) {}
    fn on_color_event_internal(&self, me: &TRef, g: &mut Game, cell: Pos, origin: Pos) {}
    fn on_adjacent_to_internal(&self, me: &TRef, g: &mut Game, cell: Pos) {}
    fn on_not_adjacent_to_internal(&self, me: &TRef, g: &mut Game, cell: Pos) {}
}

/// Implements Piece and Terrain for a decorator struct (with a `d: Dec`
/// field and a Hooks impl): is() asks the terrain inside, as Decorator does.
#[macro_export]
macro_rules! decorator {
    ($t:ty, |$s:ident| $tn:expr, [$($class:literal),*], |$k:ident| $key:expr) => {
        impl $crate::piece::Piece for $t {
            fn base(&self) -> &$crate::piece::Base {
                &self.d.base
            }
            fn symbol(&self) -> $crate::symbol::Symbol {
                $crate::pieces::decorators::Hooks::symbol_h(self)
            }
            fn is(&self, f: u32) -> bool {
                self.d.terrain.is(f)
            }
            fn type_name(&self) -> &'static str {
                let $s = self;
                $tn
            }
            fn is_a(&self, c: &str) -> bool {
                c == self.type_name() || matches!(c, "Decorator" | "TerrainProxy" | "ColorListener") $(|| c == $class)* || self.is_a_extra(c)
            }
            fn key(&self) -> String {
                let $k = self;
                $key
            }
            fn as_any(&self) -> &dyn std::any::Any {
                self
            }
        }
        impl $crate::piece::Terrain for $t {
            fn can_enter(&self, _me: &$crate::piece::TRef, g: &$crate::game::Game, agent: &$crate::piece::ARef, cell: $crate::piece::Pos, dir: $crate::dir::Dir) -> bool {
                self.can_enter_h(g, agent, cell, dir)
            }
            fn can_exit(&self, _me: &$crate::piece::TRef, g: &$crate::game::Game, agent: &$crate::piece::ARef, cell: $crate::piece::Pos, dir: $crate::dir::Dir) -> bool {
                self.can_exit_h(g, agent, cell, dir)
            }
            fn on_enter(&self, me: &$crate::piece::TRef, g: &mut $crate::game::Game, ev: &mut $crate::piece::Event, cell: $crate::piece::Pos, dir: $crate::dir::Dir) {
                self.on_enter_h(me, g, ev, cell, dir)
            }
            fn on_exit(&self, me: &$crate::piece::TRef, g: &mut $crate::game::Game, ev: &mut $crate::piece::Event, cell: $crate::piece::Pos, dir: $crate::dir::Dir) {
                self.on_exit_h(me, g, ev, cell, dir)
            }
            fn on_agent_enter(&self, me: &$crate::piece::TRef, g: &mut $crate::game::Game, ev: &mut $crate::piece::Event, agent: &$crate::piece::ARef, cell: $crate::piece::Pos, dir: $crate::dir::Dir) {
                self.on_agent_enter_h(me, g, ev, agent, cell, dir)
            }
            fn on_agent_exit(&self, me: &$crate::piece::TRef, g: &mut $crate::game::Game, ev: &mut $crate::piece::Event, agent: &$crate::piece::ARef, cell: $crate::piece::Pos, dir: $crate::dir::Dir) {
                self.on_agent_exit_h(me, g, ev, agent, cell, dir)
            }
            fn on_fly_over(&self, me: &$crate::piece::TRef, g: &mut $crate::game::Game, ev: &mut $crate::piece::Event, cell: $crate::piece::Pos, flier: &$crate::piece::InFlight) {
                self.on_fly_over_h(me, g, ev, cell, flier)
            }
            fn on_drop(&self, me: &$crate::piece::TRef, g: &mut $crate::game::Game, ev: &mut $crate::piece::Event, cell: $crate::piece::Pos, item: &$crate::piece::IRef) {
                self.on_drop_h(me, g, ev, cell, item)
            }
            fn on_pickup(&self, me: &$crate::piece::TRef, g: &mut $crate::game::Game, ev: &mut $crate::piece::Event, cell: $crate::piece::Pos, agent: &$crate::piece::ARef, item: &$crate::piece::IRef) {
                self.on_pickup_h(me, g, ev, cell, agent, item)
            }
            fn on_adjacent_to(&self, me: &$crate::piece::TRef, g: &mut $crate::game::Game, cell: $crate::piece::Pos) {
                self.on_adjacent_to_h(me, g, cell)
            }
            fn on_not_adjacent_to(&self, me: &$crate::piece::TRef, g: &mut $crate::game::Game, cell: $crate::piece::Pos) {
                self.on_not_adjacent_to_h(me, g, cell)
            }
            fn is_animated(&self) -> bool {
                self.animated_h()
            }
            fn on_frame(&self, me: &$crate::piece::TRef, g: &mut $crate::game::Game, cell: $crate::piece::Pos, frame: i32) {
                self.on_frame_h(me, g, cell, frame)
            }
            fn is_color_listener(&self) -> bool {
                true
            }
            fn on_color_event(&self, me: &$crate::piece::TRef, g: &mut $crate::game::Game, cell: $crate::piece::Pos, origin: $crate::piece::Pos) {
                self.on_color_event_h(me, g, cell, origin)
            }
            fn proxied(&self) -> Option<$crate::piece::TRef> {
                Some(self.proxied_h())
            }
            fn proxy(&self, t: $crate::piece::TRef) -> $crate::piece::TRef {
                self.proxy_h(t)
            }
            fn equals(&self, other: &$crate::piece::TRef) -> bool {
                self.equals_h(other)
            }
        }
    };
}

// ---------------------------------------------------------------------------
// AgentDestroyer

/// Kills an agent that walks in (when it has no colour), or whatever stands
/// on it when its colour event comes.
pub struct AgentDestroyer {
    pub d: Dec,
}

impl Hooks for AgentDestroyer {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(AgentDestroyer { d: Dec::new(t, self.d.base.color) })
    }
    fn on_agent_enter_internal(&self, _me: &TRef, g: &mut Game, _ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        if self.d.base.color == NONE {
            if let Some(from) = g.adjacent(cell, dir.reverse()) {
                g.remove_agent(from, agent);
            }
            g.die(cell, agent);
        }
    }
    fn on_color_event_internal(&self, _me: &TRef, g: &mut Game, cell: Pos, _origin: Pos) {
        if let Some(a) = g.agent(cell) {
            g.die(cell, &a);
        }
    }
}

crate::decorator!(AgentDestroyer, |_s| "AgentDestroyer", [], |s| format!(
    "AgentDestroyer|{}|{}",
    esc(&s.d.terrain.key()),
    s.d.base.color.name()
));

// ---------------------------------------------------------------------------
// AgentGate

/// Keeps agents out (they may still attack the player standing on it).
pub struct AgentGate {
    pub d: Dec,
}

impl Hooks for AgentGate {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(AgentGate { d: Dec::new(t, NONE) })
    }
    fn can_enter_h(&self, g: &Game, _agent: &ARef, cell: Pos, _dir: Dir) -> bool {
        g.agent(cell).map(|a| a.is(PLAYER)).unwrap_or(false)
    }
    fn can_exit_h(&self, _g: &Game, _agent: &ARef, _cell: Pos, _dir: Dir) -> bool {
        false
    }
}

crate::decorator!(AgentGate, |_s| "AgentGate", [], |s| format!("AgentGate|{}", esc(&s.d.terrain.key())));

// ---------------------------------------------------------------------------
// ColorRelay

/// Passes its colour event on as another colour.
pub struct ColorRelay {
    pub d: Dec,
    pub relay_to: Col,
}

impl Hooks for ColorRelay {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(ColorRelay { d: Dec::new(t, self.d.base.color), relay_to: self.relay_to })
    }
    fn on_color_event_internal(&self, _me: &TRef, g: &mut Game, _cell: Pos, origin: Pos) {
        g.fire_color_event(self.relay_to, origin);
    }
}

crate::decorator!(ColorRelay, |_s| "ColorRelay", [], |s| format!(
    "ColorRelay|{}|{}|{}",
    esc(&s.d.terrain.key()),
    s.d.base.color.name(),
    s.relay_to.name()
));

// ---------------------------------------------------------------------------
// Equipper, Unequipper

/// Gives the player an item on its colour event.
pub struct Equipper {
    pub d: Dec,
    pub item: IRef,
}

impl Hooks for Equipper {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(Equipper { d: Dec::new(t, self.d.base.color), item: self.item.clone() })
    }
    fn on_color_event_internal(&self, _me: &TRef, g: &mut Game, _cell: Pos, _origin: Pos) {
        g.bag_add_player(self.item.clone());
    }
}

crate::decorator!(Equipper, |_s| "Equipper", [], |s| format!(
    "Equipper|{}|{}|{}",
    esc(&s.d.terrain.key()),
    s.d.base.color.name(),
    esc(&s.item.key())
));

/// Takes an item from the player on its colour event.
pub struct Unequipper {
    pub d: Dec,
    pub item: IRef,
}

impl Hooks for Unequipper {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(Unequipper { d: Dec::new(t, self.d.base.color), item: self.item.clone() })
    }
    fn on_color_event_internal(&self, _me: &TRef, g: &mut Game, _cell: Pos, _origin: Pos) {
        g.bag_remove_player(&self.item);
    }
}

crate::decorator!(Unequipper, |_s| "Unequipper", [], |s| format!(
    "Unequipper|{}|{}|{}",
    esc(&s.d.terrain.key()),
    s.d.base.color.name(),
    esc(&s.item.key())
));

// ---------------------------------------------------------------------------
// Flagger, Unflagger

/// Sets (or, unflagging, clears) one of the player's flags on its colour event.
pub struct Flagger {
    pub d: Dec,
    pub flag_str: String,
    pub flag: u32,
    pub set: bool,
}

impl Flagger {
    fn new(terrain: TRef, color: Col, flag_str: &str, set: bool) -> Flagger {
        let flag = get_flag(flag_str).unwrap_or_else(|| panic!("Flag is not valid"));
        Flagger { d: Dec::new(terrain, color), flag_str: flag_str.to_string(), flag, set }
    }
}

impl Hooks for Flagger {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(Flagger::new(t, self.d.base.color, &self.flag_str, self.set))
    }
    fn on_color_event_internal(&self, _me: &TRef, g: &mut Game, _cell: Pos, _origin: Pos) {
        if self.set {
            g.player_add(self.flag);
        } else {
            g.player_remove(self.flag);
        }
    }
}

crate::decorator!(Flagger, |s| if s.set { "Flagger" } else { "Unflagger" }, [], |s| format!(
    "{}|{}|{}|{}",
    s.type_name(),
    esc(&s.d.terrain.key()),
    s.d.base.color.name(),
    s.flag_str
));

// ---------------------------------------------------------------------------
// Messenger

/// Shows a message (one you must dismiss) on its colour event.
pub struct Messenger {
    pub d: Dec,
    pub message: String,
}

impl Hooks for Messenger {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(Messenger { d: Dec::new(t, self.d.base.color), message: self.message.clone() })
    }
    fn on_color_event_internal(&self, _me: &TRef, g: &mut Game, _cell: Pos, _origin: Pos) {
        g.modal_message(&self.message);
    }
}

crate::decorator!(Messenger, |_s| "Messenger", [], |s| format!(
    "Messenger|{}|{}|{}",
    esc(&s.d.terrain.key()),
    s.d.base.color.name(),
    s.message
));

// ---------------------------------------------------------------------------
// Mimic, PitTrap, SecretPassage

#[derive(Clone, Copy, PartialEq)]
pub enum MimicKind {
    Mimic,
    PitTrap,
    SecretPassage,
}

/// Looks like one terrain and acts like another; a player who can detect
/// hidden things sees the truth when next to it. PitTrap is floor over a pit;
/// SecretPassage is a wall you can walk through.
pub struct Mimic {
    pub d: Dec,
    pub appears_as: TRef,
    pub kind: MimicKind,
}

impl Mimic {
    pub fn new(appears_as: TRef, actual: TRef, color: Col, kind: MimicKind) -> Mimic {
        Mimic { d: Dec::new(actual, color), appears_as, kind }
    }
}

impl Hooks for Mimic {
    fn dec(&self) -> &Dec {
        &self.d
    }
    /// Mimic.proxy (PitTrap and SecretPassage inherit it): a plain Mimic.
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(Mimic::new(t, self.d.terrain.clone(), self.d.base.color, MimicKind::Mimic))
    }
    fn proxied_h(&self) -> TRef {
        self.appears_as.clone()
    }
    fn symbol_h(&self) -> Symbol {
        self.appears_as.symbol()
    }
    fn can_enter_h(&self, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        match self.kind {
            MimicKind::Mimic => {
                let t = self.inner();
                t.can_enter(&t, g, agent, cell, dir)
            }
            MimicKind::PitTrap => false,
            MimicKind::SecretPassage => {
                let t = self.appears_as.clone();
                t.can_enter(&t, g, agent, cell, dir)
            }
        }
    }
    fn can_exit_h(&self, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        let t = if self.kind == MimicKind::SecretPassage { self.appears_as.clone() } else { self.inner() };
        t.can_exit(&t, g, agent, cell, dir)
    }
    fn on_adjacent_to_h(&self, _me: &TRef, g: &mut Game, cell: Pos) {
        if g.player_is(DETECT_HIDDEN) {
            g.rerender(cell, Layer::Terrain, &self.d.terrain.symbol());
        }
    }
    fn on_not_adjacent_to_h(&self, _me: &TRef, g: &mut Game, cell: Pos) {
        g.rerender(cell, Layer::Terrain, &self.appears_as.symbol());
    }
    fn on_enter_h(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        if self.kind != MimicKind::PitTrap {
            let t = self.inner();
            t.on_enter(&t, g, ev, cell, dir);
            self.on_enter_internal(me, g, ev, cell, dir);
            return;
        }
        // PitTrap.onEnter: the player falls through to the board below. The
        // Java waited 200ms on a timer; the board change waits for the
        // effects on this board anyway.
        g.modal_message("You fall through a pit!");
        g.set_terrain(cell, self.d.terrain.clone());
        let player = g.player_ref.clone();
        g.damage(cell, &player, 20);
        if g.health() > 0 {
            if let Some(below) = g.board.adjacent_board(Dir::Down) {
                g.teleport(&below, cell.x, cell.y);
            }
        }
    }
    fn on_agent_enter_h(&self, me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        if self.kind != MimicKind::PitTrap {
            let t = self.inner();
            t.on_agent_enter(&t, g, ev, agent, cell, dir);
            self.on_agent_enter_internal(me, g, ev, agent, cell, dir);
            return;
        }
        if agent.is_a("Boulder") || agent.is_a("Slider") || agent.is_a("Pusher") {
            if let Some(from) = g.adjacent(cell, dir.reverse()) {
                g.remove_agent(from, agent);
            }
            g.set_terrain(cell, self.d.terrain.clone());
            if agent.is_a("Boulder") {
                g.message(cell, "The boulder fills a hidden pit!");
                let floor = registry::terrain("Floor");
                g.set_terrain_force(cell, floor, true);
            } else {
                g.message(cell, &format!("The {} falls through a hidden pit", agent.name().to_lowercase()));
            }
        }
    }
}

crate::decorator!(
    Mimic,
    |s| match s.kind {
        MimicKind::Mimic => "Mimic",
        MimicKind::PitTrap => "PitTrap",
        MimicKind::SecretPassage => "SecretPassage",
    },
    ["Mimic"],
    |s| match s.kind {
        MimicKind::Mimic => format!("Mimic|{}|{}|{}", esc(&s.appears_as.key()), esc(&s.d.terrain.key()), s.d.base.color.name()),
        _ => s.type_name().to_string(),
    }
);

// ---------------------------------------------------------------------------
// PieceCreator

/// Makes an agent or an item, here or where the colour event came from.
pub struct PieceCreator {
    pub d: Dec,
    pub piece: PieceRef,
    pub at_origin: bool,
}

impl Hooks for PieceCreator {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(PieceCreator { d: Dec::new(t, self.d.base.color), piece: self.piece.clone(), at_origin: self.at_origin })
    }
    fn on_color_event_internal(&self, _me: &TRef, g: &mut Game, cell: Pos, origin: Pos) {
        let target = if self.at_origin { origin } else { cell };
        match &self.piece {
            PieceRef::A(a) => {
                if g.agent(target).is_none() {
                    g.set_agent(target, a.clone());
                }
            }
            PieceRef::I(i) => g.bag_add(target, i.clone()),
            _ => {}
        }
    }
}

crate::decorator!(PieceCreator, |_s| "PieceCreator", [], |s| format!(
    "PieceCreator|{}|{}|{}|{}",
    esc(&s.d.terrain.key()),
    s.d.base.color.name(),
    esc(&s.piece.key()),
    if s.at_origin { "true" } else { "false" }
));

// ---------------------------------------------------------------------------
// PlayerGate

/// Lets the player in only with a flag or an item; otherwise shows a message.
pub struct PlayerGate {
    pub d: Dec,
    pub flag: String,
    pub message: Option<String>,
}

impl Hooks for PlayerGate {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(PlayerGate { d: Dec::new(t, NONE), flag: self.flag.clone(), message: self.message.clone() })
    }
    fn on_enter_internal(&self, _me: &TRef, g: &mut Game, ev: &mut Event, _cell: Pos, _dir: Dir) {
        if !g.matches_flag_or_item(&self.flag) {
            ev.cancel();
            if let Some(m) = &self.message {
                if !m.trim().is_empty() {
                    g.modal_message(m);
                }
            }
        }
    }
}

crate::decorator!(PlayerGate, |_s| "PlayerGate", [], |s| match &s.message {
    None => format!("PlayerGate|{}|{}", esc(&s.d.terrain.key()), s.flag),
    Some(m) => format!("PlayerGate|{}|{}|{}", esc(&s.d.terrain.key()), s.flag, m),
});

// ---------------------------------------------------------------------------
// TrapContainerBase and its three traps

#[derive(Clone, Copy, PartialEq)]
pub enum TrapKind {
    Poison,
    Energy,
    Resistances,
}

/// A chest or crate that springs a cloud when opened; a player who can
/// detect hidden things sees it in red.
pub struct TrapContainer {
    pub d: Dec,
    pub kind: TrapKind,
    pub detected: Symbol,
}

impl TrapContainer {
    pub fn new(terrain: TRef, kind: TrapKind) -> TrapContainer {
        let s = terrain.symbol();
        let detected = Symbol {
            entity: s.entity.clone(),
            advanced: s.advanced.clone(),
            color: s.color,
            background: Some(RED),
            outside_color: s.outside_color,
            outside_background: Some(RED),
        };
        TrapContainer { d: Dec::new(terrain, NONE), kind, detected }
    }
}

impl Hooks for TrapContainer {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(TrapContainer::new(t, self.kind))
    }
    /// Once the container inside has started to open, its Open effect gets a
    /// command that springs the trap before the contents appear. A trapped
    /// Open is marked NOT_EDITABLE so it is not wrapped twice (the Java
    /// tested for its TrappedOpenCommand class).
    fn on_enter_internal(&self, _me: &TRef, g: &mut Game, _ev: &mut Event, cell: Pos, _dir: Dir) {
        for e in g.effects(cell) {
            if !e.is_a("Open") {
                continue;
            }
            let Some(old) = cast::<Open>(&*e) else { continue };
            if old.base.flags & NOT_EDITABLE != 0 {
                continue;
            }
            let Some(command) = old.command.borrow_mut().take() else { continue };
            let kind = self.kind;
            let trapped: Command = Box::new(move |g: &mut Game, c: Pos| {
                match kind {
                    TrapKind::Poison => {
                        g.message(cell, "A poison trap!");
                        g.create_cloud(cell, "PoisonCloud");
                    }
                    TrapKind::Energy => {
                        g.message(cell, "An energy trap!");
                        g.create_cloud(cell, "EnergyCloud");
                    }
                    TrapKind::Resistances => {
                        g.message(cell, "A resistance trap!");
                        g.create_cloud(cell, "ResistancesCloud");
                    }
                }
                command(g, c);
            });
            g.effect_remove(cell, &e);
            let mut open = Open::new(trapped);
            open.base.flags |= NOT_EDITABLE;
            g.effect_add(cell, Rc::new(open));
            return;
        }
    }
    fn on_adjacent_to_internal(&self, _me: &TRef, g: &mut Game, cell: Pos) {
        if g.player_is(DETECT_HIDDEN) && (self.d.terrain.is_a("Chest") || self.d.terrain.is_a("Crate")) {
            g.rerender(cell, Layer::Terrain, &self.detected);
        }
    }
    fn on_not_adjacent_to_internal(&self, _me: &TRef, g: &mut Game, cell: Pos) {
        g.rerender(cell, Layer::Terrain, &self.d.terrain.symbol());
    }
}

crate::decorator!(
    TrapContainer,
    |s| match s.kind {
        TrapKind::Poison => "PoisonTrapContainer",
        TrapKind::Energy => "EnergyTrapContainer",
        TrapKind::Resistances => "ResistancesTrapContainer",
    },
    ["TrapContainerBase"],
    |s| format!("{}|{}", s.type_name(), esc(&s.d.terrain.key()))
);

// ---------------------------------------------------------------------------
// Timer

/// Fires its colour every so many frames.
pub struct Timer {
    pub d: Dec,
    pub frames: i32,
}

impl Hooks for Timer {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(Timer { d: Dec::new(t, self.d.base.color), frames: self.frames })
    }
    fn animated_h(&self) -> bool {
        true
    }
    fn on_frame_h(&self, _me: &TRef, g: &mut Game, cell: Pos, frame: i32) {
        if frame % self.frames == 0 && frame != 0 {
            g.fire_color_event(self.d.base.color, cell);
        }
    }
}

crate::decorator!(Timer, |_s| "Timer", [], |s| format!(
    "Timer|{}|{}|{}",
    esc(&s.d.terrain.key()),
    s.d.base.color.name(),
    s.frames
));

// ---------------------------------------------------------------------------
// WinGame

/// Ends the game in victory, showing a page of the scenario.
pub struct WinGame {
    pub d: Dec,
    pub url: String,
}

impl Hooks for WinGame {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(WinGame { d: Dec::new(t, self.d.base.color), url: self.url.clone() })
    }
    fn on_color_event_internal(&self, _me: &TRef, g: &mut Game, _cell: Pos, _origin: Pos) {
        g.game_over(&self.url, true);
    }
}

crate::decorator!(WinGame, |_s| "WinGame", [], |s| format!(
    "WinGame|{}|{}|{}",
    esc(&s.d.terrain.key()),
    s.d.base.color.name(),
    s.url
));

// ---------------------------------------------------------------------------
// DualTerrain

/// Two terrains, one showing; its colour event swaps them.
pub struct DualTerrain {
    pub base: Base,
    pub t1: TRef,
    pub t2: TRef,
    pub state: State,
}

impl DualTerrain {
    pub fn new(t1: TRef, t2: TRef, state: State, color: Col) -> DualTerrain {
        let shown = if state.is_on() { t1.clone() } else { t2.clone() };
        DualTerrain { base: Base::new(&shown.name(), 0, color, shown.symbol()), t1, t2, state }
    }
    fn cur(&self) -> TRef {
        if self.state.is_on() { self.t1.clone() } else { self.t2.clone() }
    }
}

impl Piece for DualTerrain {
    fn base(&self) -> &Base {
        &self.base
    }
    fn name(&self) -> String {
        self.cur().name()
    }
    fn symbol(&self) -> Symbol {
        self.cur().symbol()
    }
    fn is(&self, f: u32) -> bool {
        self.cur().is(f)
    }
    fn type_name(&self) -> &'static str {
        "DualTerrain"
    }
    fn is_a(&self, c: &str) -> bool {
        matches!(c, "DualTerrain" | "TerrainProxy" | "ColorListener")
    }
    fn key(&self) -> String {
        format!("DualTerrain|{}|{}|{}|{}", esc(&self.t1.key()), esc(&self.t2.key()), self.state.name(), self.base.color.name())
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Terrain for DualTerrain {
    fn can_enter(&self, _me: &TRef, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        let t = self.cur();
        t.can_enter(&t, g, agent, cell, dir)
    }
    fn can_exit(&self, _me: &TRef, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        let t = self.cur();
        t.can_exit(&t, g, agent, cell, dir)
    }
    fn on_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        let t = self.cur();
        t.on_enter(&t, g, ev, cell, dir)
    }
    fn on_exit(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        let t = self.cur();
        t.on_exit(&t, g, ev, cell, dir)
    }
    fn on_agent_enter(&self, _me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        let t = self.cur();
        t.on_agent_enter(&t, g, ev, agent, cell, dir)
    }
    fn on_agent_exit(&self, _me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        let t = self.cur();
        t.on_agent_exit(&t, g, ev, agent, cell, dir)
    }
    fn on_fly_over(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, flier: &InFlight) {
        let t = self.cur();
        t.on_fly_over(&t, g, ev, cell, flier)
    }
    fn on_drop(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, item: &IRef) {
        let t = self.cur();
        t.on_drop(&t, g, ev, cell, item)
    }
    fn on_pickup(&self, _me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, agent: &ARef, item: &IRef) {
        let t = self.cur();
        t.on_pickup(&t, g, ev, cell, agent, item)
    }
    fn on_adjacent_to(&self, _me: &TRef, g: &mut Game, cell: Pos) {
        let t = self.cur();
        t.on_adjacent_to(&t, g, cell)
    }
    fn on_not_adjacent_to(&self, _me: &TRef, g: &mut Game, cell: Pos) {
        let t = self.cur();
        t.on_not_adjacent_to(&t, g, cell)
    }
    fn is_color_listener(&self) -> bool {
        true
    }
    /// Swaps the two terrains (the state stays as it is).
    fn on_color_event(&self, _me: &TRef, g: &mut Game, cell: Pos, _origin: Pos) {
        let t: TRef = Rc::new(DualTerrain::new(self.t2.clone(), self.t1.clone(), self.state, self.base.color));
        g.set_terrain(cell, registry::cache_terrain(t));
    }
    fn proxied(&self) -> Option<TRef> {
        Some(self.cur())
    }
    fn proxy(&self, t: TRef) -> TRef {
        if self.state.is_on() {
            Rc::new(DualTerrain::new(t, self.t2.clone(), self.state, self.base.color))
        } else {
            Rc::new(DualTerrain::new(self.t1.clone(), t, self.state, self.base.color))
        }
    }
}

// ---------------------------------------------------------------------------

fn t(p: Rc<impl Terrain + 'static>) -> PieceRef {
    PieceRef::T(p)
}

pub fn register() {
    registry::register("AgentDestroyer", |a| t(Rc::new(AgentDestroyer { d: Dec::new(unesc_terrain(&a[1]), col(&a[2])) })));
    registry::register("AgentGate", |a| t(Rc::new(AgentGate { d: Dec::new(unesc_terrain(&a[1]), NONE) })));
    registry::register("ColorRelay", |a| {
        t(Rc::new(ColorRelay { d: Dec::new(unesc_terrain(&a[1]), col(&a[2])), relay_to: col(&a[3]) }))
    });
    registry::register("DualTerrain", |a| {
        t(Rc::new(DualTerrain::new(unesc_terrain(&a[1]), unesc_terrain(&a[2]), State::by_name(&a[3]), col(&a[4]))))
    });
    registry::register("EnergyTrapContainer", |a| t(Rc::new(TrapContainer::new(unesc_terrain(&a[1]), TrapKind::Energy))));
    registry::register("PoisonTrapContainer", |a| t(Rc::new(TrapContainer::new(unesc_terrain(&a[1]), TrapKind::Poison))));
    registry::register("ResistancesTrapContainer", |a| {
        t(Rc::new(TrapContainer::new(unesc_terrain(&a[1]), TrapKind::Resistances)))
    });
    registry::register("Equipper", |a| {
        t(Rc::new(Equipper { d: Dec::new(unesc_terrain(&a[1]), col(&a[2])), item: unesc_item(&a[3]) }))
    });
    registry::register("Unequipper", |a| {
        t(Rc::new(Unequipper { d: Dec::new(unesc_terrain(&a[1]), col(&a[2])), item: unesc_item(&a[3]) }))
    });
    registry::register("Flagger", |a| t(Rc::new(Flagger::new(unesc_terrain(&a[1]), col(&a[2]), &a[3], true))));
    registry::register("Unflagger", |a| t(Rc::new(Flagger::new(unesc_terrain(&a[1]), col(&a[2]), &a[3], false))));
    registry::register("Messenger", |a| {
        t(Rc::new(Messenger { d: Dec::new(unesc_terrain(&a[1]), col(&a[2])), message: a[3].clone() }))
    });
    registry::register("Mimic", |a| {
        t(Rc::new(Mimic::new(unesc_terrain(&a[1]), unesc_terrain(&a[2]), col(&a[3]), MimicKind::Mimic)))
    });
    registry::register("PitTrap", |_| {
        t(Rc::new(Mimic::new(registry::terrain("Floor"), registry::terrain("Pit"), NONE, MimicKind::PitTrap)))
    });
    registry::register("SecretPassage", |_| {
        t(Rc::new(Mimic::new(registry::terrain("Wall"), registry::terrain("Floor"), NONE, MimicKind::SecretPassage)))
    });
    registry::register("PieceCreator", |a| {
        t(Rc::new(PieceCreator {
            d: Dec::new(unesc_terrain(&a[1]), col(&a[2])),
            piece: unesc_piece(&a[3]),
            at_origin: registry::is_true(&a[4]),
        }))
    });
    registry::register("PlayerGate", |a| {
        let a = java_split(a);
        t(Rc::new(PlayerGate {
            d: Dec::new(unesc_terrain(&a[1]), NONE),
            flag: a[2].clone(),
            message: if a.len() == 4 { Some(a[3].clone()) } else { None },
        }))
    });
    registry::register("Timer", |a| {
        let frames: i32 = a[3].trim().parse().expect("Timer frames");
        if frames <= 0 {
            panic!("Ticks must be positive");
        }
        t(Rc::new(Timer { d: Dec::new(unesc_terrain(&a[1]), col(&a[2])), frames }))
    });
    registry::register("WinGame", |a| {
        let url = a[3].clone();
        if !url.ends_with(".html") {
            panic!("WinGame does not specify an URL");
        }
        t(Rc::new(WinGame { d: Dec::new(unesc_terrain(&a[1]), col(&a[2])), url }))
    });
}
