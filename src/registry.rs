//! The piece registry, after Registry.java: makes pieces from their keys and
//! caches them, so one key is one instance. Keys are fields joined with "|";
//! a piece nested in another's key has its "|" written as "^".

use std::cell::RefCell;
use std::collections::HashMap;

use crate::piece::*;

/// Makes a piece from the split fields of its key (args[0] is the type).
pub type Factory = fn(&[String]) -> PieceRef;

thread_local! {
    static FACTORIES: RefCell<HashMap<&'static str, Factory>> = RefCell::new(HashMap::new());
    static CACHE: RefCell<HashMap<String, PieceRef>> = RefCell::new(HashMap::new());
}

pub fn register(type_name: &'static str, f: Factory) {
    FACTORIES.with(|m| m.borrow_mut().insert(type_name, f));
}

fn ensure_init() {
    let empty = FACTORIES.with(|m| m.borrow().is_empty());
    if empty {
        crate::pieces::register_all();
    }
}

/// Registry.getPiece(key)
pub fn get(key: &str) -> PieceRef {
    try_get(key).unwrap_or_else(|e| panic!("{e}"))
}

pub fn try_get(key: &str) -> Result<PieceRef, String> {
    ensure_init();
    if let Some(p) = CACHE.with(|c| c.borrow().get(key).cloned()) {
        return Ok(p);
    }
    let args: Vec<String> = key.split('|').map(|s| s.to_string()).collect();
    let f = FACTORIES
        .with(|m| m.borrow().get(args[0].as_str()).copied())
        .ok_or_else(|| format!("Deserializer cannot be found for key: {key}"))?;
    let made = std::panic::catch_unwind(std::panic::AssertUnwindSafe(|| f(&args)))
        .map_err(|_| format!("Serializer.create() failed for: {key}"))?;
    // Keys written two ways ("steel blue", "Steel Blue") share one instance.
    let canonical = made.key();
    let p = CACHE.with(|c| c.borrow().get(&canonical).cloned()).unwrap_or(made);
    CACHE.with(|c| {
        let mut c = c.borrow_mut();
        c.insert(key.to_string(), p.clone());
        c.insert(canonical, p.clone());
    });
    Ok(p)
}

/// Registry.cache(piece): the cached instance with this piece's key.
pub fn cache(p: PieceRef) -> PieceRef {
    get(&p.key())
}

pub fn terrain(key: &str) -> TRef {
    get(key).terrain()
}
pub fn agent(key: &str) -> ARef {
    get(key).agent()
}
pub fn item(key: &str) -> IRef {
    get(key).item()
}
pub fn effect(key: &str) -> ERef {
    get(key).effect()
}
pub fn cache_terrain(t: TRef) -> TRef {
    terrain(&t.key())
}

/// BaseSerializer.esc: a nested piece's key with "|" as "^".
pub fn esc(key: &str) -> String {
    key.replace('|', "^")
}
/// BaseSerializer.unesc
pub fn unesc(key: &str) -> String {
    key.replace('^', "|")
}
pub fn unesc_terrain(key: &str) -> TRef {
    terrain(&unesc(key))
}
pub fn unesc_item(key: &str) -> IRef {
    item(&unesc(key))
}
pub fn unesc_agent(key: &str) -> ARef {
    agent(&unesc(key))
}
pub fn unesc_piece(key: &str) -> PieceRef {
    get(&unesc(key))
}

/// BaseSerializer.isTrue
pub fn is_true(s: &str) -> bool {
    match s.to_lowercase().as_str() {
        "true" => true,
        "false" => false,
        _ => panic!("Boolean not true/false"),
    }
}

/// Every registered type name, for tests.
pub fn types() -> Vec<&'static str> {
    ensure_init();
    let mut v: Vec<&'static str> = FACTORIES.with(|m| m.borrow().keys().copied().collect());
    v.sort();
    v
}

/// Replaces whole words in a key, as the Java's replaceAll("\\bon\\b", "off").
pub fn replace_word(key: &str, from: &str, to: &str) -> String {
    let mut out = String::new();
    let b = key.as_bytes();
    let mut i = 0;
    let w = |c: u8| c.is_ascii_alphanumeric() || c == b'_';
    while i < key.len() {
        if key[i..].starts_with(from)
            && (i == 0 || !w(b[i - 1]))
            && (i + from.len() == key.len() || !w(b[i + from.len()]))
        {
            out.push_str(to);
            i += from.len();
        } else {
            let ch = key[i..].chars().next().unwrap();
            out.push(ch);
            i += ch.len_utf8();
        }
    }
    out
}

/// Util.getItemOtherColor: the same item in another colour.
pub fn item_other_color(item: &IRef, color: crate::color::Col) -> IRef {
    let key = item.key();
    self::item(&replace_word(&key, item.color().name(), color.name()))
}
