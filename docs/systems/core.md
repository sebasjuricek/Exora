# Core

**Implemented** · Mod metadata, the NeoForge entry point, Workshop registrations, and server-owned press state. Shared progression, authorization and later machine services are proposed. [Architecture](../ARCHITECTURE.md)

## Shared player controls

A single machine starts with a recipe preview, one clear input area and a readable status. Open its screen or inspect the machine face to see whether it is ready, operating, paused or unable to complete. Diagnose energy, output capacity, other supplies, control policy, and authorization with visible reasons. A Research Bench adds knowledge and evidence status. Later meters, machine inspectors and controllers offer a summary over the same authoritative information.

Use one consistent approach for rotation and side configuration. A preview explains what a connected face sends or receives. Change one face without clearing other settings. Copying a configuration offers a preview of changed routes, keeps stock and credentials local, and reports incompatible ports. Visual feedback uses labels and icon shape as well as color.

## Data and extensions

- Register stable blocks, items, recipes, menus, and payloads in the module that owns them, using the existing loader entry point. For example, Industry owns the Mechanical Press and its inventory, while Science owns the Research Bench and the campaign ledger.
- Start with recipes and tags for starter ingredients and a data definition for the first experiment when it needs reload support. Define how a pack can add or change technologies before promoting a new internal format to a public API.
- Server configuration controls world limits and policy. Client configuration controls interface, particles, or presentation. Tags and recipe data handle materials and technical balance. Present broken data with a namespace, ID and reason. On a failed reload preserve the previous valid definition set and progress.
- Keep simple placement, inventory and sided interaction available through native Minecraft/NeoForge behavior. Add bounded custom requests only for interactions that need them, such as confirming research, beginning a route or configuring a remote controller.

## Authority, saved state, and recovery

| Operation | Server checks | Saved record and feedback |
| --- | --- | --- |
| Use the Research Bench | Acting player, valid menu and station, available costs and prerequisites | Durable unlock ledger, costs debited once, unmet requirement visible next to the action. |
| Run or inspect a machine | Ownership and permitted port or interaction, valid recipe and work state | Block entity inventory, reservations, active job and completed work event. Pauses report an actionable cause. |
| Remotely command a route or controller | Operator role, valid current endpoints, outstanding obligations and current permissions | Role and route state, authorization changes, visible pending or completed operation. Reject stale commands with a fresh status. |
| Reopen after a crash or unload | Recognized version and IDs, stable owner, validated pending jobs | Restore completed records and settle or resume in-flight work once. A terminal reports suspended sites until loaded. |

The first Workshop release can scope campaign credit per player and use familiar access rules for the physical building. Design team membership, transfer and migration before writing shared ownership semantics into saves. Keep claims on working machines separate from campaign evidence. Preserve older ID aliases or migrate deliberately when data definitions change.

## Interaction checks

Open a screen, change the source inventory while it is open, and exercise a stale action. Repeated research confirmation should have one outcome. Save halfway through a press cycle, restart, and verify exactly one output. Validate dedicated server startup without client-only classes. Later checks include reload during an active prototype, transfer between loaded and unloaded inventories, and two players sending permitted and denied requests. [Progression](../PROGRESSION.md) · [Development roadmap](../ROADMAP.md)
