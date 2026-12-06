//! terrain/TerrainUtils.java

use crate::board::{COLUMNS, ROWS};
use crate::dir::{Dir, ADJ};
use crate::game::Game;
use crate::piece::*;
use crate::registry;
use crate::state::State;

/// TerrainUtils.removeDecorator: every cell whose terrain equals this
/// decorator goes back to the terrain inside it.
pub fn remove_decorator(g: &mut Game, decorator: &TRef) {
    g.visit_all(|g, p| {
        let t = g.terrain(p);
        if decorator.equals(&t) {
            if let Some(inner) = t.proxied() {
                g.set_terrain_force(p, inner, true);
            }
        }
    });
}

/// TerrainUtils.getTerrainWithReverseDirection
pub fn terrain_with_reverse_direction(g: &Game, cell: Pos, dir: Dir) -> TRef {
    let key = g.terrain(cell).key();
    let parts: Vec<&str> = key.splitn(2, dir.name()).collect();
    let key = format!("{}{}{}", parts[0], dir.reverse().name(), parts.get(1).unwrap_or(&""));
    registry::terrain(&key)
}

/// TerrainUtils.getCellOnOppositeSide: the wrap-around cell across the board.
pub fn cell_on_opposite_side(g: &Game, cell: Pos, d: Dir) -> Option<Pos> {
    if cell.y == 0 || cell.y == ROWS - 1 {
        if d.is_northerly() {
            return g.cell_at(cell.x, ROWS - 1);
        } else if d.is_southerly() {
            return g.cell_at(cell.x, 0);
        } else if d.is_easterly() {
            return g.cell_at(0, cell.y);
        } else if d.is_westerly() {
            return g.cell_at(COLUMNS - 1, cell.y);
        }
    } else if d.is_easterly() {
        return g.cell_at(0, cell.y);
    } else if d.is_westerly() {
        return g.cell_at(COLUMNS - 1, cell.y);
    } else if d.is_northerly() {
        return g.cell_at(cell.x, ROWS - 1);
    } else if d.is_southerly() {
        return g.cell_at(cell.x, 0);
    }
    None
}

pub fn random_direction(g: &Game) -> Dir {
    ADJ[g.rand(8) as usize]
}

pub fn random_cell(g: &Game, cells: &[Pos]) -> Option<Pos> {
    if cells.is_empty() { None } else { Some(cells[g.rand(cells.len() as u32) as usize]) }
}

/// TerrainUtils.toggleCellState: on becomes off and off on, unless an agent
/// stands there.
pub fn toggle_cell_state(g: &mut Game, cell: Pos, terrain: &TRef, state: State) {
    if g.agent(cell).is_none() {
        let other = terrain_other_state(terrain, state);
        g.set_terrain_force(cell, other, false);
    }
}

pub fn terrain_other_state(terrain: &TRef, state: State) -> TRef {
    let key = terrain.key();
    let key = if state.is_on() {
        registry::replace_word(&key, "on", "off")
    } else {
        registry::replace_word(&key, "off", "on")
    };
    registry::terrain(&key)
}
