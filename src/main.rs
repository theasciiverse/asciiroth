//! The Tombs of Asciiroth, Alx Dark's 2009 puzzle adventure in a world of
//! coloured characters, ported from Java (GWT) to Rust for the terminal.

#![allow(dead_code)]

mod agentutils;
mod bag;
mod board;
mod color;
mod demo;
mod combat;
mod dir;
mod flags;
mod game;
mod html;
mod io;
mod piece;
mod pieces;
mod player;
mod registry;
mod scenario;
mod state;
mod symbol;
mod terrainutils;
mod ui;

#[cfg(test)]
mod tests;

use std::io::Write as _;
use std::process::ExitCode;
use std::time::{Duration, Instant};

use ratatui::crossterm::event::{
    self, DisableMouseCapture, EnableMouseCapture, Event as CEvent, KeyCode, KeyEvent, KeyEventKind, KeyEventState,
    KeyModifiers, KeyboardEnhancementFlags, MouseButton, MouseEventKind, PopKeyboardEnhancementFlags,
    PushKeyboardEnhancementFlags,
};
use ratatui::crossterm::execute;

use game::{Dialog, Game, Key};

const HELP: &str = "The Tombs of Asciiroth: a puzzle adventure drawn in coloured characters.

Usage: asciiroth [options]

  --new NAME          start a new game as NAME without the menus
  --scenario ID       with --new: tutorial, goldcastle or toa (the default)
  --load NAME         load a saved game
  --extended-fonts    the extended character set of the original's option
  --demo              watch the tutorial played by itself
  --version           print the version
  --help              this help

Keys: arrows, h j k l and y u b n (or the number pad) move; shift or ctrl
with a direction fires; a s select, Enter uses, t throws, d drops, p picks
up, z climbs stairs; Esc is the game menu, F1 help, F3 save.

Saved games, settings and the session log (session.log; the level is set by
ASCIIROTH_LOG or RUST_LOG, default info) are in $XDG_STATE_HOME/asciiroth
(~/.local/state/asciiroth).";

fn version() -> String {
    format!("The Tombs of Asciiroth {}", env!("CARGO_PKG_VERSION"))
}

fn init_logging() {
    let Some(dir) = io::state_dir() else { return };
    let Ok(file) = std::fs::File::create(dir.join("session.log")) else { return };
    let level = std::env::var("ASCIIROTH_LOG").or_else(|_| std::env::var("RUST_LOG")).unwrap_or_else(|_| "info".into());
    env_logger::Builder::new()
        .parse_filters(&level)
        .target(env_logger::Target::Pipe(Box::new(file)))
        .format(|buf, rec| writeln!(buf, "{} {:<5} {}", buf.timestamp_millis(), rec.level(), rec.args()))
        .init();
}

fn settings_path() -> Option<std::path::PathBuf> {
    io::state_dir().map(|d| d.join("settings.txt"))
}

fn load_settings() {
    if let Some(p) = settings_path() {
        if let Ok(s) = std::fs::read_to_string(p) {
            for l in s.lines() {
                if l.trim() == "extended_fonts = true" {
                    game::set_extended_fonts(true);
                }
            }
        }
    }
}

pub fn save_settings() {
    if let Some(p) = settings_path() {
        let _ = std::fs::write(p, format!("extended_fonts = {}\n", game::extended_fonts()));
    }
}

fn main() -> ExitCode {
    let args: Vec<String> = std::env::args().skip(1).collect();
    let mut new_name = None;
    let mut scenario = "toa".to_string();
    let mut load = None;
    let mut ext = false;
    let mut demo = false;
    let mut seed_arg: Option<u64> = None;
    let mut i = 0;
    while i < args.len() {
        match args[i].as_str() {
            "--help" | "-h" => {
                println!("{HELP}");
                return ExitCode::SUCCESS;
            }
            "--version" | "-V" => {
                println!("{}", version());
                return ExitCode::SUCCESS;
            }
            "--new" => {
                i += 1;
                new_name = args.get(i).cloned();
            }
            "--scenario" => {
                i += 1;
                scenario = args.get(i).cloned().unwrap_or_default();
            }
            "--load" => {
                i += 1;
                load = args.get(i).cloned();
            }
            "--extended-fonts" => ext = true,
            "--demo" => demo = true,
            "--seed" => {
                i += 1;
                seed_arg = args.get(i).and_then(|s| s.parse().ok());
            }
            a => {
                eprintln!("asciiroth: unknown option {a}\n\n{HELP}");
                return ExitCode::from(2);
            }
        }
        i += 1;
    }
    init_logging();
    log::info!("{} starting", version());
    load_settings();
    if ext {
        game::set_extended_fonts(true);
    }
    let seed = std::time::SystemTime::now().duration_since(std::time::UNIX_EPOCH).map(|d| d.as_nanos() as u64).unwrap_or(7);
    let mut g = Game::new(seed_arg.unwrap_or(seed));
    let mut bot = None;
    if demo {
        g.new_game("Demo", "scenarios/tutorial/");
        bot = Some(demo::Bot::new(demo::tutorial()));
    } else if let Some(n) = new_name {
        let url = format!("scenarios/{scenario}/");
        if scenario::by_url(&url).is_none() {
            eprintln!("asciiroth: no scenario {scenario} (tutorial, goldcastle, toa)");
            return ExitCode::from(2);
        }
        g.new_game(&n, &url);
    } else if let Some(n) = load {
        g.load_game(&n);
    } else {
        g.push_dialog(Dialog::MainMenu { sel: 0 });
    }
    let r = run(&mut g, bot);
    match r {
        Ok(()) => ExitCode::SUCCESS,
        Err(e) => {
            eprintln!("asciiroth: {e}");
            ExitCode::FAILURE
        }
    }
}

fn run(g: &mut Game, bot: Option<demo::Bot>) -> std::io::Result<()> {
    let mut terminal = ratatui::init();
    let mut out = std::io::stdout();
    execute!(out, EnableMouseCapture)?;
    let enhanced = matches!(ratatui::crossterm::terminal::supports_keyboard_enhancement(), Ok(true));
    if enhanced {
        let _ = execute!(out, PushKeyboardEnhancementFlags(KeyboardEnhancementFlags::DISAMBIGUATE_ESCAPE_CODES));
    }
    let result = event_loop(g, &mut terminal, bot);
    if enhanced {
        let _ = execute!(out, PopKeyboardEnhancementFlags);
    }
    let _ = execute!(out, DisableMouseCapture);
    ratatui::restore();
    log::info!("quit");
    result
}

fn event_loop(g: &mut Game, terminal: &mut ratatui::DefaultTerminal, mut bot: Option<demo::Bot>) -> std::io::Result<()> {
    let mut last = Instant::now();
    let mut lay = ui::Layout::default();
    let mut hover = None;
    let mut last_snapshot = Instant::now();
    // the demo player: a key every other frame, messages read for a moment
    let mut bot_frame = 0u64;
    let mut dialog_since: Option<Instant> = None;
    while !g.quit {
        if let Some(b) = bot.as_mut() {
            if g.is_paused() || !g.in_progress {
                let since = *dialog_since.get_or_insert_with(Instant::now);
                let wait = if g.in_progress { 1800 } else { 4000 };
                if g.flash.is_none() && since.elapsed() > Duration::from_millis(wait) {
                    dialog_since = None;
                    if !g.in_progress {
                        g.quit = true;
                    } else {
                        g.pop_dialog();
                    }
                }
            } else {
                dialog_since = None;
                if g.frames >= bot_frame + 2 && g.input.processed && g.pending.is_none() {
                    bot_frame = g.frames;
                    if let Some(k) = b.next_key(g) {
                        g.key_down(k, false);
                    }
                }
            }
        }
        terminal.draw(|f| {
            let area = f.area();
            lay = ui::draw(g, f.buffer_mut(), area, hover);
        })?;
        if event::poll(Duration::from_millis(15))? {
            match event::read()? {
                CEvent::Key(k) if k.kind != KeyEventKind::Release => on_key(g, k),
                CEvent::Mouse(m) => match m.kind {
                    MouseEventKind::Down(MouseButton::Left) => {
                        if let Some(p) = lay.cell_at(m.column, m.row) {
                            log::debug!("click {},{}", p.x, p.y);
                            g.click(p, m.modifiers.contains(KeyModifiers::SHIFT));
                        }
                    }
                    MouseEventKind::Moved => hover = lay.cell_at(m.column, m.row),
                    MouseEventKind::ScrollUp if !g.is_paused() && g.in_progress => g.select_up(),
                    MouseEventKind::ScrollDown if !g.is_paused() && g.in_progress => g.select_down(),
                    _ => {}
                },
                _ => {}
            }
        }
        let now = Instant::now();
        let dt = now.duration_since(last).as_secs_f64() * 1000.0;
        last = now;
        g.advance(dt.min(250.0));
        if now.duration_since(last_snapshot) > Duration::from_secs(1) && g.in_progress {
            last_snapshot = now;
            let c = g.current();
            log::debug!(
                "state: board {} at {},{} health {} flags {:#x} holding {} paused {}",
                g.player.board_id,
                c.x,
                c.y,
                g.health(),
                g.player_flags(),
                g.selected().name(),
                g.is_paused()
            );
        }
    }
    Ok(())
}

/// Maps a terminal key to the game's keys; shift or ctrl makes a special
/// (firing) command, as in the browser.
fn to_key(k: &KeyEvent) -> Option<(Key, bool)> {
    let shift = k.modifiers.contains(KeyModifiers::SHIFT);
    let ctrl = k.modifiers.contains(KeyModifiers::CONTROL);
    let keypad = k.state.contains(KeyEventState::KEYPAD);
    let key = match k.code {
        KeyCode::Up => Key::Up,
        KeyCode::Down => Key::Down,
        KeyCode::Left => Key::Left,
        KeyCode::Right => Key::Right,
        KeyCode::Home => Key::Num(7),
        KeyCode::PageUp => Key::Num(9),
        KeyCode::End => Key::Num(1),
        KeyCode::PageDown => Key::Num(3),
        KeyCode::KeypadBegin => Key::Num(5),
        KeyCode::Enter => Key::Enter,
        KeyCode::Esc => Key::Esc,
        KeyCode::F(n) => Key::F(n),
        KeyCode::Char(c) if keypad && c.is_ascii_digit() => Key::Num(c as u8 - b'0'),
        KeyCode::Char(c) => {
            if ctrl && c == 'c' {
                return None;
            }
            let lower = c.to_ascii_lowercase();
            // shift with a letter arrives as the capital
            let special = shift || ctrl || (c.is_ascii_uppercase() && "HJKLYUBN".contains(c));
            return Some((Key::Char(lower), special));
        }
        _ => return None,
    };
    Some((key, shift || ctrl))
}

fn on_key(g: &mut Game, k: KeyEvent) {
    if k.code == KeyCode::Char('c') && k.modifiers.contains(KeyModifiers::CONTROL) {
        log::info!("ctrl-c");
        g.quit = true;
        return;
    }
    let Some((key, special)) = to_key(&k) else { return };
    if g.is_paused() || !g.in_progress {
        dialog_key(g, key, &k);
        return;
    }
    if g.pending.is_some() || g.flash.is_some() {
        return;
    }
    if key == Key::F(7) {
        game::set_extended_fonts(!game::extended_fonts());
        save_settings();
        g.rerender_board();
        return;
    }
    g.key_down(key, special);
}

fn dialog_key(g: &mut Game, key: Key, k: &KeyEvent) {
    log::debug!("dialog key {:?}", key);
    let Some(top) = g.dialogs.last().cloned() else {
        if !g.in_progress && g.flash.is_none() {
            g.push_dialog(Dialog::MainMenu { sel: 0 });
        }
        return;
    };
    let n = g.dialogs.len();
    match top {
        Dialog::Modal(_) => {
            if matches!(key, Key::Enter | Key::Esc | Key::Num(5)) {
                g.pop_dialog();
            }
        }
        Dialog::Page { game_over, .. } => match key {
            Key::Up | Key::Char('k') => g.page_scroll = g.page_scroll.saturating_sub(1),
            Key::Down | Key::Char('j') => g.page_scroll += 1,
            Key::Num(9) => g.page_scroll = g.page_scroll.saturating_sub(10),
            Key::Num(3) | Key::Char(' ') => g.page_scroll += 10,
            Key::Enter | Key::Esc => {
                g.page_scroll = 0;
                g.pop_dialog();
                if game_over {
                    g.push_dialog(Dialog::MainMenu { sel: 0 });
                }
            }
            _ => {}
        },
        Dialog::MainMenu { sel } => {
            let items = ui::main_menu_items(g);
            match key {
                Key::Up | Key::Char('k') => g.dialogs[n - 1] = Dialog::MainMenu { sel: (sel + items.len() - 1) % items.len() },
                Key::Down | Key::Char('j') => g.dialogs[n - 1] = Dialog::MainMenu { sel: (sel + 1) % items.len() },
                Key::Esc | Key::F(5) => {
                    if g.in_progress {
                        g.pop_dialog();
                    }
                }
                Key::Enter => match items[sel] {
                    "Play" => {
                        g.pop_dialog();
                    }
                    "Save Game" => {
                        let name = g.player.name.clone();
                        g.push_dialog(Dialog::SaveGame { name, error: None });
                    }
                    "Load Game" => g.push_dialog(Dialog::LoadGame { sel: 0, names: io::saved_games() }),
                    "New Game" => g.push_dialog(Dialog::NewGame { name: String::new(), sel: 2, field: 0, error: None }),
                    "Help" => {
                        let text = scenario::system_page("help.html").map(|h| html::to_text(&h)).unwrap_or_default();
                        g.push_dialog(Dialog::Page { title: "Help".into(), text, game_over: false });
                    }
                    "About" => {
                        let text = about_text();
                        g.push_dialog(Dialog::Page { title: "About".into(), text, game_over: false });
                    }
                    "Quit" => {
                        if g.in_progress {
                            g.push_dialog(Dialog::ConfirmQuit);
                        } else {
                            g.quit = true;
                        }
                    }
                    _ => {}
                },
                _ => {}
            }
        }
        Dialog::NewGame { mut name, mut sel, mut field, .. } => {
            let mut error = None;
            match (key, k.code) {
                (Key::Esc, _) => {
                    g.pop_dialog();
                    return;
                }
                (_, KeyCode::Tab) | (_, KeyCode::BackTab) => field = 1 - field,
                (Key::Up, _) if field == 1 => sel = (sel + SCENARIOS_LEN - 1) % SCENARIOS_LEN,
                (Key::Down, _) if field == 1 => sel = (sel + 1) % SCENARIOS_LEN,
                (Key::Up, _) | (Key::Down, _) => field = 1 - field,
                (Key::Enter, _) => {
                    let taken = io::saved_games().iter().any(|s| io::stem(s) == io::stem(&name));
                    if name.trim().is_empty() {
                        error = Some("Please enter a name.".to_string());
                    } else if taken {
                        error = Some("That name is already taken.".to_string());
                    } else {
                        let url = scenario::SCENARIOS[sel].url;
                        g.new_game(&name, url);
                        return;
                    }
                }
                (_, KeyCode::Backspace) if field == 0 => {
                    name.pop();
                }
                (_, KeyCode::Char(c)) if field == 0 && name.chars().count() < 20 => name.push(c),
                (_, KeyCode::Char('k')) => sel = (sel + SCENARIOS_LEN - 1) % SCENARIOS_LEN,
                (_, KeyCode::Char('j')) => sel = (sel + 1) % SCENARIOS_LEN,
                _ => {}
            }
            g.dialogs[n - 1] = Dialog::NewGame { name, sel, field, error };
        }
        Dialog::LoadGame { sel, names } => match (key, k.code) {
            (Key::Esc, _) => {
                g.pop_dialog();
            }
            (Key::Up, _) | (Key::Char('k'), _) if !names.is_empty() => {
                g.dialogs[n - 1] = Dialog::LoadGame { sel: (sel + names.len() - 1) % names.len(), names }
            }
            (Key::Down, _) | (Key::Char('j'), _) if !names.is_empty() => {
                g.dialogs[n - 1] = Dialog::LoadGame { sel: (sel + 1) % names.len(), names }
            }
            (Key::Enter, _) if !names.is_empty() => {
                let name = names[sel].clone();
                g.pop_all();
                g.load_game(&name);
            }
            (_, KeyCode::Delete) | (Key::Char('x'), _) if !names.is_empty() => {
                g.push_dialog(Dialog::ConfirmDelete { name: names[sel].clone() })
            }
            _ => {}
        },
        Dialog::ConfirmDelete { name } => {
            if matches!(key, Key::Char('y')) {
                io::delete_game(&name);
                g.pop_dialog();
                if let Some(Dialog::LoadGame { .. }) = g.dialogs.last() {
                    let n = g.dialogs.len();
                    g.dialogs[n - 1] = Dialog::LoadGame { sel: 0, names: io::saved_games() };
                }
            } else if matches!(key, Key::Char('n') | Key::Esc) {
                g.pop_dialog();
            }
        }
        Dialog::SaveGame { mut name, .. } => match (key, k.code) {
            (Key::Esc, _) => {
                g.pop_dialog();
            }
            (Key::Enter, _) => {
                if name.trim().is_empty() {
                    g.dialogs[n - 1] = Dialog::SaveGame { name, error: Some("Please enter a name.".into()) };
                } else {
                    g.pop_all();
                    g.save_game(&name, false);
                }
            }
            (_, KeyCode::Backspace) => {
                name.pop();
                g.dialogs[n - 1] = Dialog::SaveGame { name, error: None };
            }
            (_, KeyCode::Char(c)) if name.chars().count() < 20 => {
                name.push(c);
                g.dialogs[n - 1] = Dialog::SaveGame { name, error: None };
            }
            _ => {}
        },
        Dialog::ConfirmQuit => match key {
            Key::Char('y') => g.quit = true,
            Key::Char('s') => {
                let name = g.player.name.clone();
                g.pop_all();
                g.save_game(&name, true);
            }
            Key::Char('n') | Key::Esc => {
                g.pop_dialog();
            }
            _ => {}
        },
        Dialog::Error(_) => {
            if matches!(key, Key::Enter | Key::Esc) {
                g.pop_dialog();
                if !g.in_progress && g.dialogs.is_empty() {
                    g.push_dialog(Dialog::MainMenu { sel: 0 });
                }
            }
        }
        Dialog::Loading => {}
    }
}

const SCENARIOS_LEN: usize = 3;

fn about_text() -> String {
    let about = scenario::system_page("about.html").map(|h| html::to_text(&h)).unwrap_or_default();
    // the about page ends with the Gears and AIR notices, which this edition
    // does not include
    let cut = about.find("Google Gears").unwrap_or(about.len());
    let about = about[..cut].trim_end().replace("Version @app.version@.", "");
    format!("{}\n\nThis terminal edition: {}, Asciiverse.", about.trim(), version())
}
