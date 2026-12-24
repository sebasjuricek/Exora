# Computing

> **Archive · 1e3ce30.** This page uses the original phases and may include unbuilt proposals. Use the [2.0 guide](../../README.md) for design and development.

**Local controls implemented.** In Phase A, use the Industrial Controller to read adjacent machine batch totals and occupied crate slots. Sneak-use it with empty hands to toggle a redstone hold. Networked monitoring and the templates below remain proposed. Use computing to see what machines are doing, keep materials available, request manufacturing and later reach separate sites. Start with an Industrial Controller and a powered [factory network](digital-storage.md). All basic functions are reachable with ordinary buttons and familiar inventory controls.

## First factory

The proposed networked Industrial Controller joins nearby compatible devices over Data Cable. It shows which recipe is selected, completion, FE draw, blocked outputs and missing stock. Its local control page adds a small set of useful templates. A controller and an active widget may issue a bounded request but the actual machine, pump, network or dock owns and performs the change.

| Template | Configuration | Effect |
| --- | --- | --- |
| Keep stocked | Select an authorized source or network, an item and a target input count. | Queue a bounded refill and show which item or face is stopping it. |
| Run batch | Select a supported machine, recipe and count. | Ask the machine to perform a defined work order with actual reserved ingredients and output space. A stopped machine advertises the reason. |
| Alert and pause | Pair a stock or machine-status measurement with a threshold. | Show a local alert or begin a lower-priority pause request. The Energy owner still resolves supply and reserve decisions. |
| Repeat expedition | Choose a dock's compatible local material profile and a stock target. | Arm the dock's ordinary Repeat control while a real deficit exists. The dock admits and pays each trip under its own rules. |

An industrial controller comes before a digital network and can read physical buffers and control one pair of machines. The Network Controller supplies a separate stock ownership and access function later in the age. Both can share a connected data bus without requiring a dedicated rack, permission matrix, network address form or programming language to keep a basic line working. Put presets directly in the controller or terminal screen. Let a user inspect locally or pause a rule while a cable, interface or part is replaced. Use hardwired redstone and earlier Power Meters for a simple line if that is enough.

## Growth through later ages

| Age | Capability | Purpose |
| --- | --- | --- |
| III · Factory Networks and Robotics | Local Industrial Controller templates, readable alarms and the Crafting Terminal's first pattern | Steel and polymer machinery feeds a digital terminal. One common design can replenish an Assembly Bench, request an actuator run and show the returned parts. |
| IV · Aerospace | Powered Wireless Access near a loaded site, repeated work requests and Flight Console | Check materials from a nearby fabrication floor. Run recurring spare-part batches. Flight Console reads real flight, crew, reserve and recovery state. |
| V · Atomic | Local instruments and alarm adapters | View exposure samples or reactor condition and request an approved pause. Keep protective limits and controls with the reactor and its explicitly allowed local interface. |
| VI · Fusion | Compute Rack for parallel fabrication, bounded planning and more advanced diagnostics | Trade sustained FE for more work queues or a meaningful scheduling or scientific capability. The rack does not manufacture evidence or output by itself. |
| VII · Orbital and Planetary | Paired relay endpoints, remote status and known request templates | View an established outpost and request a legitimate job. Distinguish unreachable, site offline, admission pending and expired. Physical inventory, power consumption and jobs remain local. |
| VIII · Cosmic Engineering | Nexus coordination and Phase Link freight service | Couple approved requests to local fabrication and funded transfer endpoints. Consolidate views while preserving separate buffers and owners. |

Radio range and line of sight may matter to optional field and flight instruments. Do not require calculating them before normal nearby Wireless Access can be used; the access point can show range and a clear link state. Outpost relays pair simple named site endpoints. They expose one common read/operate sharing model. A remote craft request targets exactly one owner and has a showable age. Physical item delivery uses its own route/transfer receipt and cannot be substituted with a remote command. [Digital storage](digital-storage.md) · [Logistics](logistics.md) · [Aerospace](aerospace.md)

## Backend behavior and validation

A basic rule has a type, selected endpoints, a threshold or count when needed, and an enabled state. The server checks owner and sharing, target power/load, allowed action, request freshness and current topology before dispatch. Recheck at commit where permissions, stock or target state can change. Use bounded queues, subscription deltas, visible fault reasons and a small default set of in-game control templates. If later projects justify richer orchestration, expand registered game actions and dependencies rather than adding arbitrary host scripting. Physical safety modes, ordinary access checks, and manual fictional range payloads remain with their owning systems.

Test a paused control after a full output, stale device link, two simultaneous requests for one reservation, owner changes with a terminal open, loss of site power, range or topology change mid-job, and a late or repeated acknowledgement. When a remote site is unavailable, keep any actual inventory at its rightful owner. Restore safe independent machine operation when the local controller is removed. Measure query sizes, subscriptions, and large graph invalidations at dedicated-server load. [Architecture](../ARCHITECTURE.md) · [Industrial products](../catalog/industrial-products.md#industrial-computing-and-telecommunications)
