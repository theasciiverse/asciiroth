//! items/*.java (to be ported)

use std::rc::Rc;

use crate::color::*;
use crate::piece::*;
use crate::registry;
use crate::symbol::Symbol;

pub struct EmptyHanded {
    pub base: Base,
}
crate::piece!(EmptyHanded, "EmptyHanded");
impl Item for EmptyHanded {}

pub fn register() {
    registry::register("EmptyHanded", |_| PieceRef::I(Rc::new(EmptyHanded { base: Base::nc("Empty-Handed", 0, Symbol::new("&emsp;", WHITE)) })));
}
