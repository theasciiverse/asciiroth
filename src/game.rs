//! The game, after core/Game.java with the cell operations of board/Cell.java,
//! the board walks of board/Board.java, the event bus of event/Events.java and
//! the keyboard handling of ui/InputManager.java. Every piece handler gets
//! `&mut Game`; the Java reached the same state through singletons.

use std::cell::Cell as StdCell;
use std::collections::HashMap;
use std::rc::Rc;
use std::sync::atomic::{AtomicBool, Ordering};

use crate::agentutils::{self, Targeting};
use crate::bag::Bag;
use crate::board::*;
use crate::color::{self, Col};
use crate::dir::{Dir, ADJ};
use crate::flags::*;
use crate::piece::*;
use crate::player::{PlayerAgent, PlayerBag, MAX_HEALTH};
use crate::registry;
use crate::symbol::Symbol;

static EXTENDED_FONTS: AtomicBool = AtomicBool::new(false);
pub fn extended_fonts() -> bool {
    EXTENDED_FONTS.load(Ordering::Relaxed)
}
pub fn set_extended_fonts(on: bool) {
    EXTENDED_FONTS.store(on, Ordering::Relaxed)
}

/// Milliseconds between animation frames (AnimationManager.period).
pub const FRAME_MS: f64 = 80.0;

/// Which layer of a cell a rerender replaces (Cell.getCurrentSymbol's piece).
#[derive(Clone, Copy, Debug, PartialEq)]
pub enum Layer {
    Terrain,
    Item,
    Effect { above: bool },
    Agent,
}

/// A message shown beside a cell (CellMessagePanel).
#[derive(Clone, Debug)]
pub struct CellMsg {
    pub pos: Pos,
    pub shown: Vec<String>,
    pub list: Vec<String>,
    pub timeout: f64,
}

/// The dialogs that pause the game (DialogManager's stack).
#[derive(Clone, Debug, PartialEq)]
pub enum Dialog {
    /// Modal messages near the player, closed with Enter or Esc.
    Modal(Vec<String>),
    /// A page of text (help, about, a scenario's win or death page).
    Page { title: String, text: String, game_over: bool },
    MainMenu { sel: usize },
    NewGame { name: String, sel: usize, field: usize, error: Option<String> },
    LoadGame { sel: usize, names: Vec<String> },
    SaveGame { name: String, error: Option<String> },
    ConfirmDelete { name: String },
    ConfirmQuit,
    Error(String),
    Loading,
}

/// A key, as InputManager saw it.
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum Key {
    Char(char),
    Up,
    Down,
    Left,
    Right,
    /// The number pad, 1 to 9 (Home, End, PgUp, PgDn and arrows count too).
    Num(u8),
    Enter,
    Esc,
    F(u8),
}

#[derive(Default)]
pub struct Input {
    pub key: Option<Key>,
    pub special: bool,
    pub processed: bool,
    pub throw: bool,
    pub limited: bool,
}

/// A board change waiting for the board's effects to finish (loadingTimer).
#[derive(Clone, Debug)]
pub enum Pending {
    Teleport { board: String, x: i32, y: i32 },
    OffBoard { url: String, dir: Dir },
    Save { name: String, quit: bool },
}

pub struct PlayerState {
    pub name: String,
    pub scenario_url: String,
    pub board_id: String,
    pub start_x: i32,
    pub start_y: i32,
    pub unsaved: HashMap<String, String>,
    pub bag: PlayerBag,
}

pub struct Game {
    pub board: Board,
    pub pa: Rc<PlayerAgent>,
    pub player_ref: ARef,
    pub player: PlayerState,
    pub display: Vec<Rendered>,
    pub msgs: Vec<CellMsg>,
    pub modal: Vec<String>,
    pub dialogs: Vec<Dialog>,
    pub input: Input,
    pub pending: Option<Pending>,
    pub in_progress: bool,
    pub running: bool,
    pub now: f64,
    pub last_frame: f64,
    pub frames: u64,
    pub rng: StdCell<u64>,
    /// The win flash: frames of random background colour still to show.
    pub flash: Option<(i32, bool, String)>,
    pub flash_bg: Option<Col>,
    pub quit: bool,
    /// Width of a board cell on screen, for placing messages.
    pub cell_w: i32,
    pub log_events: bool,
    pub page_scroll: usize,
}

impl Game {
    pub fn new(seed: u64) -> Game {
        let pa = Rc::new(PlayerAgent::new());
        let player_ref: ARef = pa.clone();
        let fill = registry::terrain("Floor");
        Game {
            board: Board::new(fill),
            pa,
            player_ref,
            player: PlayerState {
                name: String::new(),
                scenario_url: String::new(),
                board_id: String::new(),
                start_x: -1,
                start_y: -1,
                unsaved: HashMap::new(),
                bag: PlayerBag::new(),
            },
            display: vec![Rendered::default(); (COLUMNS * ROWS) as usize],
            msgs: Vec::new(),
            modal: Vec::new(),
            dialogs: Vec::new(),
            input: Input { processed: true, ..Default::default() },
            pending: None,
            in_progress: false,
            running: false,
            now: 0.0,
            last_frame: 0.0,
            frames: 0,
            rng: StdCell::new(seed.max(1)),
            flash: None,
            flash_bg: None,
            quit: false,
            cell_w: 2,
            log_events: true,
            page_scroll: 0,
        }
    }

    /// Random.nextInt(n)
    pub fn rand(&self, n: u32) -> u32 {
        if n == 0 {
            return 0;
        }
        let mut x = self.rng.get();
        x ^= x << 13;
        x ^= x >> 7;
        x ^= x << 17;
        self.rng.set(x);
        ((x >> 33) % n as u64) as u32
    }

    // -----------------------------------------------------------------------
    // Cells

    pub fn cell(&self, p: Pos) -> &CellData {
        self.board.cell(p)
    }
    pub fn terrain(&self, p: Pos) -> TRef {
        self.board.cell(p).terrain.clone()
    }
    /// Cell.getApparentTerrain: the terrain inside a decorator.
    pub fn apparent_terrain(&self, p: Pos) -> TRef {
        let t = self.terrain(p);
        t.proxied().unwrap_or(t)
    }
    pub fn agent(&self, p: Pos) -> Option<ARef> {
        self.board.cell(p).agent.clone()
    }
    pub fn bag_empty(&self, p: Pos) -> bool {
        self.board.cell(p).bag.is_empty()
    }
    pub fn has_no_effects(&self, p: Pos) -> bool {
        self.board.cell(p).effects.is_empty()
    }
    pub fn contains_meat(&self, p: Pos) -> bool {
        self.board.cell(p).meat > 0
    }
    pub fn visited(&self, p: Pos) -> i32 {
        self.board.cell(p).visited
    }
    pub fn is_outside(&self) -> bool {
        self.board.outside
    }
    /// Board.getCellAt
    pub fn cell_at(&self, x: i32, y: i32) -> Option<Pos> {
        let p = Pos::new(x, y);
        if Board::in_bounds(p) { Some(p) } else { None }
    }
    /// Cell.getAdjacentCell: None off the board and for up and down.
    pub fn adjacent(&self, p: Pos, dir: Dir) -> Option<Pos> {
        if dir == Dir::None || dir.is_vertical() {
            return None;
        }
        self.cell_at(p.x + dir.dx(), p.y + dir.dy())
    }
    /// Cell.getAdjacentCells(null)
    pub fn adjacent_cells(&self, p: Pos) -> Vec<Pos> {
        ADJ.iter().filter_map(|d| self.adjacent(p, *d)).collect()
    }
    /// Cell.getAdjacentCells(filter): the filter gets the direction from p.
    pub fn adjacent_cells_with(&self, p: Pos, mut f: impl FnMut(&Game, Pos, Dir) -> bool) -> Vec<Pos> {
        ADJ.iter().filter_map(|d| self.adjacent(p, *d).filter(|c| f(self, *c, *d))).collect()
    }
    /// Board.getCurrentCell: where the player is.
    pub fn current(&self) -> Pos {
        Pos::new(self.board.player_x, self.board.player_y)
    }
    pub fn contains_player(&self, p: Pos) -> bool {
        p == self.current()
    }

    fn anim_frame_seed(&self, random_seed: bool) -> i32 {
        if random_seed { self.rand(100) as i32 } else { 0 }
    }

    /// Cell.setAgent
    pub fn set_agent(&mut self, p: Pos, agent: ARef) {
        if let Some(old) = self.agent(p) {
            self.remove_agent(p, &old);
        }
        self.board.cell_mut(p).agent = Some(agent.clone());
        if agent.is_animated() {
            let f = self.anim_frame_seed(agent.random_seed());
            self.board.add_animated(p.x, p.y, PieceRef::A(agent.clone()), f);
        }
        if agent.is(PLAYER) {
            self.board.player_x = p.x;
            self.board.player_y = p.y;
            let v = self.board.visit_count;
            self.board.visit_count += 1;
            self.board.cell_mut(p).visited = v;
        }
        self.cell_changed(p);
    }
    /// Cell.removeAgent: empties the cell, and stops the given agent's animation.
    pub fn remove_agent(&mut self, p: Pos, agent: &ARef) {
        if agent.is_animated() {
            self.board.remove_animated(p.x, p.y, &PieceRef::A(agent.clone()));
        }
        self.board.cell_mut(p).agent = None;
        self.cell_changed(p);
    }
    /// Cell.removeAgent(cell.getAgent())
    pub fn clear_agent(&mut self, p: Pos) {
        if let Some(a) = self.agent(p) {
            self.remove_agent(p, &a);
        }
    }
    /// Cell.moveAgentTo
    pub fn move_agent_to(&mut self, from: Pos, to: Pos, agent: Option<ARef>) {
        if let Some(agent) = agent {
            self.board.cell_mut(from).agent = None;
            self.board.cell_mut(to).agent = Some(agent.clone());
            if agent.is_animated() {
                self.board.move_animated(from.x, from.y, &PieceRef::A(agent.clone()), to.x, to.y);
            }
            if agent.is(PLAYER) {
                self.board.player_x = to.x;
                self.board.player_y = to.y;
                let v = self.board.visit_count;
                self.board.visit_count += 1;
                self.board.cell_mut(to).visited = v;
            }
        }
        self.cell_changed(from);
        self.cell_changed(to);
    }

    /// Cell.setTerrain(newTerrain)
    pub fn set_terrain(&mut self, p: Pos, t: TRef) {
        self.set_terrain_force(p, t, false)
    }
    /// Cell.setTerrain(newTerrain, forceProxyReplace): a decorator stays on
    /// the cell and wraps the new terrain, unless forced or the new one is
    /// itself a decorator.
    pub fn set_terrain_force(&mut self, p: Pos, new: TRef, force: bool) {
        let old = self.terrain(p);
        let mut new = new;
        if !force && old.is_a("TerrainProxy") && !new.is_a("TerrainProxy") {
            new = registry::cache_terrain(old.proxy(new));
        }
        if old.is_animated() {
            self.board.remove_animated(p.x, p.y, &PieceRef::T(old.clone()));
        }
        if old.is_a("TerrainProxy") {
            if let Some(inner) = old.proxied() {
                if inner.is_animated() {
                    self.board.remove_animated(p.x, p.y, &PieceRef::T(inner));
                }
            }
        }
        if new.is_animated() {
            let f = self.anim_frame_seed(new.random_seed());
            self.board.add_animated(p.x, p.y, PieceRef::T(new.clone()), f);
        }
        if new.is_a("TerrainProxy") {
            if let Some(inner) = new.proxied() {
                if inner.is_animated() {
                    let f = self.anim_frame_seed(inner.random_seed());
                    self.board.add_animated(p.x, p.y, PieceRef::T(inner), f);
                }
            }
        }
        self.board.cell_mut(p).terrain = new;
        self.cell_changed(p);
    }

    /// ItemBag.add
    pub fn bag_add(&mut self, p: Pos, item: IRef) {
        self.board.cell_mut(p).bag.add(item.clone());
        self.item_added(p, &item);
    }
    /// ItemBag.add(index, item)
    pub fn bag_add_at(&mut self, p: Pos, index: usize, item: IRef) {
        self.board.cell_mut(p).bag.add_at(index, item.clone());
        self.item_added(p, &item);
    }
    fn item_added(&mut self, p: Pos, item: &IRef) {
        if item.is(MEAT) {
            self.board.cell_mut(p).meat += 1;
        } else if item.is_animated() {
            let f = self.anim_frame_seed(item.random_seed());
            self.board.add_animated(p.x, p.y, PieceRef::I(item.clone()), f);
        }
        self.cell_changed(p);
    }
    /// ItemBag.remove
    pub fn bag_remove(&mut self, p: Pos, item: &IRef) {
        self.board.cell_mut(p).bag.remove(item);
        if item.is(MEAT) {
            self.board.cell_mut(p).meat -= 1;
        } else if item.is_animated() {
            self.board.remove_animated(p.x, p.y, &PieceRef::I(item.clone()));
        }
        self.cell_changed(p);
    }
    pub fn bag_get(&self, p: Pos, index: i32) -> Option<IRef> {
        self.board.cell(p).bag.get(index)
    }

    /// EffectBag.add
    pub fn effect_add(&mut self, p: Pos, e: ERef) {
        self.board.cell_mut(p).effects.add(e.clone());
        self.effect_added(p, &e);
        self.cell_changed(p);
    }
    /// EffectBag.add(index, effect)
    pub fn effect_add_at(&mut self, p: Pos, index: usize, e: ERef) {
        self.board.cell_mut(p).effects.add_at(index, e.clone());
        self.effect_added(p, &e);
        self.cell_changed(p);
    }
    /// EffectBag.addInFlightItem: underneath, and no redraw.
    pub fn add_in_flight(&mut self, p: Pos, e: ERef) {
        self.board.cell_mut(p).effects.add_at(0, e.clone());
        self.effect_added(p, &e);
    }
    fn effect_added(&mut self, p: Pos, e: &ERef) {
        if e.is_animated() {
            let f = self.anim_frame_seed(e.random_seed());
            self.board.add_animated(p.x, p.y, PieceRef::E(e.clone()), f);
        }
    }
    /// EffectBag.remove
    pub fn effect_remove(&mut self, p: Pos, e: &ERef) {
        self.board.cell_mut(p).effects.remove(e);
        if e.is_animated() {
            self.board.remove_animated(p.x, p.y, &PieceRef::E(e.clone()));
        }
        self.cell_changed(p);
    }
    /// EffectBag.moveEffectTo
    pub fn move_effect_to(&mut self, from: Pos, to: Pos, e: &ERef) {
        self.board.move_animated(from.x, from.y, &PieceRef::E(e.clone()), to.x, to.y);
        self.board.cell_mut(from).effects.remove(e);
        self.cell_changed(from);
        self.board.cell_mut(to).effects.add_at(0, e.clone());
        self.cell_changed(to);
    }
    pub fn effects(&self, p: Pos) -> Vec<ERef> {
        self.board.cell(p).effects.entries.iter().map(|e| e.piece.clone()).collect()
    }
    pub fn items(&self, p: Pos) -> Vec<IRef> {
        self.board.cell(p).bag.entries.iter().map(|e| e.piece.clone()).collect()
    }

    /// Cell.onSteppedOn: every item in the cell is stepped on.
    pub fn on_stepped_on(&mut self, ev: &mut Event, cell: Pos, agent: &ARef) {
        for item in self.items(cell) {
            item.on_stepped_on(&item, self, ev, cell, agent);
        }
    }

    /// Cell.canEnter(agentLoc, agent, dir, targetPlayer)
    pub fn can_enter_cell(&self, cell: Pos, agent_loc: Pos, agent: &ARef, dir: Dir, target_player: bool) -> bool {
        if !agent.agent_can_enter(agent, self, dir, agent_loc, cell) {
            return false;
        }
        if let Some(a) = self.agent(cell) {
            if !(a.is(PLAYER) && target_player) {
                return false;
            }
        }
        let t = self.terrain(cell);
        t.can_enter(&t, self, agent, cell, dir)
    }

    /// Cell.openContainer: an Open effect, then the cell becomes `terrain`;
    /// when the effect ends the items appear, or "The chest is empty".
    pub fn open_container(&mut self, p: Pos, name: &str, item: Option<IRef>, count: i32, terrain: &str) {
        let name = name.to_string();
        let e: ERef = Rc::new(crate::pieces::effects::Open::new(Box::new(move |g: &mut Game, cell: Pos| {
            match &item {
                Some(item) => {
                    for _ in 0..count {
                        g.bag_add(cell, item.clone());
                    }
                }
                None => g.message(cell, &format!("The {name} is empty")),
            }
        })));
        self.effect_add(p, e);
        let t = registry::terrain(terrain);
        self.set_terrain(p, t);
    }

    /// Cell.explosion: fire here and in every adjacent cell the player could enter.
    pub fn explosion(&mut self, p: Pos) {
        let fire = registry::effect("Fire");
        let player = self.player_ref.clone();
        let cells: Vec<(Pos, Dir)> = ADJ.iter().filter_map(|d| self.adjacent(p, *d).map(|c| (c, *d))).collect();
        for (c, d) in cells {
            let t = self.terrain(c);
            if t.can_enter(&t, self, &player, c, d) {
                self.effect_add(c, fire.clone());
            }
        }
        self.effect_add(p, fire);
    }

    /// Cell.createCloud
    pub fn create_cloud(&mut self, p: Pos, effect_type: &str) {
        let cloud = registry::effect(effect_type);
        self.visit_range(p, 4, true, |g, c, _| {
            if g.terrain(c).is(PENETRABLE) && agentutils::distance(p, c) <= 2.5 {
                g.effect_add(c, cloud.clone());
            }
            true
        });
    }

    pub fn has_opening_effect(&self, p: Pos) -> bool {
        self.board.cell(p).effects.entries.iter().any(|e| e.piece.is_a("Open"))
    }

    // -----------------------------------------------------------------------
    // Board walks

    /// Board.visit: every cell, row by row.
    pub fn visit_all(&mut self, mut f: impl FnMut(&mut Game, Pos)) {
        for y in 0..ROWS {
            for x in 0..COLUMNS {
                f(self, Pos::new(x, y));
            }
        }
    }

    /// Board.visitRange: rings around the centre out to range-1; the visitor
    /// returns false to stop.
    pub fn visit_range(&mut self, center: Pos, range: i32, include_center: bool, mut f: impl FnMut(&mut Game, Pos, i32) -> bool) {
        if include_center && !f(self, center, 0) {
            return;
        }
        for dist in 1..range {
            for y in -dist..=dist {
                if y == -dist || y == dist {
                    for x in -dist..=dist {
                        if let Some(c) = self.cell_at(center.x + x, center.y + y) {
                            if !f(self, c, dist) {
                                return;
                            }
                        }
                    }
                } else {
                    if let Some(c) = self.cell_at(center.x + dist, center.y + y) {
                        if !f(self, c, dist) {
                            return;
                        }
                    }
                    if let Some(c) = self.cell_at(center.x - dist, center.y + y) {
                        if !f(self, c, dist) {
                            return;
                        }
                    }
                }
            }
        }
    }

    /// Board.find
    pub fn find(&self, f: impl Fn(&Game, Pos) -> bool) -> Option<Pos> {
        for y in 0..ROWS {
            for x in 0..COLUMNS {
                let p = Pos::new(x, y);
                if f(self, p) {
                    return Some(p);
                }
            }
        }
        None
    }

    /// Board.findRandomCell: a traversable cell with no agent.
    pub fn find_random_cell(&self) -> Pos {
        loop {
            let p = Pos::new(self.rand(COLUMNS as u32) as i32, self.rand(ROWS as u32) as i32);
            if self.terrain(p).is(TRAVERSABLE) && self.agent(p).is_none() {
                return p;
            }
        }
    }

    /// Board.findAdjacent: the cells connected to start through the filter.
    pub fn find_adjacent(&self, start: Pos, f: impl Fn(&Game, Pos, Dir) -> bool) -> Vec<Pos> {
        let mut found = Vec::new();
        if f(self, start, Dir::None) {
            found.push(start);
        }
        let mut i = 0;
        while i < found.len() {
            let cur = found[i];
            for d in ADJ {
                if let Some(c) = self.adjacent(cur, d) {
                    if f(self, c, d) && !found.contains(&c) {
                        found.push(c);
                    }
                }
            }
            i += 1;
        }
        found
    }

    pub fn has_non_transient_effect(&self) -> bool {
        self.board.cells.iter().any(|c| c.effects.entries.iter().any(|e| e.piece.not(TRANSIENT)))
    }

    /// Board.fireColorEvent: every terrain and agent of this colour hears it.
    pub fn fire_color_event(&mut self, color: Col, origin: Pos) {
        if color == color::NONE {
            return;
        }
        if self.log_events {
            log::debug!("colour event {} from {:?}", color.name(), origin);
        }
        for y in 0..ROWS {
            for x in 0..COLUMNS {
                let p = Pos::new(x, y);
                let t = self.terrain(p);
                if t.is_color_listener() {
                    if t.color() == color {
                        t.on_color_event(&t, self, p, origin);
                    }
                    if t.is_a("DualTerrain") {
                        if let Some(inner) = t.proxied() {
                            if inner.is_color_listener() && inner.color() == color {
                                inner.on_color_event(&inner, self, p, origin);
                            }
                        }
                    }
                }
                if let Some(a) = self.agent(p) {
                    if a.is_color_listener() && a.color() == color {
                        a.on_color_event(&a, self, p, origin);
                    }
                }
            }
        }
    }

    // -----------------------------------------------------------------------
    // Events and messages

    /// Events.fireMessage: a message beside a cell.
    pub fn message(&mut self, p: Pos, msg: &str) {
        if self.log_events {
            log::info!("message at {},{}: {}", p.x, p.y, msg);
        }
        let len = msg.chars().count();
        let now = self.now;
        let m = match self.msgs.iter_mut().position(|m| m.pos == p) {
            Some(i) => &mut self.msgs[i],
            None => {
                self.msgs.push(CellMsg { pos: p, shown: Vec::new(), list: Vec::new(), timeout: 0.0 });
                self.msgs.last_mut().unwrap()
            }
        };
        m.list.push(msg.to_string());
        m.shown = m.list.clone();
        let total: usize = m.shown.iter().map(|s| s.chars().count()).sum::<usize>().max(len);
        m.timeout = now + total as f64 * 40.0;
    }
    /// Events.fireModalMessage: shown after the frame, pausing the game.
    pub fn modal_message(&mut self, msg: &str) {
        if self.log_events {
            log::info!("modal: {}", msg);
        }
        self.modal.push(msg.to_string());
    }
    /// Event.cancel(message): cancel, with a message at the player.
    pub fn cancel_msg(&mut self, ev: &mut Event, msg: &str) {
        ev.cancel();
        let c = self.current();
        self.message(c, msg);
    }
    /// Event.cancel(cell, message)
    pub fn cancel_at(&mut self, ev: &mut Event, p: Pos, msg: &str) {
        ev.cancel();
        self.message(p, msg);
    }
    pub fn clear_cell_msgs(&mut self, p: Pos) {
        let w = self.cell_w;
        let rects: Vec<_> = self.msg_rects(w);
        let keep: Vec<bool> = rects.iter().map(|r| !r.overlaps_cell(p, w)).collect();
        let mut i = 0;
        self.msgs.retain(|_| {
            let k = keep[i];
            i += 1;
            k
        });
    }
    pub fn clear_current_cell_msgs(&mut self) {
        let c = self.current();
        self.msgs.retain(|m| m.pos != c);
    }
    pub fn hide_all_messages(&mut self) {
        self.msgs.clear();
    }
    /// MessageManager.handleInventoryMessaging: after every action, list what
    /// is underfoot, and start the next messages afresh.
    pub fn handle_inventory_messaging(&mut self) {
        let c = self.current();
        if Board::in_bounds(c) && !self.bag_empty(c) {
            let mut lines = Vec::new();
            let bag = &self.cell(c).bag;
            if self.terrain(c).is(HIDES_ITEMS) {
                lines.push("Some items are hidden here...".to_string());
            } else if bag.size() > 10 {
                lines.push("Use 'r' to rotate items in list".to_string());
            } else {
                lines.push("Use 'p' or # to pick up item".to_string());
            }
            let len = bag.size().min(10);
            for i in 0..len {
                let j = if i < 9 { i + 1 } else { 0 };
                let e = &bag.entries[i];
                let count = if e.count > 1 { format!(" (x{})", e.count) } else { String::new() };
                lines.push(format!("{}. \u{1}{}\u{2}{}{}", j, Self::sym_code(&e.piece.symbol()), e.piece.name(), count));
            }
            let text = lines.join("\n");
            self.message(c, &text);
        }
        if Board::in_bounds(c) {
            self.clear_cell_msgs(c);
        }
        for m in &mut self.msgs {
            m.list.clear();
        }
    }
    /// Encodes a symbol inline in a message line, for the renderer.
    pub fn sym_code(s: &Symbol) -> String {
        let fg = s.get_color(false).map(|c| {
            let (r, g, b) = c.rgb();
            format!("{r:02x}{g:02x}{b:02x}")
        });
        format!("{}{}", fg.unwrap_or_else(|| "------".into()), s.adjusted())
    }
    pub fn expire_messages(&mut self) {
        let now = self.now;
        self.msgs.retain(|m| m.timeout >= now);
    }
    /// Shows queued modal messages (Events.fireHandleModalMessage).
    pub fn handle_modal_message(&mut self) {
        if !self.modal.is_empty() {
            let mut lines = std::mem::take(&mut self.modal);
            lines.push("ESC/ENTER to continue\u{2026}".to_string());
            self.push_dialog(Dialog::Modal(lines));
        }
    }

    pub fn push_dialog(&mut self, d: Dialog) {
        let loading = d == Dialog::Loading;
        self.dialogs.push(d);
        if self.dialogs.len() == 1 && !loading {
            self.running = false;
        }
    }
    pub fn pop_dialog(&mut self) -> Option<Dialog> {
        let d = self.dialogs.pop();
        if self.dialogs.is_empty() {
            self.running = true;
        }
        d
    }
    pub fn pop_all(&mut self) {
        while !self.dialogs.is_empty() {
            self.pop_dialog();
        }
    }
    pub fn is_paused(&self) -> bool {
        !self.dialogs.is_empty()
    }

    /// Events.fireCellChanged: redraws the cell from its pieces.
    pub fn cell_changed(&mut self, p: Pos) {
        if Board::in_bounds(p) {
            let r = self.current_symbol(p, None);
            self.display[Board::idx(p)] = r;
        }
    }
    /// Events.fireRerender: redraws the cell with one layer's symbol replaced.
    pub fn rerender(&mut self, p: Pos, layer: Layer, sym: &Symbol) {
        if Board::in_bounds(p) {
            let r = self.current_symbol(p, Some((layer, sym)));
            self.display[Board::idx(p)] = r;
        }
    }
    pub fn rerender_board(&mut self) {
        for y in 0..ROWS {
            for x in 0..COLUMNS {
                self.cell_changed(Pos::new(x, y));
            }
        }
    }

    /// Cell.getCurrentSymbol: terrain, top item, effect under the agent, the
    /// agent, effect above it; each layer's character, colour and background
    /// replace those below where they are given.
    pub fn current_symbol(&self, p: Pos, over: Option<(Layer, &Symbol)>) -> Rendered {
        let outside = self.board.outside;
        let cell = self.board.cell(p);
        let mut r = Rendered { ch: String::new(), fg: None, bg: None };
        let mut add = |s: &Symbol| {
            r.ch = s.adjusted().to_string();
            if let Some(c) = s.get_color(outside) {
                r.fg = Some(c);
            }
            if let Some(b) = s.get_background(outside) {
                r.bg = Some(b);
            }
        };
        match over {
            Some((Layer::Terrain, s)) => add(s),
            _ => add(&cell.terrain.symbol()),
        }
        if cell.terrain.not(HIDES_ITEMS) {
            match over {
                Some((Layer::Item, s)) => add(s),
                _ => {
                    if let Some(i) = cell.bag.last() {
                        add(&i.symbol())
                    }
                }
            }
        }
        let effect = cell.effects.last();
        match over {
            Some((Layer::Effect { above: false }, s)) => add(s),
            _ => {
                if let Some(e) = &effect {
                    if !e.is_above_agent() {
                        add(&e.symbol())
                    }
                }
            }
        }
        match over {
            Some((Layer::Agent, s)) => add(s),
            _ => {
                if let Some(a) = &cell.agent {
                    add(&a.symbol())
                }
            }
        }
        match over {
            Some((Layer::Effect { above: true }, s)) => add(s),
            _ => {
                if let Some(e) = &effect {
                    if e.is_above_agent() {
                        add(&e.symbol())
                    }
                }
            }
        }
        r
    }

    // -----------------------------------------------------------------------
    // The player

    pub fn player_flags(&self) -> u32 {
        self.pa.flags.get()
    }
    pub fn player_is(&self, f: u32) -> bool {
        self.pa.flags.get() & f == f
    }
    /// Player.add(flag)
    pub fn player_add(&mut self, f: u32) {
        self.pa.flags.set(self.pa.flags.get() | f);
        self.flags_changed();
    }
    /// Player.remove(flag)
    pub fn player_remove(&mut self, f: u32) {
        self.pa.flags.set(self.pa.flags.get() & !f);
        self.flags_changed();
    }
    fn flags_changed(&mut self) {
        let fl = self.pa.flags.get();
        self.input.limited = is(PARALYZED, fl) || is(TURNED_TO_STONE, fl);
    }
    pub fn health(&self) -> i32 {
        self.pa.health.get()
    }
    pub fn set_health(&mut self, h: i32) {
        self.pa.health.set(h);
    }
    /// Player.changeHealth: the player loses `delta` points (gains, if negative).
    pub fn player_change_health(&mut self, delta: i32) -> i32 {
        let health = self.pa.health.get();
        if delta == 0 {
            return health;
        }
        let new = (health - delta).clamp(0, MAX_HEALTH);
        self.pa.health.set(new);
        if new < health {
            self.pa.damage_cd.set(2);
        } else if health < new {
            self.pa.heal_cd.set(2);
        }
        let c = self.current();
        self.cell_changed(c);
        if new <= 0 {
            self.game_over("../../dead.html", false);
        }
        new
    }
    /// Player.testResistance
    pub fn test_resistance(&mut self, resistance: u32) -> bool {
        if self.player_is(resistance) {
            let sel = self.selected();
            if (self.player_is(FIRE_RESISTANT) && sel.is_a("RedRing"))
                || (self.player_is(WATER_RESISTANT) && sel.is_a("BlueRing"))
            {
                return true;
            }
            if self.rand(100) < 15 {
                self.player_remove(resistance);
            }
            return true;
        }
        false
    }
    /// Player.cureWeakness
    pub fn cure_weakness(&mut self, ev: &mut Event, healer: &IRef) {
        if !self.player_is(WEAK) {
            self.cancel_msg(ev, "You feel pretty good right now, let's save it");
        } else {
            self.player_remove(WEAK);
            self.modal_message("Your energy is restored.");
            self.bag_remove_player(healer);
        }
    }
    /// Player.curePoison
    pub fn cure_poison(&mut self, ev: &mut Event, healer: &IRef) {
        if !self.player_is(POISONED) {
            if healer.is_a("PurpleMushroom") {
                self.cancel_msg(ev, "Let's not eat strange fungus until we're really desperate, shall we?");
            } else {
                self.cancel_msg(ev, "If you were poisoned, this would have cured it");
            }
        } else {
            self.player_remove(POISONED);
            self.modal_message("The sick feeling goes away. ");
            self.bag_remove_player(healer);
        }
    }
    /// Player.heal
    pub fn heal(&mut self, ev: &mut Event, healer: &IRef, amount: i32) {
        let cur = self.player_change_health(0);
        if self.player_is(POISONED) {
            self.cancel_msg(ev, "You can't heal, you're poisoned.");
        } else if cur == MAX_HEALTH {
            self.cancel_msg(ev, "You're at full health already; let's skip it.");
        } else {
            let new = self.player_change_health(-amount);
            let c = self.current();
            self.message(c, &format!("Healed {} points.", new - cur));
            self.bag_remove_player(healer);
        }
    }
    /// Player.enforceWeakness: a weak player swaps what is in hand for the item.
    pub fn enforce_weakness(&mut self, ev: &mut Event, loc: Pos, item: &IRef) -> bool {
        if !self.player_is(WEAK) || self.player.bag.bag.size() <= 1 {
            return false;
        }
        self.cancel_msg(ev, "You're weak, you can only hold one thing at a time");
        let mut empty_handed = false;
        if self.player.bag.is_empty_handed() {
            empty_handed = true;
            self.bag_select(1);
        }
        let old = self.bag_exchange(item.clone());
        self.bag_remove(loc, item);
        if let Some(old) = old {
            self.bag_add(loc, old);
        }
        if empty_handed {
            self.bag_select(0);
        }
        true
    }
    /// Player.weaken
    pub fn weaken(&mut self, cell: Pos) {
        if !self.player_is(WEAK) {
            self.player_add(WEAK);
            let n = self.player.bag.bag.size();
            for i in (0..n).rev() {
                let e = self.player.bag.bag.entries[i].clone();
                if !Rc::ptr_eq(&e.piece, &self.player.bag.selected) && !e.piece.is_a("EmptyHanded") {
                    for _ in 0..e.count {
                        self.bag_remove_player(&e.piece);
                        self.bag_add(cell, e.piece.clone());
                    }
                }
            }
            self.message(cell, "You are weak; you can only hold one item at a time");
        }
    }
    /// Player.teleport: the player fades out in the given direction, then
    /// the game moves to another board.
    pub fn player_teleport(&mut self, ev: &mut Event, dir: Dir, board: &str, x: i32, y: i32) {
        ev.cancel();
        let cur = self.current();
        let me = self.player_ref.clone();
        self.remove_agent(cur, &me);
        let board = board.to_string();
        let fade: ERef = Rc::new(crate::pieces::effects::Fade::new(
            self.pa.symbol(),
            Box::new(move |g: &mut Game, _cell: Pos| g.teleport(&board, x, y)),
        ));
        if let Some(c) = self.adjacent(cur, dir) {
            self.effect_add(c, fade);
        } else {
            self.effect_add(cur, fade);
        }
    }
    /// Player.matchesFlagOrItem
    pub fn matches_flag_or_item(&self, token: &str) -> bool {
        self.player.bag.by_name(token).is_some() || matches(token, self.player_flags())
    }
    pub fn selected(&self) -> IRef {
        self.player.bag.selected.clone()
    }

    // The player's bag, with the events PlayerBag fires.

    pub fn bag_add_player(&mut self, item: IRef) {
        self.player.bag.add(item);
    }
    pub fn bag_remove_player(&mut self, item: &IRef) {
        if item.is_a("EmptyHanded") {
            return;
        }
        let sel = self.player.bag.selected.clone();
        if Rc::ptr_eq(&sel, item) {
            let i = self.player.bag.bag.find(item);
            if i.map(|i| self.player.bag.bag.entries[i].count <= 1).unwrap_or(false) {
                self.bag_change_index(-1);
            }
        }
        self.player.bag.split_ammo(item);
        self.player.bag.bag.remove(item);
    }
    pub fn bag_select(&mut self, index: usize) {
        self.bag_change_selection(index);
    }
    pub fn bag_change_index(&mut self, delta: i32) {
        let n = self.player.bag.bag.size() as i32;
        let mut i = self.player.bag.selected_index() as i32 + delta;
        if i < 0 {
            i = n - 1;
        } else if i > n - 1 {
            i = 0;
        }
        self.bag_change_selection(i as usize);
    }
    /// PlayerBag.changeSelection: the old item may refuse to be put away.
    pub fn bag_change_selection(&mut self, index: usize) {
        let mut ev = Event::new();
        let old = self.player.bag.selected.clone();
        let c = self.current();
        old.on_deselect(&old, self, &mut ev, c);
        if !ev.is_cancelled() {
            if let Some(new) = self.player.bag.bag.get(index as i32) {
                new.on_select(&new, self, &mut ev, c);
                if !ev.is_cancelled() {
                    self.player.bag.selected = new;
                }
            }
        }
    }
    /// PlayerBag.exchange
    pub fn bag_exchange(&mut self, item: IRef) -> Option<IRef> {
        if self.player.bag.is_empty_handed() {
            return None;
        }
        let sel = self.player.bag.selected.clone();
        self.bag_remove_player(&sel);
        self.bag_add_player(item.clone());
        let i = self.player.bag.bag.index(&item);
        self.bag_change_selection(i.max(0) as usize);
        Some(sel)
    }
    /// AgentUtils.assessAmmo: one shot from the weapon's ammunition.
    pub fn assess_ammo(&mut self, weapon: &IRef, ret: IRef) -> Option<IRef> {
        if let Some(i) = self.player.bag.bag.find(weapon) {
            if self.player.bag.bag.entries[i].ammo > 0 {
                self.player.bag.bag.entries[i].ammo -= 1;
                return Some(ret);
            }
        }
        let c = self.current();
        self.message(c, "Out of ammo");
        None
    }

    // -----------------------------------------------------------------------
    // Game.java

    pub fn game_over(&mut self, url: &str, won: bool) {
        log::info!("game over: {} ({})", url, if won { "won" } else { "lost" });
        self.in_progress = false;
        let page = if let Some(sys) = url.strip_prefix("../../") {
            crate::scenario::system_page(sys)
        } else {
            crate::scenario::read(&self.player.scenario_url, url)
        };
        let text = page.map(|h| crate::html::to_text(&h)).unwrap_or_else(|| "The end.".into());
        let title = if won { "You win!" } else { "Game over" };
        self.flash = Some((if won { 20 } else { 0 }, won, format!("{title}\u{0}{text}")));
    }

    /// Game.fireWeapon
    pub fn fire_weapon(&mut self, dir: Dir) {
        let mut ev = Event::new();
        let item = self.selected();
        if item.is_a("Grenade") {
            self.throw_item(dir);
        } else if let Some(ammo) = item.on_fire(&item, self, &mut ev) {
            let c = self.current();
            let me = PieceRef::A(self.player_ref.clone());
            self.shoot_dir(&mut ev, c, me, ammo, dir);
        }
    }
    /// Game.shoot(agentLoc, agent, ammo, targeting): an agent fires at the player.
    pub fn shoot(&mut self, agent_loc: Pos, agent: &ARef, ammo: IRef, t: &Targeting) {
        let cur = self.current();
        if let Some(dir) = agentutils::direction_to_cell_range_limited(agent_loc, cur, t) {
            let mut ev = Event::new();
            self.shoot_dir(&mut ev, agent_loc, PieceRef::A(agent.clone()), ammo, dir);
        }
    }
    /// Game.shoot(event, agentLoc, originator, ammo, dir)
    pub fn shoot_dir(&mut self, ev: &mut Event, loc: Pos, originator: PieceRef, ammo: IRef, dir: Dir) {
        let flier = Rc::new(InFlight::new(ammo, dir, originator));
        let t = self.terrain(loc);
        t.on_fly_over(&t, self, ev, loc, &flier);
        if !ev.is_cancelled() {
            self.add_in_flight(loc, flier);
        }
        ev.cancel();
    }
    pub fn set_to_throw_item(&mut self) {
        if !self.player.bag.is_empty_handed() {
            let c = self.current();
            self.message(c, "Throw in what direction?");
        } else {
            self.input.processed = true;
        }
    }
    /// Game.throwItem
    pub fn throw_item(&mut self, dir: Dir) {
        let mut ev = Event::new();
        let item = self.selected();
        let cur = self.current();
        if item.is_a("EmptyHanded") {
            return;
        } else if item.is(AMMUNITION) {
            self.message(cur, "Uh, you don't throw ammo, you use it with a weapon...");
            return;
        }
        let flier = Rc::new(InFlight::new(item.clone(), dir, PieceRef::A(self.player_ref.clone())));
        let t = self.terrain(cur);
        t.on_fly_over(&t, self, &mut ev, cur, &flier);
        if ev.is_cancelled() {
            return;
        }
        item.on_throw(&item, self, &mut ev, cur);
        if ev.is_cancelled() {
            return;
        }
        self.bag_remove_player(&item);
        self.add_in_flight(cur, flier);
    }
    /// Game.agentMove(agentLoc, agent, targeting)
    pub fn agent_move(&mut self, agent_loc: Pos, agent: &ARef, t: &Targeting) {
        if let Some(dir) = agentutils::find_path_to_target(self, agent_loc, agent, t) {
            let mut ev = Event::new();
            self.agent_move_dir(&mut ev, agent_loc, agent, dir);
        }
    }
    /// Game.agentMove(event, agentLoc, agent, direction)
    pub fn agent_move_dir(&mut self, ev: &mut Event, agent_loc: Pos, agent: &ARef, dir: Dir) {
        let next = self.adjacent(agent_loc, dir);
        let t = self.terrain(agent_loc);
        t.on_agent_exit(&t, self, ev, agent, agent_loc, dir);
        if ev.is_cancelled() {
            return;
        }
        let Some(next) = next else {
            ev.cancel();
            return;
        };
        let nt = self.terrain(next);
        nt.on_agent_enter(&nt, self, ev, agent, next, dir);
        if ev.is_cancelled() {
            return;
        }
        if let Some(next_agent) = self.agent(next) {
            if next_agent.is(PLAYER) {
                agent.on_hit(agent, self, ev, agent_loc, next, &next_agent);
            }
            next_agent.on_hit_by(&next_agent, self, ev, agent_loc, agent, dir);
            if ev.is_cancelled() {
                return;
            }
        }
        let a = self.agent(agent_loc);
        self.move_agent_to(agent_loc, next, a);
        if !self.bag_empty(next) {
            if let Some(na) = self.agent(next) {
                self.on_stepped_on(ev, next, &na);
            }
        }
    }
    /// Game.land: the player arrives on a board.
    pub fn land(&mut self) {
        self.land_without_events();
        let cur = self.current();
        if Board::in_bounds(cur) {
            self.running = true;
            let mut ev = Event::new();
            for adj in self.adjacent_cells(cur) {
                let t = self.terrain(adj);
                t.on_adjacent_to(&t, self, cur);
            }
            let t = self.terrain(cur);
            t.on_enter(&t, self, &mut ev, cur, Dir::None);
        }
    }
    pub fn land_without_events(&mut self) {
        self.hide_all_messages();
        self.pop_all();
        self.running = true;
        self.pending = None;
    }
    /// Game.moveVertical: up or down stairs and cave entrances.
    pub fn move_vertical(&mut self) {
        let t = self.apparent_terrain(self.current());
        if t.is_a("StairsUp") {
            self.move_player(Dir::Up);
        } else if t.is_a("StairsDown") {
            self.move_player(Dir::Down);
        } else if t.is_a("CaveEntrance") {
            if self.board.outside {
                self.move_player(Dir::Down);
            } else {
                self.move_player(Dir::Up);
            }
        }
    }
    /// Game.move: the player steps in a direction.
    pub fn move_player(&mut self, dir: Dir) {
        let mut ev = Event::new();
        let origin = self.current();
        let target = self.adjacent(origin, dir);
        let ot = self.terrain(origin);
        ot.on_exit(&ot, self, &mut ev, origin, dir);
        if ev.is_cancelled() {
            return;
        }
        let Some(target) = target else {
            self.move_off_board(&mut ev, dir);
            return;
        };
        let tt = self.terrain(target);
        tt.on_enter(&tt, self, &mut ev, target, dir);
        if ev.is_cancelled() {
            return;
        }
        if let Some(agent) = self.agent(target) {
            let me = self.player_ref.clone();
            me.on_hit(&me, self, &mut ev, origin, target, &agent);
            agent.on_hit_by(&agent, self, &mut ev, origin, &me, dir);
            if ev.is_cancelled() {
                return;
            }
        }
        let ot = self.terrain(origin);
        ot.on_not_adjacent_to(&ot, self, origin);
        for adj in self.adjacent_cells(origin) {
            let t = self.terrain(adj);
            t.on_not_adjacent_to(&t, self, adj);
        }
        self.visit_range(origin, crate::player::DETECT_HIDDEN_RANGE, true, |g, c, _| {
            let t = g.terrain(c);
            t.on_not_adjacent_to(&t, g, c);
            true
        });
        let me = self.player_ref.clone();
        self.move_agent_to(origin, target, Some(me.clone()));
        self.visit_range(target, crate::player::DETECT_HIDDEN_RANGE, true, |g, c, _| {
            let t = g.terrain(c);
            t.on_adjacent_to(&t, g, c);
            true
        });
        if !self.bag_empty(target) {
            self.on_stepped_on(&mut ev, target, &me);
        }
    }
    /// Game.damage: hurts the player, or rolls to kill any other agent.
    pub fn damage(&mut self, cell: Pos, agent: &ARef, delta: i32) {
        let v = agent.change_health(agent, self, delta);
        if v == 0 {
            self.die(cell, agent);
        }
    }
    /// Game.die
    pub fn die(&mut self, cell: Pos, agent: &ARef) {
        let mut ev = Event::new();
        agent.on_die(agent, self, &mut ev, cell);
        if !ev.is_cancelled() {
            self.clear_agent(cell);
            self.remove_agent(cell, agent);
            let hit: ERef = Rc::new(crate::pieces::effects::Hit::new(agent));
            self.effect_add(cell, hit);
        }
    }
    /// Game.drop: a thrown item comes down.
    pub fn drop(&mut self, ev: &mut Event, cell: Pos, item: &IRef) {
        if item.is(AMMUNITION) {
            item.on_throw_end(item, self, ev, cell);
        } else {
            ev.suppress_cancel();
            let t = self.terrain(cell);
            t.on_drop(&t, self, ev, cell, item);
            if !ev.is_cancelled() {
                item.on_throw_end(item, self, ev, cell);
                if !ev.is_cancelled() {
                    self.bag_add(cell, item.clone());
                }
            }
        }
    }
    pub fn select_up(&mut self) {
        self.bag_change_index(-1);
    }
    pub fn select_down(&mut self) {
        self.bag_change_index(1);
    }
    pub fn select_empty_handed(&mut self) {
        self.bag_change_selection(0);
    }
    pub fn use_selected_item(&mut self) {
        let mut ev = Event::new();
        let item = self.selected();
        item.on_use(&item, self, &mut ev);
    }
    pub fn pickup_item(&mut self, index: i32) {
        let c = self.current();
        self.pickup_item_at(c, index);
    }
    /// Game.pickupItem(cell, index)
    pub fn pickup_item_at(&mut self, cell: Pos, index: i32) {
        let mut ev = Event::new();
        if let Some(item) = self.bag_get(cell, index) {
            if !self.enforce_weakness(&mut ev, cell, &item) {
                let t = self.terrain(cell);
                let me = self.player_ref.clone();
                t.on_pickup(&t, self, &mut ev, cell, &me, &item);
                if !ev.is_cancelled() {
                    self.bag_remove(cell, &item);
                    self.bag_add_player(item);
                }
            }
        }
    }
    pub fn drop_selected_item(&mut self) {
        let mut ev = Event::new();
        let item = self.selected();
        if item.is_a("EmptyHanded") {
            return;
        }
        let cur = self.current();
        item.on_drop(&item, self, &mut ev, cur);
        if ev.is_cancelled() {
            return;
        }
        self.bag_remove_player(&item);
        let t = self.terrain(cur);
        t.on_drop(&t, self, &mut ev, cur, &item);
        if ev.is_cancelled() {
            return;
        }
        self.bag_add(cur, item);
    }
    pub fn move_selected_up(&mut self) {
        self.player.bag.move_selected(-1);
    }
    pub fn move_selected_down(&mut self) {
        self.player.bag.move_selected(1);
    }
    pub fn select_first_weapon(&mut self) {
        let n = self.player.bag.bag.size();
        for i in 1..n {
            if self.player.bag.bag.entries[i].piece.is(WEAPON) {
                self.bag_change_selection(i);
                break;
            }
        }
    }
    pub fn rotate_items(&mut self) {
        let c = self.current();
        let bag = &mut self.board.cell_mut(c).bag;
        if bag.size() > 1 {
            let e = bag.entries.remove(0);
            bag.entries.push(e);
        }
    }
    /// Game.defaultForCurrentCell (number pad 5, or a click on the player)
    pub fn default_for_current_cell(&mut self) {
        let c = self.current();
        if self.bag_empty(c) {
            if self.terrain(c).is(VERTICAL) {
                self.move_vertical();
            } else {
                self.use_selected_item();
            }
        } else {
            self.pickup_item(0);
        }
    }
    /// Game.teleport: to a place on another board, once effects have settled.
    pub fn teleport(&mut self, board: &str, x: i32, y: i32) {
        if self.pending.is_some() {
            return;
        }
        self.hide_all_messages();
        self.pending = Some(Pending::Teleport { board: board.to_string(), x, y });
    }
    fn move_off_board(&mut self, ev: &mut Event, dir: Dir) {
        if self.pending.is_some() {
            return;
        }
        self.hide_all_messages();
        let url = self.board.adjacent_board(dir);
        if dir.is_diagonal() {
            self.cancel_msg(ev, "You cannot move diagonally off a map");
        } else if url.is_none() {
            self.cancel_msg(ev, "Currently this leads nowhere");
        } else {
            self.pending = Some(Pending::OffBoard { url: url.unwrap(), dir });
        }
    }
    /// Runs a waiting board change or save once no lasting effect is in play.
    pub fn check_pending(&mut self) {
        let Some(p) = self.pending.clone() else { return };
        if self.has_non_transient_effect() {
            return;
        }
        self.pending = None;
        match p {
            Pending::Teleport { board, x, y } => {
                self.running = false;
                self.stash_board();
                self.player.board_id = board;
                self.player.start_x = x;
                self.player.start_y = y;
                self.load_board_and_land();
            }
            Pending::OffBoard { url, dir } => {
                self.running = false;
                let cur = self.current();
                self.stash_board();
                self.player.board_id = url;
                let (x, y) = match dir {
                    Dir::North => (cur.x, ROWS - 1),
                    Dir::South => (cur.x, 0),
                    Dir::East => (0, cur.y),
                    Dir::West => (COLUMNS - 1, cur.y),
                    _ => (cur.x, cur.y),
                };
                self.player.start_x = x;
                self.player.start_y = y;
                self.load_board_and_land();
            }
            Pending::Save { name, quit } => {
                if let Err(e) = crate::io::save_game(self, &name) {
                    self.push_dialog(Dialog::Error(format!("Could not save: {e}")));
                } else {
                    let c = self.current();
                    self.message(c, "Game saved.");
                    if quit {
                        self.quit = true;
                    }
                }
            }
        }
    }
    /// Keeps the board being left, as the board writer did.
    pub fn stash_board(&mut self) {
        let json = crate::io::write_board(self);
        let id = self.player.board_id.clone();
        self.player.unsaved.insert(id, json);
    }
    pub fn load_board_and_land(&mut self) {
        match crate::io::load_board(self) {
            Ok(()) => self.land(),
            Err(e) => {
                log::error!("board {} failed: {}", self.player.board_id, e);
                self.push_dialog(Dialog::Error(format!(
                    "Couldn't load map {}. This saved game cannot be played further, unfortunately.",
                    self.player.board_id
                )));
            }
        }
    }

    // -----------------------------------------------------------------------
    // The frame loop

    /// One animation frame (AnimationManager.run): every animated piece,
    /// newest first, then any modal messages.
    pub fn frame(&mut self) {
        self.frames += 1;
        let mut i = self.board.animated.len();
        while i > 0 {
            i -= 1;
            if i >= self.board.animated.len() {
                continue;
            }
            let (id, x, y, frame, piece) = {
                let a = &self.board.animated[i];
                (a.id, a.x, a.y, a.frame, a.piece.clone())
            };
            let cell = Pos::new(x, y);
            match &piece {
                PieceRef::T(t) => t.on_frame(t, self, cell, frame),
                PieceRef::A(a) => a.on_frame(a, self, cell, frame),
                PieceRef::I(it) => it.on_frame(it, self, cell, frame),
                PieceRef::E(e) => e.on_frame(e, self, cell, frame),
            }
            if let Some(a) = self.board.animated.iter_mut().find(|a| a.id == id) {
                a.frame += 1;
            }
        }
        self.handle_modal_message();
    }

    /// Advances the clock; runs frames, pending changes and the win flash.
    pub fn advance(&mut self, ms: f64) {
        self.now += ms;
        if let Some((n, won, text)) = self.flash.take() {
            if won && n > 0 {
                self.flash_bg = Some(color::random(self.rand(10_000)));
                self.flash = Some((n - 1, won, text));
                return;
            }
            self.flash_bg = None;
            let (title, body) = text.split_once('\u{0}').unwrap_or(("Game over", &text));
            self.push_dialog(Dialog::Page { title: title.into(), text: body.into(), game_over: true });
            return;
        }
        if self.running && !self.is_paused() && self.in_progress {
            if self.now - self.last_frame >= FRAME_MS {
                self.last_frame = self.now;
                self.frame();
            }
        }
        self.check_pending();
        self.expire_messages();
    }

    // -----------------------------------------------------------------------
    // Input (InputManager)

    /// A key arrives: it is taken on the player's next frame.
    pub fn key_down(&mut self, key: Key, special: bool) {
        if self.log_events {
            log::debug!("key {:?}{}", key, if special { " (special)" } else { "" });
        }
        self.input.key = Some(key);
        self.input.special = special;
        self.input.processed = false;
    }
    pub fn clear_action_buffer(&mut self) {
        self.input.processed = true;
    }
    /// InputManager.processNextAction, called from the player's frame.
    pub fn process_next_action(&mut self) {
        if self.input.processed {
            return;
        }
        self.input.processed = true;
        let Some(key) = self.input.key else { return };
        self.clear_current_cell_msgs();
        let limited = self.input.limited;
        if self.input.throw && !limited {
            if let Some(d) = key_dir(key) {
                self.throw_item(d);
            }
        } else if self.input.special && !limited {
            if let Some(d) = key_dir(key) {
                self.fire_weapon(d);
            }
        } else {
            self.handle_command(key);
        }
        if key != Key::Char('t') {
            self.input.throw = false;
        }
        self.handle_inventory_messaging();
    }
    fn handle_command(&mut self, key: Key) {
        match key {
            Key::F(1) => {
                let text = crate::scenario::system_page("help.html").map(|h| crate::html::to_text(&h)).unwrap_or_default();
                self.push_dialog(Dialog::Page { title: "Help".into(), text, game_over: false });
                return;
            }
            Key::F(3) => {
                let name = self.player.name.clone();
                self.push_dialog(Dialog::SaveGame { name, error: None });
                return;
            }
            Key::F(5) | Key::Esc => {
                self.push_dialog(Dialog::MainMenu { sel: 0 });
                return;
            }
            Key::F(10) => {
                let name = self.player.name.clone();
                self.save_game(&name, true);
                return;
            }
            _ => {}
        }
        if self.input.limited {
            return;
        }
        if let Some(d) = key_dir(key) {
            self.move_player(d);
            return;
        }
        match key {
            Key::Char('a') => self.select_up(),
            Key::Char('s') => self.select_down(),
            Key::Char('d') => self.drop_selected_item(),
            Key::Char('c') => self.move_selected_up(),
            Key::Char('v') => self.move_selected_down(),
            Key::Char('w') => self.select_first_weapon(),
            Key::Char('p') | Key::Char('.') => self.pickup_item(0),
            Key::Char('e') => self.select_empty_handed(),
            Key::Char('r') => self.rotate_items(),
            Key::Char('t') => {
                self.input.throw = true;
                self.set_to_throw_item();
            }
            Key::Enter => self.use_selected_item(),
            Key::Num(5) => self.default_for_current_cell(),
            Key::Char(c @ '1'..='9') => self.pickup_item(c as i32 - '1' as i32),
            Key::Char('0') => self.pickup_item(9),
            Key::Char('z') | Key::Char('>') | Key::Char('<') => self.move_vertical(),
            _ => {}
        }
    }
    /// A click on the board (InputManager.onMouseDown).
    pub fn click(&mut self, cell: Pos, shifted: bool) {
        if self.is_paused() || !self.in_progress {
            return;
        }
        self.clear_current_cell_msgs();
        self.clear_action_buffer();
        let cur = self.current();
        if cur == cell {
            if self.adjacent(cell, Dir::North).is_none() {
                self.move_player(Dir::North);
            } else if self.adjacent(cell, Dir::South).is_none() {
                self.move_player(Dir::South);
            } else if self.adjacent(cell, Dir::East).is_none() {
                self.move_player(Dir::East);
            } else if self.adjacent(cell, Dir::West).is_none() {
                self.move_player(Dir::West);
            } else {
                self.default_for_current_cell();
            }
        } else {
            let dir = agentutils::direction_to_cell(cur, Some(cell)).unwrap_or(Dir::North);
            if self.input.throw {
                self.throw_item(dir);
                self.input.throw = false;
            } else if shifted {
                self.fire_weapon(dir);
            } else if self.adjacent(cur, dir) == Some(cell) {
                self.move_player(dir);
            } else {
                let me = self.player_ref.clone();
                let d = agentutils::find_path_in_direction(self, cur, &me, Some(cell), dir, &Targeting::new());
                if let Some(d) = d {
                    self.move_player(d);
                }
            }
        }
        self.handle_inventory_messaging();
    }

    // -----------------------------------------------------------------------
    // Starting, saving and loading

    /// Game.newGame
    pub fn new_game(&mut self, name: &str, scenario_url: &str) {
        log::info!("new game: {} in {}", name, scenario_url);
        self.pop_all();
        self.in_progress = true;
        self.reset_player(name, scenario_url, "start", -1, -1);
        self.load_board_and_land();
    }
    pub fn reset_player(&mut self, name: &str, scenario_url: &str, board: &str, x: i32, y: i32) {
        let pa = Rc::new(PlayerAgent::new());
        self.player_ref = pa.clone();
        self.pa = pa;
        self.player = PlayerState {
            name: name.trim().to_string(),
            scenario_url: scenario_url.to_string(),
            board_id: board.to_string(),
            start_x: x,
            start_y: y,
            unsaved: HashMap::new(),
            bag: PlayerBag::new(),
        };
        self.input = Input { processed: true, ..Default::default() };
        self.flags_changed();
    }
    pub fn save_game(&mut self, name: &str, quit: bool) {
        if self.pending.is_some() || !self.in_progress {
            return;
        }
        self.pending = Some(Pending::Save { name: name.trim().to_string(), quit });
        self.check_pending();
    }
    pub fn load_game(&mut self, name: &str) {
        match crate::io::load_game(self, name) {
            Ok(()) => {
                self.in_progress = true;
                self.load_board_and_land();
            }
            Err(e) => self.push_dialog(Dialog::Error(format!("Could not load {name}: {e}"))),
        }
    }
}

/// A direction key: arrows, hjkl yubn, or the number pad.
pub fn key_dir(key: Key) -> Option<Dir> {
    Some(match key {
        Key::Char('k') | Key::Up | Key::Num(8) => Dir::North,
        Key::Char('j') | Key::Down | Key::Num(2) => Dir::South,
        Key::Char('l') | Key::Right | Key::Num(6) => Dir::East,
        Key::Char('h') | Key::Left | Key::Num(4) => Dir::West,
        Key::Char('u') | Key::Num(9) => Dir::NorthEast,
        Key::Char('b') | Key::Num(1) => Dir::SouthWest,
        Key::Char('y') | Key::Num(7) => Dir::NorthWest,
        Key::Char('n') | Key::Num(3) => Dir::SouthEast,
        _ => return None,
    })
}

/// A message panel's place on the board, in board cells (for overlap tests).
#[derive(Clone, Copy, Debug)]
pub struct MsgRect {
    pub x0: i32,
    pub y0: i32,
    pub x1: i32,
    pub y1: i32,
}

impl MsgRect {
    pub fn overlaps_cell(&self, p: Pos, cell_w: i32) -> bool {
        let cx0 = p.x * cell_w;
        let cx1 = cx0 + cell_w - 1;
        !(self.y1 < p.y || self.y0 > p.y || self.x1 < cx0 || self.x0 > cx1)
    }
    pub fn overlaps(&self, o: &MsgRect) -> bool {
        !(self.y1 < o.y0 || self.y0 > o.y1 || self.x1 < o.x0 || self.x0 > o.x1)
    }
}

pub const MSG_WIDTH: i32 = 28;

impl Game {
    /// Where each message panel goes, in screen columns from the board's left
    /// edge and board rows: beside the cell where it fits without covering
    /// another panel or the player's neighbours (MessageManager's positioners).
    pub fn msg_rects(&self, cell_w: i32) -> Vec<MsgRect> {
        let mut out: Vec<MsgRect> = Vec::new();
        let board_w = COLUMNS * cell_w;
        let cur = self.current();
        for m in &self.msgs {
            let lines = crate::html::wrap_msg(&m.shown, MSG_WIDTH - 4).len() as i32;
            let h = lines + 2;
            let w = MSG_WIDTH;
            let cx = m.pos.x * cell_w;
            let cy = m.pos.y;
            let cands = [
                (cx + cell_w + 1, cy),
                (cx + cell_w + 1, cy - h + 1),
                (cx - w - 1, cy),
                (cx - w - 1, cy - h + 1),
                (cx, cy + 1),
                (cx - w, cy + 1),
                (cx - w, cy - h),
                (cx, cy - h),
            ];
            let mut chosen = None;
            for (x, y) in cands {
                let r = MsgRect { x0: x, y0: y, x1: x + w - 1, y1: y + h - 1 };
                if r.x0 < 0 || r.y0 < 0 || r.x1 >= board_w + 20 || r.y1 >= ROWS + 4 {
                    continue;
                }
                if out.iter().any(|o| o.overlaps(&r)) {
                    continue;
                }
                if m.pos != cur && Board::in_bounds(cur) {
                    let near = self.adjacent_cells(cur).into_iter().chain(std::iter::once(cur));
                    if near.into_iter().any(|c| r.overlaps_cell(c, cell_w)) {
                        continue;
                    }
                }
                chosen = Some(r);
                break;
            }
            let r = chosen.unwrap_or_else(|| {
                let x = (cx + cell_w + 1).min(board_w - w).max(0);
                let y = cy.min(ROWS - h).max(0);
                MsgRect { x0: x, y0: y, x1: x + w - 1, y1: y + h - 1 }
            });
            out.push(r);
        }
        out
    }
}

/// Uses the item bag type from crate::bag for players too.
pub type ItemBag = Bag<dyn Item>;
