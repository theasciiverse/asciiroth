//! Embeds the original game's scenarios and help pages, unchanged, from the
//! Java tree (game/src/us/asciiroth/public).
use std::fmt::Write;
use std::path::Path;

fn main() {
    let root = Path::new(env!("CARGO_MANIFEST_DIR")).join("game/src/us/asciiroth/public");
    let mut files = Vec::new();
    for dir in ["scenarios/tutorial", "scenarios/goldcastle", "scenarios/toa", "scenarios/toa/texts"] {
        let mut names: Vec<_> = std::fs::read_dir(root.join(dir)).unwrap().map(|e| e.unwrap().path()).collect();
        names.sort();
        for p in names {
            if p.is_file() {
                files.push(format!("{}/{}", dir, p.file_name().unwrap().to_str().unwrap()));
            }
        }
    }
    for f in ["help.html", "dead.html", "about.html"] {
        files.push(f.to_string());
    }
    let mut out = String::from("pub static FILES: &[(&str, &str)] = &[\n");
    for f in &files {
        let abs = root.join(f);
        writeln!(out, "    ({:?}, include_str!({:?})),", f, abs.to_str().unwrap()).unwrap();
    }
    out.push_str("];\n");
    let dest = Path::new(&std::env::var("OUT_DIR").unwrap()).join("files.rs");
    std::fs::write(dest, out).unwrap();
    println!("cargo:rerun-if-changed=game/src/us/asciiroth/public");
}
