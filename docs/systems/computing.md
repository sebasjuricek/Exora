# Computing

**Status** — Proposed. Factory intelligence grows from a local controller to scheduling jobs and coordinating multiple sites.

A player can always inspect a machine locally. Networking lets the player see the same status from a useful location, group equipment into a production line, and decide what to do when stock, power, or input changes. Later computation belongs to design and scheduling jobs with visible demand and outputs.

## Devices and dependencies

| Device or capability | Availability and inputs | What it adds |
| --- | --- | --- |
| Industrial Controller and Data Cable | Mechanized, using Basic Circuits and Mechanized hardware | Enroll compatible nearby machines. Show power, recipe, work, input, and backpressure. Run a line trial and apply authorized start or pause settings. |
| Stock Terminal and Storage Drive | Mechanized stock control and access branch | Query connected permitted storage and request transfers. A reserved stack stays bound to the real stock owner. |
| Access Panel and Status Display | Mechanized stock control and access branch | Show alarms, a safe control mode, and visible permissions. Products and machine state remain owned by actual devices. |
| Flight Console | Aerospace Remote Survey or Starter Spaceflight | Show survey work and drone status in Aerospace. At a Launch Pad, show crew, route margins, reserves, landing checks, and the manifest. Starter Spaceflight grants it to crews who skipped drones. |
| Lab instrumentation | Atomic powered instrument line | Collect bounded production and observation results from a specific site. Consumers distinguish in-progress runs from completed results. |
| Quantum Compute Rack | Fusion, supplied by prior industrial capacity and assigned validated jobs | Process scheduling work and mandatory advanced design jobs where the age calls for them. Reserve bounded compute capacity and power. Publish validated design data or a job record on completion. |
| Site gateway and managed long-distance status | Orbital and Cosmic proposals | Show endpoint pressure, energy reserve, cargo, and availability. Queue behind a declared loaded link. Authorize remote controls separately from read-only subscriptions. |

## Plant control

The Industrial Controller enrolls explicit endpoints. Its screen lists the recipe a machine is running, the input or output it is waiting on, and the selected response for a stop. The first Mechanized trial can run a Power Lathe and Assembly Bench with a loaded buffer and a filter. Begin with three control arrangements.

| Arrangement | Inputs | Result |
| --- | --- | --- |
| Repeat while supplied | Local stock above a starting minimum and downstream capacity available. | Submit work through the machine's configured recipe and rate limit. |
| Hold on backpressure | Product buffer reaches maximum or the verified route cannot accept output. | Stop new submissions automatically, preserve work already started, and surface the affected port. |
| Prioritize essential load | Configured essential service alarm, reservation, or backup threshold. | Pause lower-priority work or notify the Energy owner. The Energy system applies the resulting allocation policy. |

Commands can change requested state and policy within their allowed endpoints. The owner resolves the effect. Industry owns job progress, Energy owns allocation, Logistics owns transfers, and Computing turns a rule into a constrained request. A rejected command shows the affected device and reason, and an overloaded controller preserves local machine operation. Controller unavailability pauses work that depends on its authorization and leaves configured safe local behavior in place.

For advanced work, a rack displays total capacity, currently reserved capacity, owners, power, and expected output. If resources disappear, pause and expose the blocker. Support cancel and reservation release. Starting a new sim does not invalidate completed once-only evidence. Add rule blocks only when machines expose stable actions. Starter layouts may rely on simple buttons rather than programmable scripts.

## Permissions, remote use, and performance

Define named in-game permission groups at a facility, such as view, operate, service, configure, and administrate. A server receives a typed request, resolves its origin and target, verifies authorization and currently valid range/link, and asks the owning system to apply it. A view cannot change a machine. New facilities allow safe personal ownership by default and offer intentional sharing. For a failed or transferred membership, remove access and show read-only status only if still permitted.

The loaded network graph caches device identities and updates changed state at bounded rates. Use subscriptions for open interfaces and a slow update rate for status displays. Report unavailable endpoints explicitly. Border gateways do not implicitly load chunks. Keep wireless access within configured ranges or facilities and reuse the same command and permission surfaces. Remote diagnostics and fictional security remain in-game features.

### Factory example and validation

A Mechanized controller reads a Buffer Crate's inventory to determine when to feed the lathe. Its status screen explains that the actuator bin is full. Later, a factory owner gives the lab read access to stock status and permission to request specific ceramic parts while keeping plant configuration private. The player can inspect the early controller and still fix a jam after a site gateway goes offline.

Test local status, start and pause, stale or denied requests, topology changes, expired reservations, terminal removal, permissions altered mid-task, shared devices, and server performance under live subscriptions. Quantum tests include competing jobs, power loss, cancellation, and one completion record across save/reload. [Core](core.md) · [Logistics](logistics.md) · [Industry](industry.md)

## Programmable control and networking

Mechanized computers run event and action programs built from a starter template or a bounded in-game instruction list. Examples include **when the tank is low, request a delivery** and **when the output fills, pause the line**. A powered terminal edits and simulates a program against authorized endpoints. A Server Rack owns its enabled schedules and persistent state, with quotas for instructions, queued requests and concurrent jobs. Programs select registered actions. They cannot execute host code, open internet connections or grant permissions. Faults halt the affected job and report the failed step.

Wired links connect local endpoints. Paired radio masts trade energy and line range for mobility. Orbital relay satellites extend authorized telemetry and service requests between registered sites. The Nexus Coordinator later routes approved work orders over a commissioned link using the same action contracts. Stop dispatch on revoked access or an unavailable target. Deliveries, energy and actual job commits remain accounted for by their own systems. [Mechanized catalog](../catalog/03-mechanized.md#applied-vehicles-and-worksites)

## Program templates and link budgets

Offer event, comparison, delay, request and acknowledgement steps. A dry run shows the downstream endpoints and reservations. Each deployed program has a version, owner, priority, queue budget and last acknowledged result. A local override suspends queued automatic actions for that port. Later links reuse those requests and show reach, message age and outstanding work. A radio or satellite packet carries an authorized request. The receiving site owns execution, the item transfer and its completion receipt. [Computers and telecommunications products](../catalog/industrial-products.md#industrial-computing-and-telecommunications)
