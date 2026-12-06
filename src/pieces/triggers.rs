//! terrain/triggers/*.java: terrains that fire their colour when the player
//! steps on them (always, once, only with or without a flag or item), or
//! when a named item is dropped or picked up there.

use std::rc::Rc;

use crate::color::*;
use crate::dir::Dir;
use crate::game::Game;
use crate::piece::*;
use crate::pieces::decorators::{java_split, Dec, Hooks};
use crate::registry::{self, esc, unesc_terrain};
use crate::terrainutils;

#[derive(Clone, Copy, PartialEq, Debug)]
pub enum TriggerKind {
    Trigger,
    If,
    IfNot,
    Once,
    OnceIf,
    OnceIfNot,
}

impl TriggerKind {
    fn type_name(self) -> &'static str {
        match self {
            TriggerKind::Trigger => "Trigger",
            TriggerKind::If => "TriggerIf",
            TriggerKind::IfNot => "TriggerIfNot",
            TriggerKind::Once => "TriggerOnce",
            TriggerKind::OnceIf => "TriggerOnceIf",
            TriggerKind::OnceIfNot => "TriggerOnceIfNot",
        }
    }
    /// TriggerOnce and the classes that extend it.
    fn is_once(self) -> bool {
        matches!(self, TriggerKind::Once | TriggerKind::OnceIf | TriggerKind::OnceIfNot)
    }
}

/// Trigger and its subclasses. `test` is the flag or item name of the If
/// kinds.
pub struct Trigger {
    pub d: Dec,
    pub kind: TriggerKind,
    pub message: Option<String>,
    pub test: Option<String>,
}

fn not_blank(m: &Option<String>) -> Option<&str> {
    m.as_deref().filter(|s| !s.trim().is_empty())
}

impl Trigger {
    fn fire_and_message(&self, g: &mut Game, cell: Pos) {
        g.fire_color_event(self.d.base.color, cell);
        if let Some(m) = not_blank(&self.message) {
            g.message(cell, m);
        }
    }
    fn fire_once(&self, me: &TRef, g: &mut Game, cell: Pos) {
        g.fire_color_event(self.d.base.color, cell);
        if let Some(m) = not_blank(&self.message) {
            g.modal_message(m);
        }
        terrainutils::remove_decorator(g, me);
    }
    fn test(&self) -> &str {
        self.test.as_deref().unwrap_or("")
    }
}

impl Hooks for Trigger {
    fn dec(&self) -> &Dec {
        &self.d
    }
    /// Trigger.proxy, which none of the subclasses override: wrapped round a
    /// new terrain, any trigger becomes a plain Trigger.
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(Trigger { d: Dec::new(t, self.d.base.color), kind: TriggerKind::Trigger, message: self.message.clone(), test: None })
    }
    fn is_a_extra(&self, class: &str) -> bool {
        class == "TriggerOnce" && self.kind.is_once()
    }
    fn equals_h(&self, other: &TRef) -> bool {
        match self.kind {
            TriggerKind::Once | TriggerKind::OnceIf => match cast::<Trigger>(&**other) {
                Some(o) => o.kind.is_once() && o.d.base.color == self.d.base.color && o.message == self.message,
                None => false,
            },
            TriggerKind::OnceIfNot => match cast::<Trigger>(&**other) {
                Some(o) => {
                    o.kind == TriggerKind::OnceIfNot
                        && o.d.base.color == self.d.base.color
                        && o.message == self.message
                        && o.test == self.test
                }
                None => false,
            },
            _ => self.key() == other.key(),
        }
    }
    fn on_enter_internal(&self, me: &TRef, g: &mut Game, _ev: &mut Event, cell: Pos, _dir: Dir) {
        match self.kind {
            TriggerKind::Trigger => self.fire_and_message(g, cell),
            TriggerKind::If => {
                if g.matches_flag_or_item(self.test()) {
                    self.fire_and_message(g, cell);
                }
            }
            TriggerKind::IfNot => {
                if !g.matches_flag_or_item(self.test()) {
                    self.fire_and_message(g, cell);
                }
            }
            TriggerKind::Once => self.fire_once(me, g, cell),
            TriggerKind::OnceIf => {
                if g.matches_flag_or_item(self.test()) {
                    self.fire_once(me, g, cell);
                }
            }
            TriggerKind::OnceIfNot => {
                if !g.matches_flag_or_item(self.test()) {
                    self.fire_once(me, g, cell);
                }
            }
        }
    }
}

crate::decorator!(Trigger, |s| s.kind.type_name(), ["Trigger"], |s| {
    let mut k = format!("{}|{}|", s.kind.type_name(), esc(&s.d.terrain.key()));
    if let Some(t) = &s.test {
        k += &format!("{t}|");
    }
    k += s.d.base.color.name();
    if let Some(m) = &s.message {
        k += &format!("|{m}");
    }
    k
});


/// TriggerOnceOnDrop and TriggerOnceOnPickup: fire once when an item with
/// this name (or of this type) is dropped or picked up here.
pub struct TriggerOnceOn {
    pub d: Dec,
    pub flag: String,
    pub pickup: bool,
}

impl TriggerOnceOn {
    fn matches(&self, item: &IRef) -> bool {
        self.flag == item.name() || self.flag == item.type_name()
    }
}

impl Hooks for TriggerOnceOn {
    fn dec(&self) -> &Dec {
        &self.d
    }
    fn proxy_h(&self, t: TRef) -> TRef {
        Rc::new(TriggerOnceOn { d: Dec::new(t, self.d.base.color), flag: self.flag.clone(), pickup: self.pickup })
    }
    fn equals_h(&self, other: &TRef) -> bool {
        match cast::<TriggerOnceOn>(&**other) {
            Some(o) => o.pickup == self.pickup && o.d.base.color == self.d.base.color && o.flag == self.flag,
            None => false,
        }
    }
    fn on_drop_internal(&self, me: &TRef, g: &mut Game, _ev: &mut Event, cell: Pos, item: &IRef) {
        if !self.pickup && self.matches(item) {
            g.fire_color_event(self.d.base.color, cell);
            terrainutils::remove_decorator(g, me);
        }
    }
    fn on_pickup_internal(&self, me: &TRef, g: &mut Game, _ev: &mut Event, cell: Pos, _agent: &ARef, item: &IRef) {
        if self.pickup && self.matches(item) {
            g.fire_color_event(self.d.base.color, cell);
            terrainutils::remove_decorator(g, me);
        }
    }
}

crate::decorator!(TriggerOnceOn, |s| if s.pickup { "TriggerOnceOnPickup" } else { "TriggerOnceOnDrop" }, [], |s| format!(
    "{}|{}|{}|{}",
    s.type_name(),
    esc(&s.d.terrain.key()),
    s.d.base.color.name(),
    s.flag
));

fn trigger(a: &[String], kind: TriggerKind) -> PieceRef {
    let a = java_split(a);
    let has_test = matches!(kind, TriggerKind::If | TriggerKind::IfNot | TriggerKind::OnceIf | TriggerKind::OnceIfNot);
    let (test, ci) = if has_test { (Some(a[2].clone()), 3) } else { (None, 2) };
    let message = a.get(ci + 1).cloned();
    PieceRef::T(Rc::new(Trigger { d: Dec::new(unesc_terrain(&a[1]), col(&a[ci])), kind, message, test }))
}

pub fn register() {
    registry::register("Trigger", |a| trigger(a, TriggerKind::Trigger));
    registry::register("TriggerIf", |a| trigger(a, TriggerKind::If));
    registry::register("TriggerIfNot", |a| trigger(a, TriggerKind::IfNot));
    registry::register("TriggerOnce", |a| trigger(a, TriggerKind::Once));
    registry::register("TriggerOnceIf", |a| trigger(a, TriggerKind::OnceIf));
    registry::register("TriggerOnceIfNot", |a| trigger(a, TriggerKind::OnceIfNot));
    registry::register("TriggerOnceOnDrop", |a| {
        PieceRef::T(Rc::new(TriggerOnceOn { d: Dec::new(unesc_terrain(&a[1]), col(&a[2])), flag: a[3].clone(), pickup: false }))
    });
    registry::register("TriggerOnceOnPickup", |a| {
        PieceRef::T(Rc::new(TriggerOnceOn { d: Dec::new(unesc_terrain(&a[1]), col(&a[2])), flag: a[3].clone(), pickup: true }))
    });
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::color::RED;
    use crate::flags::*;
    use crate::symbol::Symbol;

    /// A door-like listener for the tests: its colour event turns it to wall.
    struct TestLock {
        base: Base,
    }
    crate::piece!(TestLock, "TestLock");
    impl Terrain for TestLock {
        fn is_color_listener(&self) -> bool {
            true
        }
        fn on_color_event(&self, _me: &TRef, g: &mut Game, cell: Pos, _origin: Pos) {
            g.set_terrain(cell, registry::terrain("Wall"));
        }
    }

    fn setup() -> Game {
        let _ = registry::get("Floor");
        registry::register("TestLock", |_| {
            PieceRef::T(Rc::new(TestLock { base: Base::new("Lock", TRAVERSABLE, RED, Symbol::new("+", RED)) }))
        });
        let mut g = Game::new(1);
        g.log_events = false;
        let me = g.player_ref.clone();
        g.set_agent(Pos::new(5, 5), me);
        g.set_terrain(Pos::new(10, 10), registry::terrain("TestLock"));
        g
    }

    #[test]
    fn trigger_fires_its_colour() {
        let mut g = setup();
        let cell = Pos::new(6, 5);
        g.set_terrain(cell, registry::terrain("Trigger|Floor|Red"));
        g.move_player(Dir::East);
        assert_eq!(g.current(), cell);
        assert_eq!(g.terrain(Pos::new(10, 10)).type_name(), "Wall");
        assert_eq!(g.terrain(cell).type_name(), "Trigger");
    }

    #[test]
    fn trigger_once_removes_itself_everywhere() {
        let mut g = setup();
        g.set_terrain(Pos::new(6, 5), registry::terrain("TriggerOnce|Floor|Red|Hello"));
        // the same trigger over wall elsewhere goes too: equals ignores the terrain
        g.set_terrain(Pos::new(20, 20), registry::terrain("TriggerOnce|Wall|Red|Hello"));
        g.move_player(Dir::East);
        assert_eq!(g.terrain(Pos::new(6, 5)).type_name(), "Floor");
        assert_eq!(g.terrain(Pos::new(20, 20)).type_name(), "Wall");
        assert_eq!(g.terrain(Pos::new(10, 10)).type_name(), "Wall");
        assert_eq!(g.modal, vec!["Hello".to_string()]);
    }

    #[test]
    fn trigger_if_not_needs_the_flag_missing() {
        let mut g = setup();
        g.player_add(POISONED);
        g.set_terrain(Pos::new(6, 5), registry::terrain("TriggerIfNot|Floor|Poisoned|Red"));
        g.move_player(Dir::East);
        assert_eq!(g.terrain(Pos::new(10, 10)).type_name(), "TestLock");
    }

    #[test]
    fn keys_round_trip() {
        let _ = setup();
        for k in [
            "Trigger|Floor|Red",
            "TriggerOnceIf|Floor|Sword|Red|You may pass",
            "Messenger|Wall|Lime|A note",
            "PlayerGate|Floor|Poisoned",
            "DualTerrain|Floor|Wall|on|Red",
            "Timer|Floor|Red|10",
            "TriggerOnceOnPickup|Floor|Lime|Sword",
            "ColorRelay|Wall|Red|Blue",
        ] {
            assert_eq!(registry::get(k).key(), k);
        }
        assert_eq!(registry::get("Trigger|Floor|Red|").key(), "Trigger|Floor|Red");
    }

    #[test]
    fn decorator_follows_its_terrain() {
        let mut g = setup();
        let cell = Pos::new(10, 10);
        g.set_terrain(cell, registry::terrain("TriggerOnce|TestLock|Blue"));
        // a Red event does not reach a lock inside a Blue decorator
        g.fire_color_event(RED, cell);
        assert_eq!(g.terrain(cell).type_name(), "TriggerOnce");
        // a new terrain goes inside the decorator, which Trigger.proxy makes a plain Trigger
        g.set_terrain(cell, registry::terrain("Wall"));
        let t = g.terrain(cell);
        assert_eq!(t.key(), "Trigger|Wall|Blue");
        assert!(t.is_a("Trigger") && t.is_a("Decorator") && !t.is_a("TriggerOnce"));
    }

    #[test]
    fn dual_terrain_swaps() {
        let mut g = setup();
        let cell = Pos::new(12, 12);
        g.set_terrain(cell, registry::terrain("DualTerrain|Floor|Wall|on|Red"));
        assert!(g.terrain(cell).is(TRAVERSABLE));
        g.fire_color_event(RED, cell);
        assert_eq!(g.terrain(cell).key(), "DualTerrain|Wall|Floor|on|Red");
        assert!(!g.terrain(cell).is(TRAVERSABLE));
    }

    #[test]
    fn relay_and_messenger() {
        let mut g = setup();
        g.set_terrain(Pos::new(1, 1), registry::terrain("ColorRelay|Wall|Blue|Red"));
        g.set_terrain(Pos::new(2, 2), registry::terrain("Messenger|Wall|Blue|Relayed"));
        g.fire_color_event(crate::color::BLUE, Pos::new(0, 0));
        assert_eq!(g.terrain(Pos::new(10, 10)).type_name(), "Wall");
        assert_eq!(g.modal, vec!["Relayed".to_string()]);
    }
}
