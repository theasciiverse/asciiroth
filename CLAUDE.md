# The Tombs of Asciiroth (asciiroth)

Alx Dark's 2009 puzzle adventure (Java, GWT, Apache-2.0), ported to Rust +
Ratatui for the Asciiverse catalog. Catalog id `asciiroth`, repo
theasciiverse/asciiroth (created private 2026-12-06; going public is
David's step). Our version: 0.9.0 (1.0.0 once David has played it through).

## Layout

- `upstream` branch: the whole Subversion history of
  svn://svn.icculus.org/asciiroth (/trunk), replayed by a small ra_svn
  reader because neither svn nor git-svn was installed; tags `upstream/*`.
  See UPSTREAM.md.
- `asciiverse` branch (default): the Java tree untouched, plus the port:
  `Cargo.toml`, `build.rs` (embeds the scenario maps and help pages from
  `game/src/us/asciiroth/public/`), `src/`.
- `src/` maps onto the Java: `game.rs` (Game, Cell, Board walks, Events,
  InputManager), `piece.rs` (the interfaces, with AbstractTerrain/Agent/Item
  as trait defaults), `registry.rs` (pieces made from keys and cached:
  same key, same Rc), `io.rs` (BoardReader/Writer and PlayerReader/Writer
  in the original JSON; saves), `agentutils.rs`, `terrainutils.rs`,
  `player.rs`, `pieces/` (one module per Java package; terrain is split
  into `terrain.rs` A to L and `terrain2.rs` M to Z), `ui.rs` (screen and
  dialogs), `demo.rs` (the bot: path finding, fighting; drives `--demo`
  and the scripted routes), `tests.rs`.
- Every piece handler gets `me` (the Rc it was called through) and
  `&mut Game`; cells are `Pos`. instanceof is `is_a("ClassName")`.

## Faithfulness notes

Ported class by class; deliberate differences (each also in the module):
places where the Java would crash on a missing cell return quietly; the
Hooloovoo theft loop and Asciiroth's ray search are bounded; ammunition
held in a weapon is saved (the Java lost it); PitTrap drops the player
right after the damage instead of after a 200 ms timer; Java quirks kept
on purpose (Agentray's serializer makes a Weakray, Trigger.proxy makes a
plain Trigger, Scrub is named "Scrum"). Numpad digits are told from the
top row only where the terminal reports keypad keys; Home/End/PgUp/PgDn
work as the diagonals everywhere.

## Testing

`cargo test`: unit tests per module, every map loads and round-trips,
a monkey plays every board of every scenario (no panics), the tutorial is
played start to win by key presses, the opening of the Tombs with a board
change and save/load, and the Tombs endgame (shards into engines,
transporter home, win). Tests never touch the state folder. Builds and
tests under `systemd-run --user --scope -p MemoryMax=4G`.

## Release

Tag `vX.Y.Z` (matching Cargo.toml) on `asciiverse`; the workflow builds
Linux musl (x86_64, aarch64), macOS (macos-15, macos-15-intel) and Windows
(x86_64, aarch64), Rust pinned to 1.93.1. Preview:
`asciiverse/record-preview.sh target/release/asciiroth` (the `--demo`
tutorial, 100x30, about 50 s). Catalog drafts in `asciiverse/`.

## Next

- David plays The Tombs of Asciiroth through; then 1.0.0.
- The map editor (the Java `editor/`) is not ported; a later stretch.
