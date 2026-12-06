//! effects/*.java: flying items, fades, hits, opening chests, smashes, fire
//! and the three clouds.

use std::cell::RefCell;
use std::rc::Rc;

use crate::color::*;
use crate::combat;
use crate::dir::Dir;
use crate::flags::*;
use crate::game::{Game, Layer};
use crate::piece::*;
use crate::registry;
use crate::symbol::Symbol;

pub type Command = Box<dyn Fn(&mut Game, Pos)>;

/// effects/InFlightItem: an item thrown or fired, moving a cell a frame.
pub struct InFlight {
    pub base: Base,
    pub item: RefCell<IRef>,
    pub direction: std::cell::Cell<Dir>,
    pub originator: RefCell<PieceRef>,
}

impl InFlight {
    pub fn new(item: IRef, direction: Dir, originator: PieceRef) -> InFlight {
        let flags = if item.is(AMMUNITION) { TRANSIENT } else { 0 };
        InFlight {
            base: Base::nc(&item.name(), flags, item.symbol()),
            item: RefCell::new(item),
            direction: std::cell::Cell::new(direction),
            originator: RefCell::new(originator),
        }
    }
    pub fn item(&self) -> IRef {
        self.item.borrow().clone()
    }
    pub fn set_item(&self, i: IRef) {
        *self.item.borrow_mut() = i;
    }
    pub fn direction(&self) -> Dir {
        self.direction.get()
    }
    pub fn set_direction(&self, d: Dir) {
        self.direction.set(d)
    }
    pub fn originator(&self) -> PieceRef {
        self.originator.borrow().clone()
    }
    pub fn set_originator(&self, p: PieceRef) {
        *self.originator.borrow_mut() = p;
    }
}

impl Piece for InFlight {
    fn base(&self) -> &Base {
        &self.base
    }
    fn is(&self, f: u32) -> bool {
        self.item().is(f) || self.base.flags & f == f
    }
    fn symbol(&self) -> Symbol {
        self.item().symbol()
    }
    fn type_name(&self) -> &'static str {
        "InFlightItem"
    }
    fn key(&self) -> String {
        format!("InFlightItem|{}", self.item().key())
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Effect for InFlight {
    fn is_animated(&self) -> bool {
        true
    }
    fn in_flight(&self) -> Option<&InFlight> {
        Some(self)
    }
    fn on_frame(&self, me: &ERef, g: &mut Game, cell: Pos, _frame: i32) {
        let mut e = Event::new();
        let dir = self.direction();
        let next = g.adjacent(cell, dir);
        let item = self.item();
        if let Some(next) = next {
            if let Some(agent) = g.agent(next) {
                agent.on_hit_by_item(&agent, g, &mut e, next, &item, dir);
                let orig = self.originator();
                if orig.is(AMMO_ENLIVENER) || (!orig.is_agent(&agent) && (agent.is(PLAYER) || orig.is(PLAYER))) {
                    // The item may have changed (a reflected shot keeps its item).
                    let item = self.item();
                    item.on_hit(&item, g, &mut e, next, &agent);
                }
            } else {
                let t = g.terrain(next);
                t.on_fly_over(&t, g, &mut e, next, self);
            }
        } else {
            e.cancel();
        }
        if e.is_cancelled() {
            g.effect_remove(cell, me);
            let item = self.item();
            g.drop(&mut e, cell, &item);
        } else if let Some(next) = next {
            g.move_effect_to(cell, next, me);
            if self.originator().is_agent(&g.player_ref) {
                g.clear_cell_msgs(next);
            }
        }
    }
}

/// effects/Fade: a symbol fading into the background, then a command.
pub struct Fade {
    pub base: Base,
    pub command: RefCell<Option<Command>>,
    pub current: RefCell<Symbol>,
}

impl Fade {
    pub fn new(symbol: Symbol, command: Command) -> Fade {
        Fade {
            base: Base::nc("Fade", TRANSIENT, symbol.clone()),
            command: RefCell::new(Some(command)),
            current: RefCell::new(symbol),
        }
    }
}

impl Piece for Fade {
    fn base(&self) -> &Base {
        &self.base
    }
    fn symbol(&self) -> Symbol {
        self.current.borrow().clone()
    }
    fn type_name(&self) -> &'static str {
        "Fade"
    }
    fn key(&self) -> String {
        "Fade".into()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Effect for Fade {
    fn is_above_agent(&self) -> bool {
        true
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn on_frame(&self, me: &ERef, g: &mut Game, cell: Pos, frame: i32) {
        let outside = g.is_outside();
        let bg = g.terrain(cell).symbol().get_background(outside).unwrap_or(BLACK);
        let fg = oscillate(Some(bg), self.base.symbol.get_color(outside), 10, frame);
        if frame < 10 {
            let s = Symbol::new(self.base.symbol.adjusted(), fg);
            *self.current.borrow_mut() = s.clone();
            g.rerender(cell, Layer::Effect { above: true }, &s);
        } else {
            g.effect_remove(cell, me);
            if let Some(c) = self.command.borrow_mut().take() {
                c(g, cell);
            }
        }
    }
}

/// effects/Hit: the flash where an agent dies.
pub struct Hit {
    pub base: Base,
}

impl Hit {
    pub fn new(agent: &ARef) -> Hit {
        Hit { base: Base::nc("Hit", TRANSIENT, Symbol::bg(agent.symbol().adjusted(), BLACK, Some(RED))) }
    }
}

crate::piece!(Hit, "Hit");

impl Effect for Hit {
    fn is_above_agent(&self) -> bool {
        true
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn on_frame(&self, me: &ERef, g: &mut Game, cell: Pos, frame: i32) {
        if frame == 0 {
            // The Java rerenders with the agent field, which is never set, so
            // the hit shows as a top layer.
            g.rerender(cell, Layer::Effect { above: true }, &self.base.symbol);
        } else {
            g.effect_remove(cell, me);
        }
    }
}

/// effects/Open: a lid opening over three steps, then the contents.
pub struct Open {
    pub base: Base,
    pub command: RefCell<Option<Command>>,
}

fn open_symbols() -> [Symbol; 3] {
    [
        Symbol::io("_", WHITE, None, BUILDING_WALL, None),
        Symbol::adv_io("&lt;", "&ang;", WHITE, None, BUILDING_WALL, None),
        Symbol::io("&#8735;", WHITE, None, BUILDING_WALL, None),
    ]
}

impl Open {
    pub fn new(command: Command) -> Open {
        Open { base: Base::new("Open", TRANSIENT, NONE, open_symbols()[0].clone()), command: RefCell::new(Some(command)) }
    }
}

crate::piece!(Open, "Open");

impl Effect for Open {
    fn is_animated(&self) -> bool {
        true
    }
    fn on_frame(&self, me: &ERef, g: &mut Game, cell: Pos, frame: i32) {
        if frame < 15 {
            let s = &open_symbols()[(frame / 5) as usize];
            g.rerender(cell, Layer::Effect { above: false }, s);
        } else {
            if let Some(c) = self.command.borrow_mut().take() {
                c(g, cell);
            }
            g.effect_remove(cell, me);
        }
    }
}

/// effects/Smash: something breaking apart.
pub struct Smash {
    pub base: Base,
}

fn smash_symbols() -> [Symbol; 5] {
    [
        Symbol::io("&lowast;", WHITE, None, BUILDING_WALL, None),
        Symbol::io("%", WHITE, None, BUILDING_WALL, None),
        Symbol::io("&permil;", WHITE, None, BUILDING_WALL, None),
        Symbol::adv_io("&#4347;", "&there4;", WHITE, None, BUILDING_WALL, None),
        Symbol::adv_io("&#4347;", "&there4;", LESSNEARBLACK, None, BUILDING_WALL, None),
    ]
}

impl Smash {
    pub fn new() -> Smash {
        Smash { base: Base::new("Smash", TRANSIENT, NONE, smash_symbols()[0].clone()) }
    }
}

impl Default for Smash {
    fn default() -> Self {
        Self::new()
    }
}

crate::piece!(Smash, "Smash");

impl Effect for Smash {
    fn is_animated(&self) -> bool {
        true
    }
    fn on_frame(&self, me: &ERef, g: &mut Game, cell: Pos, frame: i32) {
        if frame < 5 {
            g.rerender(cell, Layer::Effect { above: false }, &smash_symbols()[frame as usize]);
        } else {
            g.effect_remove(cell, me);
        }
    }
}

/// effects/Fire: burns what is organic, turns trees to stumps, sets off bombs.
pub struct Fire {
    pub base: Base,
}

fn fire_symbols() -> [Symbol; 4] {
    [Symbol::new("&omega;", RED), Symbol::new("&omega;", ORANGE), Symbol::new("&omega;", RED), Symbol::new("&omega;", YELLOW)]
}

crate::piece!(Fire, "Fire");

impl Effect for Fire {
    fn is_above_agent(&self) -> bool {
        true
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn on_frame(&self, me: &ERef, g: &mut Game, cell: Pos, frame: i32) {
        let agent = g.agent(cell);
        if frame < 5 {
            if let Some(a) = &agent {
                if a.is(ORGANIC) && a.not(FIRE_RESISTANT) {
                    g.damage(cell, a, combat::FIRE_DAMAGE);
                }
            }
            g.rerender(cell, Layer::Effect { above: true }, &fire_symbols()[(frame % 4) as usize]);
        } else {
            g.effect_remove(cell, me);
            if let Some(a) = &agent {
                if a.is_a("Tree") {
                    g.remove_agent(cell, a);
                    g.set_agent(cell, registry::agent("Stump"));
                }
            }
            let bomb = registry::item("Bomb");
            if g.cell(cell).bag.contains(&bomb) {
                g.bag_remove(cell, &bomb);
                g.explosion(cell);
            }
        }
    }
}

/// The three clouds: a background pulse over a few frames, doing something
/// to the player inside it.
#[derive(Clone, Copy, PartialEq)]
pub enum CloudKind {
    Poison,
    Energy,
    Resistances,
}

pub struct Cloud {
    pub base: Base,
    pub kind: CloudKind,
}

impl Piece for Cloud {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.type_name_of()
    }
    fn key(&self) -> String {
        self.type_name_of().to_string()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Cloud {
    fn type_name_of(&self) -> &'static str {
        match self.kind {
            CloudKind::Poison => "PoisonCloud",
            CloudKind::Energy => "EnergyCloud",
            CloudKind::Resistances => "ResistancesCloud",
        }
    }
}

impl Effect for Cloud {
    fn is_animated(&self) -> bool {
        true
    }
    fn on_frame(&self, me: &ERef, g: &mut Game, cell: Pos, frame: i32) {
        let outside = g.is_outside();
        let bg = g.terrain(cell).symbol().get_background(outside);
        let rate = if self.kind == CloudKind::Poison { 5 } else { 7 };
        let new_bg = oscillate(bg, self.base.symbol.get_background(outside), rate, frame);
        let agent = g.agent(cell);
        if frame < rate {
            let s = Symbol::full(self.base.symbol.adjusted(), self.base.symbol.adjusted(), None, Some(new_bg), None, Some(new_bg));
            g.rerender(cell, Layer::Effect { above: false }, &s);
            if agent.map(|a| a.is(PLAYER)).unwrap_or(false) {
                match self.kind {
                    CloudKind::Poison => {
                        if !g.test_resistance(POISON_RESISTANT) {
                            g.player_add(POISONED);
                        }
                    }
                    CloudKind::Energy => g.weaken(cell),
                    CloudKind::Resistances => {
                        for (f, m) in [
                            (THEFT_RESISTANT, "Theft resistance is gone. "),
                            (POISON_RESISTANT, "Poison resistance is gone. "),
                            (PARALYSIS_RESISTANT, "Paralysis resistance is gone. "),
                            (STONING_RESISTANT, "Resistance to stoning gone. "),
                        ] {
                            if g.player_is(f) {
                                g.player_remove(f);
                                g.message(cell, m);
                            }
                        }
                    }
                }
            }
        } else {
            g.effect_remove(cell, me);
        }
    }
}

pub fn register() {
    registry::register("Fire", |_| PieceRef::E(Rc::new(Fire { base: Base::nc("Fire", TRANSIENT, fire_symbols()[0].clone()) })));
    registry::register("PoisonCloud", |_| {
        PieceRef::E(Rc::new(Cloud {
            base: Base::nc("Poison Cloud", TRANSIENT, Symbol::bg("&emsp;", NONE, Some(PURPLE))),
            kind: CloudKind::Poison,
        }))
    });
    registry::register("EnergyCloud", |_| {
        PieceRef::E(Rc::new(Cloud {
            base: Base::nc("Energy Cloud", TRANSIENT, Symbol::bg("&emsp;", NONE, Some(YELLOWGREEN))),
            kind: CloudKind::Energy,
        }))
    });
    registry::register("ResistancesCloud", |_| {
        PieceRef::E(Rc::new(Cloud {
            base: Base::nc("Resistances Cloud", TRANSIENT, Symbol::bg("&emsp;", NONE, Some(CORAL))),
            kind: CloudKind::Resistances,
        }))
    });
}
