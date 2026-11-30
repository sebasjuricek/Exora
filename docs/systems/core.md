# Core

**Implemented** — Mod metadata and loader entry point.

## Proposed foundation

Keep registration in the owning packages with lifecycle coordination in Core. Start with deferred blocks, items, and the first machine recipe. Add server and client configuration only when a feature has a meaningful setting. Balance recipes through datapacks and reserve server config for world-level policy or simulation limits.

Use data codecs and stable identifiers for definitions. Version persistent records where format changes need migrations. Add network actions only where a built-in menu or data synchronization mechanism falls short. Payload handlers validate size, authority, and menu context before applying changes on the server.

Expose an ownership check based on the acting player and target. The first multiplayer slice can use explicit per-player attribution and vanilla access patterns while the shared team policy is designed. Test reconnects, invalid requests, and server-only classloading with the first relevant feature. [Architecture](../ARCHITECTURE.md)
