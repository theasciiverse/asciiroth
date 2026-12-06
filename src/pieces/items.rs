//! items/*.java: everything the player can carry, throw, fire, eat or wear.

use std::cell::Cell;
use std::rc::Rc;

use crate::agentutils;
use crate::color::*;
use crate::combat;
use crate::dir::ADJ;
use crate::flags::*;
use crate::game::{Dialog, Game, Layer};
use crate::piece::*;
use crate::player::DETECT_HIDDEN_RANGE;
use crate::registry;
use crate::symbol::Symbol;

/// A plain item with no behaviour beyond AbstractItem's (and the
/// pieces that differ only in data: Gold Coin, Fishing Pole...).
pub struct Plain {
    pub base: Base,
    pub tname: &'static str,
}

impl Piece for Plain {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.tname
    }
    fn key(&self) -> String {
        self.tname.to_string()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}
impl Item for Plain {}

fn plain(tname: &'static str, name: &str, flags: u32, symbol: Symbol) -> PieceRef {
    PieceRef::I(Rc::new(Plain { base: Base::nc(name, flags, symbol), tname }))
}

/// A tiny generator for the symbols that flicker at random (Fireball,
/// Stoneray); getSymbol has no game at hand, and this is only looks.
fn flicker(c: &Cell<u32>, n: u32) -> usize {
    let mut x = c.get();
    x ^= x << 13;
    x ^= x >> 17;
    x ^= x << 5;
    c.set(x);
    (x % n) as usize
}

// ---------------------------------------------------------------------------

pub struct EmptyHanded {
    pub base: Base,
}
crate::piece!(EmptyHanded, "EmptyHanded");
impl Item for EmptyHanded {}

/// Agentray: the Asciiroth's shot, which becomes a new agent where it lands.
/// Its serializer in the Java makes a Weakray, so the key "Agentray" does too.
pub struct Agentray {
    pub base: Base,
    pub agent: ARef,
}
impl Agentray {
    pub fn new(agent: ARef) -> Agentray {
        let s = agent.symbol();
        Agentray {
            base: Base::nc(
                "Agentray",
                AMMUNITION | NOT_EDITABLE,
                Symbol::full("&deg;", "&deg;", s.get_color(false), None, s.get_color(true), None),
            ),
            agent,
        }
    }
}
crate::piece!(Agentray, "Agentray");
impl Item for Agentray {
    fn on_throw_end(&self, _me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        ev.cancel();
        if g.agent(cell).is_none() {
            g.set_agent(cell, self.agent.clone());
        }
    }
}

/// The weapons that use up ammunition (AmmoBow, AmmoGun, AmmoParalyzer,
/// AmmoSling), with the shot they fire and the ammunition they hold.
pub struct AmmoWeapon {
    pub base: Base,
    pub tname: &'static str,
    pub shot: &'static str,
    pub ammo: &'static str,
    pub use_msg: &'static str,
}
impl Piece for AmmoWeapon {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.tname
    }
    fn is_a(&self, c: &str) -> bool {
        c == self.tname || c == "ConsumesAmmo"
    }
    fn key(&self) -> String {
        self.tname.to_string()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}
impl Item for AmmoWeapon {
    fn on_fire(&self, me: &IRef, g: &mut Game, _ev: &mut Event) -> Option<IRef> {
        g.assess_ammo(me, registry::item(self.shot))
    }
    fn on_use(&self, _me: &IRef, g: &mut Game, ev: &mut Event) {
        g.cancel_msg(ev, self.use_msg);
    }
    fn ammo_type(&self) -> Option<IRef> {
        Some(registry::item(self.ammo))
    }
}

/// The weapons that fire for free (Bow, Gun, Paralyzer, Sling).
pub struct FreeWeapon {
    pub base: Base,
    pub tname: &'static str,
    pub shot: &'static str,
    pub use_msg: &'static str,
}
impl Piece for FreeWeapon {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.tname
    }
    fn key(&self) -> String {
        self.tname.to_string()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}
impl Item for FreeWeapon {
    fn on_fire(&self, _me: &IRef, _g: &mut Game, _ev: &mut Event) -> Option<IRef> {
        Some(registry::item(self.shot))
    }
    fn on_use(&self, _me: &IRef, g: &mut Game, ev: &mut Event) {
        g.cancel_msg(ev, self.use_msg);
    }
}

/// Things that hit for damage: melee weapons and ammunition (Arrow, Bullet,
/// Rock, SlingRock, Sword, Dagger, Hammer, Crowbar). Some provide ammunition
/// for a weapon.
pub struct Hitter {
    pub base: Base,
    pub tname: &'static str,
    pub damage: i32,
    pub ammo_for: Option<&'static str>,
}
impl Piece for Hitter {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.tname
    }
    fn is_a(&self, c: &str) -> bool {
        c == self.tname || (c == "ProvidesAmmo" && self.ammo_for.is_some())
    }
    fn key(&self) -> String {
        self.tname.to_string()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}
impl Item for Hitter {
    fn on_hit(&self, _me: &IRef, g: &mut Game, _ev: &mut Event, agent_loc: Pos, agent: &ARef) {
        g.damage(agent_loc, agent, self.damage);
    }
    fn provides_ammo_for(&self) -> Option<IRef> {
        self.ammo_for.map(registry::item)
    }
}

/// Food and medicine that heal (Apple, Bread, Fish, Healer, Kiwi, Mushroom).
/// Meat (Fish) can be eaten by carnivores standing on it.
pub struct Food {
    pub base: Base,
    pub tname: &'static str,
    pub heal: i32,
}
impl Piece for Food {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.tname
    }
    fn key(&self) -> String {
        self.tname.to_string()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}
impl Item for Food {
    fn on_use(&self, me: &IRef, g: &mut Game, ev: &mut Event) {
        g.heal(ev, me, self.heal);
    }
    fn on_stepped_on(&self, me: &IRef, g: &mut Game, _ev: &mut Event, agent_loc: Pos, agent: &ARef) {
        if self.tname == "Fish" && agent.is(CARNIVORE) && g.rand(100) < 15 {
            g.bag_remove(agent_loc, me);
            g.bag_add(agent_loc, registry::item("Bone"));
        }
    }
}

/// The potions and pills that give a resistance (CopperPill, KelpSmoothie,
/// PeachElixir).
pub struct Tonic {
    pub base: Base,
    pub tname: &'static str,
    pub msg: &'static str,
    pub flag: u32,
}
impl Piece for Tonic {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.tname
    }
    fn key(&self) -> String {
        self.tname.to_string()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}
impl Item for Tonic {
    fn on_use(&self, me: &IRef, g: &mut Game, _ev: &mut Event) {
        let c = g.current();
        g.message(c, self.msg);
        g.player_add(self.flag);
        g.bag_remove_player(me);
    }
}

pub struct BlueRing {
    pub base: Base,
}
crate::piece!(BlueRing, "BlueRing");
impl Item for BlueRing {
    fn on_throw(&self, _me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        if g.terrain(cell).is(AQUATIC) {
            g.cancel_msg(ev, "That would be suicide");
        }
    }
    fn on_select(&self, _me: &IRef, g: &mut Game, _ev: &mut Event, _cell: Pos) {
        g.player_add(WATER_RESISTANT);
    }
    fn on_deselect(&self, _me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        if g.terrain(cell).is(AQUATIC) {
            g.cancel_msg(ev, "You can't swim. You've got to keep the ring on.");
        } else {
            g.player_remove(WATER_RESISTANT);
        }
    }
    fn on_drop(&self, _me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        if g.terrain(cell).is(AQUATIC) {
            g.cancel_msg(ev, "You'd drown. Really.");
        }
    }
    fn on_use(&self, _me: &IRef, g: &mut Game, ev: &mut Event) {
        g.cancel_msg(ev, "To wear the ring, just keep it selected");
    }
}

pub struct RedRing {
    pub base: Base,
}
crate::piece!(RedRing, "RedRing");
impl Item for RedRing {
    fn on_select(&self, _me: &IRef, g: &mut Game, _ev: &mut Event, _cell: Pos) {
        g.player_add(FIRE_RESISTANT);
    }
    fn on_deselect(&self, _me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        if g.terrain(cell).is(LAVITIC) {
            g.cancel_msg(ev, "Are you kidding? You'd fry!");
        } else {
            g.player_remove(FIRE_RESISTANT);
        }
    }
    fn on_throw(&self, _me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        if g.terrain(cell).is(LAVITIC) {
            g.cancel_msg(ev, "That would be suicide");
        }
    }
    fn on_drop(&self, _me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        if g.terrain(cell).is(LAVITIC) {
            g.cancel_msg(ev, "That would be suicide");
        }
    }
    fn on_use(&self, _me: &IRef, g: &mut Game, ev: &mut Event) {
        g.cancel_msg(ev, "To wear the ring, just keep it selected");
    }
}

pub struct Bomb {
    pub base: Base,
}
crate::piece!(Bomb, "Bomb");
impl Item for Bomb {
    fn is_animated(&self) -> bool {
        true
    }
    fn on_frame(&self, _me: &IRef, g: &mut Game, cell: Pos, frame: i32) {
        let from = if g.is_outside() { BLACK } else { WHITE };
        let nfg = oscillate(Some(from), Some(RED), 5, frame);
        let s = Symbol::bg(self.base.symbol.adjusted(), nfg, None);
        g.rerender(cell, Layer::Item, &s);
    }
    fn on_stepped_on(&self, me: &IRef, g: &mut Game, _ev: &mut Event, agent_loc: Pos, agent: &ARef) {
        if agent.is(PLAYER) {
            return;
        } else if agent.is_a("Slider") || agent.is_a("Pusher") {
            g.remove_agent(agent_loc, agent);
        }
        g.bag_remove(agent_loc, me);
        g.explosion(agent_loc);
    }
}

pub struct Bone {
    pub base: Base,
}
crate::piece!(Bone, "Bone");
impl Item for Bone {
    fn on_stepped_on(&self, me: &IRef, g: &mut Game, _ev: &mut Event, agent_loc: Pos, agent: &ARef) {
        if agent.is(CARNIVORE) && g.rand(100) < 5 {
            g.bag_remove(agent_loc, me);
        }
    }
}

fn chalice_symbols() -> [Symbol; 5] {
    [
        Symbol::new("Y", GOLD),
        Symbol::new("Y", RED),
        Symbol::io("Y", YELLOW, None, BLACK, None),
        Symbol::new("Y", GREEN),
        Symbol::new("Y", WHITE),
    ]
}

pub struct Chalice {
    pub base: Base,
}
crate::piece!(Chalice, "Chalice");
impl Item for Chalice {
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, _me: &IRef, g: &mut Game, cell: Pos, frame: i32) {
        g.rerender(cell, Layer::Item, &chalice_symbols()[(frame % 5) as usize]);
    }
}

pub struct Chalk {
    pub base: Base,
}
crate::piece!(Chalk, "Chalk");
impl Item for Chalk {
    fn on_use(&self, _me: &IRef, g: &mut Game, _ev: &mut Event) {
        let cur = g.current();
        let t = g.apparent_terrain(cur);
        if t.is_a("Floor") {
            g.set_terrain(cur, registry::terrain("ChalkedFloor"));
            g.message(cur, "You mark the floor");
        } else if t.is_a("ChalkedFloor") {
            g.set_terrain(cur, registry::terrain("Floor"));
            g.message(cur, "You wipe the chalk off the floor");
        }
    }
}

/// Crystal and EuclideanShard: coloured gems.
pub struct Gem {
    pub base: Base,
    pub tname: &'static str,
}
impl Piece for Gem {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.tname
    }
    fn key(&self) -> String {
        format!("{}|{}", self.tname, self.base.color.name())
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}
impl Item for Gem {}

/// Grenade, and Fireball which is one.
pub struct Grenade {
    pub base: Base,
    pub fireball: bool,
    pub seed: Cell<u32>,
}
fn fireball_symbols() -> [Symbol; 4] {
    [Symbol::new("*", RED), Symbol::new("*", ORANGE), Symbol::new("*", RED), Symbol::new("*", YELLOW)]
}
impl Piece for Grenade {
    fn base(&self) -> &Base {
        &self.base
    }
    fn symbol(&self) -> Symbol {
        if self.fireball {
            fireball_symbols()[flicker(&self.seed, 4)].clone()
        } else {
            self.base.symbol.clone()
        }
    }
    fn type_name(&self) -> &'static str {
        if self.fireball { "Fireball" } else { "Grenade" }
    }
    fn is_a(&self, c: &str) -> bool {
        c == "Grenade" || c == self.type_name()
    }
    fn key(&self) -> String {
        self.type_name().to_string()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}
impl Item for Grenade {
    fn on_use(&self, _me: &IRef, g: &mut Game, _ev: &mut Event) {
        let c = g.current();
        g.message(c, "Just throw a grenade to use it, but stand back");
    }
    fn on_throw_end(&self, _me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        ev.cancel();
        g.explosion(cell);
    }
}

pub struct GlassEye {
    pub base: Base,
}
crate::piece!(GlassEye, "GlassEye");
impl Item for GlassEye {
    fn on_select(&self, _me: &IRef, g: &mut Game, _ev: &mut Event, _cell: Pos) {
        g.player_add(DETECT_HIDDEN);
        agentutils::update_adjacent(g, DETECT_HIDDEN_RANGE);
    }
    fn on_deselect(&self, _me: &IRef, g: &mut Game, _ev: &mut Event, _cell: Pos) {
        g.player_remove(DETECT_HIDDEN);
        agentutils::update_adjacent(g, DETECT_HIDDEN_RANGE);
    }
    fn on_drop(&self, _me: &IRef, g: &mut Game, _ev: &mut Event, _cell: Pos) {
        agentutils::update_adjacent(g, DETECT_HIDDEN_RANGE);
    }
    fn on_throw(&self, _me: &IRef, g: &mut Game, _ev: &mut Event, _cell: Pos) {
        agentutils::update_adjacent(g, DETECT_HIDDEN_RANGE);
    }
    fn on_use(&self, _me: &IRef, g: &mut Game, ev: &mut Event) {
        g.cancel_msg(ev, "Just holding it brings power (look at your flags)");
    }
}

pub struct GoldenHarp {
    pub base: Base,
}
crate::piece!(GoldenHarp, "GoldenHarp");
impl Item for GoldenHarp {
    fn on_use(&self, _me: &IRef, g: &mut Game, _ev: &mut Event) {
        let c = g.current();
        g.message(c, "Twang!");
    }
}

pub struct Head {
    pub base: Base,
    pub who: String,
}
crate::piece!(Head, "Head", |s| format!("Head|{}", s.who));
impl Item for Head {
    fn on_throw(&self, _me: &IRef, g: &mut Game, ev: &mut Event, _cell: Pos) {
        g.cancel_msg(ev, "Please, show some respect!");
    }
    fn on_use(&self, _me: &IRef, g: &mut Game, ev: &mut Event) {
        g.cancel_msg(ev, "That makes no family-friendly sense whatsoever.");
    }
    fn on_stepped_on(&self, me: &IRef, g: &mut Game, _ev: &mut Event, agent_loc: Pos, agent: &ARef) {
        if agent.is(CARNIVORE) && g.rand(100) < 15 {
            g.bag_remove(agent_loc, me);
            g.bag_add(agent_loc, registry::item("Bone"));
        }
    }
}

pub struct HelmOfTheAsciiroth {
    pub base: Base,
}
crate::piece!(HelmOfTheAsciiroth, "HelmOfTheAsciiroth");
impl Item for HelmOfTheAsciiroth {
    fn on_use(&self, _me: &IRef, g: &mut Game, _ev: &mut Event) {
        let ray = registry::item("Stoneray");
        for d in ADJ {
            let mut e = Event::new();
            let c = g.current();
            let p = PieceRef::A(g.player_ref.clone());
            g.shoot_dir(&mut e, c, p, ray.clone(), d);
        }
        let c = g.current();
        let me = g.player_ref.clone();
        g.damage(c, &me, 10);
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, _me: &IRef, g: &mut Game, cell: Pos, frame: i32) {
        let outside = g.is_outside();
        let bg = g.terrain(cell).symbol().get_background(outside);
        let nbg = oscillate(bg, Some(GREEN), 10, frame);
        let sym = &self.base.symbol;
        let s = Symbol::full(sym.adjusted(), sym.adjusted(), sym.get_color(false), Some(nbg), sym.get_color(true), Some(nbg));
        g.rerender(cell, Layer::Item, &s);
    }
    fn definite_noun(&self, phrase: &str) -> String {
        phrase.replace("{0}", &format!("the {}", self.base.name))
    }
    fn indefinite_noun(&self, phrase: &str) -> String {
        phrase.replace("{0}", &format!("the {}", self.base.name))
    }
}

pub struct Key {
    pub base: Base,
}
crate::piece!(Key, "Key", |s| format!("Key|{}", s.base.color.name()));
impl Item for Key {
    fn on_use(&self, _me: &IRef, g: &mut Game, ev: &mut Event) {
        g.cancel_msg(ev, "Try walking toward a door while holding the key.");
    }
}

pub struct Parabullet {
    pub base: Base,
}
crate::piece!(Parabullet, "Parabullet", |s| "Parabullet".to_string(), {
    fn is_a(&self, c: &str) -> bool {
        c == "Parabullet" || c == "ProvidesAmmo"
    }
});
impl Item for Parabullet {
    fn on_hit(&self, _me: &IRef, g: &mut Game, _ev: &mut Event, agent_loc: Pos, agent: &ARef) {
        if agent.is_a("AgentProxy") {
            return;
        }
        if agent.is(PLAYER) {
            if g.test_resistance(PARALYSIS_RESISTANT) {
                return;
            }
            g.player_add(PARALYZED);
        }
        let p: ARef = Rc::new(crate::pieces::agents::Paralyzed::new(agent.clone()));
        g.set_agent(agent_loc, p);
    }
    fn provides_ammo_for(&self) -> Option<IRef> {
        Some(registry::item("AmmoParalyzer"))
    }
}

pub struct PoisonDart {
    pub base: Base,
}
crate::piece!(PoisonDart, "PoisonDart");
impl Item for PoisonDart {
    fn on_hit(&self, _me: &IRef, g: &mut Game, _ev: &mut Event, agent_loc: Pos, agent: &ARef) {
        g.damage(agent_loc, agent, combat::DART_DAMAGE);
        if agent.is(PLAYER) && !g.test_resistance(POISON_RESISTANT) {
            g.player_add(POISONED);
        }
    }
}

pub struct ProteinBar {
    pub base: Base,
}
crate::piece!(ProteinBar, "ProteinBar");
impl Item for ProteinBar {
    fn on_use(&self, me: &IRef, g: &mut Game, ev: &mut Event) {
        g.cure_weakness(ev, me);
    }
}

pub struct PurpleMushroom {
    pub base: Base,
}
crate::piece!(PurpleMushroom, "PurpleMushroom");
impl Item for PurpleMushroom {
    fn on_use(&self, me: &IRef, g: &mut Game, ev: &mut Event) {
        g.cure_poison(ev, me);
    }
}

pub struct Scroll {
    pub base: Base,
    pub url: Option<String>,
}
crate::piece!(Scroll, "Scroll", |s| match &s.url {
    Some(u) => format!("Scroll|{}|{}", s.base.name, u),
    None => format!("Scroll|{}", s.base.name),
}, {
    fn name(&self) -> String {
        format!("Scroll: \u{201c}{}\u{201d}", self.base.name)
    }
});
impl Item for Scroll {
    fn definite_noun(&self, phrase: &str) -> String {
        // AbstractItem uses the bare name here, not getName()
        let name = &self.base.name;
        if name.starts_with("The ") {
            return phrase.replace("{0}", name);
        }
        sentence(&phrase.replace("{0}", &format!("the {name}")))
    }
    fn indefinite_noun(&self, phrase: &str) -> String {
        phrase.replace("{0}", &format!("a scroll: \u{201c}{}\u{201d}", self.base.name))
    }
    fn on_use(&self, _me: &IRef, g: &mut Game, _ev: &mut Event) {
        match &self.url {
            Some(url) => {
                let text = crate::scenario::read(&g.player.scenario_url, url)
                    .map(|h| crate::html::to_text(&h))
                    .unwrap_or_default();
                g.push_dialog(Dialog::Page { title: self.base.name.clone(), text, game_over: false });
            }
            None => {
                let c = g.current();
                g.message(c, "It says nothing unexpected (or interesting).");
            }
        }
    }
}

fn stoneray_symbols() -> [Symbol; 2] {
    [Symbol::io("&times;", LIGHTBLUE, None, BLUE, None), Symbol::io("+", LIGHTBLUE, None, BLUE, None)]
}

pub struct Stoneray {
    pub base: Base,
    pub seed: Cell<u32>,
}
crate::piece!(Stoneray, "Stoneray", |s| "Stoneray".to_string(), {
    fn symbol(&self) -> Symbol {
        stoneray_symbols()[flicker(&self.seed, 2)].clone()
    }
});
impl Item for Stoneray {
    fn on_hit(&self, _me: &IRef, g: &mut Game, _ev: &mut Event, agent_loc: Pos, agent: &ARef) {
        agentutils::turn_to_stone(g, agent_loc, agent, NONE);
    }
}

pub struct TerminusEst {
    pub base: Base,
}
crate::piece!(TerminusEst, "TerminusEst");
impl Item for TerminusEst {
    fn on_hit(&self, _me: &IRef, g: &mut Game, _ev: &mut Event, cell: Pos, agent: &ARef) {
        g.damage(cell, agent, combat::TERMINUS_EST_DAMAGE);
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, _me: &IRef, g: &mut Game, cell: Pos, frame: i32) {
        let color = if !g.is_outside() {
            oscillate(Some(RED), Some(ORANGE), 8, frame)
        } else {
            oscillate(Some(DARKRED), Some(DARKORANGE), 8, frame)
        };
        let s = Symbol::new(self.base.symbol.adjusted(), color);
        g.rerender(cell, Layer::Item, &s);
    }
    fn definite_noun(&self, phrase: &str) -> String {
        phrase.replace("{0}", &self.base.name)
    }
    fn indefinite_noun(&self, phrase: &str) -> String {
        phrase.replace("{0}", &self.base.name)
    }
}

pub struct Weakray {
    pub base: Base,
}
crate::piece!(Weakray, "Weakray");
impl Item for Weakray {
    fn on_throw_end(&self, _me: &IRef, g: &mut Game, ev: &mut Event, cell: Pos) {
        ev.cancel();
        g.create_cloud(cell, "EnergyCloud");
    }
}

// ---------------------------------------------------------------------------

fn weakray() -> PieceRef {
    PieceRef::I(Rc::new(Weakray {
        base: Base::nc("Weakray", AMMUNITION | NOT_EDITABLE, Symbol::adv_io("&#4347;", "&there4;", WHITE, None, BLACK, None)),
    }))
}

fn arg_col(args: &[String], i: usize) -> Col {
    col(args.get(i).map(|s| s.as_str()).unwrap_or("None"))
}

pub fn register() {
    use registry::register as reg;
    reg("EmptyHanded", |_| PieceRef::I(Rc::new(EmptyHanded { base: Base::nc("Empty-Handed", 0, Symbol::new("&emsp;", WHITE)) })));
    reg("Agentray", |_| weakray());
    reg("Weakray", |_| weakray());
    reg("AmmoBow", |_| {
        PieceRef::I(Rc::new(AmmoWeapon {
            base: Base::nc("Bow", RANGED_WEAPON | REQUIRES_AMMO, Symbol::new("&#41;", SADDLEBROWN)),
            tname: "AmmoBow",
            shot: "Arrow",
            ammo: "Arrow",
            use_msg: "Use shift-direction to aim at something (requires arrow ammo)",
        }))
    });
    reg("AmmoGun", |_| {
        PieceRef::I(Rc::new(AmmoWeapon {
            base: Base::nc("Gun", RANGED_WEAPON | REQUIRES_AMMO, Symbol::io("&not;", WHITE, None, BLACK, None)),
            tname: "AmmoGun",
            shot: "Bullet",
            ammo: "Bullet",
            use_msg: "Use shift-direction to fire at something (requires bullet ammo)",
        }))
    });
    reg("AmmoParalyzer", |_| {
        PieceRef::I(Rc::new(AmmoWeapon {
            base: Base::nc("Paralyzer", RANGED_WEAPON | REQUIRES_AMMO, Symbol::new("&not;", DARKVIOLET)),
            tname: "AmmoParalyzer",
            shot: "Parabullet",
            ammo: "Parabullet",
            use_msg: "Use shift-direction to fire at something",
        }))
    });
    reg("AmmoSling", |_| {
        PieceRef::I(Rc::new(AmmoWeapon {
            base: Base::nc("Sling", RANGED_WEAPON | REQUIRES_AMMO, Symbol::new("&thetasym;", SADDLEBROWN)),
            tname: "AmmoSling",
            shot: "SlingRock",
            ammo: "Rock",
            use_msg: "Use shift-direction to aim at something (requires rock ammo)",
        }))
    });
    reg("Bow", |_| {
        PieceRef::I(Rc::new(FreeWeapon {
            base: Base::nc("Bow", RANGED_WEAPON, Symbol::new("&#41;", SADDLEBROWN)),
            tname: "Bow",
            shot: "Arrow",
            use_msg: "Use shift-direction to aim at something",
        }))
    });
    reg("Gun", |_| {
        PieceRef::I(Rc::new(FreeWeapon {
            base: Base::nc("Gun", RANGED_WEAPON, Symbol::io("&not;", WHITE, None, BLACK, None)),
            tname: "Gun",
            shot: "Bullet",
            use_msg: "Use shift-direction to fire at something",
        }))
    });
    reg("Paralyzer", |_| {
        PieceRef::I(Rc::new(FreeWeapon {
            base: Base::nc("Paralyzer", RANGED_WEAPON, Symbol::new("&not;", DARKVIOLET)),
            tname: "Paralyzer",
            shot: "Parabullet",
            use_msg: "Use shift-direction to fire at something (requires paralyzer bullet ammo)",
        }))
    });
    reg("Sling", |_| {
        PieceRef::I(Rc::new(FreeWeapon {
            base: Base::nc("Sling", RANGED_WEAPON, Symbol::adv("&#999;", "&thetasym;", SADDLEBROWN)),
            tname: "Sling",
            shot: "SlingRock",
            use_msg: "Use shift-direction to aim at something",
        }))
    });
    reg("Arrow", |_| {
        PieceRef::I(Rc::new(Hitter {
            base: Base::nc("Arrow", AMMUNITION, Symbol::new("&#39;", SADDLEBROWN)),
            tname: "Arrow",
            damage: combat::ARROW_DAMAGE,
            ammo_for: Some("AmmoBow"),
        }))
    });
    reg("Bullet", |_| {
        PieceRef::I(Rc::new(Hitter {
            base: Base::nc("Bullet", AMMUNITION, Symbol::io("&bull;", LIGHTSTEELBLUE, None, DARKSLATEBLUE, None)),
            tname: "Bullet",
            damage: combat::BULLET_DAMAGE,
            ammo_for: Some("AmmoGun"),
        }))
    });
    reg("Rock", |_| {
        PieceRef::I(Rc::new(Hitter {
            base: Base::nc("Rock", 0, Symbol::io("&bull;", WHITE, None, NEARBLACK, None)),
            tname: "Rock",
            damage: combat::ROCK_DAMAGE,
            ammo_for: Some("AmmoSling"),
        }))
    });
    reg("SlingRock", |_| {
        PieceRef::I(Rc::new(Hitter {
            base: Base::nc("Rock", AMMUNITION | NOT_EDITABLE, Symbol::io("&bull;", SILVER, None, NEARBLACK, None)),
            tname: "SlingRock",
            damage: combat::SLING_ROCK_DAMAGE,
            ammo_for: None,
        }))
    });
    reg("Sword", |_| {
        PieceRef::I(Rc::new(Hitter {
            base: Base::nc("Sword", MELEE_WEAPON, Symbol::adv_io("&dagger;", "&#1006;", WHITE, None, BLACK, None)),
            tname: "Sword",
            damage: combat::SWORD_DAMAGE,
            ammo_for: None,
        }))
    });
    reg("Dagger", |_| {
        PieceRef::I(Rc::new(Hitter {
            base: Base::nc("Dagger", MELEE_WEAPON, Symbol::adv_io("+", "&#1007;", SILVER, None, NEARBLACK, None)),
            tname: "Dagger",
            damage: combat::DAGGER_DAMAGE,
            ammo_for: None,
        }))
    });
    reg("Hammer", |_| {
        PieceRef::I(Rc::new(Hitter {
            base: Base::nc("Hammer", MELEE_WEAPON, Symbol::io("&tau;", SILVER, None, NEARBLACK, None)),
            tname: "Hammer",
            damage: combat::HAMMER_DAMAGE,
            ammo_for: None,
        }))
    });
    reg("Crowbar", |_| {
        PieceRef::I(Rc::new(Hitter {
            base: Base::nc("Crowbar", MELEE_WEAPON, Symbol::adv_io("]", "&int;", WHITE, None, BLACK, None)),
            tname: "Crowbar",
            damage: combat::CROWBAR_DAMAGE,
            ammo_for: None,
        }))
    });
    reg("Apple", |_| PieceRef::I(Rc::new(Food { base: Base::nc("Apple", 0, Symbol::new("&otilde;", RED)), tname: "Apple", heal: 5 })));
    reg("Bread", |_| PieceRef::I(Rc::new(Food { base: Base::nc("Bread", 0, Symbol::new("&infin;", TAN)), tname: "Bread", heal: 10 })));
    reg("Kiwi", |_| PieceRef::I(Rc::new(Food { base: Base::nc("Kiwi", 0, Symbol::new("o", LIMEGREEN)), tname: "Kiwi", heal: 5 })));
    reg("Healer", |_| PieceRef::I(Rc::new(Food { base: Base::nc("Healer", 0, Symbol::new("&#9829;", RED)), tname: "Healer", heal: 50 })));
    reg("Mushroom", |_| {
        PieceRef::I(Rc::new(Food { base: Base::nc("Mushroom", 0, Symbol::io("&#9824;", WHEAT, None, PERU, None)), tname: "Mushroom", heal: 2 }))
    });
    reg("Fish", |_| {
        PieceRef::I(Rc::new(Food { base: Base::nc("Fish", MEAT, Symbol::adv("&alpha;", "&prop;", DARKKHAKI)), tname: "Fish", heal: 25 }))
    });
    reg("CopperPill", |_| {
        PieceRef::I(Rc::new(Tonic {
            base: Base::nc("Copper Pill", 0, Symbol::new("&theta;", PERU)),
            tname: "CopperPill",
            msg: "Is it healthy to swallow this much copper? (You can't be paralyzed, but the effect can wear off when used.)",
            flag: PARALYSIS_RESISTANT,
        }))
    });
    reg("KelpSmoothie", |_| {
        PieceRef::I(Rc::new(Tonic {
            base: Base::nc("Kelp Smoothie", 0, Symbol::new("&iexcl;", CHARTREUSE)),
            tname: "KelpSmoothie",
            msg: "Truly foul. (You can't be poisoned, but the effect can wear off when used.)",
            flag: POISON_RESISTANT,
        }))
    });
    reg("PeachElixir", |_| {
        PieceRef::I(Rc::new(Tonic {
            base: Base::nc("Peach Elixir", 0, Symbol::io("&iexcl;", PEACHPUFF, None, LIGHTSALMON, None)),
            tname: "PeachElixir",
            msg: "Delicious! (You can't be turned to stone, but the effect can wear off when used.)",
            flag: STONING_RESISTANT,
        }))
    });
    reg("BlueRing", |_| PieceRef::I(Rc::new(BlueRing { base: Base::nc("Blue Ring", 0, Symbol::new("o", BLUE)) })));
    reg("RedRing", |_| PieceRef::I(Rc::new(RedRing { base: Base::nc("Red Ring", 0, Symbol::new("o", RED)) })));
    reg("Bomb", |_| PieceRef::I(Rc::new(Bomb { base: Base::nc("Bomb", 0, Symbol::io("&delta;", WHITE, None, BLACK, None)) })));
    reg("Bone", |_| PieceRef::I(Rc::new(Bone { base: Base::nc("Bone", MEAT, Symbol::io("&iota;", WHITE, None, BLACK, None)) })));
    reg("Chalice", |_| PieceRef::I(Rc::new(Chalice { base: Base::nc("The Chalice", 0, chalice_symbols()[0].clone()) })));
    reg("Chalk", |_| PieceRef::I(Rc::new(Chalk { base: Base::nc("Chalk", 0, Symbol::io("-", WHITE, None, BLACK, None)) })));
    reg("Crystal", |a| {
        let c = arg_col(a, 1);
        PieceRef::I(Rc::new(Gem { base: Base::new(&format!("{} Crystal", c.name()), 0, c, Symbol::new("&diams;", c)), tname: "Crystal" }))
    });
    reg("EuclideanShard", |a| {
        let c = arg_col(a, 1);
        PieceRef::I(Rc::new(Gem {
            base: Base::new(&format!("{} Euclidean Shard", c.name()), 0, c, Symbol::new("&diams;", c)),
            tname: "EuclideanShard",
        }))
    });
    reg("Grenade", |_| {
        PieceRef::I(Rc::new(Grenade { base: Base::nc("Grenade", 0, Symbol::new("&sigma;", OLIVE)), fireball: false, seed: Cell::new(1) }))
    });
    reg("Fireball", |_| {
        PieceRef::I(Rc::new(Grenade {
            base: Base::nc("Fireball", AMMUNITION | NOT_EDITABLE, fireball_symbols()[0].clone()),
            fireball: true,
            seed: Cell::new(2463534242),
        }))
    });
    reg("FishingPole", |_| plain("FishingPole", "Fishing Pole", 0, Symbol::new("&#383;", SADDLEBROWN)));
    reg("GoldCoin", |_| plain("GoldCoin", "Gold Coin", 0, Symbol::io("&bull;", GOLD, None, GOLDENROD, None)));
    reg("MirrorShield", |_| plain("MirrorShield", "The Mirror Shield", 0, Symbol::io("&oslash;", WHITE, None, BLACK, None)));
    reg("SilverAnkh", |_| plain("SilverAnkh", "Silver Ankh", 0, Symbol::io("&#9765;", SILVER, None, BUILDING_WALL, None)));
    reg("GlassEye", |_| {
        PieceRef::I(Rc::new(GlassEye {
            base: Base::nc("The Glass Eye", 0, Symbol::io("&Theta;", MEDIUMSPRINGGREEN, None, MEDIUMAQUAMARINE, None)),
        }))
    });
    reg("GoldenHarp", |_| {
        PieceRef::I(Rc::new(GoldenHarp { base: Base::nc("Golden Harp", 0, Symbol::io("&#1513;", GOLD, None, DARKGOLDENROD, None)) }))
    });
    reg("Head", |a| {
        let who = a.get(1).cloned().unwrap_or_default();
        PieceRef::I(Rc::new(Head { base: Base::nc(&format!("{who} Head"), MEAT, Symbol::io("&#9787;", WHITE, None, BLACK, None)), who }))
    });
    reg("HelmOfTheAsciiroth", |_| {
        PieceRef::I(Rc::new(HelmOfTheAsciiroth {
            base: Base::nc("Helm of the Asciiroth", 0, Symbol::io("&Omega;", WHITE, None, BLACK, None)),
        }))
    });
    reg("Key", |a| {
        let c = arg_col(a, 1);
        PieceRef::I(Rc::new(Key { base: Base::new(&format!("{} Key", c.name()), 0, c, Symbol::new("&#126;", c)) }))
    });
    reg("Parabullet", |_| PieceRef::I(Rc::new(Parabullet { base: Base::nc("Paralysis Bullet", AMMUNITION, Symbol::new("*", DARKVIOLET)) })));
    reg("PoisonDart", |_| {
        PieceRef::I(Rc::new(PoisonDart { base: Base::nc("Poison Dart", AMMUNITION | NOT_EDITABLE, Symbol::new("&#39;", SADDLEBROWN)) }))
    });
    reg("ProteinBar", |_| PieceRef::I(Rc::new(ProteinBar { base: Base::nc("Protein Bar", 0, Symbol::io("=", BURLYWOOD, None, PERU, None)) })));
    reg("PurpleMushroom", |_| PieceRef::I(Rc::new(PurpleMushroom { base: Base::nc("Purple Mushroom", 0, Symbol::new("&#9824;", PURPLE)) })));
    reg("Scroll", |a| {
        let name = a.get(1).cloned().unwrap_or_default();
        let url = if a.len() == 3 { Some(a[2].clone()) } else { None };
        if let Some(u) = &url {
            assert!(u.ends_with(".html"), "Scroll name or url is null");
        }
        PieceRef::I(Rc::new(Scroll { base: Base::nc(&name, 0, Symbol::io("&sect;", WHITE, None, BLACK, None)), url }))
    });
    reg("Stoneray", |_| {
        PieceRef::I(Rc::new(Stoneray {
            base: Base::nc("Stoning Bullet", AMMUNITION | NOT_EDITABLE, stoneray_symbols()[0].clone()),
            seed: Cell::new(88172645),
        }))
    });
    reg("TerminusEst", |_| {
        PieceRef::I(Rc::new(TerminusEst { base: Base::nc("Terminus Est", MELEE_WEAPON, Symbol::io("&dagger;", RED, None, DARKRED, None)) }))
    });
}

/// An Agentray for an agent (the Asciiroth's shot).
pub fn agentray(agent: ARef) -> IRef {
    Rc::new(Agentray::new(agent))
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::piece::Event;

    fn game() -> Game {
        let mut g = Game::new(42);
        g.log_events = false;
        let me = g.player_ref.clone();
        g.set_agent(Pos::new(5, 5), me);
        g
    }

    #[test]
    fn arrows_load_into_the_bow() {
        let mut g = game();
        let bow = registry::item("AmmoBow");
        let arrow = registry::item("Arrow");
        g.bag_add_player(arrow.clone());
        g.bag_add_player(arrow.clone());
        g.bag_add_player(bow.clone());
        assert_eq!(g.player.bag.ammo_of(&bow), 2);
        assert!(!g.player.bag.bag.contains(&arrow));
        g.bag_add_player(arrow.clone());
        assert_eq!(g.player.bag.ammo_of(&bow), 3);
        // firing uses a shot
        let mut ev = Event::new();
        assert!(bow.on_fire(&bow, &mut g, &mut ev).is_some());
        assert_eq!(g.player.bag.ammo_of(&bow), 2);
        // the last bow leaves its arrows behind
        g.bag_remove_player(&bow);
        assert_eq!(g.player.bag.bag.count(&arrow), 2);
    }

    #[test]
    fn healer_heals_and_is_used_up() {
        let mut g = game();
        let healer = registry::item("Healer");
        g.bag_add_player(healer.clone());
        let mut ev = Event::new();
        healer.on_use(&healer, &mut g, &mut ev);
        assert!(ev.is_cancelled(), "full health, so it is kept");
        assert!(g.player.bag.bag.contains(&healer));
        g.player_change_health(100);
        let mut ev = Event::new();
        healer.on_use(&healer, &mut g, &mut ev);
        assert_eq!(g.health(), 205);
        assert!(!g.player.bag.bag.contains(&healer));
    }

    #[test]
    fn names_and_keys() {
        let key = registry::item("Key|Steel Blue");
        assert_eq!(key.name(), "Steel Blue Key");
        assert_eq!(key.key(), "Key|Steel Blue");
        assert_eq!(key.definite_noun("You pick up {0}"), "You pick up the steel blue key");
        let s = registry::item("Scroll|Old Map");
        assert_eq!(s.name(), "Scroll: \u{201c}Old Map\u{201d}");
        assert_eq!(s.key(), "Scroll|Old Map");
        assert!(registry::item("Fireball").is_a("Grenade"));
        assert_eq!(registry::item("Head|Sleestak").name(), "Sleestak Head");
        for t in ["Arrow", "Bullet", "Rock", "Parabullet"] {
            assert!(registry::item(t).provides_ammo_for().is_some(), "{t}");
        }
    }
}
