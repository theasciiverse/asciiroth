# Upstream

The Tombs of Asciiroth was written by Alx Dark between 2008 and 2009, in
Java compiled to JavaScript with the Google Web Toolkit, and released as a
browser game and an Adobe AIR desktop app, with a map editor.

- Home page: https://icculus.org/asciiroth/ (version 0.7, 24 July 2009)
- Source: Subversion at `svn://svn.icculus.org/asciiroth`, hosted by Ryan
  Gordon at icculus.org. The home page gives `trunk/asciiroth` as the path
  to check out; the code is at `/trunk` (with `game`, `editor` and `misc`
  folders), and `trunk/asciiroth` is not in the repository.
- Licence: Apache 2.0. The home page says "The Tombs of Asciiroth and the
  map editor are provided under the Apache 2.0 license", the about page in
  the game says the same, and the Java sources carry the Apache 2.0 header
  ("Copyright 2008 Alx Dark"). The scenarios (the maps in
  `game/src/us/asciiroth/public/scenarios/`) sit in the same tree and ship
  in the same release. The Chalice of Goldcastle scenario is by anna
  anthropy, contributed to the project and released with it.

## History in this repository

The `upstream` branch is the whole Subversion history of `/trunk`, revisions
2 to 398 (2008-04-16 to 2009-08-04), replayed into git commit by commit
with Alx Dark as author and a `git-svn-id` line naming each revision. The
Subversion tags are git tags `upstream/0.3` to `upstream/0.7`. The tree at
the last revision is identical to a checkout of the repository head.

The `asciiverse` branch starts from there and adds the Rust port at the
top level (`Cargo.toml`, `build.rs`, `src/`), which reads the original
scenario files unchanged from the Java tree.
