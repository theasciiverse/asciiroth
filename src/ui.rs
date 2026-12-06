//! The screen, after the GWT client: the 40x25 board with each cell two
//! columns wide, the player and inventory palettes on the right, messages in
//! boxes beside their cells, the link bar at the foot, and the dialogs.

use ratatui::buffer::Buffer;
use ratatui::layout::Rect;
use ratatui::style::{Color as TColor, Modifier, Style};

use crate::board::{Board, COLUMNS, ROWS};
use crate::color::Col;
use crate::flags;
use crate::game::{Dialog, Game, MSG_WIDTH};
use crate::html::{vis_len, wrap, wrap_msg};
use crate::piece::Pos;
use crate::player::MAX_HEALTH;
use crate::scenario::SCENARIOS;

pub const STEEL: TColor = TColor::Rgb(0x46, 0x82, 0xB4);
const GREY: TColor = TColor::Rgb(0x55, 0x55, 0x55);
const DIM: TColor = TColor::Rgb(0x99, 0x99, 0x99);

pub fn tc(c: Col) -> TColor {
    let (r, g, b) = c.rgb();
    TColor::Rgb(r, g, b)
}

/// Where things are on the screen this frame.
#[derive(Clone, Copy, Debug, Default)]
pub struct Layout {
    pub board_x: u16,
    pub board_y: u16,
    pub cell_w: u16,
    pub rows: u16,
    pub top_row: i32,
    pub side_x: Option<u16>,
    pub status_y: Option<u16>,
    pub area: Rect,
}

impl Layout {
    pub fn compute(g: &Game, area: Rect) -> Layout {
        let wide = area.width >= 100;
        let cell_w: u16 = if area.width >= 80 { 2 } else { 1 };
        let board_w = COLUMNS as u16 * cell_w;
        let side_w: u16 = if wide { 20 } else if cell_w == 1 && area.width >= 40 + 20 { 20 } else { 0 };
        let total_w = board_w + side_w;
        let x0 = area.x + area.width.saturating_sub(total_w) / 2;
        // a title row and a link bar when there is room
        let tall = area.height >= 30;
        let status = side_w == 0;
        let avail = area.height.saturating_sub(if tall { 2 } else { 0 } + if status { 1 } else { 0 });
        let rows = avail.min(ROWS as u16);
        let used = rows + if tall { 2 } else { 0 } + if status { 1 } else { 0 };
        let y0 = area.y + area.height.saturating_sub(used.max(if tall { 30 } else { used })) / 2;
        let board_y = y0 + if tall { 1 } else { 0 };
        let mut top_row = 0;
        if (rows as i32) < ROWS {
            let cur = g.current();
            top_row = (cur.y - rows as i32 / 2).clamp(0, ROWS - rows as i32);
        }
        Layout {
            board_x: x0,
            board_y,
            cell_w,
            rows,
            top_row,
            side_x: if side_w > 0 { Some(x0 + board_w + 1) } else { None },
            status_y: if status { Some(board_y + rows) } else { None },
            area,
        }
    }
    pub fn cell_at(&self, col: u16, row: u16) -> Option<Pos> {
        if col < self.board_x || row < self.board_y {
            return None;
        }
        let x = ((col - self.board_x) / self.cell_w) as i32;
        let y = (row - self.board_y) as i32 + self.top_row;
        let p = Pos::new(x, y);
        if Board::in_bounds(p) && (row - self.board_y) < self.rows { Some(p) } else { None }
    }
}

fn put(buf: &mut Buffer, area: Rect, x: i32, y: i32, s: &str, st: Style) -> i32 {
    let mut x = x;
    for ch in s.chars() {
        if x >= area.x as i32 && x < (area.x + area.width) as i32 && y >= area.y as i32 && y < (area.y + area.height) as i32 {
            let w = unicode_width::UnicodeWidthChar::width(ch).unwrap_or(1).max(1) as i32;
            if let Some(c) = buf.cell_mut((x as u16, y as u16)) {
                c.set_char(ch).set_style(st);
            }
            x += w;
        } else {
            x += 1;
        }
    }
    x
}

/// Writes a line that may hold inline symbols (\u{1}rrggbbX\u{2}).
fn put_rich(buf: &mut Buffer, area: Rect, x: i32, y: i32, s: &str, st: Style) -> i32 {
    let mut x = x;
    let mut rest = s;
    while let Some(i) = rest.find('\u{1}') {
        x = put(buf, area, x, y, &rest[..i], st);
        let after = &rest[i + 1..];
        let code: String = after.chars().take(6).collect();
        let sym_and_more = &after[code.len()..];
        let end = sym_and_more.find('\u{2}').unwrap_or(sym_and_more.len());
        let sym = &sym_and_more[..end];
        let mut sst = st;
        if let Ok(v) = u32::from_str_radix(&code, 16) {
            sst = sst.fg(TColor::Rgb((v >> 16) as u8, (v >> 8) as u8, v as u8));
        }
        let sym = if sym.trim().is_empty() { " " } else { sym };
        x = put(buf, area, x, y, sym, sst);
        x = put(buf, area, x, y, " ", st);
        rest = sym_and_more.get(end + 1..).unwrap_or("");
    }
    put(buf, area, x, y, rest, st)
}

fn fill(buf: &mut Buffer, area: Rect, r: Rect, st: Style) {
    for y in r.y..r.y + r.height {
        for x in r.x..r.x + r.width {
            if x >= area.x && x < area.x + area.width && y >= area.y && y < area.y + area.height {
                if let Some(c) = buf.cell_mut((x, y)) {
                    c.set_char(' ').set_style(st);
                }
            }
        }
    }
}

/// A box with a white border, as the message and dialog panels had.
fn frame(buf: &mut Buffer, area: Rect, r: Rect, st: Style, title: Option<&str>) {
    fill(buf, area, r, st);
    let (x0, y0, x1, y1) = (r.x as i32, r.y as i32, (r.x + r.width - 1) as i32, (r.y + r.height - 1) as i32);
    let b = st.fg(TColor::White);
    for x in x0 + 1..x1 {
        put(buf, area, x, y0, "\u{2500}", b);
        put(buf, area, x, y1, "\u{2500}", b);
    }
    for y in y0 + 1..y1 {
        put(buf, area, x0, y, "\u{2502}", b);
        put(buf, area, x1, y, "\u{2502}", b);
    }
    put(buf, area, x0, y0, "\u{256d}", b);
    put(buf, area, x1, y0, "\u{256e}", b);
    put(buf, area, x0, y1, "\u{2570}", b);
    put(buf, area, x1, y1, "\u{256f}", b);
    if let Some(t) = title {
        put(buf, area, x0 + 2, y0, &format!(" {t} "), b.add_modifier(Modifier::BOLD));
    }
}

pub struct Hover(pub Option<Pos>);

pub fn draw(g: &mut Game, buf: &mut Buffer, area: Rect, hover: Option<Pos>) -> Layout {
    let lay = Layout::compute(g, area);
    g.cell_w = lay.cell_w as i32;
    let bg = g.flash_bg.map(tc).unwrap_or(TColor::Black);
    fill(buf, area, area, Style::default().bg(bg).fg(TColor::White));
    if !g.in_progress && g.flash.is_none() && !g.dialogs.iter().any(|d| matches!(d, Dialog::Page { game_over: true, .. })) {
        draw_title(buf, area);
    } else {
        draw_board(g, buf, area, &lay);
        draw_side(g, buf, area, &lay, hover);
        draw_messages(g, buf, area, &lay);
    }
    draw_dialogs(g, buf, area, &lay);
    lay
}

fn draw_title(buf: &mut Buffer, area: Rect) {
    let art = [
        "  _____ _          _____               _          ",
        " |_   _| |_  ___  |_   _|__ _ __  _ __| |__ ___   ",
        "   | | | ' \\/ -_)   | |/ _ \\ '  \\| '_ \\ '_ (_-<   ",
        "   |_| |_||_\\___|   |_|\\___/_|_|_|_.__/_.__/__/   ",
        "                  of Asciiroth                    ",
    ];
    let y0 = area.y as i32 + 2;
    for (i, l) in art.iter().enumerate() {
        let x = area.x as i32 + (area.width as i32 - l.chars().count() as i32) / 2;
        put(buf, area, x, y0 + i as i32, l, Style::default().fg(tc(crate::color::GOLD)));
    }
}

fn draw_board(g: &Game, buf: &mut Buffer, area: Rect, lay: &Layout) {
    let title = match (&g.board.scenario_name, crate::scenario::by_url(&g.player.scenario_url)) {
        (_, Some(s)) => s.name.to_string(),
        (Some(n), None) => n.clone(),
        _ => String::new(),
    };
    if lay.board_y > area.y {
        put(buf, area, lay.board_x as i32, lay.board_y as i32 - 1, &title, Style::default().fg(STEEL));
    }
    for r in 0..lay.rows as i32 {
        let y = r + lay.top_row;
        for x in 0..COLUMNS {
            let d = &g.display[Board::idx(Pos::new(x, y))];
            let mut st = Style::default();
            st = st.fg(d.fg.map(tc).unwrap_or(TColor::White));
            st = st.bg(d.bg.map(tc).unwrap_or(TColor::Black));
            let sx = lay.board_x as i32 + x * lay.cell_w as i32;
            let sy = lay.board_y as i32 + r;
            let ch = d.ch.chars().next().unwrap_or(' ');
            let ch = if ch == '\u{2003}' || ch == '\u{a0}' { ' ' } else { ch };
            let w = unicode_width::UnicodeWidthChar::width(ch).unwrap_or(1);
            if lay.cell_w == 2 {
                if w >= 2 {
                    put(buf, area, sx, sy, &ch.to_string(), st);
                } else {
                    put(buf, area, sx, sy, &ch.to_string(), st);
                    put(buf, area, sx + 1, sy, " ", st);
                }
            } else {
                let ch = if w >= 2 { '?' } else { ch };
                put(buf, area, sx, sy, &ch.to_string(), st);
            }
        }
    }
}

fn health_bar(h: i32, width: i32) -> (String, String) {
    let filled = ((h as f64 / MAX_HEALTH as f64) * width as f64).round() as i32;
    ("\u{2588}".repeat(filled.max(0) as usize), "\u{2591}".repeat((width - filled).max(0) as usize))
}

fn draw_side(g: &Game, buf: &mut Buffer, area: Rect, lay: &Layout, hover: Option<Pos>) {
    let white = Style::default().fg(TColor::White);
    let steel = Style::default().fg(STEEL);
    if let Some(sx) = lay.side_x {
        let x = sx as i32;
        let mut y = lay.board_y as i32;
        put(buf, area, x, y, &g.player.name, white.add_modifier(Modifier::BOLD));
        y += 1;
        let (a, b) = health_bar(g.health(), 18);
        let xx = put(buf, area, x, y, &a, Style::default().fg(TColor::Rgb(0xcc, 0x22, 0x22)));
        put(buf, area, xx, y, &b, Style::default().fg(GREY));
        y += 1;
        let fl = flags::description(g.player_flags());
        if fl.is_empty() {
            put(buf, area, x, y, "None", Style::default().fg(DIM).add_modifier(Modifier::ITALIC));
            y += 1;
        } else {
            for f in fl {
                put(buf, area, x, y, f, Style::default().fg(TColor::Yellow));
                y += 1;
            }
        }
        y += 1;
        put(buf, area, x, y, "Inventory", steel);
        y += 1;
        let bag = &g.player.bag;
        let entries = &bag.bag.entries;
        const INV: i32 = 11;
        let total = entries.len() as i32;
        let sel = bag.selected_index() as i32;
        let mut start = sel - INV / 2;
        let mut end = start + INV;
        if end > total {
            start -= end - total;
            end = total;
        }
        if start < 0 {
            end += -start;
            start = 0;
        }
        let end = end.min(total);
        for i in start..end {
            let e = &entries[i as usize];
            let selected = bag.is_selected(&e.piece);
            let st = if selected { white.bg(GREY) } else { white };
            let sym = e.piece.symbol();
            let sym_st = st.fg(sym.get_color(false).map(tc).unwrap_or(TColor::White));
            let sym_st = match sym.get_background(false) {
                Some(b) => sym_st.bg(tc(b)),
                None => sym_st,
            };
            let ch = sym.adjusted().chars().next().unwrap_or(' ');
            let ch = if ch == '\u{2003}' { ' ' } else { ch };
            fill(buf, area, Rect::new(sx, y as u16, 19, 1), st);
            put(buf, area, x, y, &ch.to_string(), sym_st);
            let ca = e.piece.ammo_type().is_some();
            let mut name = if e.piece.is_a("EmptyHanded") { "Empty-Handed".to_string() } else { e.piece.name() };
            if e.count > 1 || ca {
                let mut p = String::from(" (");
                if e.count > 1 {
                    p += &format!("x{}", e.count);
                }
                if e.count > 1 && ca {
                    p += "; ";
                }
                if ca {
                    p += &format!("{} shots", e.ammo);
                }
                p += ")";
                name += &p;
            }
            let name: String = name.chars().take(17).collect();
            let nst = if e.piece.is_a("EmptyHanded") { st.add_modifier(Modifier::ITALIC) } else { st };
            put(buf, area, x + 2, y, &name, nst);
            y += 1;
        }
        // what the mouse is over (CellInfoPanel)
        if let Some(p) = hover {
            let mut y = (lay.board_y + lay.rows) as i32 - 4;
            let mut line = |piece_name: String, sym: crate::symbol::Symbol, y: &mut i32| {
                let ch = sym.adjusted().chars().next().unwrap_or(' ');
                let st = Style::default().fg(sym.get_color(false).map(tc).unwrap_or(TColor::White));
                let st = match sym.get_background(false) {
                    Some(b) => st.bg(tc(b)),
                    None => st,
                };
                put(buf, area, x, *y, &ch.to_string(), st);
                let n: String = piece_name.chars().take(17).collect();
                put(buf, area, x + 2, *y, &n, Style::default().fg(DIM));
                *y += 1;
            };
            let t = g.terrain(p);
            line(t.name(), t.symbol(), &mut y);
            if let Some(a) = g.agent(p) {
                line(a.name(), a.symbol(), &mut y);
            }
            if !g.bag_empty(p) && t.not(flags::HIDES_ITEMS) {
                let it = g.cell(p).bag.last().unwrap();
                let n = g.cell(p).bag.count(&it);
                let nm = if n > 1 { format!("{} (x{n})", it.name()) } else { it.name() };
                line(nm, it.symbol(), &mut y);
            }
        }
    }
    // the link bar, or the status line when the side panel has no room
    let foot_y = (lay.board_y + lay.rows) as i32;
    if let Some(sy) = lay.status_y {
        let (a, b) = health_bar(g.health(), 10);
        let mut x = lay.board_x as i32;
        x = put(buf, area, x, sy as i32, &a, Style::default().fg(TColor::Rgb(0xcc, 0x22, 0x22)));
        x = put(buf, area, x, sy as i32, &b, Style::default().fg(GREY));
        let sel = g.selected();
        let name = if sel.is_a("EmptyHanded") { "Empty-Handed".into() } else { sel.name() };
        let ammo = if sel.ammo_type().is_some() { format!(" ({} shots)", g.player.bag.ammo_of(&sel)) } else { String::new() };
        let fl = flags::description(g.player_flags()).join(", ");
        let s = format!(
            "  {} {}/{}{}  {}",
            name,
            g.player.bag.selected_index() + 1,
            g.player.bag.bag.size(),
            ammo,
            fl
        );
        put(buf, area, x, sy as i32, &s, white);
    } else if foot_y < (area.y + area.height) as i32 {
        let bar = "F1 Help | F3 Save | Esc Game Menu | F7 Extended fonts | F10 Save & Quit | \u{a9} 2009 Alx Dark";
        let x = lay.board_x as i32 + ((COLUMNS * lay.cell_w as i32) - bar.chars().count() as i32).max(0) / 2;
        put(buf, area, x, foot_y + 1, bar, Style::default().fg(STEEL));
    }
}

fn draw_messages(g: &Game, buf: &mut Buffer, area: Rect, lay: &Layout) {
    let rects = g.msg_rects(lay.cell_w as i32);
    let st = Style::default().fg(TColor::White).bg(TColor::Black);
    for (m, r) in g.msgs.iter().zip(rects.iter()) {
        let lines = wrap_msg(&m.shown, MSG_WIDTH - 4);
        let x0 = lay.board_x as i32 + r.x0;
        let y0 = lay.board_y as i32 + r.y0 - lay.top_row;
        let h = lines.len() as u16 + 2;
        let rr = Rect::new(x0.max(0) as u16, y0.max(0) as u16, MSG_WIDTH as u16, h);
        frame(buf, area, rr, st, None);
        for (i, l) in lines.iter().enumerate() {
            put_rich(buf, area, x0 + 2, y0 + 1 + i as i32, l, st);
        }
    }
}

fn centered(area: Rect, w: u16, h: u16) -> Rect {
    let w = w.min(area.width);
    let h = h.min(area.height);
    Rect::new(area.x + (area.width - w) / 2, area.y + (area.height - h) / 2, w, h)
}

fn text_box(buf: &mut Buffer, area: Rect, title: Option<&str>, lines: &[String], w: u16, scroll: usize) {
    let st = Style::default().fg(TColor::White).bg(TColor::Black);
    let maxh = area.height.saturating_sub(2).max(5);
    let h = (lines.len() as u16 + 2).min(maxh);
    let r = centered(area, w, h);
    frame(buf, area, r, st, title);
    let inner = (h - 2) as usize;
    for (i, l) in lines.iter().skip(scroll).take(inner).enumerate() {
        put_rich(buf, area, r.x as i32 + 2, r.y as i32 + 1 + i as i32, l, st);
    }
}

pub fn main_menu_items(g: &Game) -> Vec<&'static str> {
    let mut v = Vec::new();
    if g.in_progress {
        v.push("Play");
        v.push("Save Game");
    }
    v.push("Load Game");
    v.push("New Game");
    v.push("Help");
    v.push("About");
    v.push("Quit");
    v
}

fn draw_dialogs(g: &Game, buf: &mut Buffer, area: Rect, lay: &Layout) {
    let st = Style::default().fg(TColor::White).bg(TColor::Black);
    let Some(d) = g.dialogs.last() else { return };
    match d {
        Dialog::Modal(lines) => {
            let mut wrapped = Vec::new();
            for (i, l) in lines.iter().enumerate() {
                if i == lines.len() - 1 {
                    wrapped.push(format!("\u{1}4682b4\u{2}{l}"));
                } else {
                    wrapped.extend(wrap_msg(std::slice::from_ref(l), 34));
                }
            }
            // beside the player, as CellMessageModalPanel
            let cur = g.current();
            let w: u16 = 38;
            let h = (wrapped.len() as u16 + 2).min(area.height);
            let px = lay.board_x as i32 + cur.x * lay.cell_w as i32 + lay.cell_w as i32 + 2;
            let py = lay.board_y as i32 + cur.y - lay.top_row;
            let mut x = px;
            let mut y = py;
            if x + w as i32 > (area.x + area.width) as i32 {
                x = lay.board_x as i32 + cur.x * lay.cell_w as i32 - w as i32 - 1;
            }
            if x < area.x as i32 {
                x = area.x as i32;
            }
            if y + h as i32 > (area.y + area.height) as i32 {
                y = (area.y + area.height) as i32 - h as i32;
            }
            let r = Rect::new(x as u16, y.max(0) as u16, w, h);
            frame(buf, area, r, st, None);
            for (i, l) in wrapped.iter().enumerate() {
                // the prompt line is drawn small and steel blue in the original
                if let Some(rest) = l.strip_prefix("\u{1}4682b4\u{2}") {
                    put(buf, area, x + 2, y + 1 + i as i32, rest, st.fg(STEEL));
                } else {
                    put_rich(buf, area, x + 2, y + 1 + i as i32, l, st);
                }
            }
        }
        Dialog::Page { title, text, .. } => {
            let w = 64.min(area.width);
            let mut lines = wrap(text, (w - 4) as usize);
            lines.push(String::new());
            lines.push("\u{1}4682b4\u{2}Enter to close, arrows to scroll".into());
            let scroll = g.page_scroll.min(lines.len().saturating_sub(1));
            text_box(buf, area, Some(title), &lines, w, scroll);
        }
        Dialog::MainMenu { sel } => {
            let items = main_menu_items(g);
            let w = 30;
            let h = items.len() as u16 + 4;
            let r = centered(area, w, h);
            frame(buf, area, r, st, Some("The Tombs of Asciiroth"));
            for (i, it) in items.iter().enumerate() {
                let s = if i == *sel { st.fg(TColor::Black).bg(STEEL) } else { st };
                let label = format!("  {:<22}", it);
                put(buf, area, r.x as i32 + 3, r.y as i32 + 2 + i as i32, &label, s);
            }
        }
        Dialog::NewGame { name, sel, field, error } => {
            let w = 64u16.min(area.width);
            let r = centered(area, w, 22);
            frame(buf, area, r, st, Some("New Game"));
            let x = r.x as i32 + 2;
            let mut y = r.y as i32 + 1;
            put(buf, area, x, y, "What is your name, adventurer?", st);
            y += 1;
            let fs = if *field == 0 { st.bg(GREY) } else { st.bg(TColor::Rgb(0x22, 0x22, 0x22)) };
            fill(buf, area, Rect::new(x as u16, y as u16, 24, 1), fs);
            let cursor = if *field == 0 { "_" } else { "" };
            put(buf, area, x, y, &format!("{name}{cursor}"), fs);
            y += 1;
            if let Some(e) = error {
                put(buf, area, x, y, e, st.fg(TColor::Red));
            }
            y += 2;
            put(buf, area, x, y, "Select a scenario", st);
            y += 1;
            for (i, s) in SCENARIOS.iter().enumerate() {
                let ss = if i == *sel { if *field == 1 { st.fg(TColor::Black).bg(STEEL) } else { st.bg(GREY) } } else { st };
                put(buf, area, x, y, &format!(" {:<28}", s.name), ss);
                y += 1;
            }
            y += 1;
            let s = &SCENARIOS[*sel];
            put(buf, area, x, y, s.name, st.add_modifier(Modifier::BOLD));
            y += 1;
            put(buf, area, x, y, &format!("by {}", s.creator), st.fg(DIM));
            y += 1;
            for l in wrap(s.description, (w - 4) as usize) {
                put(buf, area, x, y, &l, st);
                y += 1;
            }
            put(buf, area, x, r.y as i32 + r.height as i32 - 2, "Tab: name/scenario   Enter: play   Esc: cancel", st.fg(STEEL));
        }
        Dialog::LoadGame { sel, names } => {
            let w = 40;
            let h = (names.len() as u16 + 5).max(7);
            let r = centered(area, w, h);
            frame(buf, area, r, st, Some("Load Game"));
            if names.is_empty() {
                put(buf, area, r.x as i32 + 2, r.y as i32 + 2, "No saved games yet.", st);
            }
            for (i, n) in names.iter().enumerate() {
                let s = if i == *sel { st.fg(TColor::Black).bg(STEEL) } else { st };
                put(buf, area, r.x as i32 + 2, r.y as i32 + 1 + i as i32, &format!(" {:<34}", n), s);
            }
            put(buf, area, r.x as i32 + 2, r.y as i32 + h as i32 - 2, "Enter: load  Del: delete  Esc", st.fg(STEEL));
        }
        Dialog::SaveGame { name, error } => {
            let r = centered(area, 40, 7);
            frame(buf, area, r, st, Some("Save"));
            put(buf, area, r.x as i32 + 2, r.y as i32 + 1, "Save game as", st);
            fill(buf, area, Rect::new(r.x + 2, r.y + 2, 30, 1), st.bg(GREY));
            put(buf, area, r.x as i32 + 2, r.y as i32 + 2, &format!("{name}_"), st.bg(GREY));
            if let Some(e) = error {
                put(buf, area, r.x as i32 + 2, r.y as i32 + 3, e, st.fg(TColor::Red));
            }
            put(buf, area, r.x as i32 + 2, r.y as i32 + 5, "Enter: save  Esc: cancel", st.fg(STEEL));
        }
        Dialog::ConfirmDelete { name } => {
            text_box(buf, area, Some("Delete"), &[format!("Delete the saved game {name}?"), String::new(), "y: delete   n: keep".into()], 44, 0);
        }
        Dialog::ConfirmQuit => {
            text_box(
                buf,
                area,
                Some("Quit"),
                &["Quit without saving?".into(), String::new(), "y: quit   n: back   s: save and quit".into()],
                44,
                0,
            );
        }
        Dialog::Error(e) => {
            let mut lines = wrap(e, 50);
            lines.push(String::new());
            lines.push("\u{1}4682b4\u{2}Enter to continue".into());
            text_box(buf, area, Some("Error"), &lines, 56, 0);
        }
        Dialog::Loading => {}
    }
    let _ = vis_len;
}
