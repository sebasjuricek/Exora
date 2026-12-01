# Architecture

## Repository scaffold

Gradle builds a single Java 21 JAR. ModDevGradle supplies the NeoForge compile environment and client and server development tasks. Mod metadata is expanded during resource processing. The entry point connects Equipment, Materials, Workshop machine and Research Bench registrations to the mod event bus. The remaining package directories reserve ownership for planned modules.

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

### Workshop press

The adjacent crank calls the press on the logical server. The press checks its socket and a machine-wide stroke cooldown. A first stroke snapshots the recipe ID, operator UUID, reserved input, result and required work in the block entity. Further turns advance that job. A single commit deposits the full result and clears the reservation. The top item port accepts recipe inputs and the bottom port exposes committed output. Output removal schedules a retry after inventory transfers settle. Idle presses have no ticker. Breaking the press settles its queued and reserved blanks and committed output. A new job requires Mechanical Working. Its saved eligibility flag marks researched blank-to-plate work. P2 jobs load with that flag clear. On commitment, Science receives a `PlatePressedEvent` and advances the original operator's record, including when the operator is offline. [Workshop test route](ages/01-workshop.md#p3-survival-walkthrough)

The Research Bench is stateless. Its menu syncs the viewer's checkpoint, crafting history, carried materials and Rotary Drives discovery using vanilla menu data. A button action rechecks the active menu, owner, block, reach, samples and evidence on the server. The overworld SavedData file `exora_workshop.dat` stores the highest earned checkpoint by UUID. Version two adds independent Rotary Drives research, which defaults to unlearned for version-one saves. A single forward transition makes repeat requests and repeated delivery events idempotent.

Mechanical Working and Rotary Drives gate their crafting recipe IDs at the vanilla grid's server-side result check, which has access to the crafting player. A second mixin filters the same IDs from the ownerless Crafter's preview and dispense. The recipe data stays available to JEI, and normal recipe-book discovery and limited crafting still apply.

The crank uses a small `CrankReceiver` contract, so the press and later machines can accept strokes without the crank block depending on their classes. Its static mount and axle remain in the block model; a client block entity renderer turns the separate arm and handle model through a quarter revolution per accepted stroke, driven by a server-sent block event. The angle is cosmetic and starts at rest after a reload.

The Water Wheel alone schedules its flow checks and work offers. A wet wheel walks a single two-port path of at most 16 loaded connectors at each offer and calls the destination's `RotaryReceiver` on the matching machine face. Live block state determines the route. The shaft line carries no saved balances. A stopped or unloaded route supplies no catch-up work. The client reads the wheel's synced flow state to animate the rotor.

An optional `RotaryOperator` UUID in the press block entity authorizes new automatic jobs. Using an assembly checks Mechanical Working on the server before changing the setting. A press shares one job, stroke cooldown and completion path across both drives. Changing the drive or its authorizing player leaves the job's existing owner intact. P2 and P3 presses load with rotary feed disabled.

## Proposed simulation boundaries

| Shared operation | Authoritative owner | State exchanged |
| --- | --- | --- |
| Allocate power, work or heat | Energy | Endpoint identity, accepted units and available capacity, and bounded transfer or storage results. Industry owns the job consuming the units. |
| Manufacture a part | Industry | Recipe and machine IDs, committed inputs and outputs, current job owner, durable event for completed work. Logistics sees transfer ports and Computing sees an inspectable snapshot. |
| Record progress | Science | Accepted evidence from validated game events, per-player discovery and milestones, and the unlock query. An owned part is a recipe input, whereas a verified operation can grant capability. |
| Move resources or index stock | Logistics | Reservations and actual committed stock changes at permitted inventories. Computing issues controls and observes status. Robots perform physical routes with their own job state. |
| Dispatch movement or a robot | Vehicles, Aerospace, or Robotics, according to operation | An operation ID, permissions, payload or cargo, route and reserve. Positions and claims follow the authoritative owner. |
| Query exposure and protection | Worlds for environment, Equipment for suit | A local atmosphere/temperature/gravity snapshot, suit fitting and consumable state, and an exposure decision for the acting entity. |
| Commission a phase or stellar connection | Frontiers | Paired endpoint IDs, reachability and safe landing status, transfer receipts, reserved power, and verified completion. Energy still governs local dispatch. |

The API boundaries should follow a proved consumer. Start with concrete implementations for the first adjacent crank and press. Extract the endpoint contract when the Dynamo or another producer can use it. The same rule applies to advanced multiblocks, fictional fields and off-world jobs. Where the research module and a producing module would otherwise depend on each other, use an event or capability query at the existing boundary and bind the subscriber during registration.

## State and lifecycle

A process can be ready, active, paused, output-blocked, or finished. A pause keeps its reservation and progress, and a canceled process has an explicit settlement rule. Commit an output and mark its job complete under one authoritative operation. Derive evidence from confirmed completion. Put persistent state next to the authority that can recover it. Track IDs across persistence and synchronization so duplicate requests, reconnects and chunk unloads cannot grant an output twice.

A network has a finite set of loaded endpoints and current route rules. Invalidate cached topology after a link, port mode or chunk changes. Keep buffers tied to block, inventory or controller state so a network split cannot copy them. Meter an actual committed transfer. Request restricted remote views on demand and expire them when the station becomes unavailable.

A multiblock must identify one controller and unique port positions. Report missing, unloaded, invalid, or conflicting parts to the controller. Stop reserving new work when invalid. Finish or pause a checkpoint according to the documented process, and settle reserved items on dismantle. Capacity and speed changes are recipe or structure properties rather than new item identities.

World-facing services can use separate checkpoints for departure, transit, arrival and reconciliation. Site records reference stable dimension, facility and route IDs. Resolving a route must respect permissions, snapshot freshness and destination safety. A persistent mission record can represent an abstract time in transit. Simulation of active entities, inventories and facility state remains bounded to loaded or explicitly budgeted sites. Off-world travel needs a clearly defined recovery location and transfer rules before adding scheduled freight. [Aerospace](systems/aerospace.md) · [Worlds](systems/worlds.md) · [Frontiers](systems/frontiers.md)

## Applied systems and shared state

Vehicles own hull identity, loadout, motion and the parked-to-active transition. Aerospace owns launch, destination and recovery transitions. Worlds owns site and environment profiles. Equipment evaluates fitted protection. Science records the qualified profile, mission receipt and sample provenance. A changed route or unsafe loadout can hold departure while preserving earned research.

A local Server Rack or Nexus Coordinator submits a versioned job request with an authorized owner, destination, action ID and request ID. The receiving service admits work under its own policy and returns an acceptance or completion receipt. The Nexus reads energy, transit, work and freight results from the owning modules. It coordinates them using one registered corridor ID without duplicating buffers, manifests or inventory state. A later policy change can suspend a service while the historical commissioning record persists.

Use validated configuration for chassis slots, route hazard requirements, site services and fictional effect presets. Staged work orders reserve items, volume, destination capacity or energy before commitment. Keep one authoritative cursor and a recoverable receipt through disconnect, chunk unload and restart. Bound route search, work, messages and chunk loading per owner and per server. A proposed Valkron collection can use campaign entitlement and equipment interfaces after license and migration review. Keep its Exora registry IDs distinct from standalone. A staged converter needs versioned item and component mappings, receipts for stack and round settlement, and coverage of player and offline storage before standalone is removed. [Collection and migration](catalog/valkron-collection.md)

## Data owners and editable scope

| Definition | Likely source | Validation or policy |
| --- | --- | --- |
| Materials and part equivalence | Item and fluid tags, recipe data | Preserve semantic differences between interchangeable ingredient families, materials with different quality and evidence. |
| Recipes and support requirements | Recipe manager or a scoped data reload | Validate a positive duration, available outputs, typed transfer operations and reproducible conditions. Persist a recoverable definition or settlement for jobs active during a change. |
| Research, milestone predicates, and report types | Namespaced campaign data | Verify all references and cycles, attainable campaign milestones and reachable standard technology grants, and stable references for existing saves. |
| Bodies, biomes and site rules | Minecraft world data and Exora environment definitions | Default unknown local conditions predictably. Provision a travel and recovery path for each required destination. |
| Limits and authority | Server config and durable world ownership | Bound route search, sync size, participant limits, tickets and active jobs. Keep access changes auditable where they affect another player. |

Compose the first save and networking fixtures when a feature starts writing meaningful state. Future checks should cover repeated actions, one successful commit under concurrent requests, server restarts mid-operation, moved owners, blockers with full inventories, and readable reasons in the client. Any automatic JSON or datapack validation introduced later should be tested against the base survival route and a small modified pack. [Development roadmap](ROADMAP.md)

[NeoForge 1.21.1 documentation](https://docs.neoforged.net/docs/1.21.1/) · [ModDevGradle](https://github.com/neoforged/ModDevGradle)
