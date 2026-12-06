//! core/Player.java and core/PlayerBag.java. The player is an agent on the
//! board like any other; its health and flags live in cells of the shared
//! PlayerAgent so the piece can answer is() without the game at hand.

use std::cell::Cell;
use std::rc::Rc;

use crate::bag::Bag;
use crate::color::*;
use crate::dir::Dir;
use crate::flags::*;
use crate::game::Game;
use crate::piece::*;
use crate::registry;
use crate::symbol::Symbol;

pub const DETECT_HIDDEN_RANGE: i32 = 3;
pub const MAX_HEALTH: i32 = 255;

pub struct PlayerAgent {
    pub base: Base,
    pub flags: Cell<u32>,
    pub health: Cell<i32>,
    pub damage_cd: Cell<i32>,
    pub heal_cd: Cell<i32>,
}

impl PlayerAgent {
    pub fn new() -> PlayerAgent {
        PlayerAgent {
            base: Base::new("Player", NOT_EDITABLE | ORGANIC | PLAYER, NONE, Symbol::new("@", WHITE)),
            flags: Cell::new(NOT_EDITABLE | ORGANIC | PLAYER),
            health: Cell::new(MAX_HEALTH),
            damage_cd: Cell::new(0),
            heal_cd: Cell::new(0),
        }
    }
}

impl Default for PlayerAgent {
    fn default() -> Self {
        Self::new()
    }
}

impl Piece for PlayerAgent {
    fn base(&self) -> &Base {
        &self.base
    }
    fn is(&self, f: u32) -> bool {
        self.flags.get() & f == f
    }
    /// PlayerSymbol: white fading to red inside, red fading to black outside,
    /// with a green or red flash for healing and damage.
    fn symbol(&self) -> Symbol {
        let h = self.health.get();
        let bg = if self.heal_cd.get() > 0 {
            Some(GREEN)
        } else if self.damage_cd.get() > 0 {
            Some(RED)
        } else {
            None
        };
        Symbol::full(
            "@",
            "@",
            Some(Col::new_rgb(MAX_HEALTH, h, h)),
            bg,
            Some(Col::new_rgb(MAX_HEALTH - h, 0, 0)),
            bg,
        )
    }
    fn type_name(&self) -> &'static str {
        "Player"
    }
    fn key(&self) -> String {
        "Player".into()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Agent for PlayerAgent {
    fn change_health(&self, _me: &ARef, g: &mut Game, delta: i32) -> i32 {
        g.player_change_health(delta)
    }
    fn on_hit(&self, _me: &ARef, g: &mut Game, ev: &mut Event, _attacker_loc: Pos, agent_loc: Pos, agent: &ARef) {
        let item = g.selected();
        item.on_hit(&item, g, ev, agent_loc, agent);
    }
    fn on_hit_by(&self, _me: &ARef, _g: &mut Game, ev: &mut Event, _agent_loc: Pos, _agent: &ARef, _dir: Dir) {
        ev.cancel();
    }
    fn on_hit_by_item(&self, me: &ARef, g: &mut Game, ev: &mut Event, item_loc: Pos, item: &IRef, dir: Dir) {
        let sel = g.selected();
        if (item.is_a("Parabullet") || item.is_a("Stoneray")) && sel.is_a("MirrorShield") {
            g.shoot_dir(ev, item_loc, PieceRef::A(me.clone()), item.clone(), dir.reverse());
        }
        ev.cancel();
    }
    fn on_die(&self, _me: &ARef, _g: &mut Game, _ev: &mut Event, _cell: Pos) {}
    fn is_animated(&self) -> bool {
        true
    }
    fn on_frame(&self, me: &ARef, g: &mut Game, cell: Pos, _frame: i32) {
        let d = self.damage_cd.get();
        if d > 0 {
            self.damage_cd.set(d - 1);
            if d - 1 == 0 {
                g.rerender(cell, crate::game::Layer::Agent, &me.symbol());
            }
        }
        let h = self.heal_cd.get();
        if h > 0 {
            self.heal_cd.set(h - 1);
            if h - 1 == 0 {
                g.rerender(cell, crate::game::Layer::Agent, &me.symbol());
            }
        }
        g.process_next_action();
    }
}

/// core/PlayerBag: the inventory, always holding Empty-Handed first, with a
/// selection, and ammunition folded into the weapon that fires it.
pub struct PlayerBag {
    pub bag: Bag<dyn Item>,
    pub selected: IRef,
}

impl PlayerBag {
    pub fn new() -> PlayerBag {
        let empty = registry::item("EmptyHanded");
        let mut bag = Bag::new();
        bag.add(empty.clone());
        PlayerBag { bag, selected: empty }
    }
    pub fn is_empty_handed(&self) -> bool {
        self.selected.is_a("EmptyHanded")
    }
    pub fn selected_index(&self) -> usize {
        self.bag.find(&self.selected).unwrap_or(0)
    }
    pub fn is_selected(&self, p: &IRef) -> bool {
        Rc::ptr_eq(p, &self.selected)
    }
    /// getByName: by name or by type
    pub fn by_name(&self, name: &str) -> Option<IRef> {
        self.bag
            .entries
            .iter()
            .find(|e| e.piece.name() == name || e.piece.type_name() == name)
            .map(|e| e.piece.clone())
    }
    /// PlayerBag.add
    pub fn add(&mut self, item: IRef) {
        self.bag.add(item.clone());
        self.combine_ammo(&item);
    }
    fn combine_ammo(&mut self, item: &IRef) {
        let (weapon, ammo) = if let Some(a) = item.ammo_type() {
            (item.clone(), a)
        } else if let Some(w) = item.provides_ammo_for() {
            (w, item.clone())
        } else {
            return;
        };
        if let (Some(wi), Some(ai)) = (self.bag.find(&weapon), self.bag.find(&ammo)) {
            let n = self.bag.entries[ai].count;
            self.bag.entries[wi].ammo += n;
            for _ in 0..n {
                self.bag.remove(&ammo);
            }
        }
    }
    /// splitAmmoIfNecessary: the last weapon leaves its ammunition behind.
    pub fn split_ammo(&mut self, item: &IRef) {
        if let Some(ammo) = item.ammo_type() {
            if let Some(i) = self.bag.find(item) {
                let e = &self.bag.entries[i];
                if e.count == 1 && e.ammo > 0 {
                    let n = e.ammo;
                    for _ in 0..n {
                        self.bag.add_at(i, ammo.clone());
                    }
                }
            }
        }
    }
    pub fn move_selected(&mut self, delta: i32) {
        if self.is_empty_handed() {
            return;
        }
        let i = self.selected_index();
        let e = self.bag.entries.remove(i);
        let len = self.bag.entries.len() as i32;
        let mut ni = i as i32 + delta;
        if delta < 0 && ni < 1 {
            ni = len;
        }
        if delta > 0 && ni > len {
            ni = 1;
        }
        self.bag.entries.insert(ni as usize, e);
    }
    pub fn ammo_of(&self, item: &IRef) -> i32 {
        self.bag.find(item).map(|i| self.bag.entries[i].ammo).unwrap_or(0)
    }
}

impl Default for PlayerBag {
    fn default() -> Self {
        Self::new()
    }
}
