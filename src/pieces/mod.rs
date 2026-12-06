//! Every piece of the game, one module per Java package.

pub mod agents;
pub mod decorators;
pub mod effects;
pub mod grasses;
pub mod items;
pub mod npc;
pub mod terrain;
pub mod terrain2;
pub mod trees;
pub mod triggers;

/// Registers every piece's factory with the registry (Registry's constructor).
pub fn register_all() {
    effects::register();
    terrain::register();
    terrain2::register();
    grasses::register();
    decorators::register();
    triggers::register();
    items::register();
    agents::register();
    npc::register();
    trees::register();
}
