//! board/Board.java and board/Cell.java data: a 40x25 grid of cells, each
//! with terrain, an agent, a bag of items and a bag of effects, plus the list
//! of animated pieces the frame loop walks.

use std::collections::HashMap;

use crate::bag::Bag;
use crate::color::Col;
use crate::piece::*;

pub const COLUMNS: i32 = 40;
pub const ROWS: i32 = 25;

pub struct CellData {
    pub terrain: TRef,
    pub agent: Option<ARef>,
    pub bag: Bag<dyn Item>,
    pub effects: Bag<dyn Effect>,
    pub visited: i32,
    pub meat: i32,
}

/// AnimationProxy: an animated piece at a place, with its frame counter.
pub struct AnimProxy {
    pub id: u64,
    pub x: i32,
    pub y: i32,
    pub frame: i32,
    pub piece: PieceRef,
}

pub struct Board {
    pub cells: Vec<CellData>,
    pub animated: Vec<AnimProxy>,
    pub adjacent: HashMap<String, String>,
    pub player_x: i32,
    pub player_y: i32,
    pub outside: bool,
    pub scenario_name: Option<String>,
    pub creator: Option<String>,
    pub description: Option<String>,
    pub visit_count: i32,
    pub start_inventory: Option<String>,
    pub start_x: i32,
    pub start_y: i32,
    pub music: Option<String>,
    pub next_anim_id: u64,
}

impl Board {
    pub fn new(fill: TRef) -> Board {
        let mut cells = Vec::with_capacity((COLUMNS * ROWS) as usize);
        for _ in 0..COLUMNS * ROWS {
            cells.push(CellData {
                terrain: fill.clone(),
                agent: None,
                bag: Bag::new(),
                effects: Bag::new(),
                visited: 0,
                meat: 0,
            });
        }
        Board {
            cells,
            animated: Vec::new(),
            adjacent: HashMap::new(),
            player_x: -1,
            player_y: -1,
            outside: false,
            scenario_name: None,
            creator: None,
            description: None,
            visit_count: 0,
            start_inventory: None,
            start_x: -1,
            start_y: -1,
            music: None,
            next_anim_id: 1,
        }
    }
    pub fn in_bounds(p: Pos) -> bool {
        p.x >= 0 && p.x < COLUMNS && p.y >= 0 && p.y < ROWS
    }
    pub fn idx(p: Pos) -> usize {
        (p.y * COLUMNS + p.x) as usize
    }
    pub fn cell(&self, p: Pos) -> &CellData {
        &self.cells[Board::idx(p)]
    }
    pub fn cell_mut(&mut self, p: Pos) -> &mut CellData {
        &mut self.cells[Board::idx(p)]
    }
    pub fn add_animated(&mut self, x: i32, y: i32, piece: PieceRef, frame: i32) {
        let id = self.next_anim_id;
        self.next_anim_id += 1;
        self.animated.push(AnimProxy { id, x, y, frame, piece });
    }
    pub fn remove_animated(&mut self, x: i32, y: i32, piece: &PieceRef) {
        if let Some(i) = self.animated.iter().position(|a| a.x == x && a.y == y && a.piece.ptr_eq(piece)) {
            self.animated.remove(i);
        }
    }
    pub fn move_animated(&mut self, fx: i32, fy: i32, piece: &PieceRef, tx: i32, ty: i32) {
        if let Some(a) = self.animated.iter_mut().find(|a| a.x == fx && a.y == fy && a.piece.ptr_eq(piece)) {
            a.x = tx;
            a.y = ty;
        }
    }
    pub fn adjacent_board(&self, dir: crate::dir::Dir) -> Option<String> {
        self.adjacent.get(dir.name()).cloned().filter(|s| !s.is_empty())
    }
}

/// What a cell looks like right now: the BoardView's td.
#[derive(Clone, Debug, PartialEq)]
pub struct Rendered {
    pub ch: String,
    pub fg: Option<Col>,
    pub bg: Option<Col>,
}

impl Default for Rendered {
    fn default() -> Self {
        Rendered { ch: " ".into(), fg: None, bg: None }
    }
}
