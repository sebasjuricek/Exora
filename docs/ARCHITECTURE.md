# Architecture

## Repository scaffold

Gradle builds a single Java 21 JAR. ModDevGradle supplies the NeoForge compile environment and client and server development tasks. Mod metadata is expanded during resource processing. The current entry point logs when NeoForge constructs the mod. Package directories reserve ownership for planned modules.

## Package ownership

| Package | Owns | May consume |
| --- | --- | --- |
| `exora.core` | Loader lifecycle, shared identifiers, configuration, networking entry points, permissions, storage conventions | NeoForge and Minecraft |
| `exora.materials` | Material identities, common tags, standardized components | Core |
| `exora.energy` | Mechanical, electrical, thermal, and exotic transfer contracts and implementations | Core |
| `exora.industry` | Machine recipes, inventories, work execution, multiblock orchestration | Core, Materials, Energy |
| `exora.science` | Research graph, capability evidence, team progression and milestones | Core, Materials, Energy, Industry |
| `exora.logistics` | Item and fluid routes, filters, physical and digital storage services | Core, Energy, Industry |
| `exora.computing` | Compute resources, network control, security devices and policy administration | Core, Energy, Logistics, Science |
| `exora.robotics` | Robot jobs, docking, capabilities and fleet controls | Core, Energy, Industry, Logistics, Computing |
| `exora.worlds` | Dimensions, environments, resources and environmental queries | Core, Materials |
| `exora.equipment` | Powersuit platform, modules, tools and servicing | Core, Energy, Industry, Worlds |
| `exora.vehicles` | Vehicle components, assemblies, cargo and driving behavior | Core, Energy, Industry, Logistics, Worlds |
| `exora.aerospace` | Rockets, spacecraft, trajectory abstractions and orbital facilities | Core, Energy, Science, Equipment, Vehicles, Worlds |
| `exora.frontiers` | Exotic applications and campaign-scale engineering | Capability APIs of earlier modules |

Dependencies in this table are proposed upper bounds. Producers of gameplay events stay independent of the consumers. For example, Industry reports successful work to an event owned by Industry. Science subscribes and derives progression evidence from it.

## Foundation contracts

These are proposed boundaries for the first implementation. Use concrete types until a demonstrated second use or interoperability boundary calls for an interface.

| Contract | Responsibility |
| --- | --- |
| Material and component identity | Stable resource IDs and Minecraft tags resolve interchangeable ingredients. Definitions describe properties used by recipes. |
| Energy endpoint and transfer | Explicit energy type, access direction, maximum throughput, and simulation before committed transfer. Use bounded integer quantities and account for losses. Expose the electrical adapter through NeoForge energy capabilities. |
| Machine and recipe | A recipe describes ingredients, result, duration, and required capability. Persist progress and in-flight work, and commit output once per successful job. Distinguish stalled states so UI and automation can act on causes. |
| Research and capability evidence | Research definitions reference prerequisites and costs. Server-generated evidence identifies demonstrated capabilities and the owning progression scope. |
| Progression query | Read current age, completed milestones, unlocked knowledge, and unmet requirements for a campaign scope. Progression services perform updates following verified evidence and research completion. |
| Network and maintenance | Loaded endpoints expose transfer or status. A network owns topology. Machine status describes measurable wear and servicing needs when the feature exists. |
| Environment and ownership | Query local atmosphere, gravity, temperature, and exposure. Resolve ownership and action permissions on the logical server at the point of use. |

## Lifecycle and data

Use NeoForge deferred registries for stable game objects, recipe types, menus, and serializers. Use server config for per-world settings and client config for visual preferences. Define recipe and progression inputs with codecs or serializers appropriate to their reload path. Validate graph edges and cycles before replacing the active research graph. Keep IDs stable across reloads.

Use block-entity data for machine state and world-level SavedData for shared campaign progress. Persist stable IDs with a schema version for records that need migration. Define load defaults and migration tests before changing existing schemas. Membership rules and migration policy for removed data-pack nodes will be specified alongside their first gameplay consumers.

The logical server owns inventory, energy, ownership, machine progress, and research. Proposed design uses NeoForge payload registration for bounded, versioned messages and dedicated client packages for screens and rendering. Validate action, permission, coordinates, and current menu ownership before applying a request. Send client views on open and changes afterwards, and send a fresh snapshot on reconnect. Work from verified server state when the client is stale.

Use event-driven graph invalidation on block, chunk, or topology changes. Keep tick work bounded and schedule by loaded network or active job where possible. Avoid loading chunks just to move items, process work, or deliver a client update. Handle split and merge transitions without duplicating stored resources.

[NeoForge 1.21.1 documentation](https://docs.neoforged.net/docs/1.21.1/) · [ModDevGradle](https://github.com/neoforged/ModDevGradle)
