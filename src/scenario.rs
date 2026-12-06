//! The scenarios that came with the game (public/init.js), embedded from the
//! original map files.

include!(concat!(env!("OUT_DIR"), "/files.rs"));

pub struct Scenario {
    pub name: &'static str,
    pub url: &'static str,
    pub creator: &'static str,
    pub description: &'static str,
}

pub const SCENARIOS: &[Scenario] = &[
    Scenario {
        name: "Tutorial",
        url: "scenarios/tutorial/",
        creator: "Alx Dark",
        description: "A short tutorial that demonstrates everything you need to know in order to play.",
    },
    Scenario {
        name: "The Chalice of Goldcastle",
        url: "scenarios/goldcastle/",
        creator: "anna anthropy",
        description: "It's the stuff of legends. But now, your pilgrimage complete, you may get the chance to touch with your own hands the holy relic itself: the Chalice of Goldcastle!",
    },
    Scenario {
        name: "The Tombs of Asciiroth",
        url: "scenarios/toa/",
        creator: "Alx Dark",
        description: "Escape from the isles of Asciiroth with some proof of your archaeological prowess. A larger and more involved scenario, to be sure.",
    },
];

/// A scenario file, by the scenario's url and a path inside it.
pub fn read(scenario_url: &str, file: &str) -> Option<String> {
    let path = normalize(&format!("{scenario_url}{file}"));
    FILES.iter().find(|(p, _)| *p == path).map(|(_, s)| s.to_string())
}

/// A board's map, by id ("island.kasfeu" is island.kasfeu.js).
pub fn board(scenario_url: &str, id: &str) -> Option<String> {
    read(scenario_url, &format!("{id}.js"))
}

/// help.html, dead.html, about.html
pub fn system_page(name: &str) -> Option<String> {
    FILES.iter().find(|(p, _)| *p == name).map(|(_, s)| s.to_string())
}

fn normalize(p: &str) -> String {
    let mut out: Vec<&str> = Vec::new();
    for part in p.split('/') {
        match part {
            "." | "" => {}
            ".." => {
                out.pop();
            }
            x => out.push(x),
        }
    }
    out.join("/")
}

pub fn by_url(url: &str) -> Option<&'static Scenario> {
    SCENARIOS.iter().find(|s| s.url == url)
}
