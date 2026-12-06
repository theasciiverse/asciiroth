//! Colours, after core/Color.java: the CSS named colours plus the game's own
//! (Bushes, Lava, Pier...). Named colours compare by identity, as in Java, so
//! "Near Black" and "Less Near Black" stay different pieces of state even
//! where their names collide.

#[path = "color_table.rs"]
mod table;
pub use table::*;

#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
pub enum Col {
    Named(u16),
    Rgb(u8, u8, u8),
}

impl Col {
    pub fn rgb(self) -> (u8, u8, u8) {
        match self {
            Col::Named(i) => {
                let t = TABLE[i as usize];
                (t.1, t.2, t.3)
            }
            Col::Rgb(r, g, b) => (r, g, b),
        }
    }
    pub fn red(self) -> i32 {
        self.rgb().0 as i32
    }
    pub fn green(self) -> i32 {
        self.rgb().1 as i32
    }
    pub fn blue(self) -> i32 {
        self.rgb().2 as i32
    }
    /// The colour's name as it is written in a piece key ("Steel Blue").
    pub fn name(self) -> &'static str {
        match self {
            Col::Named(i) => TABLE[i as usize].0,
            Col::Rgb(..) => "<Unknown>",
        }
    }
    /// new Color(r, g, b), clamped to 0..255.
    pub fn new_rgb(r: i32, g: i32, b: i32) -> Col {
        let c = |v: i32| v.clamp(0, 255) as u8;
        Col::Rgb(c(r), c(g), c(b))
    }
    /// Color.byName: the exact name, its lower case form, or with a capital
    /// first letter. The last colour declared under a name wins, as with the
    /// Java HashMap.
    pub fn by_name(name: &str) -> Option<Col> {
        let mut found = None;
        for (i, t) in TABLE.iter().enumerate() {
            let n = t.0;
            if n == name || n.to_lowercase() == name || caps(&n.to_lowercase()) == name || caps(n) == name {
                found = Some(Col::Named(i as u16));
            }
        }
        found
    }
    pub fn frozen(self) -> Col {
        let avg = (self.red() + self.green() + self.blue()) / 3 + 150;
        Col::new_rgb(avg, avg, avg)
    }
    pub fn burnt(self) -> Col {
        Col::new_rgb(
            (self.red() as f64 * 0.42) as i32,
            (self.green() as f64 * 0.21) as i32,
            (self.blue() as f64 * 0.06) as i32,
        )
    }
    pub fn is_none(self) -> bool {
        self == NONE
    }
}

fn caps(s: &str) -> String {
    let mut c = s.chars();
    match c.next() {
        Some(f) => f.to_uppercase().collect::<String>() + c.as_str(),
        None => String::new(),
    }
}

/// Color.byName, but a missing colour is an error in a piece key.
pub fn col(name: &str) -> Col {
    Col::by_name(name).unwrap_or_else(|| panic!("no colour named {name:?}"))
}

/// Util.oscillate: steps a colour towards another and back over `rate` frames.
pub fn oscillate(from: Option<Col>, to: Option<Col>, rate: i32, frame: i32) -> Col {
    let from = from.unwrap_or(BLACK);
    let to = to.unwrap_or(BLACK);
    Col::new_rgb(
        osc(from.red(), to.red(), rate, frame),
        osc(from.green(), to.green(), rate, frame),
        osc(from.blue(), to.blue(), rate, frame),
    )
}

fn osc(start: i32, end: i32, frames: i32, frame: i32) -> i32 {
    if start == end {
        return start;
    }
    let diff = (end - start).abs();
    // Java: (int)Math.ceil(diff/frames) with integer division, so a floor.
    let steps = diff / frames;
    let inc = ((frame % (frames * 2)) - frames).abs() * steps;
    if end < start {
        let f = start - inc;
        return if f < end { end } else if f > start { start } else { f };
    }
    let f = start + inc;
    if f < start { start } else if f > end { end } else { f }
}

/// A random named colour, for the win animation.
pub fn random(r: u32) -> Col {
    Col::Named((r as usize % TABLE.len()) as u16)
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn names() {
        assert_eq!(col("Steel Blue"), STEELBLUE);
        assert_eq!(col("steel blue"), STEELBLUE);
        assert_eq!(col("None"), NONE);
        assert_eq!(col("Near Black"), LESSNEARBLACK);
        assert!(Col::by_name("Nope").is_none());
        assert_eq!(STEELBLUE.rgb(), (0x46, 0x82, 0xB4));
    }
    #[test]
    fn oscillates() {
        assert_eq!(oscillate(Some(BLACK), Some(WHITE), 10, 0).red(), 250);
        assert_eq!(oscillate(Some(BLACK), Some(WHITE), 10, 10).red(), 0);
    }
}
