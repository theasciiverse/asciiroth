#!/bin/sh
# Records the 100x30 catalog preview, asciiverse/asciiroth.cast
# (hub/RECORDING.md): `asciiroth --demo`, the tutorial played by the demo
# player from the first room to the chalice on the altar, about a minute.
# asciinema records a tmux pane (own socket, no status line, no user
# config) with a throwaway state folder. Needs asciinema 3 and tmux.
#   asciiverse/record-preview.sh target/release/asciiroth
set -eu
binary=$(cd "$(dirname "$1")" && pwd)/$(basename "$1")
here=$(cd "$(dirname "$0")" && pwd)
out=$here/asciiroth.cast
home=$(mktemp -d)
trap 'tmux -L avrec kill-server 2>/dev/null; rm -rf "$home"' EXIT
mkdir "$home/bin" "$home/state" && cp "$binary" "$home/bin/asciiroth"
cd "$home"  # nothing in the recording names a local path
export HOME="$home" XDG_STATE_HOME="$home/state" PATH="$home/bin:$PATH" \
  USER=player LOGNAME=player TERM=xterm-256color COLORTERM=truecolor LANG=C.UTF-8
unset XDG_CONFIG_HOME RUST_LOG ASCIIROTH_LOG
tmux -L avrec -f /dev/null new-session -d -s rec -x 100 -y 30 "asciiroth --demo --seed 7" \; set -g status off
asciinema rec --headless --overwrite -q \
  --window-size 100x30 --idle-time-limit 2 \
  --capture-env "TERM,COLORTERM,LANG" --title "The Tombs of Asciiroth" \
  --command "tmux -L avrec attach -t rec" "$out"
