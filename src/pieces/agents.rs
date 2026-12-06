//! agents/*.java (to be ported)

use crate::color::*;
use crate::piece::*;
use crate::symbol::Symbol;

pub struct Paralyzed {
    pub base: Base,
    pub agent: ARef,
}
impl Paralyzed {
    pub fn new(agent: ARef) -> Paralyzed {
        Paralyzed { base: Base::nc(&agent.name(), 0, agent.symbol()), agent }
    }
}
crate::piece!(Paralyzed, "Paralyzed", |s| format!("Paralyzed|{}", crate::registry::esc(&s.agent.key())));
impl Agent for Paralyzed {}

pub struct Statue {
    pub base: Base,
    pub agent: ARef,
}
impl Statue {
    pub fn new(agent: ARef, color: Col) -> Statue {
        Statue { base: Base::new(&format!("{} Statue", agent.name()), 0, color, Symbol::new("@", GRAY)), agent }
    }
}
crate::piece!(Statue, "Statue", |s| format!("Statue|{}|{}", crate::registry::esc(&s.agent.key()), s.base.color.name()));
impl Agent for Statue {}

pub fn register() {}
