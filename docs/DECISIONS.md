# Design decisions

Keep the applicable choice and its reason here. Update a changed decision in place, retaining its ID when the subject stays the same. Git keeps previous wording. Put trial values, competing options and open questions in the [owning specification](README.md). The owner decides consequential mechanics, compatibility breaks and creative direction.

## Campaign and engineering

| ID | Decision and reason | Systems and consequences |
| --- | --- | --- |
| 2.0-01 | Keep Minecraft Java 1.21.1, Java 21, NeoForge, `exora`, MIT and one JAR. A package can own a capability without adding a dependency. | Retain dedicated servers, pack overrides and optional integration paths. Preserve original work and third-party notices. |
| 2.0-02 | Infrastructure determines access. Players can trade parts and share shops. | Eight ages are guidance. No research currency, mandatory tour, tracked achievement or previous-machine check. Retain early repair and manual paths. |
| 2.0-03 | Let players automate an actuator **before** they need a yard full of them. | Basic physical distribution in II. Steel, ceramics and Level I power can supply the entire first connected shop in III-B. III-C scales it and supplies vehicles. |
| 2.0-04 | Make a connected inventory as easy to use as a chest. Keep industrial layout meaningful. | The powered item bus supports ordinary inventory and crafting at any authorized local terminal. Physical stores and digital folios own stock. Delivery tickets serve kits and destinations. Fluids and FE have their own routes. |
| 2.0-05 | Teach the build in the world. Spend resources on labor, never on finding out how to build. | One plan drives free previews, manual repair, the powered setter and a supervised builder. Robots reuse ordinary operating rights. Mining uses paid regional expeditions. |
| 2.0-06 | Give each age a recognizable character. Keep actions and warnings understandable across different interfaces. | Reconsider every asset family, including Workshop and Electrical. Use evidence from representative prototypes. Presentation choices remain open across all families. |
| 2.0-07 | Preserve recoverable work without forcing every earlier schema into the redesign. | Preserve supported saves. A future incompatible change requires an explicit owner decision, a migration strategy, protected backups and compatibility tests before adoption. |
| 2.0-08 | Make useful civilian projects the route to the Nexus. | Road collections, field systems, military themes and extra destinations remain elective. Keep combat and exotic processes fictional, configurable and playable on peaceful servers. |
| 2.0-10 | Keep the factory safe today and extensible tomorrow. | Preserve authority, bounded work, recovery and conservation. Tune numerical limits and storage density from evidence without hard-coding the first site size as the final one. |
| 2.0-11 | Scope work to an age, phase, stage or individual technology so a focused change can be reviewed on its own. Technical dependencies determine what else needs attention. | All 27 named Electrical stages are retained. Stage references are editorial, with no change to player access, registry or save IDs. |
| 2.0-12 | Preserve a hand-supplied first oil route alongside the planned factory. Requiring factory parts would create a dependency on automation. | Keep the existing Pumpjack recipe and early power route. An optional monitor reads a published status face. The desk and robots need no petroleum, and oil needs neither. |
| 2.0-13 | Let the [Electric Press](ELECTRICAL.md) form ingots directly to save repeated blank preparation. | Keep the Workshop startup bill, blank recipes, metal yield and power rates. The original press remains the unpowered route. |
| 2.0-14 | Keep [local links](ELECTRICAL.md#c4--local-logistics) optional before steel. One clip per ordinary chest prevents return loops and makes the source reserve enforceable without a network controller. | The reader is passive. A paired line pays per delivery and checks the configuring player's access in the same dimension. The grid recipes use Electrical stock. No shared inventory, job queue or factory prerequisite. |

## Materials, energy and exploration

| ID | Decision and reason | Systems and consequences |
| --- | --- | --- |
| EX-004 | Use Forge Energy for general power and preserve distinct physical services where they change the build. | Keep crank motion, steam, typed fuel and future field processes explicit. Preserve sided FE interoperability. |
| EX-005 | Own core behavior so a player can operate and recover equipment without add-ons. | [Review dependencies](DEPENDENCIES.md) for actual need, version, support, license, performance and fallback. Original work and permission boundaries apply to code and assets. |
| EX-008 | Physical protection makes a hazardous destination meaningful. | Aerospace provides the starter sealed suit. Atomic introduces three later frames. Material armor alone cannot qualify a suit. Reserve a way home. |
| EX-013 | Scale storage with actual loads while keeping early devices useful. | Workshop has no FE storage. Ages II–VIII introduce Levels I–VII. Existing IDs, ratings and charge records remain valid. A larger bank does not raise cable capacity. |
| EX-014 | Keep established worlds usable and limit new Overworld geology to useful stock. | Use persistent regional reserves, constrained by rate and supply. Survey existing terrain. Preserve manual samples and avoid mandatory relocation. |
| EX-015 | Give automation a distinct use without destructive distant simulation. | Factory stock is real inventory. Resource robots use paid, bounded expeditions. Existing wells support fuel, materials and flight supply independently. |
| EX-016 | Prioritize useful installations and exploration. | No NPC administration, economy simulation or mandatory freight paperwork. Preserve civilian access through the Nexus. |

## Mechanized design baseline

These are the recommended implementation choices under the [phase mandate](MECHANIZED.md#phase-boundaries). They confer no world changes. Numerical tuning stays with each specification.

| ID | Decision and tradeoff | Consequence |
| --- | --- | --- |
| III-01 | Six stationary network stages. Mobile service belongs to shared Robotics so a courier can leave before the first desk. | Keep II clips optional and supply the first controller by hand. No seventh B stage. |
| III-02 | Choose local authority and honest partial availability over transparent failover. | On split, stop remote writes outside the controller component. Preserve physical access and paid batches. Reconcile receipts before rejoining. |
| III-03 | Build a common hull with replaceable systems and class-specific collision. | More profile testing up front buys reusable service, crew and recovery for tracks and aircraft. No vehicle milestone for flight. |
| III-04 | Adopt [#37’s](https://github.com/sebasjuricek/Exora/pull/37) eight field roles, local arming and default-off rule. Use Harrier Vale for the rotorcraft and reserve Bastion for ground armor. | Harmless practice is separate. A narrower initial hostile set avoids player damage and build destruction. Physical supplies never delegate command. |
| III-05 | Preserve the C4 independent manifest. C5–C6 buy yield choices and sustained output. | No late generator, conflict reward, Level II cell or vehicle on the first flight supply bill. Existing IDs and supported worlds retain their meanings. |
