//! Reading and writing boards and players, after board/BoardReader.java,
//! BoardWriter.java, core/PlayerReader.java and PlayerWriter.java, in the
//! original JSON formats; and the saved games, which the browser kept in
//! Gears or HTML 5 storage and we keep in the state folder.

use std::path::PathBuf;

use serde_json::{json, Map, Value};

use crate::board::*;
use crate::color::NONE;
use crate::dir::MAP;
use crate::flags::*;
use crate::game::Game;
use crate::piece::*;
use crate::registry;

/// $XDG_STATE_HOME/asciiroth (never in tests).
pub fn state_dir() -> Option<PathBuf> {
    if cfg!(test) {
        return None;
    }
    let base = std::env::var_os("XDG_STATE_HOME")
        .filter(|v| !v.is_empty())
        .map(PathBuf::from)
        .or_else(|| std::env::var_os("HOME").filter(|v| !v.is_empty()).map(|h| PathBuf::from(h).join(".local/state")))
        .or_else(|| std::env::var_os("LOCALAPPDATA").filter(|v| !v.is_empty()).map(PathBuf::from))?;
    let dir = base.join("asciiroth");
    std::fs::create_dir_all(&dir).ok()?;
    Some(dir)
}

fn saves_dir() -> Option<PathBuf> {
    let d = state_dir()?.join("saves");
    std::fs::create_dir_all(&d).ok()?;
    Some(d)
}

/// A file name for a saved game's name.
pub fn stem(name: &str) -> String {
    let s: String = name.to_lowercase().chars().map(|c| if c.is_alphanumeric() { c } else { '-' }).collect();
    let s = s.split('-').filter(|p| !p.is_empty()).collect::<Vec<_>>().join("-");
    if s.is_empty() { "player".into() } else { s }
}

/// Loads the player's board: one left earlier this game, else the map.
pub fn load_board(g: &mut Game) -> Result<(), String> {
    let id = g.player.board_id.clone();
    let json = match g.player.unsaved.get(&id) {
        Some(j) => {
            log::debug!("{id} unsaved, retrieved from memory");
            j.clone()
        }
        None => {
            log::debug!("{id} never visited, retrieved from the scenario");
            crate::scenario::board(&g.player.scenario_url, &id).ok_or_else(|| format!("no map {id}"))?
        }
    };
    read_board(g, &json, true)
}

/// BoardReader.read: a board from its JSON, with the player placed on it.
pub fn read_board(g: &mut Game, json: &str, place_player: bool) -> Result<(), String> {
    let v: Value = serde_json::from_str(json).map_err(|e| e.to_string())?;
    let s = |k: &str| v.get(k).and_then(|x| x.as_str()).map(|x| x.to_string()).filter(|x| !x.is_empty());
    let n = |k: &str| v.get(k).and_then(|x| x.as_i64()).unwrap_or(-1) as i32;
    let fill = registry::terrain("Floor");
    g.board = Board::new(fill);
    g.board.music = s("music");
    g.board.outside = v.get("outside").and_then(|x| x.as_bool()).unwrap_or(false);
    g.board.scenario_name = s("name");
    g.board.creator = s("creator");
    g.board.description = s("description");
    for d in MAP {
        if let Some(id) = s(d.name()) {
            g.board.adjacent.insert(d.name().to_string(), id);
        }
    }
    let diagram = v.get("diagram").and_then(|d| d.as_array()).ok_or("no diagram")?;
    let legend = v.get("terrain").and_then(|d| d.as_object()).ok_or("no terrain legend")?;
    for y in 0..ROWS {
        let row: Vec<char> = diagram.get(y as usize).and_then(|r| r.as_str()).ok_or("short diagram")?.chars().collect();
        for x in 0..COLUMNS {
            let token = row.get(x as usize).ok_or("short row")?.to_string();
            let key = legend.get(&token).and_then(|k| k.as_str()).ok_or_else(|| format!("Token {token} not mapped to a piece"))?;
            let p = registry::try_get(key)?;
            match p {
                PieceRef::T(t) => g.set_terrain_force(Pos::new(x, y), t, true),
                _ => return Err(format!("The key {key} added as terrain, but it is not.")),
            }
        }
    }
    if let Some(pieces) = v.get("pieces").and_then(|p| p.as_array()) {
        for pj in pieces {
            let x = pj.get("x").and_then(|x| x.as_i64()).unwrap_or(-1) as i32;
            let y = pj.get("y").and_then(|x| x.as_i64()).unwrap_or(-1) as i32;
            let key = pj.get("key").and_then(|x| x.as_str()).unwrap_or("");
            let Some(cell) = g.cell_at(x, y) else { continue };
            match registry::try_get(key)? {
                PieceRef::T(_) => return Err(format!("Terrain {key} incorrectly added as item/agent piece")),
                PieceRef::I(i) => g.bag_add(cell, i),
                PieceRef::A(a) => g.set_agent(cell, a),
                PieceRef::E(e) => g.effect_add(cell, e),
            }
        }
    }
    g.board.start_x = n("startX");
    g.board.start_y = n("startY");
    g.board.start_inventory = s("startInv");
    if place_player {
        let (mut sx, mut sy) = (g.player.start_x, g.player.start_y);
        if sx == -1 && sy == -1 {
            sx = g.board.start_x;
            sy = g.board.start_y;
            if let Some(inv) = g.board.start_inventory.clone() {
                for k in inv.split(',') {
                    if let Ok(PieceRef::I(i)) = registry::try_get(k.trim()) {
                        g.bag_add_player(i);
                    }
                }
            }
        }
        if let Some(cell) = g.cell_at(sx, sy) {
            let me = g.player_ref.clone();
            if g.player_is(PARALYZED) {
                let p: ARef = std::rc::Rc::new(crate::pieces::agents::Paralyzed::new(me));
                g.set_agent(cell, p);
            } else if g.player_is(TURNED_TO_STONE) {
                let s: ARef = std::rc::Rc::new(crate::pieces::agents::Statue::new(me, NONE));
                g.set_agent(cell, s);
            } else {
                g.set_agent(cell, me);
            }
        }
    }
    g.rerender_board();
    Ok(())
}

/// BoardWriter.write(board, true)
pub fn write_board(g: &Game) -> String {
    let mut b = Map::new();
    for d in MAP {
        if let Some(id) = g.board.adjacent_board(d) {
            b.insert(d.name().into(), json!(id));
        }
    }
    b.insert("outside".into(), json!(g.board.outside));
    b.insert("startX".into(), json!(g.board.start_x));
    b.insert("startY".into(), json!(g.board.start_y));
    let mut put = |k: &str, v: &Option<String>| {
        if let Some(v) = v {
            if !v.is_empty() {
                b.insert(k.into(), json!(v));
            }
        }
    };
    put("startInv", &g.board.start_inventory);
    put("music", &g.board.music);
    put("name", &g.board.scenario_name);
    put("creator", &g.board.creator);
    put("description", &g.board.description);
    let mut legend: Vec<(String, String)> = Vec::new();
    let mut code = 35u32; // skipping the " character
    let mut rows = Vec::new();
    let mut pieces = Vec::new();
    for y in 0..ROWS {
        let mut row = String::new();
        for x in 0..COLUMNS {
            let p = Pos::new(x, y);
            let cell = g.cell(p);
            let key = cell.terrain.key();
            let sym = match legend.iter().find(|(_, k)| *k == key) {
                Some((s, _)) => s.clone(),
                None => {
                    let mut c = char::from_u32(code).unwrap_or('?');
                    code += 1;
                    if c == '\\' {
                        c = char::from_u32(code).unwrap_or('?');
                        code += 1;
                    }
                    legend.push((c.to_string(), key));
                    c.to_string()
                }
            };
            row.push_str(&sym);
            for e in &cell.bag.entries {
                for _ in 0..e.count {
                    pieces.push(json!({"x": x, "y": y, "key": e.piece.key()}));
                }
            }
            if let Some(a) = &cell.agent {
                if a.not(PLAYER) {
                    pieces.push(json!({"x": x, "y": y, "key": a.key()}));
                }
            }
        }
        rows.push(json!(row));
    }
    b.insert("diagram".into(), Value::Array(rows));
    let mut lg = Map::new();
    for (s, k) in legend {
        lg.insert(s, json!(k));
    }
    b.insert("terrain".into(), Value::Object(lg));
    b.insert("pieces".into(), Value::Array(pieces));
    Value::Object(b).to_string()
}

/// PlayerWriter.write; the ammunition held in weapons is kept too.
pub fn write_player(g: &Game) -> Value {
    let cur = g.current();
    let mut bag = Vec::new();
    for e in &g.player.bag.bag.entries {
        if e.piece.is_a("EmptyHanded") {
            continue;
        }
        let mut o = Map::new();
        o.insert("key".into(), json!(e.piece.key()));
        o.insert("count".into(), json!(e.count));
        if e.ammo > 0 {
            o.insert("ammo".into(), json!(e.ammo));
        }
        if g.player.bag.is_selected(&e.piece) {
            o.insert("selected".into(), json!(true));
        }
        bag.push(Value::Object(o));
    }
    json!({
        "name": g.player.name,
        "base": g.player.scenario_url,
        "url": g.player.board_id,
        "health": g.health(),
        "x": cur.x,
        "y": cur.y,
        "flags": g.player_flags(),
        "bag": bag,
    })
}

/// PlayerReader.read
pub fn read_player(g: &mut Game, v: &Value) -> Result<(), String> {
    let s = |k: &str| v.get(k).and_then(|x| x.as_str()).unwrap_or("").to_string();
    let n = |k: &str| v.get(k).and_then(|x| x.as_i64()).unwrap_or(-1) as i32;
    g.reset_player(&s("name"), &s("base"), &s("url"), n("x"), n("y"));
    g.set_health(n("health").clamp(0, crate::player::MAX_HEALTH));
    let flags = v.get("flags").and_then(|x| x.as_u64()).unwrap_or(0) as u32;
    g.player_add(flags);
    if let Some(bag) = v.get("bag").and_then(|b| b.as_array()) {
        for (i, e) in bag.iter().enumerate() {
            let key = e.get("key").and_then(|k| k.as_str()).ok_or("bag entry without key")?;
            let item = registry::try_get(key)?.item();
            let count = e.get("count").and_then(|c| c.as_i64()).unwrap_or(1);
            for _ in 0..count {
                g.bag_add_player(item.clone());
            }
            if let Some(a) = e.get("ammo").and_then(|c| c.as_i64()) {
                if let Some(j) = g.player.bag.bag.find(&item) {
                    g.player.bag.bag.entries[j].ammo += a as i32;
                }
            }
            if e.get("selected").and_then(|s| s.as_bool()).unwrap_or(false) {
                if let Some(sel) = g.player.bag.bag.get(i as i32 + 1) {
                    g.player.bag.selected = sel;
                }
            }
        }
    }
    Ok(())
}

/// The saved game as a document: the player and every board visited.
pub fn save_doc(g: &mut Game, name: &str) -> Result<String, String> {
    let id = g.player.board_id.clone();
    let cur = write_board(g);
    g.player.unsaved.insert(id, cur);
    g.player.name = name.trim().to_string();
    let mut boards = Map::new();
    for (k, v) in &g.player.unsaved {
        boards.insert(k.clone(), serde_json::from_str(v).map_err(|e| e.to_string())?);
    }
    let doc = json!({
        "game": "The Tombs of Asciiroth",
        "player": write_player(g),
        "boards": Value::Object(boards),
    });
    serde_json::to_string(&doc).map_err(|e| e.to_string())
}

/// Saves the game under a name in the state folder.
pub fn save_game(g: &mut Game, name: &str) -> Result<(), String> {
    let dir = saves_dir().ok_or("no state folder")?;
    let text = save_doc(g, name)?;
    let path = dir.join(format!("{}.json", stem(name)));
    let tmp = path.with_extension("tmp");
    std::fs::write(&tmp, text).map_err(|e| e.to_string())?;
    std::fs::rename(&tmp, &path).map_err(|e| e.to_string())?;
    log::info!("saved {}", path.display());
    Ok(())
}

pub fn load_game(g: &mut Game, name: &str) -> Result<(), String> {
    let dir = saves_dir().ok_or("no state folder")?;
    let path = dir.join(format!("{}.json", stem(name)));
    let text = std::fs::read_to_string(&path).map_err(|e| e.to_string())?;
    load_game_from(g, &text)
}

pub fn load_game_from(g: &mut Game, text: &str) -> Result<(), String> {
    let doc: Value = serde_json::from_str(text).map_err(|e| e.to_string())?;
    read_player(g, doc.get("player").ok_or("no player")?)?;
    if let Some(boards) = doc.get("boards").and_then(|b| b.as_object()) {
        for (k, v) in boards {
            g.player.unsaved.insert(k.clone(), v.to_string());
        }
    }
    Ok(())
}

/// The names of the saved games, newest first.
pub fn saved_games() -> Vec<String> {
    let Some(dir) = saves_dir() else { return Vec::new() };
    let mut v: Vec<(std::time::SystemTime, String)> = Vec::new();
    if let Ok(rd) = std::fs::read_dir(dir) {
        for e in rd.flatten() {
            let p = e.path();
            if p.extension().map(|x| x == "json").unwrap_or(false) {
                let t = e.metadata().and_then(|m| m.modified()).unwrap_or(std::time::UNIX_EPOCH);
                let name = std::fs::read_to_string(&p)
                    .ok()
                    .and_then(|s| serde_json::from_str::<Value>(&s).ok())
                    .and_then(|d| d.pointer("/player/name").and_then(|n| n.as_str()).map(|s| s.to_string()))
                    .unwrap_or_else(|| p.file_stem().unwrap().to_string_lossy().to_string());
                v.push((t, name));
            }
        }
    }
    v.sort_by(|a, b| b.0.cmp(&a.0));
    v.into_iter().map(|x| x.1).collect()
}

pub fn delete_game(name: &str) {
    if let Some(dir) = saves_dir() {
        let _ = std::fs::remove_file(dir.join(format!("{}.json", stem(name))));
    }
}
