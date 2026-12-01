# Research

Research gives players useful methods and tools. A starter sample can teach a process. Later experiments can consume specimens, machine time, power and compute to teach calibration, manufacturing modes, or operating limits. The result is knowledge associated with a progression scope. Subsequent manufacturing still consumes its own ingredients and infrastructure. The Workshop bench supports Mechanical Working, commissioning and Rotary Drives. Later discoveries and the general research graph are proposed. [Science system](systems/science.md) · [Confirmed decisions](DECISIONS.md)

## From question to upgrade

1. **Find the next opportunity.** The Research Bench first shows the required samples, required technology, and what the discovery enables. Later stations show experiment recipes, available equipment, missing references, and likely applications.
2. **Prepare an in-world test.** Simple Workshop discoveries use representative materials. Advanced discoveries may require operating history, a recovered Flight Telemetry run, an instrument trace, or a known environmental condition.
3. **Run and review.** The server reserves costs and records progress at the supplying station. A stalled test identifies whether a supply, instrument, calibration, or compute slot is missing. Completed tests grant knowledge once and record evidence where the age asks for it.
4. **Use the result.** The next action is a useful process or infrastructure capability, such as pressing a plate, using a Circuit Bench, installing a controller, producing Field Ceramic, or commissioning paired Phase Gates. Milestone credit still requires actual demonstrated work.

## Campaign discoveries and age technologies

Checkpoint IDs and exact equipment requirements live in the age specifications. Several checkpoints are production or engineering records. Research is spent only on an explicit discovery. The following map groups those records by the knowledge they build. The standard Research Bench interface lists all technologies for the current and previously reached ages. It shows prerequisites for each unlearned technology so players can research it later. The listed grants form the full gameplay scope of the age.

| Age | Required knowledge and in-world source | Practical payoff | Standard age technologies |
| --- | --- | --- | --- |
| [I](ages/01-workshop.md) | **Mechanical Working** · Supply copper and iron samples at the Research Bench after hand tooling. | Build a Mechanical Press, shape a plate with the Hand Crank, and make a shaft assembly. | Rotary Drives keeps small shops powered continuously. Material recovery makes offcuts useful. |
| [II](ages/02-electrical.md) | **Electrical Fundamentals** · Apply Workshop commissioning to build and meter a physical circuit. | Wire, generation, grid monitoring and Basic Circuit production. | Storage, automatic switching, generation alternatives and thermal handling. |
| [III](ages/03-mechanized.md) | **Foundry, motion and control methods** · Make usable steel and motion parts, then observe an operating line and its backpressure response. | Controller policies, repeatable manufacturing and readouts for local automation. | Logistics routing and fluid networks, fixed robot arms, permissions and digital storage. |
| [IV](ages/04-aerospace.md) | **Starter Spaceflight** follows recovered Flight Telemetry. | First lunar route after suit qualification. | Helicopters, jets, drone freight and flight gear. |
| [V](ages/05-atomic.md) | **Suit Engineering** follows verified data and a ceramic batch. | Shield qualification and Cinder access. | Modular Atomic Reactor and process recovery. |
| [VI](ages/06-fusion.md) | **Fusion Engineering** follows coil qualification and a precision batch. | Productive reactor certification and deep-range refit. | Fusion Miner, Constructor, adaptive robots and precision heads. |
| [VII](ages/07-orbital-and-planetary.md) | **Expedition Planning** follows Fusion Works Certified. | Nacre and Prism sorties, operated lunar industry and resupply. | Stations, satellites, flying cars and freight. |
| [VIII](ages/08-cosmic-engineering.md) | **Nexus Engineering** follows Field Lattice, phase transit and stellar supply. | Exora Nexus commissioning across four services. | Swarms, elevators, artificial habitats, material recovery and the proposed Valkron collection. |

Later specialties can add fictional biotechnology for closed habitats, cybernetics, chemistry, particle science, nanotechnology, and exotic physics. Introduce them when they unlock a real recipe, operating mode or new interaction. Reuse the same station or instrumentation where the input and output semantics fit. [Game design](GAME_DESIGN.md) · [Catalog](CONTENT_CATALOG.md)

## Experiment records and sharing

Distinguish reference ingredients, shareable samples or documents, and authenticated campaign evidence. Players may trade parts and samples and use a shared lab. A consumed record grants or proves something only under the scope rules written for that research node. A flight result records its operator, experiment or route, completed outcome, station context, and stable result ID. The server can use that evidence again for a later discovery without rerunning a long flight. Spending a sample or operating a lab consumes its own inputs once. Invalidated or revoked authorization has a defined recovery path and does not strand reserved inventory.

Short tests teach quickly. Long experiments can queue at a configured lab once the player has established power and compute. Allow pauses on shortages, display available capacity, and preserve work on unload. An operating lab can be a sustained player project, with follow-up experiments that yield better recoveries, stronger environmental measurements, or useful process variants. Avoid randomly withholding a required discovery after the documented conditions are met.

## Data and world changes

A proposed research definition has a namespaced ID, age, discipline, prerequisite IDs, required capability predicates, typed costs, grants, and localization keys. A milestone definition can consume or inspect records, but commissioning normally retains the engineering component and reads durable work evidence. Use explicit alternative prerequisites when multiple paths can satisfy a capability. Reload validates references, duplicate identities, cycles, invalid costs, and required progression reachability before activating new definitions. Persist stable identities and original ownership with an explicit migration when names or membership models change.

Duplicate unlock requests, reconnects, simultaneous lab actions, and stale menu state leave completed research and inventories consistent. Present a deterministic reason when a node is locked, including the relevant station or physical prerequisite. Keep exact costs and rates provisional until survival and multiplayer tests. [Progression](PROGRESSION.md) · [Architecture](ARCHITECTURE.md)
