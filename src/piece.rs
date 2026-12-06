//! The piece model, after core/Piece, Terrain, Agent, Item, Effect, Animated,
//! ColorListener and TerrainProxy, with the default behaviour of
//! AbstractTerrain, AbstractAgent and AbstractItem as trait defaults.
//!
//! Pieces are immutable flyweights shared through `Rc`, made from their keys
//! ("Door|Steel Blue|off") by the registry and cached, so the same key is the
//! same instance, as in the Java. A piece changes state by being replaced in
//! its cell. Every handler gets `me`, the `Rc` the call was made through, for
//! the places the Java passes `this` on.

use std::any::Any;
use std::rc::Rc;

use crate::color::{Col, NONE};
use crate::dir::Dir;
use crate::flags::*;
use crate::game::Game;
use crate::symbol::Symbol;

pub type TRef = Rc<dyn Terrain>;
pub type ARef = Rc<dyn Agent>;
pub type IRef = Rc<dyn Item>;
pub type ERef = Rc<dyn Effect>;

/// A board position (Cell in the Java; cells are addressed by place).
#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
pub struct Pos {
    pub x: i32,
    pub y: i32,
}

impl Pos {
    pub fn new(x: i32, y: i32) -> Pos {
        Pos { x, y }
    }
}

/// core/Event: a context that handlers can cancel.
#[derive(Debug, Default)]
pub struct Event {
    cancelled: bool,
}

impl Event {
    pub fn new() -> Event {
        Event { cancelled: false }
    }
    pub fn cancel(&mut self) {
        self.cancelled = true;
    }
    pub fn is_cancelled(&self) -> bool {
        self.cancelled
    }
    pub fn suppress_cancel(&mut self) {
        self.cancelled = false;
    }
}

/// AbstractPiece's fields.
#[derive(Clone, Debug)]
pub struct Base {
    pub name: String,
    pub flags: u32,
    pub color: Col,
    pub symbol: Symbol,
}

impl Base {
    pub fn new(name: &str, flags: u32, color: Col, symbol: Symbol) -> Base {
        Base { name: name.to_string(), flags, color, symbol }
    }
    /// The AbstractPiece constructor without a colour (Color.NONE).
    pub fn nc(name: &str, flags: u32, symbol: Symbol) -> Base {
        Base::new(name, flags, NONE, symbol)
    }
}

pub trait Piece: Any {
    fn base(&self) -> &Base;
    fn name(&self) -> String {
        self.base().name.clone()
    }
    fn symbol(&self) -> Symbol {
        self.base().symbol.clone()
    }
    fn color(&self) -> Col {
        self.base().color
    }
    fn is(&self, flag: u32) -> bool {
        self.base().flags & flag == flag
    }
    fn not(&self, flag: u32) -> bool {
        !self.is(flag)
    }
    /// The Java class's simple name (Util.getType), the first field of a key.
    fn type_name(&self) -> &'static str;
    /// instanceof: the class or one of its superclasses or interfaces, by
    /// simple name ("Door", "Decorator", "NPC", "TerrainProxy"...).
    fn is_a(&self, class: &str) -> bool {
        self.type_name() == class
    }
    /// The serializer's store(): the key this piece is made from.
    fn key(&self) -> String;
    fn as_any(&self) -> &dyn Any;
}

/// Implements Piece for a struct with a `base: Base` field.
///   piece!(Floor, "Floor");                      key is the type name
///   piece!(Door, "Door", |s| format!(...));      key from the fields
///   piece!(Door, "Door", |s| ..., { fn is_a(&self, c: &str) -> bool {...} });
#[macro_export]
macro_rules! piece {
    ($t:ty, $name:literal) => {
        $crate::piece!($t, $name, |_s| $name.to_string(), {});
    };
    ($t:ty, $name:literal, |$s:ident| $key:expr) => {
        $crate::piece!($t, $name, |$s| $key, {});
    };
    ($t:ty, $name:literal, |$s:ident| $key:expr, { $($extra:item)* }) => {
        impl $crate::piece::Piece for $t {
            fn base(&self) -> &$crate::piece::Base {
                &self.base
            }
            fn type_name(&self) -> &'static str {
                $name
            }
            #[allow(unused_variables)]
            fn key(&self) -> String {
                let $s = self;
                $key
            }
            fn as_any(&self) -> &dyn std::any::Any {
                self
            }
            $($extra)*
        }
    };
}

// ---------------------------------------------------------------------------
// Terrain

pub trait Terrain: Piece {
    fn can_enter(&self, me: &TRef, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        let _ = me;
        abstract_can_enter(self, g, agent, cell, dir)
    }
    fn can_exit(&self, me: &TRef, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
        let _ = (me, g, cell, dir);
        abstract_can_exit(self, agent)
    }
    /// The player enters the cell (the Java passes the player; it is g.player).
    fn on_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        let _ = (me, dir);
        abstract_on_enter(self, g, ev, cell)
    }
    fn on_exit(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, dir: Dir) {
        let _ = (me, cell);
        abstract_on_exit(self, g, ev, dir)
    }
    fn on_agent_enter(&self, me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        if !self.can_enter(me, g, agent, cell, dir) {
            ev.cancel();
        }
    }
    fn on_agent_exit(&self, me: &TRef, g: &mut Game, ev: &mut Event, agent: &ARef, cell: Pos, dir: Dir) {
        if !self.can_exit(me, g, agent, cell, dir) {
            ev.cancel();
        }
    }
    fn on_fly_over(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, flier: &InFlight) {
        let _ = (me, g, cell, flier);
        if self.not(PENETRABLE) {
            ev.cancel();
        }
    }
    fn on_drop(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, item: &IRef) {
        let _ = me;
        abstract_on_drop(g, ev, cell, item)
    }
    fn on_pickup(&self, me: &TRef, g: &mut Game, ev: &mut Event, cell: Pos, agent: &ARef, item: &IRef) {
        let _ = (me, g, ev, cell, agent, item);
    }
    fn on_adjacent_to(&self, me: &TRef, g: &mut Game, cell: Pos) {
        let _ = (me, g, cell);
    }
    fn on_not_adjacent_to(&self, me: &TRef, g: &mut Game, cell: Pos) {
        let _ = (me, g, cell);
    }
    // Animated
    fn is_animated(&self) -> bool {
        false
    }
    fn random_seed(&self) -> bool {
        false
    }
    fn on_frame(&self, me: &TRef, g: &mut Game, cell: Pos, frame: i32) {
        let _ = (me, g, cell, frame);
    }
    // ColorListener
    fn is_color_listener(&self) -> bool {
        false
    }
    fn on_color_event(&self, me: &TRef, g: &mut Game, cell: Pos, origin: Pos) {
        let _ = (me, g, cell, origin);
    }
    // TerrainProxy
    fn proxied(&self) -> Option<TRef> {
        None
    }
    /// TerrainProxy.proxy: this decorator around another terrain (not cached).
    fn proxy(&self, t: TRef) -> TRef {
        let _ = t;
        panic!("{} is not a terrain proxy", self.type_name())
    }
    /// equals(): by key, which is identity for cached pieces.
    fn equals(&self, other: &TRef) -> bool {
        self.key() == other.key()
    }
}

pub fn abstract_can_enter<T: Terrain + ?Sized>(t: &T, g: &Game, agent: &ARef, cell: Pos, dir: Dir) -> bool {
    if g.terrain(cell).is(AQUATIC) {
        if let Some(from) = g.adjacent(cell, dir.reverse()) {
            if g.terrain(from).is_a("Raft") {
                return true;
            }
        }
    }
    t.is(TRAVERSABLE)
        || (t.is(PENETRABLE) && agent.is(FLIER))
        || (t.is(LAVITIC) && agent.is(LAVITIC))
        || (t.is(AQUATIC) && agent.is(AQUATIC))
}

pub fn abstract_can_exit<T: Terrain + ?Sized>(t: &T, agent: &ARef) -> bool {
    t.is(TRAVERSABLE)
        || (t.is(PENETRABLE) && agent.is(FLIER))
        || (t.is(LAVITIC) && agent.is(LAVITIC))
        || (t.is(AQUATIC) && agent.is(AQUATIC))
}

pub fn abstract_on_drop(g: &mut Game, ev: &mut Event, cell: Pos, item: &IRef) {
    if g.terrain(cell).is(ETHEREAL) && !item.is_a("Grenade") {
        ev.cancel();
    } else if let Some(a) = g.agent(cell) {
        if a.is(ETHEREAL) {
            ev.cancel();
        }
    }
}

pub fn abstract_on_enter<T: Terrain + ?Sized>(t: &T, g: &mut Game, ev: &mut Event, cell: Pos) {
    let p = g.player_flags();
    if (t.is(LAVITIC) && is(FIRE_RESISTANT, p)) || (t.is(AQUATIC) && is(WATER_RESISTANT, p)) {
        return;
    }
    if t.not(TRAVERSABLE) {
        ev.cancel();
        if t.is(PENETRABLE) && !g.bag_empty(cell) {
            let bag = &g.cell(cell).bag;
            let s = if bag.size() > 1 || bag.entries[0].count > 1 {
                "You pick up some stuff".to_string()
            } else {
                bag.entries[0].piece.definite_noun("You pick up {0}")
            };
            while !g.bag_empty(cell) {
                g.pickup_item_at(cell, 0);
            }
            g.message(cell, &s);
        }
    }
}

pub fn abstract_on_exit<T: Terrain + ?Sized>(t: &T, g: &mut Game, ev: &mut Event, dir: Dir) {
    let p = g.player_flags();
    if (t.is(LAVITIC) && is(FIRE_RESISTANT, p)) || (t.is(AQUATIC) && is(WATER_RESISTANT, p)) {
        return;
    }
    if t.not(TRAVERSABLE) || dir.is_vertical() {
        ev.cancel();
    }
}

// ---------------------------------------------------------------------------
// Agent

pub trait Agent: Piece {
    /// The chance-to-hit of AbstractAgent (0 for pieces that have none).
    fn chance_to_hit(&self) -> i32 {
        0
    }
    /// changeHealth: for agents other than the player, `delta` is added to the
    /// chance to be hit and the result is 0 (dead) or 1 (alive).
    fn change_health(&self, me: &ARef, g: &mut Game, delta: i32) -> i32 {
        let _ = me;
        let test = self.chance_to_hit() + delta;
        if g.rand(100) as i32 <= test { 0 } else { 1 }
    }
    /// Agent.canEnter(direction, from, to)
    fn agent_can_enter(&self, me: &ARef, g: &Game, dir: Dir, from: Pos, to: Pos) -> bool {
        let _ = (me, g, dir, from, to);
        true
    }
    /// This agent attacks `agent` at `agent_loc`.
    fn on_hit(&self, me: &ARef, g: &mut Game, ev: &mut Event, attacker_loc: Pos, agent_loc: Pos, agent: &ARef) {
        let _ = (me, g, ev, attacker_loc, agent_loc, agent);
    }
    /// `agent` moves into this agent, from `agent_loc` in direction `dir`.
    fn on_hit_by(&self, me: &ARef, g: &mut Game, ev: &mut Event, agent_loc: Pos, agent: &ARef, dir: Dir) {
        abstract_on_hit_by(self, me, g, ev, agent_loc, agent, dir)
    }
    /// A flying item reaches this agent from `item_loc`.
    fn on_hit_by_item(&self, me: &ARef, g: &mut Game, ev: &mut Event, item_loc: Pos, item: &IRef, dir: Dir) {
        let _ = (me, g, item_loc, item, dir);
        if self.not(PENETRABLE) {
            ev.cancel();
        }
    }
    fn on_die(&self, me: &ARef, g: &mut Game, ev: &mut Event, cell: Pos) {
        let _ = me;
        let c = self.color();
        let _ = ev;
        g.fire_color_event(c, cell);
    }
    // Animated
    fn is_animated(&self) -> bool {
        false
    }
    fn random_seed(&self) -> bool {
        false
    }
    fn on_frame(&self, me: &ARef, g: &mut Game, cell: Pos, frame: i32) {
        let _ = (me, g, cell, frame);
    }
    // ColorListener
    fn is_color_listener(&self) -> bool {
        false
    }
    fn on_color_event(&self, me: &ARef, g: &mut Game, cell: Pos, origin: Pos) {
        let _ = (me, g, cell, origin);
    }
    /// AgentProxy.getAgent: the agent inside a Paralyzed or Statue.
    fn inner_agent(&self) -> Option<ARef> {
        None
    }
}

/// AbstractAgent.onHitBy: the player pushes pushable agents, rolling boulders
/// push anything that is not immobile, everything else blocks.
pub fn abstract_on_hit_by<A: Agent + ?Sized>(
    a: &A,
    me: &ARef,
    g: &mut Game,
    ev: &mut Event,
    agent_loc: Pos,
    agent: &ARef,
    dir: Dir,
) {
    if agent.is(PLAYER) && a.is(PUSHABLE) {
        if agent.is(WEAK) {
            g.cancel_msg(ev, "You're too weak to push anything");
        } else if let Some(cell) = g.adjacent(agent_loc, dir) {
            g.agent_move_dir(ev, cell, me, dir);
        } else {
            ev.cancel();
        }
    } else if agent.is_a("RollingBoulder") && !a.is_a("ImmobileAgent") {
        match g.adjacent(agent_loc, dir) {
            Some(cell) => {
                g.agent_move_dir(ev, cell, me, dir);
                if ev.is_cancelled() {
                    g.damage(cell, me, 500);
                }
            }
            None => ev.cancel(),
        }
    } else {
        ev.cancel();
    }
}

// ---------------------------------------------------------------------------
// Item

pub trait Item: Piece {
    fn on_throw(&self, me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        let _ = (me, g, ev, cell);
    }
    /// Returns the ammunition fired, if any.
    fn on_fire(&self, me: &IRef, g: &mut Game, ev: &mut Event) -> Option<IRef> {
        let _ = (me, g, ev);
        None
    }
    fn on_hit(&self, me: &IRef, g: &mut Game, ev: &mut Event, agent_loc: Pos, agent: &ARef) {
        let _ = (me, g, ev, agent_loc, agent);
    }
    fn on_throw_end(&self, me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        let _ = (me, g, ev, cell);
    }
    fn on_use(&self, me: &IRef, g: &mut Game, ev: &mut Event) {
        let _ = (me, g, ev);
    }
    fn on_drop(&self, me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        let _ = (me, g, ev, cell);
    }
    fn on_select(&self, me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        let _ = (me, g, ev, cell);
    }
    fn on_deselect(&self, me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        let _ = (me, g, ev, cell);
    }
    fn on_stepped_on(&self, me: &IRef, g: &mut Game, ev: &mut Event, agent_loc: Pos, agent: &ARef) {
        let _ = (me, g, ev, agent_loc, agent);
    }
    /// "You pick up {0}" with "the sword" in place of {0}, capitalised.
    fn definite_noun(&self, phrase: &str) -> String {
        let name = self.name();
        if name.starts_with("The ") {
            return phrase.replace("{0}", &name);
        }
        sentence(&phrase.replace("{0}", &format!("the {name}")))
    }
    fn indefinite_noun(&self, phrase: &str) -> String {
        let name = self.name();
        if name.starts_with("The ") {
            return phrase.replace("{0}", &name);
        }
        let first = name.chars().next().unwrap_or('x');
        let article = if "aeiou".contains(first) { "an" } else { "a" };
        sentence(&phrase.replace("{0}", &format!("{article} {name}")))
    }
    /// ConsumesAmmo.getAmmoType
    fn ammo_type(&self) -> Option<IRef> {
        None
    }
    /// ProvidesAmmo.providesAmmoFor
    fn provides_ammo_for(&self) -> Option<IRef> {
        None
    }
    // Animated
    fn is_animated(&self) -> bool {
        false
    }
    fn random_seed(&self) -> bool {
        false
    }
    fn on_frame(&self, me: &IRef, g: &mut Game, cell: Pos, frame: i32) {
        let _ = (me, g, cell, frame);
    }
}

/// The Java's s.substring(0,1).toUpperCase() + s.substring(1).toLowerCase()
pub fn sentence(s: &str) -> String {
    let mut c = s.chars();
    match c.next() {
        Some(f) => f.to_uppercase().collect::<String>() + &c.as_str().to_lowercase(),
        None => String::new(),
    }
}

// ---------------------------------------------------------------------------
// Effect

pub trait Effect: Piece {
    fn is_above_agent(&self) -> bool {
        false
    }
    fn is_animated(&self) -> bool {
        false
    }
    fn random_seed(&self) -> bool {
        false
    }
    fn on_frame(&self, me: &ERef, g: &mut Game, cell: Pos, frame: i32) {
        let _ = (me, g, cell, frame);
    }
    /// The flying item, when this effect is an InFlightItem.
    fn in_flight(&self) -> Option<&InFlight> {
        None
    }
}

pub use crate::pieces::effects::InFlight;

// ---------------------------------------------------------------------------
// Any piece

#[derive(Clone)]
pub enum PieceRef {
    T(TRef),
    A(ARef),
    I(IRef),
    E(ERef),
}

impl PieceRef {
    pub fn piece(&self) -> &dyn Piece {
        match self {
            PieceRef::T(t) => &**t as &dyn Piece,
            PieceRef::A(a) => &**a as &dyn Piece,
            PieceRef::I(i) => &**i as &dyn Piece,
            PieceRef::E(e) => &**e as &dyn Piece,
        }
    }
    pub fn is(&self, f: u32) -> bool {
        self.piece().is(f)
    }
    pub fn key(&self) -> String {
        self.piece().key()
    }
    pub fn ptr_eq(&self, o: &PieceRef) -> bool {
        match (self, o) {
            (PieceRef::T(a), PieceRef::T(b)) => Rc::ptr_eq(a, b),
            (PieceRef::A(a), PieceRef::A(b)) => Rc::ptr_eq(a, b),
            (PieceRef::I(a), PieceRef::I(b)) => Rc::ptr_eq(a, b),
            (PieceRef::E(a), PieceRef::E(b)) => Rc::ptr_eq(a, b),
            _ => false,
        }
    }
    pub fn is_agent(&self, a: &ARef) -> bool {
        matches!(self, PieceRef::A(x) if Rc::ptr_eq(x, a))
    }
    pub fn terrain(self) -> TRef {
        match self {
            PieceRef::T(t) => t,
            _ => panic!("{} is not terrain", self.key()),
        }
    }
    pub fn agent(self) -> ARef {
        match self {
            PieceRef::A(a) => a,
            _ => panic!("{} is not an agent", self.key()),
        }
    }
    pub fn item(self) -> IRef {
        match self {
            PieceRef::I(i) => i,
            _ => panic!("{} is not an item", self.key()),
        }
    }
    pub fn effect(self) -> ERef {
        match self {
            PieceRef::E(e) => e,
            _ => panic!("{} is not an effect", self.key()),
        }
    }
}

/// Rc pointer identity (Java ==) for any of the piece Rcs.
pub fn same<T: ?Sized>(a: &Rc<T>, b: &Rc<T>) -> bool {
    Rc::ptr_eq(a, b)
}

/// Downcasts a piece to its concrete type.
pub fn cast<T: 'static>(p: &dyn Piece) -> Option<&T> {
    p.as_any().downcast_ref::<T>()
}
