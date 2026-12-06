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

pub fn register() {
    registry::register("Floor", |_| {
        PieceRef::T(Rc::new(Floor {
            base: Base::nc("Floor", TRAVERSABLE | PENETRABLE, Symbol::io("&#183;", VERYBLACK, Some(BLACK), BUILDING_FLOOR, Some(BUILDING_FLOOR))),
        }))
    });
}
