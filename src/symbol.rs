//! Symbols, after core/Symbol.java: a character (written as an HTML entity in
//! the Java) with colours for inside and outside maps. A colour of None means
//! "show what is underneath".

use crate::color::{Col, NONE};

#[path = "entities_table.rs"]
mod entities_table;

#[derive(Clone, Debug, PartialEq)]
pub struct Symbol {
    pub entity: String,
    pub advanced: String,
    pub color: Option<Col>,
    pub background: Option<Col>,
    pub outside_color: Option<Col>,
    pub outside_background: Option<Col>,
}

fn fg(c: Col) -> Option<Col> {
    if c == NONE { None } else { Some(c) }
}

impl Symbol {
    /// new Symbol(entity, color)
    pub fn new(entity: &str, color: Col) -> Symbol {
        Symbol::full(entity, entity, Some(color), None, Some(color), None)
    }
    /// new Symbol(entity, advanced, color)
    pub fn adv(entity: &str, advanced: &str, color: Col) -> Symbol {
        Symbol::full(entity, advanced, Some(color), None, Some(color), None)
    }
    /// new Symbol(entity, color, background)
    pub fn bg(entity: &str, color: Col, background: Option<Col>) -> Symbol {
        Symbol::full(entity, entity, Some(color), background, Some(color), background)
    }
    /// new Symbol(entity, advanced, color, background)
    pub fn adv_bg(entity: &str, advanced: &str, color: Col, background: Option<Col>) -> Symbol {
        Symbol::full(entity, advanced, Some(color), background, Some(color), background)
    }
    /// new Symbol(entity, fg, bg, outsideFg, outsideBg)
    pub fn io(entity: &str, f: Col, b: Option<Col>, of: Col, ob: Option<Col>) -> Symbol {
        Symbol::full(entity, entity, Some(f), b, Some(of), ob)
    }
    /// new Symbol(entity, advanced, fg, bg, outsideFg, outsideBg)
    pub fn adv_io(entity: &str, advanced: &str, f: Col, b: Option<Col>, of: Col, ob: Option<Col>) -> Symbol {
        Symbol::full(entity, advanced, Some(f), b, Some(of), ob)
    }
    /// The general constructor; foreground colours of None become "inherit".
    pub fn full(entity: &str, advanced: &str, f: Option<Col>, b: Option<Col>, of: Option<Col>, ob: Option<Col>) -> Symbol {
        Symbol {
            entity: decode(entity),
            advanced: decode(advanced),
            color: f.and_then(fg),
            background: b,
            outside_color: of.and_then(fg),
            outside_background: ob,
        }
    }
    pub fn get_color(&self, outside: bool) -> Option<Col> {
        if outside { self.outside_color } else { self.color }
    }
    pub fn get_background(&self, outside: bool) -> Option<Col> {
        if outside { self.outside_background } else { self.background }
    }
    /// getAdjustedEntity: the plain character, or the extended one when
    /// extended fonts are on.
    pub fn adjusted(&self) -> &str {
        if crate::game::extended_fonts() { &self.advanced } else { &self.entity }
    }
}

/// Decodes HTML entities (&middot; &#183; &#x2019;) into characters.
pub fn decode(s: &str) -> String {
    let mut out = String::new();
    let mut rest = s;
    while let Some(i) = rest.find('&') {
        out.push_str(&rest[..i]);
        let after = &rest[i..];
        if let Some(j) = after.find(';') {
            if j < 12 {
                if let Some(c) = entity(&after[1..j]) {
                    out.push(c);
                    rest = &after[j + 1..];
                    continue;
                }
            }
        }
        out.push('&');
        rest = &after[1..];
    }
    out.push_str(rest);
    out
}

fn entity(name: &str) -> Option<char> {
    if let Some(n) = name.strip_prefix('#') {
        let v = if let Some(h) = n.strip_prefix('x').or_else(|| n.strip_prefix('X')) {
            u32::from_str_radix(h, 16).ok()?
        } else {
            n.parse().ok()?
        };
        // 151 is the Windows-1252 em dash browsers show for &#151;
        let v = match v {
            151 => 0x2014,
            150 => 0x2013,
            146 => 0x2019,
            145 => 0x2018,
            147 => 0x201C,
            148 => 0x201D,
            133 => 0x2026,
            _ => v,
        };
        return char::from_u32(v);
    }
    match name {
        "apos" => Some('\''),
        "quot" => Some('"'),
        _ => entities_table::NAMED.iter().find(|e| e.0 == name).and_then(|e| char::from_u32(e.1)),
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn entities() {
        assert_eq!(decode("&middot;"), "\u{b7}");
        assert_eq!(decode("&#126;"), "~");
        assert_eq!(decode("a &amp; b"), "a & b");
        assert_eq!(decode("Tom &amp Jerry"), "Tom &amp Jerry");
        assert_eq!(decode("&Aacute;"), "\u{c1}");
    }
}
