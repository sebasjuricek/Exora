# Valkron collection and migration

**Status** — Proposed for Cosmic Engineering after Exora Nexus Commissioned. Integration depends on documented permission to redistribute the original Valkron code and assets. The source reviewed is [Valkron 1.0.0 at 87eb536](https://github.com/sebasjuricek/Valkron/tree/87eb536d907bcbecce4728409c7754a198220557). Its metadata specifies All Rights Reserved, Minecraft 1.21.1 and NeoForge 21.1.267 through the 21.1 series.

## Endgame production

The proposed collection shares Exora permissions and equipment servicing. At a powered Assembly Bench with an endgame fixture made from Field Lattice offcuts, Nacre Alloy, lenses and a precision control board, assemble the fictional devices and their separate game consumables. The fixture uses Nacre and precision hardware already made for the Nexus. Each pair offers a different game effect or practice role within server-approved contexts. Device configuration and consumable stock remain visible at the equipment station.

| Standalone item and consumable IDs in the `valkron` namespace | Exora production inputs | Elective game use |
| --- | --- | --- |
| `pulse_rifle` and `pulse_cell` | Nacre case, precision board and reusable pulse cell housing | Repeatable light-marker range events and short visual feedback. |
| `plasma_cannon` and `plasma_capsule` | Ceramic-lined alloy case and renewable light-effect inserts | Slow range game scoring with a visible bounded virtual area. |
| `railgun` and `rail_slug` | Field Coil, alloy mounting and marked game tokens | Timing challenges with virtual target lanes. |
| `laser_carbine` and `laser_cell` | Lens Stack, Prism optics and charged game cell housing | Optical marker challenges and short line-of-sight game effects. |
| `ion_blaster` and `ion_shell` | Field component, ceramic fittings and reusable ion token housings | Virtual shield or sensor disruption in enabled scenarios. |

Server presets control collection availability, permitted effects and damage rules. Default range content can use props and abstract scoring. Valkron, range equipment, and its consumables have no role in campaign commissioning, ordinary industry or site operation.

## Identity and compatibility

- Publish a versioned map for all five device IDs and all five consumable IDs to stable `exora` IDs. Keep the `valkron` namespace with the standalone mod. Enable the collection on a fresh Exora save through Nexus entitlement, independent of standalone ownership. Align names and models after confirming the rights for each asset.
- Preserve stack count, custom name and supported item data during conversion. Validate the standalone integer component `valkron:rounds` against the destination capacity. Keep extra rounds as the same compatible consumable in the migration return buffer, with a count recorded on the receipt. A legacy stack grants neither research nor use entitlement. Lock a converted item until its player has commissioned the Nexus and the server has enabled the collection.
- Treat client key bindings, network payloads and runtime state separately. Exora registers its own protocol and controls. Rebuild client reload state from Exora data after conversion. A standalone reload or active projectile must settle in the source world before the conversion begins. Keep projectile entity, sound, damage type, recipe and advancement IDs separately documented, and remove their dependencies from converted save records before retiring the standalone mod.
- Coexistence uses unique IDs and distinct key bindings. A standalone installation remains a separate mod. An optional authorized migration adapter can read both registries. Check both mods on the chosen NeoForge patch before shipping, and document the supported source and destination versions.

## Save migration and release gates

1. Back up the world and server configuration. Publish a report-only scan using the supported source version. List recognized items and supported storage, entity and player records that still depend on Valkron. Report unknown addon data for manual review.
2. With both registries available, stage eligible stacks and owners from player inventories, ender chests, loaded and offline storage, and dropped item records covered by the migration tool. Produce a durable source and destination receipt. Reserve room for any returned rounds before conversion. If storage is unsupported or unavailable, hold the item for manual exchange or leave standalone enabled until it can be recovered.
3. Convert a staged entry once and reconcile on restart. Verify nested containers and offline players on a copy. A second run reports already migrated entries without creating more output. If verification fails, restore the backup.
4. Verify the converted copy with standalone removed, including registry reload, player login, recipe discovery and server presets. Retire the standalone installation only after the scan reports all required records accounted for. Fresh installations require no migration.

Release validation covers fresh Exora, coexistence, interrupted conversion, unknown legacy data, disabled collections and already commissioned or uncommissioned owners. Confirm that backups, migration policy and asset notices are published before moving the collection into the single Exora JAR. [Dependency review](../DEPENDENCIES.md#proposed-valkron-integration-and-vehicle-identity) · [Cosmic inventory](08-cosmic-engineering.md)
