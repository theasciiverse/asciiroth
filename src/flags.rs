//! Piece flags, after core/Flags.java.

pub const PLAYER: u32 = 1 << 0;
pub const TRAVERSABLE: u32 = 1 << 1;
pub const PENETRABLE: u32 = 1 << 2;
pub const ETHEREAL: u32 = 1 << 3;
pub const AQUATIC: u32 = (1 << 4) | PENETRABLE | ETHEREAL;
pub const LAVITIC: u32 = (1 << 5) | PENETRABLE | ETHEREAL;
pub const FLIER: u32 = 1 << 6;
pub const NOT_EDITABLE: u32 = 1 << 7;
pub const AMMUNITION: u32 = 1 << 8;
pub const WEAPON: u32 = 1 << 9;
pub const MELEE_WEAPON: u32 = (1 << 10) | WEAPON;
pub const RANGED_WEAPON: u32 = (1 << 11) | WEAPON;
pub const CARNIVORE: u32 = 1 << 12;
pub const ORGANIC: u32 = 1 << 13;
pub const PUSHABLE: u32 = 1 << 14;
pub const FIRE_RESISTANT: u32 = 1 << 15;
pub const WATER_RESISTANT: u32 = 1 << 16;
pub const THEFT_RESISTANT: u32 = 1 << 17;
pub const POISON_RESISTANT: u32 = 1 << 18;
pub const PARALYSIS_RESISTANT: u32 = 1 << 19;
pub const POISONED: u32 = 1 << 20;
pub const TURNED_TO_STONE: u32 = 1 << 21;
pub const PARALYZED: u32 = 1 << 22;
pub const DETECT_HIDDEN: u32 = 1 << 23;
pub const STONING_RESISTANT: u32 = 1 << 24;
pub const WEAK: u32 = 1 << 25;
pub const AMMO_ENLIVENER: u32 = 1 << 26;
pub const MEAT: u32 = 1 << 27;
pub const HIDES_ITEMS: u32 = 1 << 28;
pub const REQUIRES_AMMO: u32 = 1 << 29;
pub const TRANSIENT: u32 = 1 << 30;
pub const VERTICAL: u32 = 1 << 31;

/// The player-facing flags, in the order the Java LinkedHashMap lists them.
pub const LABELS: &[(u32, &str)] = &[
    (DETECT_HIDDEN, "Detect Hidden"),
    (FIRE_RESISTANT, "Fire Resistant"),
    (POISONED, "Poisoned"),
    (PARALYSIS_RESISTANT, "Paralysis Resistant"),
    (PARALYZED, "Paralyzed"),
    (POISON_RESISTANT, "Poison Resistant"),
    (STONING_RESISTANT, "Resistant to Stoning"),
    (THEFT_RESISTANT, "Theft Resistant"),
    (TURNED_TO_STONE, "Turned to Stone"),
    (WATER_RESISTANT, "Water Resistant"),
    (WEAK, "Weak"),
];

pub fn is(flag: u32, flags: u32) -> bool {
    flags & flag == flag
}

pub fn matches(label: &str, flags: u32) -> bool {
    LABELS.iter().any(|(f, l)| is(*f, flags) && *l == label)
}

pub fn get_flag(label: &str) -> Option<u32> {
    LABELS.iter().find(|(_, l)| *l == label).map(|(f, _)| *f)
}

/// The player's flags as a list for the side panel ("None" when empty).
pub fn description(flags: u32) -> Vec<&'static str> {
    LABELS.iter().filter(|(f, _)| is(*f, flags)).map(|(_, l)| *l).collect()
}
