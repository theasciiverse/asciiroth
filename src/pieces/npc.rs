//! agents/npc/*.java: the people of the isles (archers, commoners, nobles,
//! riflemen, wizards) and the Malloc variants. Friendly until hit with a
//! melee weapon or shot, when every non-quest NPC on the board turns
//! hostile; quest givers fire their quest colour when talked to, and their
//! done colour once the player has the flag or item asked for.

use std::rc::Rc;

use crate::agentutils::{self, Targeting};
use crate::color::*;
use crate::combat::*;
use crate::dir::Dir;
use crate::flags::*;
use crate::game::Game;
use crate::piece::*;
use crate::registry;
use crate::state::State;
use crate::symbol::Symbol;

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum NpcKind {
    Archer,
    Commoner,
    Noble,
    Rifleman,
    Wizard,
    MallocArcher,
    MallocCommoner,
    MallocNoble,
    MallocRifleman,
    MallocWizard,
}

impl NpcKind {
    fn type_name(self) -> &'static str {
        use NpcKind::*;
        match self {
            Archer => "Archer",
            Commoner => "Commoner",
            Noble => "Noble",
            Rifleman => "Rifleman",
            Wizard => "Wizard",
            MallocArcher => "MallocArcher",
            MallocCommoner => "MallocCommoner",
            MallocNoble => "MallocNoble",
            MallocRifleman => "MallocRifleman",
            MallocWizard => "MallocWizard",
        }
    }
    /// The class it behaves as (the Malloc variants extend these).
    fn family(self) -> NpcKind {
        use NpcKind::*;
        match self {
            MallocArcher => Archer,
            MallocCommoner => Commoner,
            MallocNoble => Noble,
            MallocRifleman => Rifleman,
            MallocWizard => Wizard,
            k => k,
        }
    }
    /// name, chance to be hit, damage, symbol
    fn stats(self) -> (&'static str, i32, i32, &'static str) {
        use NpcKind::*;
        match self {
            Archer => ("Archer", ARCHER_CTBH, ARCHER_DAMAGE, "&Aacute;"),
            Commoner => ("Commoner", COMMONER_CTBH, COMMONER_DAMAGE, "A"),
            Noble => ("Noble", NOBLE_CTBH, NOBLE_DAMAGE, "&Auml;"),
            Rifleman => ("Rifleman", RIFLEMAN_CTBH, RIFLEMAN_DAMAGE, "&Acirc;"),
            Wizard => ("Wizard", WIZARD_CTBH, WIZARD_DAMAGE, "&Atilde;"),
            MallocArcher => ("Malloc Archer", ARCHER_CTBH, ARCHER_DAMAGE, "&Oacute;"),
            MallocCommoner => ("Malloc Grunt", COMMONER_CTBH, COMMONER_DAMAGE, "O"),
            MallocNoble => ("Malloc Lord", NOBLE_CTBH, NOBLE_DAMAGE, "&Ouml;"),
            MallocRifleman => ("Malloc Carbiner", RIFLEMAN_CTBH, RIFLEMAN_DAMAGE, "&Ocirc;"),
            MallocWizard => ("Malloc Shaman", WIZARD_CTBH, WIZARD_DAMAGE, "&Otilde;"),
        }
    }
}

const ENCOUNTER: Targeting = Targeting::new().attack_player(10);
const WANDER: Targeting = Targeting::new().move_randomly();
const ARCHER_ATTACK: Targeting = Targeting::new().move_randomly().attack_player(10).track_player().keep_distance(4);
const FIRE: Targeting = Targeting::new().attack_player(10);
const COMMONER_FLEE: Targeting = Targeting::new().flee_player(10).move_randomly();
const NOBLE_ATTACK: Targeting = Targeting::new().move_randomly().attack_player(15).track_player();

pub struct Npc {
    pub base: Base,
    pub kind: NpcKind,
    pub state: State,
    pub message: String,
    pub quest_color: Option<Col>,
    pub done_color: Option<Col>,
    pub in_quest_msg: Option<String>,
    pub flag: Option<String>,
    pub ctbh: i32,
    pub damage: i32,
    /// HUMAN_ALERT or MALLOC_ALERT (kept, though the Java never reads it)
    pub alert_color: Col,
}

fn has_color(c: Option<Col>) -> bool {
    matches!(c, Some(c) if c != NONE)
}

impl Npc {
    pub fn new(
        kind: NpcKind,
        state: State,
        color: Col,
        message: &str,
        quest_color: Option<Col>,
        done_color: Option<Col>,
        in_quest_msg: Option<String>,
        flag: Option<String>,
    ) -> Npc {
        let (name, ctbh, damage, sym) = kind.stats();
        let flags = if kind.family() == NpcKind::Wizard { ORGANIC | FIRE_RESISTANT } else { ORGANIC };
        let symbol = if state.is_on() {
            Symbol::io(sym, PALEVIOLETRED, None, PALEVIOLETRED, None)
        } else if quest_color == Some(NONE) && done_color.is_some() && done_color != Some(NONE) {
            Symbol::io(sym, LIGHTBLUE, None, BLUE, None)
        } else {
            Symbol::io(sym, WHITE, None, BLACK, None)
        };
        Npc {
            base: Base::new(name, flags, color, symbol),
            kind,
            state,
            message: message.to_string(),
            quest_color,
            done_color,
            in_quest_msg,
            flag,
            ctbh,
            damage,
            alert_color: if name.contains("Malloc") { MALLOC_ALERT } else { HUMAN_ALERT },
        }
    }

    fn is_quest_provider(&self) -> bool {
        has_color(self.quest_color) || has_color(self.done_color)
    }

    /// NPC.alert: every friendly NPC on the board that gives no quest turns hostile.
    fn alert(g: &mut Game) {
        g.visit_all(|g, p| {
            if let Some(a) = g.agent(p) {
                if let Some(n) = cast::<Npc>(&*a) {
                    if !n.is_quest_provider() && n.state.is_off() {
                        g.set_agent(p, agentutils::agent_other_state(&a, State::Off));
                    }
                }
            }
        });
    }

    /// NPC.talk
    fn talk(&self, g: &mut Game, cell: Pos) {
        if has_color(self.quest_color) {
            g.fire_color_event(self.quest_color.unwrap(), cell);
            Self::turn_off_color(g, cell, 4);
        } else if has_color(self.done_color) && g.matches_flag_or_item(self.flag.as_deref().unwrap_or("")) {
            g.fire_color_event(self.done_color.unwrap(), cell);
            Self::turn_off_color(g, cell, 5);
        } else if !has_color(self.quest_color) && has_color(self.done_color) {
            let m = self.in_quest_msg.clone().unwrap_or_default();
            g.modal_message(&m);
        } else if !self.message.trim().is_empty() {
            g.modal_message(&self.message);
        }
    }

    /// NPC.turnOffColor: the NPC in the cell with one colour field set to None.
    fn turn_off_color(g: &mut Game, cell: Pos, index: usize) {
        let Some(agent) = g.agent(cell) else { return };
        g.remove_agent(cell, &agent);
        let key = agent.key();
        let mut parts: Vec<&str> = key.split('|').collect();
        if index < parts.len() {
            parts[index] = "None";
        }
        g.set_agent(cell, registry::agent(&parts.join("|")));
    }

    fn friendly_turn(&self, me: &ARef, g: &mut Game, cell: Pos, frame: i32) {
        if frame % 10 == 0 {
            g.agent_move(cell, me, &WANDER);
        }
    }

    fn hostile_turn(&self, me: &ARef, g: &mut Game, cell: Pos, frame: i32) {
        match self.kind.family() {
            NpcKind::Archer => {
                if frame % 4 == 0 {
                    g.agent_move(cell, me, &ARCHER_ATTACK);
                }
                if frame % 5 == 0 {
                    g.shoot(cell, me, registry::item("Arrow"), &FIRE);
                }
            }
            NpcKind::Commoner => {
                if frame % 4 == 0 {
                    g.agent_move(cell, me, &COMMONER_FLEE);
                }
            }
            NpcKind::Noble => {
                if frame % 4 == 0 {
                    g.agent_move(cell, me, &NOBLE_ATTACK);
                }
            }
            NpcKind::Rifleman => {
                if frame % 4 == 0 {
                    g.agent_move(cell, me, &ARCHER_ATTACK);
                }
                if frame % 5 == 0 {
                    g.shoot(cell, me, registry::item("Bullet"), &FIRE);
                }
            }
            NpcKind::Wizard => {
                if frame % 5 == 0 {
                    if g.rand(3) == 0 {
                        g.shoot(cell, me, registry::item("Parabullet"), &FIRE);
                    } else {
                        g.shoot(cell, me, registry::item("Fireball"), &FIRE);
                    }
                } else if frame % 7 == 0 {
                    g.agent_move(cell, me, &ARCHER_ATTACK);
                }
            }
            _ => {}
        }
    }
}

impl Piece for Npc {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.kind.type_name()
    }
    fn is_a(&self, class: &str) -> bool {
        class == "NPC" || class == self.kind.type_name() || class == self.kind.family().type_name()
    }
    /// NPCSerializer.store
    fn key(&self) -> String {
        let t = self.kind.type_name();
        match (&self.quest_color, &self.done_color, &self.in_quest_msg, &self.flag) {
            (Some(q), Some(d), Some(m), Some(f)) => format!(
                "{}|{}|{}|{}|{}|{}|{}|{}",
                t,
                self.state.name(),
                self.base.color.name(),
                self.message,
                q.name(),
                d.name(),
                m,
                f
            ),
            _ => format!("{}|{}|{}|{}", t, self.state.name(), self.base.color.name(), self.message),
        }
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Agent for Npc {
    fn chance_to_hit(&self) -> i32 {
        self.ctbh
    }
    /// Quest providers are indestructible.
    fn change_health(&self, _me: &ARef, g: &mut Game, delta: i32) -> i32 {
        if self.is_quest_provider() {
            return 1;
        }
        let test = self.ctbh + delta;
        if g.rand(100) as i32 <= test { 0 } else { 1 }
    }
    fn on_hit(&self, _me: &ARef, g: &mut Game, _ev: &mut Event, _attacker_loc: Pos, agent_loc: Pos, agent: &ARef) {
        if self.state.is_on() {
            g.damage(agent_loc, agent, self.damage);
        }
    }
    fn on_hit_by(&self, me: &ARef, g: &mut Game, ev: &mut Event, agent_loc: Pos, agent: &ARef, dir: Dir) {
        abstract_on_hit_by(self, me, g, ev, agent_loc, agent, dir);
        if self.state.is_off() {
            let item = g.selected();
            if item.is(MELEE_WEAPON) && !self.is_quest_provider() {
                Self::alert(g);
            } else if let Some(cell) = g.adjacent(agent_loc, dir) {
                self.talk(g, cell);
            }
        }
    }
    fn on_hit_by_item(&self, _me: &ARef, g: &mut Game, ev: &mut Event, _item_loc: Pos, item: &IRef, _dir: Dir) {
        if self.not(PENETRABLE) {
            ev.cancel();
        }
        if self.state.is_off() && item.is(AMMUNITION) {
            Self::alert(g);
        }
    }
    fn is_animated(&self) -> bool {
        true
    }
    fn random_seed(&self) -> bool {
        true
    }
    fn on_frame(&self, me: &ARef, g: &mut Game, cell: Pos, frame: i32) {
        if self.state.is_off() {
            let cur = g.current();
            if has_color(self.quest_color) && agentutils::distance(cell, cur) < 3.0 && g.rand(100) < 70 {
                g.agent_move(cell, me, &ENCOUNTER);
            } else {
                self.friendly_turn(me, g, cell, frame);
            }
        } else {
            self.hostile_turn(me, g, cell, frame);
        }
    }
}

fn opt_col(s: &str) -> Option<Col> {
    Col::by_name(s)
}

/// The create() of every NPC serializer: 8 fields with a quest, else 4.
fn create(kind: NpcKind, args: &[String]) -> PieceRef {
    let npc = if args.len() == 8 {
        Npc::new(
            kind,
            State::by_name(&args[1]),
            col(&args[2]),
            &args[3],
            opt_col(&args[4]),
            opt_col(&args[5]),
            Some(args[6].clone()),
            Some(args[7].clone()),
        )
    } else {
        Npc::new(kind, State::by_name(&args[1]), col(&args[2]), &args[3], None, None, None, None)
    };
    PieceRef::A(Rc::new(npc))
}

pub fn register() {
    registry::register("Archer", |a| create(NpcKind::Archer, a));
    registry::register("Commoner", |a| create(NpcKind::Commoner, a));
    registry::register("Noble", |a| create(NpcKind::Noble, a));
    registry::register("Rifleman", |a| create(NpcKind::Rifleman, a));
    registry::register("Wizard", |a| create(NpcKind::Wizard, a));
    registry::register("MallocArcher", |a| create(NpcKind::MallocArcher, a));
    registry::register("MallocCommoner", |a| create(NpcKind::MallocCommoner, a));
    registry::register("MallocNoble", |a| create(NpcKind::MallocNoble, a));
    registry::register("MallocRifleman", |a| create(NpcKind::MallocRifleman, a));
    registry::register("MallocWizard", |a| create(NpcKind::MallocWizard, a));
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn keys_round_trip() {
        let k = "Commoner|off|None|Hello there, stranger.";
        assert_eq!(registry::get(k).key(), k);
        let q = "Noble|off|None|Hi|Gold|Red|Bring me the chalice|Chalice";
        let n = registry::agent(q);
        assert_eq!(n.key(), q);
        assert!(n.is_a("NPC") && n.is_a("Noble"));
        let m = registry::agent("MallocWizard|on|Red|Grr");
        assert!(m.is_a("Wizard") && m.is(FIRE_RESISTANT));
        assert_eq!(m.name(), "Malloc Shaman");
    }

    #[test]
    fn turning_hostile_swaps_state() {
        let a = registry::agent("Archer|off|None|Nice day");
        let b = agentutils::agent_other_state(&a, State::Off);
        assert_eq!(b.key(), "Archer|on|None|Nice day");
        assert_eq!(b.symbol().color, Some(PALEVIOLETRED));
    }

    #[test]
    fn quest_giver_symbol_and_health() {
        // a done colour without a quest colour shows light blue
        let n = registry::agent("Commoner|off|None|x|None|Red|Waiting|Chalice");
        assert_eq!(n.symbol().color, Some(LIGHTBLUE));
        let mut g = Game::new(3);
        assert_eq!(n.change_health(&n, &mut g, 500), 1);
    }
}
