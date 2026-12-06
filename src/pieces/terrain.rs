//! terrain/*.java (to be ported)

use std::rc::Rc;

use crate::color::*;
use crate::flags::*;
use crate::piece::*;
use crate::registry;
use crate::symbol::Symbol;

pub struct Floor {
    pub base: Base,
}
crate::piece!(Floor, "Floor");
impl Terrain for Floor {}

pub struct Wall {
    pub base: Base,
}
crate::piece!(Wall, "Wall");
impl Terrain for Wall {}

pub fn register() {
    registry::register("Floor", |_| {
        PieceRef::T(Rc::new(Floor {
            base: Base::nc("Floor", TRAVERSABLE | PENETRABLE, Symbol::io("&#183;", VERYBLACK, Some(BLACK), BUILDING_FLOOR, Some(BUILDING_FLOOR))),
        }))
    });
    registry::register("Wall", |_| {
        PieceRef::T(Rc::new(Wall { base: Base::nc("Wall", 0, Symbol::io("#", BUILDING_WALL, Some(BUILDING_WALL), BUILDING_WALL, Some(BUILDING_WALL))) }))
    });
}
