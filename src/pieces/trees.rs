//! agents/trees/*.java: trees (immobile, organic, so fire turns them to
//! stumps) and the stump.

use std::rc::Rc;

use crate::color::*;
use crate::flags::*;
use crate::game::Game;
use crate::piece::*;
use crate::registry;
use crate::symbol::Symbol;

/// A tree (agents/trees/Tree.java) or the Stump; both are ImmobileAgents.
pub struct Tree {
    pub base: Base,
    pub type_name: &'static str,
}

impl Piece for Tree {
    fn base(&self) -> &Base {
        &self.base
    }
    fn type_name(&self) -> &'static str {
        self.type_name
    }
    fn is_a(&self, class: &str) -> bool {
        class == self.type_name || class == "ImmobileAgent" || (class == "Tree" && self.type_name != "Stump")
    }
    fn key(&self) -> String {
        self.type_name.to_string()
    }
    fn as_any(&self) -> &dyn std::any::Any {
        self
    }
}

impl Agent for Tree {
    fn chance_to_hit(&self) -> i32 {
        crate::combat::INDESTRUCTIBLE
    }
    /// ImmobileAgent.changeHealth
    fn change_health(&self, _me: &ARef, _g: &mut Game, _delta: i32) -> i32 {
        100
    }
}

fn tree(type_name: &'static str, name: &str, symbol: Symbol) -> PieceRef {
    PieceRef::A(Rc::new(Tree { base: Base::nc(name, ORGANIC, symbol), type_name }))
}

pub fn register() {
    registry::register("Alder", |_| tree("Alder", "Alder Tree", Symbol::adv("Y", "&upsih;", FOREST)));
    registry::register("Cactus", |_| tree("Cactus", "Cactus", Symbol::new("&psi;", DARKOLIVEGREEN)));
    registry::register("Cypress", |_| tree("Cypress", "Cypress Tree", Symbol::adv("Y", "&upsih;", GRASS)));
    registry::register("Elm", |_| tree("Elm", "Elm Tree", Symbol::new("&#9827;", BUSHES)));
    registry::register("Fir", |_| tree("Fir", "Fir Tree", Symbol::new("&#9824;", FOREST)));
    registry::register("Hemlock", |_| tree("Hemlock", "Hemlock Tree", Symbol::new("&#9824;", BUSHES)));
    registry::register("Maple", |_| tree("Maple", "Maple Tree", Symbol::new("&#9827;", GRASS)));
    registry::register("Oak", |_| tree("Oak", "Oak Tree", Symbol::new("&#9827;", FOREST)));
    registry::register("Spruce", |_| tree("Spruce", "Spruce Tree", Symbol::new("&#9824;", GRASS)));
    registry::register("Willow", |_| tree("Willow", "Willow Tree", Symbol::adv("Y", "&upsih;", BUSHES)));
    registry::register("Stump", |_| {
        PieceRef::A(Rc::new(Tree {
            base: Base::nc("Stump", ORGANIC | PENETRABLE, Symbol::io("&#9576;", SADDLEBROWN, None, BURNTWOOD, None)),
            type_name: "Stump",
        }))
    });
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn trees() {
        let oak = registry::agent("Oak");
        assert!(oak.is_a("Tree") && oak.is_a("ImmobileAgent") && oak.is(ORGANIC));
        assert_eq!(oak.name(), "Oak Tree");
        let stump = registry::agent("Stump");
        assert!(!stump.is_a("Tree") && stump.is_a("ImmobileAgent"));
        assert_eq!(stump.key(), "Stump");
    }
}
