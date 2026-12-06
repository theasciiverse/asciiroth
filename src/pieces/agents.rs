//! agents/*.java: the creatures and moving room features, and the two agent
//! proxies (Paralyzed, Statue). Each Java class is a `Kind` of `Creature`;
//! the class name is still the piece's type name and the first field of its
//! key.

use std::rc::Rc;

use crate::agentutils::{self, Targeting};
use crate::color::*;
use crate::combat::*;
use crate::dir::Dir;
use crate::flags::*;
use crate::game::{Game, Layer};
use crate::piece::*;
use crate::registry::{self, esc, unesc_agent, unesc_item};
use crate::state::State;
use crate::symbol::Symbol;
use crate::terrainutils;

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum Kind {
    Asciiroth,
    Boulder,
    Campfire,
    Cephalid,
    Corvid,
    Farthapod,
    GreatOldOne,
    Hooloovoo,
    KillerBee,
    LavaWorm,
    LightningLizard,
    Optilisk,
    Pillar,
    Pusher,
    Rhindle,
    RollingBoulder,
    Sleestak,
    Slider,
    Tetrite,
    Thermadon,
    Triffid,
    Tumbleweed,
}

impl Kind {
    fn type_name(self) -> &'static str {
        use Kind::*;
        match self {
            Asciiroth => "Asciiroth",
            Boulder => "Boulder",
            Campfire => "Campfire",
            Cephalid => "Cephalid",
            Corvid => "Corvid",
            Farthapod => "Farthapod",
            GreatOldOne => "GreatOldOne",
            Hooloovoo => "Hooloovoo",
            KillerBee => "KillerBee",
            LavaWorm => "LavaWorm",
            LightningLizard => "LightningLizard",
            Optilisk => "Optilisk",
            Pillar => "Pillar",
            Pusher => "Pusher",
            Rhindle => "Rhindle",
            RollingBoulder => "RollingBoulder",
            Sleestak => "Sleestak",
            Slider => "Slider",
            Tetrite => "Tetrite",
            Thermadon => "Thermadon",
            Triffid => "Triffid",
            Tumbleweed => "Tumbleweed",
        }
    }
    /// Classes that implement Animated.
    fn animated(self) -> bool {
        !matches!(self, Kind::Boulder | Kind::Pillar | Kind::Slider)
    }
    /// AbstractAnimatedAgent seeds randomly, as do Campfire and RollingBoulder;
    /// Pusher does not.
    fn random_seed(self) -> bool {
        self != Kind::Pusher
    }
}

// Targetings (static finals in the Java classes)
const ASCIIROTH_FIRING: Targeting = Targeting::new().attack_player(20);
const ASCIIROTH_MOVE: Targeting = Targeting::new().attack_player(25).keep_distance(6).move_randomly();
const CEPHALID_SHOOT: Targeting = Targeting::new().attack_player(14);
const CEPHALID_MOVE: Targeting = Targeting::new().attack_player(14).move_randomly().track_player();
const CORVID_STEALING: Targeting = Targeting::new().attack_player(12).move_randomly().dodge_bullets(60);
const CORVID_RUNNING: Targeting = Targeting::new().flee_player(12).dodge_bullets(60);
const FARTHAPOD: Targeting = Targeting::new().dodge_bullets(90).attack_player(7).move_randomly().track_player();
const GREAT_OLD_ONE: Targeting = Targeting::new().attack_player(12).move_randomly().track_player();
const HOOLOOVOO: Targeting = Targeting::new().attack_player(8).move_randomly();
const KILLER_BEE: Targeting = Targeting::new().attack_player(7).move_randomly();
const LAVA_WORM: Targeting = Targeting::new().attack_player(8).move_randomly().track_player();
const LIGHTNING_LIZARD: Targeting = Targeting::new().attack_player(12).dodge_bullets(90);
const OPTILISK_FIRING: Targeting = Targeting::new().attack_player(10);
const OPTILISK_MOVE: Targeting = Targeting::new().attack_player(14).move_randomly().track_player();
const RHINDLE: Targeting = Targeting::new().dodge_bullets(90).attack_player(10).move_randomly().track_player();
const SLEESTAK_FIRING: Targeting = Targeting::new().attack_player(10);
const SLEESTAK_MOVING: Targeting = Targeting::new().dodge_bullets(90).attack_player(12).move_randomly().track_player();
const TETRITE: Targeting = Targeting::new().dodge_bullets(50).attack_player(14).move_randomly();
const THERMADON_SHOOT: Targeting = Targeting::new().attack_player(6);
const THERMADON_MOVE: Targeting = Targeting::new().dodge_bullets(90).attack_player(14).move_randomly().track_player();
const TRIFFID_DART: Targeting = Targeting::new().attack_player(10);
const TRIFFID_MOVE: Targeting = Targeting::new().attack_player(20).move_randomly();
const TUMBLEWEED: Targeting = Targeting::new();

fn asciiroth_symbols() -> [Symbol; 3] {
    [Symbol::new("&#1488;", CYAN), Symbol::new("&#1488;", DARKSEAGREEN), Symbol::new("&#1488;", GREENYELLOW)]
}
fn campfire_symbols() -> [Symbol; 4] {
    [Symbol::new("&omega;", RED), Symbol::new("&omega;", ORANGE), Symbol::new("&omega;", RED), Symbol::new("&omega;", YELLOW)]
}
fn corvid_symbols() -> [Symbol; 2] {
    [
        Symbol::adv_io("^", "&and;", POWDERBLUE, None, MIDNIGHTBLUE, None),
        Symbol::adv_io("v", "&or;", POWDERBLUE, None, MIDNIGHTBLUE, None),
    ]
}

pub struct Creature {
    pub base: Base,
    pub kind: Kind,
    pub ctbh: i32,
    /// Pusher, RollingBoulder, Slider, Tumbleweed
    pub direction: Dir,
    /// Pusher, RollingBoulder
    pub state: State,
    /// Tetrite
    pub generation: i32,
    /// Corvid: what it stole
    pub item: Option<IRef>,
    /// Asciiroth: the creature its agent ray makes
    pub ray_agent: Option<ARef>,
}

impl Creature {
    fn new(kind: Kind, name: &str, flags: u32, color: Col, ctbh: i32, symbol: Symbol) -> Creature {
        Creature {
            base: Base::new(name, flags, color, symbol),
            kind,
            ctbh,
            direction: Dir::None,
            state: State::On,
            generation: 0,
            item: None,
            ray_agent: None,
        }
    }

    pub fn tetrite(generation: i32) -> Creature {
        let sym = match generation {
            0 => Symbol::new("&part;", SEAGREEN),
            1 => Symbol::new("&part;", MEDIUMSEAGREEN),
            _ => Symbol::new("&part;", DARKSEAGREEN),
        };
        let mut c = Creature::new(Kind::Tetrite, "Tetrite", CARNIVORE | ORGANIC, NONE, TETRITE_CTBH, sym);
        c.generation = generation;
        c
    }

    /// Asciiroth's agent ray: an Agentray item carrying its creature.
    fn agentray(&self) -> IRef {
        Rc::new(Agentray::new(self.ray_agent.clone().expect("Asciiroth needs an agent")))
    }

    /// Asciiroth.shootAgentRay: in a random direction the ray can go.
    fn shoot_agent_ray(&self, me: &ARef, g: &mut Game, cell: Pos) {
        // The Java loops until it finds one; a cap keeps a boxed-in Asciiroth
        // from hanging the game.
        let mut found = None;
        for _ in 0..1000 {
            let dir = terrainutils::random_direction(g);
            if let Some(next) = g.adjacent(cell, dir) {
                if g.can_enter_cell(next, cell, me, dir, false) {
                    found = Some(dir);
                    break;
                }
            }
        }
        if let Some(dir) = found {
            let mut ev = Event::new();
            let ray = self.agentray();
            g.shoot_dir(&mut ev, cell, PieceRef::A(me.clone()), ray, dir);
        }
    }

    /// Tetrite.createTwoMore
    fn create_two_more(&self, me: &ARef, g: &mut Game, center: Pos, child: ARef) {
        let mut adj = g.adjacent_cells_with(center, |g, c, d| g.can_enter_cell(c, c, me, d, false));
        let mut i = adj.len().min(2);
        while i > 0 {
            let k = g.rand(adj.len() as u32) as usize;
            let cell = adj.remove(k);
            g.set_agent(cell, child.clone());
            i -= 1;
        }
    }

    /// Tumbleweed.onFrame: rolls on, and across the board's edge.
    fn tumbleweed_frame(&self, me: &ARef, g: &mut Game, cell: Pos, frame: i32) {
        if frame % 20 != 0 {
            return;
        }
        let direction = self.direction;
        if g.adjacent(cell, direction).is_some() {
            let dir = agentutils::find_path_in_direction(g, cell, me, None, direction, &TUMBLEWEED);
            if let Some(dir) = dir {
                if let Some(next) = g.adjacent(cell, dir) {
                    if g.can_enter_cell(next, cell, me, dir, false) {
                        let mut e = Event::new();
                        g.agent_move_dir(&mut e, cell, me, dir);
                    }
                }
            }
        } else {
            if let Some(next) = terrainutils::cell_on_opposite_side(g, cell, direction) {
                if g.can_enter_cell(next, cell, me, direction, false) {
                    g.remove_agent(cell, me);
                    g.set_agent(next, me.clone());
                    return;
                }
            }
            let dir = agentutils::find_path_in_direction(g, cell, me, None, direction, &TUMBLEWEED);
            let next = dir
                .and_then(|d| g.adjacent(cell, d))
                .and_then(|n| terrainutils::cell_on_opposite_side(g, n, direction));
            if let Some(next) = next {
                if g.can_enter_cell(next, cell, me, direction, false) {
                    g.remove_agent(cell, me);
                    g.set_agent(next, me.clone());
                    return;
                }
            }
            g.remove_agent(cell, me);
        }
    }
}

impl Piece for Creature {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.kind.type_name()
    }
    fn is_a(&self, class: &str) -> bool {
        class == self.kind.type_name() || (self.kind == Kind::Pillar && class == "ImmobileAgent")
    }
    fn key(&self) -> String {
        let c = self.base.color.name();
        use Kind::*;
        match self.kind {
            Asciiroth => format!("Asciiroth|{}|{}", c, esc(&self.ray_agent.as_ref().map(|a| a.key()).unwrap_or_default())),
            Boulder | Campfire | Pillar => self.kind.type_name().to_string(),
            Corvid => match &self.item {
                Some(i) => format!("Corvid|{}|{}", c, esc(&i.key())),
                None => format!("Corvid|{c}"),
            },
            Pusher | RollingBoulder => {
                format!("{}|{}|{}|{}", self.kind.type_name(), self.direction.name(), c, self.state.name())
            }
            Slider | Tumbleweed => format!("{}|{}", self.kind.type_name(), self.direction.name()),
            Tetrite => format!("Tetrite|{}", self.generation),
            _ => format!("{}|{}", self.kind.type_name(), c),
        }
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Agent for Creature {
    fn chance_to_hit(&self) -> i32 {
        self.ctbh
    }
    fn change_health(&self, _me: &ARef, g: &mut Game, delta: i32) -> i32 {
        if self.kind == Kind::Pillar {
            // ImmobileAgent
            return 100;
        }
        let test = self.ctbh + delta;
        if g.rand(100) as i32 <= test { 0 } else { 1 }
    }
    fn agent_can_enter(&self, _me: &ARef, g: &Game, _dir: Dir, _from: Pos, to: Pos) -> bool {
        if self.kind == Kind::LavaWorm {
            return g.terrain(to).is(LAVITIC);
        }
        true
    }
    fn on_hit(&self, me: &ARef, g: &mut Game, _ev: &mut Event, attacker_loc: Pos, agent_loc: Pos, agent: &ARef) {
        use Kind::*;
        match self.kind {
            Asciiroth => g.damage(agent_loc, agent, ASCIIROTH_DAMAGE),
            Cephalid => agentutils::turn_to_stone(g, agent_loc, agent, self.base.color),
            Corvid => {
                let item = g.selected();
                if !item.is_a("EmptyHanded") {
                    if g.test_resistance(THEFT_RESISTANT) {
                        return;
                    }
                    let mut e = Event::new();
                    let c = g.current();
                    item.on_deselect(&item, g, &mut e, c);
                    if e.is_cancelled() {
                        return;
                    }
                    g.bag_remove_player(&item);
                    g.modal_message(&format!("The corvid snatches the {} from your hands!", item.name()));
                    g.remove_agent(attacker_loc, me);
                    let key = format!("Corvid|{}|{}", self.base.color.name(), esc(&item.key()));
                    g.set_agent(attacker_loc, registry::agent(&key));
                } else {
                    g.damage(agent_loc, agent, CORVID_DAMAGE);
                }
            }
            Farthapod => g.damage(agent_loc, agent, FARTHAPOD_DAMAGE),
            GreatOldOne => g.damage(agent_loc, agent, GREAT_OLD_ONE_DAMAGE),
            Hooloovoo => {
                if g.player.bag.bag.size() > 1 {
                    if g.test_resistance(THEFT_RESISTANT) {
                        return;
                    }
                    // The Java takes the last item each time round; one that
                    // refuses to be put down (a ring) would loop forever, so
                    // it is stepped over and stays.
                    let mut i = g.player.bag.bag.size() as i32 - 1;
                    while i >= 1 && g.player.bag.bag.size() > 1 {
                        let item = g.player.bag.bag.entries[i as usize].piece.clone();
                        let mut e = Event::new();
                        let c = g.current();
                        item.on_deselect(&item, g, &mut e, c);
                        if e.is_cancelled() {
                            i -= 1;
                            continue;
                        }
                        g.bag_remove_player(&item);
                        let cell = g.find_random_cell();
                        g.bag_add(cell, item);
                        i = (g.player.bag.bag.size() as i32 - 1).min(i);
                    }
                    g.modal_message("The Hooloovoo teleports your stuff all over the place");
                } else {
                    g.damage(agent_loc, agent, HOOLOOVOO_DAMAGE);
                }
            }
            KillerBee => {
                g.damage(agent_loc, agent, KILLER_BEE_DAMAGE);
                g.die(attacker_loc, me);
            }
            LavaWorm => g.damage(agent_loc, agent, LAVA_WORM_DAMAGE),
            LightningLizard => g.damage(agent_loc, agent, LIGHTNING_LIZARD_DAMAGE),
            Optilisk => g.damage(agent_loc, agent, OPTILISK_DAMAGE),
            Pusher => g.damage(agent_loc, agent, PUSHER_DAMAGE),
            Rhindle => g.damage(agent_loc, agent, SQUEAKY_DAMAGE),
            RollingBoulder => {
                g.damage(agent_loc, agent, BOULDER_DAMAGE);
                let dir = crate::dir::ADJ.into_iter().find(|d| g.adjacent(attacker_loc, *d) == Some(agent_loc));
                let next = dir.and_then(|d| g.adjacent(agent_loc, d));
                let ok = match (next, dir) {
                    (Some(n), Some(d)) => g.can_enter_cell(n, n, agent, d, false),
                    _ => false,
                };
                if ok {
                    g.move_player(self.direction);
                } else {
                    g.damage(agent_loc, agent, 500);
                }
            }
            Sleestak => g.damage(agent_loc, agent, SLEESTAK_DAMAGE),
            Tetrite => g.damage(agent_loc, agent, TETRITE_DAMAGE),
            Thermadon => g.damage(agent_loc, agent, THERMADON_DAMAGE),
            Triffid => g.damage(agent_loc, agent, TRIFFID_DAMAGE),
            Boulder | Campfire | Pillar | Slider | Tumbleweed => {}
        }
    }
    fn on_hit_by(&self, me: &ARef, g: &mut Game, ev: &mut Event, agent_loc: Pos, agent: &ARef, dir: Dir) {
        use Kind::*;
        match self.kind {
            Cephalid | Corvid | Farthapod | GreatOldOne | KillerBee | LavaWorm | Optilisk | Thermadon => ev.cancel(),
            Slider => {
                if (self.direction == Dir::North && dir.is_north_south()) || (self.direction == Dir::East && dir.is_east_west()) {
                    match g.adjacent(agent_loc, dir) {
                        Some(cell) => g.agent_move_dir(ev, cell, me, dir),
                        None => ev.cancel(),
                    }
                } else {
                    ev.cancel();
                }
            }
            Tumbleweed => {
                let nd = agentutils::find_path_in_direction(g, agent_loc, agent, None, dir, &TUMBLEWEED);
                match (nd, g.adjacent(agent_loc, dir)) {
                    (Some(nd), Some(next)) => g.agent_move_dir(ev, next, me, nd),
                    _ => ev.cancel(),
                }
            }
            _ => abstract_on_hit_by(self, me, g, ev, agent_loc, agent, dir),
        }
    }
    fn on_hit_by_item(&self, me: &ARef, g: &mut Game, ev: &mut Event, item_loc: Pos, item: &IRef, dir: Dir) {
        if self.kind == Kind::Hooloovoo {
            // Ammunition bounces off a Hooloovoo and turns on the player.
            if item.is(AMMUNITION) {
                g.shoot_dir(ev, item_loc, PieceRef::A(me.clone()), item.clone(), dir.reverse());
                ev.cancel();
            }
            return;
        }
        if self.not(PENETRABLE) {
            ev.cancel();
        }
    }
    fn on_die(&self, me: &ARef, g: &mut Game, ev: &mut Event, cell: Pos) {
        match self.kind {
            Kind::Asciiroth => {
                self.shoot_agent_ray(me, g, cell);
                g.fire_color_event(self.base.color, cell);
            }
            Kind::Corvid => {
                if let Some(item) = &self.item {
                    let cancelled = ev.is_cancelled();
                    g.drop(ev, cell, item);
                    ev.suppress_cancel();
                    if cancelled {
                        ev.cancel();
                    }
                }
                g.fire_color_event(self.base.color, cell);
            }
            Kind::Tetrite => {
                // Tetrite overrides onDie without the colour event.
                if self.generation == 0 {
                    self.create_two_more(me, g, cell, registry::agent("Tetrite|1"));
                } else if self.generation == 1 {
                    self.create_two_more(me, g, cell, registry::agent("Tetrite|2"));
                }
            }
            _ => g.fire_color_event(self.base.color, cell),
        }
    }
    fn is_animated(&self) -> bool {
        self.kind.animated()
    }
    fn random_seed(&self) -> bool {
        self.kind.random_seed()
    }
    fn on_frame(&self, me: &ARef, g: &mut Game, cell: Pos, frame: i32) {
        use Kind::*;
        match self.kind {
            Asciiroth => {
                if frame % 4 == 0 {
                    g.agent_move(cell, me, &ASCIIROTH_MOVE);
                } else if frame % 11 == 0 {
                    g.shoot(cell, me, registry::item("Weakray"), &ASCIIROTH_FIRING);
                } else {
                    g.rerender(cell, Layer::Agent, &asciiroth_symbols()[(frame % 3) as usize]);
                }
            }
            Campfire => {
                if frame % 4 == 0 {
                    g.rerender(cell, Layer::Agent, &campfire_symbols()[((frame % 16) / 4) as usize]);
                }
            }
            Cephalid => {
                if frame % 5 == 0 {
                    g.agent_move(cell, me, &CEPHALID_MOVE);
                } else if frame % 7 == 0 && !g.selected().is_a("MirrorShield") {
                    // smart enough to stop shooting at a mirror shield
                    g.shoot(cell, me, registry::item("Stoneray"), &CEPHALID_SHOOT);
                }
            }
            Corvid => {
                g.rerender(cell, Layer::Agent, &corvid_symbols()[(frame % 2) as usize]);
                if frame % 3 == 0 {
                    if self.item.is_none() {
                        g.agent_move(cell, me, &CORVID_STEALING);
                    } else {
                        g.agent_move(cell, me, &CORVID_RUNNING);
                    }
                }
            }
            Farthapod => {
                if frame % 5 == 0 {
                    g.agent_move(cell, me, &FARTHAPOD);
                }
            }
            GreatOldOne => {
                if frame % 5 == 0 {
                    g.agent_move(cell, me, &GREAT_OLD_ONE);
                }
            }
            Hooloovoo => {
                if frame % 6 == 0 {
                    g.agent_move(cell, me, &HOOLOOVOO);
                }
            }
            KillerBee => {
                if frame % 3 == 0 {
                    g.agent_move(cell, me, &KILLER_BEE);
                }
            }
            LavaWorm => {
                if frame % 3 == 0 {
                    g.agent_move(cell, me, &LAVA_WORM);
                }
            }
            LightningLizard => g.agent_move(cell, me, &LIGHTNING_LIZARD),
            Optilisk => {
                if frame % 6 == 0 {
                    let cur = g.current();
                    let disabled = g.agent(cur).map(|a| a.is_a("Paralyzed")).unwrap_or(false);
                    if !disabled && !g.selected().is_a("MirrorShield") {
                        g.shoot(cell, me, registry::item("Parabullet"), &OPTILISK_FIRING);
                    }
                } else if frame % 8 == 0 {
                    g.agent_move(cell, me, &OPTILISK_MOVE);
                }
            }
            Pusher => {
                if self.state.is_on() && frame % 6 == 0 {
                    let mut ev = Event::new();
                    g.agent_move_dir(&mut ev, cell, me, self.direction);
                }
            }
            Rhindle => {
                if frame % 5 == 0 {
                    g.agent_move(cell, me, &RHINDLE);
                }
            }
            RollingBoulder => {
                if self.state.is_on() && frame % 5 == 0 {
                    let mut ev = Event::new();
                    g.agent_move_dir(&mut ev, cell, me, self.direction);
                }
            }
            Sleestak => {
                if frame % 7 == 0 {
                    g.agent_move(cell, me, &SLEESTAK_MOVING);
                } else if frame % 6 == 0 {
                    g.shoot(cell, me, registry::item("Arrow"), &SLEESTAK_FIRING);
                }
            }
            Tetrite => {
                if frame % 5 == 0 {
                    g.agent_move(cell, me, &TETRITE);
                }
            }
            Thermadon => {
                if frame % 15 == 0 {
                    g.shoot(cell, me, registry::item("Fireball"), &THERMADON_SHOOT);
                } else if frame % 7 == 0 {
                    g.agent_move(cell, me, &THERMADON_MOVE);
                }
            }
            Triffid => {
                if frame % 25 == 0 {
                    g.agent_move(cell, me, &TRIFFID_MOVE);
                } else if frame % 8 == 0 {
                    g.shoot(cell, me, registry::item("PoisonDart"), &TRIFFID_DART);
                }
            }
            Tumbleweed => self.tumbleweed_frame(me, g, cell, frame),
            Boulder | Pillar | Slider => {}
        }
    }
    fn is_color_listener(&self) -> bool {
        matches!(self.kind, Kind::Asciiroth | Kind::Pusher | Kind::RollingBoulder)
    }
    fn on_color_event(&self, me: &ARef, g: &mut Game, cell: Pos, _origin: Pos) {
        match self.kind {
            Kind::Asciiroth => self.shoot_agent_ray(me, g, cell),
            Kind::Pusher | Kind::RollingBoulder => {
                if self.state.is_off() {
                    g.remove_agent(cell, me);
                    g.set_agent(cell, agentutils::agent_other_state(me, self.state));
                }
            }
            _ => {}
        }
    }
}

/// items/Agentray: the ray Asciiroth fires, which becomes a creature where it
/// lands. Its Java serializer makes a Weakray, so it is never made from a
/// key; Asciiroth makes it directly, as here.
pub struct Agentray {
    pub base: Base,
    pub agent: ARef,
}

impl Agentray {
    pub fn new(agent: ARef) -> Agentray {
        let s = agent.symbol();
        let sym = Symbol::full("&deg;", "&deg;", s.get_color(false), None, s.get_color(true), None);
        Agentray { base: Base::nc("Agentray", AMMUNITION | NOT_EDITABLE, sym), agent }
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

// ---------------------------------------------------------------------------
// AgentProxy: Paralyzed and Statue

/// agents/Paralyzed: an agent (or the player) frozen for 40 frames.
pub struct Paralyzed {
    pub base: Base,
    pub agent: ARef,
}

impl Paralyzed {
    pub fn new(agent: ARef) -> Paralyzed {
        let s = agent.symbol();
        let sym = Symbol::full(s.adjusted(), s.adjusted(), s.get_color(false), Some(DARKVIOLET), s.get_color(true), Some(DARKVIOLET));
        Paralyzed { base: Base::nc(&agent.name(), NOT_EDITABLE, sym), agent }
    }
}

impl Piece for Paralyzed {
    fn base(&self) -> &Base {
        &self.base
    }
    fn name(&self) -> String {
        self.agent.name()
    }
    fn color(&self) -> Col {
        self.agent.color()
    }
    fn is(&self, f: u32) -> bool {
        self.agent.is(f) || self.base.flags & f == f
    }
    fn type_name(&self) -> &'static str {
        "Paralyzed"
    }
    fn is_a(&self, class: &str) -> bool {
        matches!(class, "Paralyzed" | "AgentProxy")
    }
    fn key(&self) -> String {
        format!("Paralyzed|{}", esc(&self.agent.key()))
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Agent for Paralyzed {
    fn change_health(&self, _me: &ARef, g: &mut Game, delta: i32) -> i32 {
        self.agent.change_health(&self.agent, g, delta)
    }
    fn agent_can_enter(&self, _me: &ARef, g: &Game, dir: Dir, from: Pos, to: Pos) -> bool {
        self.agent.agent_can_enter(&self.agent, g, dir, from, to)
    }
    fn on_hit(&self, _me: &ARef, g: &mut Game, ev: &mut Event, a: Pos, l: Pos, agent: &ARef) {
        self.agent.on_hit(&self.agent, g, ev, a, l, agent)
    }
    fn on_hit_by(&self, _me: &ARef, g: &mut Game, ev: &mut Event, l: Pos, agent: &ARef, dir: Dir) {
        self.agent.on_hit_by(&self.agent, g, ev, l, agent, dir)
    }
    fn on_hit_by_item(&self, _me: &ARef, g: &mut Game, ev: &mut Event, l: Pos, item: &IRef, dir: Dir) {
        self.agent.on_hit_by_item(&self.agent, g, ev, l, item, dir)
    }
    fn on_die(&self, _me: &ARef, g: &mut Game, ev: &mut Event, cell: Pos) {
        self.agent.on_die(&self.agent, g, ev, cell)
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn on_frame(&self, _me: &ARef, g: &mut Game, cell: Pos, frame: i32) {
        if frame <= 40 {
            // only the player keeps its frame (and so its keys) while frozen
            if self.is(PLAYER) && self.agent.is_animated() {
                self.agent.on_frame(&self.agent, g, cell, frame);
            }
            return;
        }
        if self.is(PLAYER) {
            g.player_remove(PARALYZED);
        }
        g.set_agent(cell, self.agent.clone());
    }
    fn inner_agent(&self) -> Option<ARef> {
        Some(self.agent.clone())
    }
}

/// agents/Statue: an agent (or the player) turned to stone, until its colour
/// event brings it back.
pub struct Statue {
    pub base: Base,
    pub agent: ARef,
}

impl Statue {
    pub fn new(agent: ARef, color: Col) -> Statue {
        let sym = Symbol::io(agent.symbol().adjusted(), LESSNEARBLACK, None, BUILDING_WALL, None);
        Statue { base: Base::new(&format!("{} Statue", agent.name()), 0, color, sym), agent }
    }
}

impl Piece for Statue {
    fn base(&self) -> &Base {
        &self.base
    }
    fn is(&self, f: u32) -> bool {
        self.agent.is(f) || self.base.flags & f == f
    }
    fn type_name(&self) -> &'static str {
        "Statue"
    }
    fn is_a(&self, class: &str) -> bool {
        matches!(class, "Statue" | "AgentProxy")
    }
    fn key(&self) -> String {
        format!("Statue|{}|{}", esc(&self.agent.key()), self.base.color.name())
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Agent for Statue {
    fn change_health(&self, _me: &ARef, _g: &mut Game, _delta: i32) -> i32 {
        100
    }
    fn agent_can_enter(&self, _me: &ARef, g: &Game, dir: Dir, from: Pos, to: Pos) -> bool {
        self.agent.agent_can_enter(&self.agent, g, dir, from, to)
    }
    fn on_hit(&self, _me: &ARef, g: &mut Game, ev: &mut Event, a: Pos, l: Pos, agent: &ARef) {
        self.agent.on_hit(&self.agent, g, ev, a, l, agent)
    }
    fn on_hit_by(&self, _me: &ARef, _g: &mut Game, ev: &mut Event, _l: Pos, _agent: &ARef, _dir: Dir) {
        ev.cancel();
    }
    fn on_hit_by_item(&self, _me: &ARef, g: &mut Game, ev: &mut Event, l: Pos, item: &IRef, dir: Dir) {
        self.agent.on_hit_by_item(&self.agent, g, ev, l, item, dir)
    }
    fn on_die(&self, _me: &ARef, g: &mut Game, ev: &mut Event, cell: Pos) {
        self.agent.on_die(&self.agent, g, ev, cell)
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn on_frame(&self, _me: &ARef, g: &mut Game, cell: Pos, frame: i32) {
        if self.is(PLAYER) && self.agent.is_animated() {
            self.agent.on_frame(&self.agent, g, cell, frame);
        }
    }
    fn is_color_listener(&self) -> bool {
        true
    }
    fn on_color_event(&self, _me: &ARef, g: &mut Game, cell: Pos, _origin: Pos) {
        g.set_agent(cell, self.agent.clone());
    }
    fn inner_agent(&self) -> Option<ARef> {
        Some(self.agent.clone())
    }
}

// ---------------------------------------------------------------------------

fn c1(args: &[String]) -> Col {
    col(&args[1])
}
fn dir_arg(s: &str) -> Dir {
    Dir::by_name(s).unwrap_or_else(|| panic!("no direction {s:?}"))
}
fn a(c: Creature) -> PieceRef {
    PieceRef::A(Rc::new(c))
}

pub fn register() {
    use Kind::*;
    registry::register("Asciiroth", |args| {
        let mut c = Creature::new(
            Asciiroth,
            "Asciiroth",
            PARALYSIS_RESISTANT | STONING_RESISTANT | FIRE_RESISTANT,
            c1(args),
            ASCIIROTH_CTBH,
            asciiroth_symbols()[0].clone(),
        );
        c.ray_agent = Some(unesc_agent(&args[2]));
        a(c)
    });
    registry::register("Boulder", |_| a(Creature::new(Boulder, "Boulder", PUSHABLE, NONE, INDESTRUCTIBLE, Symbol::new("O", DARKGOLDENROD))));
    registry::register("Campfire", |_| {
        a(Creature::new(Campfire, "Campfire", PENETRABLE | ETHEREAL, NONE, INDESTRUCTIBLE, campfire_symbols()[0].clone()))
    });
    registry::register("Cephalid", |args| {
        a(Creature::new(Cephalid, "Cephalid", ORGANIC, c1(args), CEPHALID_CTBH, Symbol::io("&euro;", ORCHID, None, DARKORCHID, None)))
    });
    registry::register("Corvid", |args| {
        let mut c = Creature::new(Corvid, "Corvid", FLIER | ORGANIC, c1(args), CORVID_CTBH, corvid_symbols()[0].clone());
        if args.len() == 3 {
            c.item = Some(unesc_item(&args[2]));
        }
        a(c)
    });
    registry::register("Farthapod", |args| {
        a(Creature::new(
            Farthapod,
            "Farthapod",
            CARNIVORE | ORGANIC,
            c1(args),
            FARTHAPOD_CTBH,
            Symbol::io("&curren;", SILVER, None, DARKSLATEBLUE, None),
        ))
    });
    registry::register("GreatOldOne", |args| {
        a(Creature::new(GreatOldOne, "Great Old One", 0, c1(args), INDESTRUCTIBLE, Symbol::io("&xi;", WHITE, None, BLACK, None)))
    });
    registry::register("Hooloovoo", |args| {
        a(Creature::new(Hooloovoo, "Hooloovoo", ORGANIC, c1(args), HOOLOOVOO_CTBH, Symbol::bg("H", SLATEBLUE, Some(DARKSLATEBLUE))))
    });
    registry::register("KillerBee", |args| {
        a(Creature::new(KillerBee, "Killer Bee", FLIER | ORGANIC, c1(args), KILLER_BEE_CTBH, Symbol::new("a", GOLD)))
    });
    registry::register("LavaWorm", |args| {
        a(Creature::new(LavaWorm, "Lava Worm", LAVITIC | CARNIVORE | FIRE_RESISTANT, c1(args), LAVA_WORM_CTBH, Symbol::new("z", RED)))
    });
    registry::register("LightningLizard", |args| {
        a(Creature::new(
            LightningLizard,
            "Lightning Lizard",
            CARNIVORE | ORGANIC,
            c1(args),
            LIGHTNING_LIZARD_CTBH,
            Symbol::io("&pound;", ORANGE, None, DARKORANGE, None),
        ))
    });
    registry::register("Optilisk", |args| {
        a(Creature::new(Optilisk, "Optilisk", 0, c1(args), OPTILISK_CTBH, Symbol::io("e", BLUE, None, DARKBLUE, None)))
    });
    registry::register("Pillar", |_| {
        a(Creature::new(
            Pillar,
            "Pillar",
            0,
            NONE,
            INDESTRUCTIBLE,
            Symbol::io("&#182;", LESSNEARBLACK, None, BUILDING_WALL, Some(BUILDING_FLOOR)),
        ))
    });
    registry::register("Pusher", |args| {
        let d = dir_arg(&args[1]);
        let e = match d {
            Dir::North => "&#9650;",
            Dir::South => "&#9660;",
            Dir::East => "&#9658;",
            Dir::West => "&#9668;",
            _ => "",
        };
        let mut c = Creature::new(Pusher, "Pushable", 0, col(&args[2]), INDESTRUCTIBLE, Symbol::io(e, LIGHTSTEELBLUE, None, MIDNIGHTBLUE, None));
        c.direction = d;
        c.state = State::by_name(&args[3]);
        a(c)
    });
    registry::register("Rhindle", |args| {
        a(Creature::new(
            Rhindle,
            "Rhindle",
            CARNIVORE | ORGANIC | FIRE_RESISTANT,
            c1(args),
            SQUEAKY_CTBH,
            Symbol::io("&amp;", WHITE, None, BLACK, None),
        ))
    });
    registry::register("RollingBoulder", |args| {
        let mut c = Creature::new(RollingBoulder, "Rolling Boulder", 0, col(&args[2]), INDESTRUCTIBLE, Symbol::new("O", BROWN));
        c.direction = dir_arg(&args[1]);
        c.state = State::by_name(&args[3]);
        a(c)
    });
    registry::register("Sleestak", |args| {
        a(Creature::new(
            Sleestak,
            "Sleestak",
            CARNIVORE | ORGANIC,
            c1(args),
            SLEESTAK_CTBH,
            Symbol::io("S", OLIVEDRAB, None, DARKOLIVEGREEN, None),
        ))
    });
    registry::register("Slider", |args| {
        let d = dir_arg(&args[1]);
        let e = match d {
            Dir::North => "&#8597;",
            Dir::East => "&#8596;",
            _ => "",
        };
        let mut c = Creature::new(Slider, "Slider", PUSHABLE, NONE, INDESTRUCTIBLE, Symbol::io(e, VIOLET, None, MAROON, None));
        c.direction = d;
        a(c)
    });
    registry::register("Tetrite", |args| {
        let generation = if args.len() == 1 { 0 } else { args[1].trim().parse().expect("Tetrite generation") };
        a(Creature::tetrite(generation))
    });
    registry::register("Thermadon", |args| {
        a(Creature::new(
            Thermadon,
            "Thermadon",
            CARNIVORE | ORGANIC | FIRE_RESISTANT,
            c1(args),
            THERMADON_CTBH,
            Symbol::new("&ETH;", FIREBRICK),
        ))
    });
    registry::register("Triffid", |args| {
        a(Creature::new(Triffid, "A Triffid", ORGANIC, c1(args), TRIFFID_CTBH, Symbol::new("&#165;", DARKGREEN)))
    });
    registry::register("Tumbleweed", |args| {
        let mut c = Creature::new(Tumbleweed, "Tumbleweed", ORGANIC, NONE, INDESTRUCTIBLE, Symbol::new("*", SADDLEBROWN));
        c.direction = dir_arg(&args[1]);
        a(c)
    });
    registry::register("Paralyzed", |args| PieceRef::A(Rc::new(Paralyzed::new(unesc_agent(&args[1])))));
    registry::register("Statue", |args| PieceRef::A(Rc::new(Statue::new(unesc_agent(&args[1]), col(&args[2])))));
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn keys_round_trip() {
        for k in [
            "Boulder",
            "Sleestak|Red",
            "Corvid|None",
            "Pusher|north|Steel Blue|off",
            "RollingBoulder|east|None|on",
            "Slider|north",
            "Tetrite|1",
            "Tumbleweed|west",
            "Statue|Sleestak^Red|Gold",
            "Paralyzed|Farthapod^None",
        ] {
            assert_eq!(registry::get(k).key(), k);
        }
        assert_eq!(registry::get("Tetrite").key(), "Tetrite|0");
    }

    #[test]
    fn proxies_delegate() {
        let s = registry::agent("Statue|Sleestak^Red|Gold");
        assert!(s.is_a("AgentProxy"));
        assert!(s.is(ORGANIC));
        assert_eq!(s.name(), "Sleestak Statue");
        assert_eq!(s.color(), GOLD);
        let p = registry::agent("Paralyzed|Farthapod^None");
        assert!(p.is(CARNIVORE) && p.is(NOT_EDITABLE));
        assert_eq!(p.symbol().background, Some(DARKVIOLET));
    }

    #[test]
    fn pusher_turns_on() {
        let off = registry::agent("Pusher|north|Steel Blue|off");
        let on = agentutils::agent_other_state(&off, State::Off);
        assert_eq!(on.key(), "Pusher|north|Steel Blue|on");
        assert!(Rc::ptr_eq(&on, &registry::agent("Pusher|north|Steel Blue|on")));
    }
}
