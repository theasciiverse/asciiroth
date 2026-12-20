<p align="center"><a href="https://asciiverse.sh"><img src="https://asciiverse.sh/img/logo.png" alt="Asciiverse: where text comes alive" width="396"></a></p>

> Part of [Asciiverse](https://asciiverse.sh), a free collection of over 400 terminal games and programs, old and new, installed and launched by one small client, [av](https://asciiverse.sh/get-av.html). To play this one: `av install asciiroth`

# The Tombs of Asciiroth

**When your crew said they would leave you here to die, they weren't
kidding!**

You are an archaeologist marooned on the isles of Asciiroth, where the last
kings of a vanished civilisation lie buried and trade ships no longer call.
One artifact from those tombs, even a statuette, would make your name
forever. First you have to find it, and then you have to find a way home.

The whole world is drawn in coloured characters. You are the `@`. The sea
rolls in blue, the Kreniak Desert drifts with tumbleweeds, willows and
cypresses crowd the islands, and the tombs are full of things with long
memories: Rhindles that rush you in packs, Sleestaks with crossbows,
Optilisks whose bullets paralyse, Cephalids that turn you to stone, Tetrites
that split in two each time you hit them, and Hooloovoos, hyper-intelligent
shades of the colour blue, which nothing seems to touch. At the centre of it
all waits Asciiroth itself, the idiot god that blasphemes and blubbers at
the centre of the universe.

It is a puzzle game as much as an adventure. Boulders roll into pits to make
bridges, coloured keys open coloured doors, switches and pressure plates
throw gates open across the board, reflectors bounce your arrows round
corners, and a careless push can shut the only way back. Pick up a red ring
and walk through lava; drop a fish and the monsters forget you for a moment;
toss a gold coin in a wishing well, once.

Three scenarios come with it:

- **Tutorial**: a short walk through everything you need to know
- **The Chalice of Goldcastle**, by anna anthropy: your pilgrimage through
  the desert ends at the holy site of the legendary Chalice, and the
  turnstiles lie still and the ticket booth is abandoned
- **The Tombs of Asciiroth**: the big one, 79 boards of islands, deserts,
  catacombs, lighthouses and a pirates' cave

## Controls

- **Arrows** or **h j k l**: move; **y u b n** or the number pad
  (**Home PgUp End PgDn**) move diagonally
- **Shift** or **Ctrl** with a direction: fire the weapon in hand
- **a** and **s**: choose an item; **Enter**: use it; **t** then a direction:
  throw it; **d**: drop it; **e**: empty your hands; **w**: your first weapon
- **p** or **.**: pick up; **1** to **0**: pick up that item from the list;
  **r**: rotate a long list
- **c** and **v**: move the chosen item up and down the inventory
- **z**: climb stairs or a cave entrance; **5** on the keypad: the obvious
  thing (pick up, climb, use)
- **Mouse**: click to walk, shift-click to fire, click yourself to step off
  the edge of a board or do the obvious thing; the wheel chooses items
- **Esc**: game menu; **F1**: help; **F3**: save; **F7**: extended
  characters; **F10**: save and quit

Save before you try a puzzle you are not sure of. Saving at the wrong time
can be fatal.

## History

Alx Dark had been trying to make this game since 1980, and other things
kept getting in the way. In 2008 he finally wrote it, in Java compiled to
JavaScript by the Google Web Toolkit, so it ran in any browser, with Google
Gears or HTML 5 storage to keep your saves and an Adobe AIR edition for the
desktop. Ryan Gordon hosted it at icculus.org, along with a map editor that
let anyone build scenarios, and anna anthropy built The Chalice of
Goldcastle with it. Version 0.7 came out on 24 July 2009. This edition is a
port of that release to Rust, faithful to its rules, its maps, its words and
its colours, so the tombs open again in a terminal.

## Credits

- The Tombs of Asciiroth: Alx Dark (2008, 2009); playtesting by Corwin Dark
  and Mark Savage
- The Chalice of Goldcastle: anna anthropy
- Terminal edition: Asciiverse
- License: Apache-2.0 (see LICENSE)

## Building

    cargo build --release

The scenarios are read from the original map files in
`game/src/us/asciiroth/public/scenarios/` and compiled into the binary.
Saved games, settings and the session log (`session.log`; set the level
with `ASCIIROTH_LOG` or `RUST_LOG`) are kept in
`$XDG_STATE_HOME/asciiroth` (`~/.local/state/asciiroth`). Drawn for a
100x30 terminal; at 80x24 the board scrolls and the side panel becomes a
status line. `asciiroth --help` lists the options. The original Java
source and its history are in `game/`, `editor/` and `misc/`; see
UPSTREAM.md.
