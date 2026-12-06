//! terrain/grasses/*.java: grass and its kinds, all plain terrain you walk
//! through.

use crate::color::*;
use crate::flags::*;
use crate::piece::*;
use crate::pieces::terrain2::Plain;
use crate::registry;
use crate::symbol::Symbol;

fn grass(tn: &'static str, name: &str, symbol: Symbol) -> PieceRef {
    let mut p = Plain::new(tn, name, TRAVERSABLE | PENETRABLE, symbol);
    p.parents = &["Grass"];
    PieceRef::T(std::rc::Rc::new(p))
}

pub fn register() {
    registry::register("Grass", |_| {
        PieceRef::T(std::rc::Rc::new(Plain::new("Grass", "Grass", TRAVERSABLE | PENETRABLE, Symbol::bg("&emsp;", NONE, Some(GRASS)))))
    });
    registry::register("BeachGrass", |_| grass("BeachGrass", "Beach Grass", Symbol::bg("&#8230;", DARKKHAKI, Some(SAND))));
    registry::register("BunchGrass", |_| grass("BunchGrass", "Bunch Grass", Symbol::bg("&#8230;", FOREST, Some(GRASS))));
    // "Scrum" is the Java's name for scrub
    registry::register("Scrub", |_| grass("Scrub", "Scrum", Symbol::bg("&#8230;", BUSHES, Some(SAND))));
    registry::register("SwampGrass", |_| grass("SwampGrass", "Swamp Grass", Symbol::bg("&#8230;", GRASS, Some(BUSHES))));
    registry::register("TallGrass", |_| grass("TallGrass", "Tall Grass", Symbol::bg("&#8230;", BUSHES, Some(GRASS))));
}
