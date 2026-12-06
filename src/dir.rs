//! Directions, after core/Direction.java. `Dir::None` also stands in for the
//! Java null direction (landing on a board).

#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
pub enum Dir {
    None,
    North,
    South,
    East,
    West,
    NorthWest,
    NorthEast,
    SouthWest,
    SouthEast,
    Up,
    Down,
}

use Dir::*;

/// Direction.getAdjacentDirections(), clockwise from north.
pub const ADJ: [Dir; 8] = [North, NorthEast, East, SouthEast, South, SouthWest, West, NorthWest];
/// Direction.getMapDirections()
pub const MAP: [Dir; 6] = [North, South, East, West, Up, Down];

impl Dir {
    pub fn name(self) -> &'static str {
        match self {
            None => "none",
            North => "north",
            South => "south",
            East => "east",
            West => "west",
            NorthWest => "northwest",
            NorthEast => "northeast",
            SouthWest => "southwest",
            SouthEast => "southeast",
            Up => "up",
            Down => "down",
        }
    }
    pub fn by_name(s: &str) -> Option<Dir> {
        [None, North, South, East, West, NorthWest, NorthEast, SouthWest, SouthEast, Up, Down]
            .into_iter()
            .find(|d| d.name() == s || caps(d.name()) == s)
    }
    pub fn dx(self) -> i32 {
        match self {
            East | NorthEast | SouthEast => 1,
            West | NorthWest | SouthWest => -1,
            _ => 0,
        }
    }
    pub fn dy(self) -> i32 {
        match self {
            North | NorthEast | NorthWest => -1,
            South | SouthEast | SouthWest => 1,
            _ => 0,
        }
    }
    pub fn reverse(self) -> Dir {
        match self {
            None => None,
            North => South,
            South => North,
            East => West,
            West => East,
            NorthWest => SouthEast,
            NorthEast => SouthWest,
            SouthWest => NorthEast,
            SouthEast => NorthWest,
            Up => Down,
            Down => Up,
        }
    }
    pub fn is_diagonal(self) -> bool {
        matches!(self, NorthEast | NorthWest | SouthEast | SouthWest)
    }
    pub fn is_vertical(self) -> bool {
        matches!(self, Up | Down)
    }
    pub fn is_north_south(self) -> bool {
        matches!(self, North | South)
    }
    pub fn is_east_west(self) -> bool {
        matches!(self, East | West)
    }
    pub fn is_northerly(self) -> bool {
        matches!(self, NorthWest | North | NorthEast)
    }
    pub fn is_southerly(self) -> bool {
        matches!(self, SouthWest | South | SouthEast)
    }
    pub fn is_westerly(self) -> bool {
        matches!(self, NorthWest | West | SouthWest)
    }
    pub fn is_easterly(self) -> bool {
        matches!(self, NorthEast | East | SouthEast)
    }
    /// Index in ADJ, for turning left and right.
    pub fn adj_index(self) -> Option<usize> {
        ADJ.iter().position(|d| *d == self)
    }
}

fn caps(s: &str) -> String {
    let mut c = s.chars();
    match c.next() {
        Some(f) => f.to_uppercase().collect::<String>() + c.as_str(),
        Option::None => String::new(),
    }
}
