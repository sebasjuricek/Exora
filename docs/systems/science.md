# Science

**Status** — The Workshop Research Bench, Mechanical Working, Powered Pressing and Workshop Commissioned are implemented. Later research is proposed. The [research graph](../RESEARCH.md) tracks technology dependencies. [Progression](../PROGRESSION.md) defines what the player demonstrates to complete an age.

Science turns machine results and observations into the ability to build or operate a new process. A player should be able to open a Research Bench or instrument view, see which facts they have established, and know exactly what to make or measure next. A sample cost is reasonable when a research task has a clear factory use.

## Knowledge and engineering evidence

| Record | Earn or consume | Player uses it to |
| --- | --- | --- |
| Material samples | Deliver recipe-defined metal, food, block, or fluid inputs where an experiment specifies them. | Unlock an applicable recipe, process, device, or calibration routine. The interface shows which inputs return from an aborted run. |
| Instrument result | Submit a processing or instrumentation run with a valid job origin and the required data, energy, and sample. | Use a specific observed property in a later design. View the source, date/order, facility, and accepted prerequisite in the bench. |
| Engineering evidence | Complete a measured activity such as pressing a plate, holding power under load, flying a survey route, or servicing a pressure system. | Demonstrate a capability and commission a facility. See the scope and evidence criteria that the server credited. |
| Learned knowledge | Resolve a research node once its age, prior knowledge, evidence, costs, and facility requirements are met. | Access the cited recipes, author selected automation jobs, or use research-dependent tools where that node grants them. |
| Milestone | Commission at the available site after the requirements display shows valid knowledge, evidence, and relevant hardware. | Open the next age's entry path. Keep historical certification even when rebuilding the machine elsewhere. |

A material and the proof of its manufacture are separate records. Trade and shared storage keep parts useful. Commissioning checks the authorized process and campaign scope. The client displays an authoritatively supplied view and sends a request to research or commission against current state. A client display or imported item label alone cannot establish a milestone.

## First learning and instrumentation path

1. **Workshop.** Craft a Research Bench from starter resources. Use accessible copper and iron samples to learn Mechanical Working. Get the Mechanical Press and use a Hand Crank on an authorized job. Workshop commissioning combines the scope's own recorded powered work, learned knowledge, and a Workshop Shaft Assembly. The reusable assembly can then serve other factories.
2. **Electrical and Mechanized.** Develop Electrical Fundamentals after Workshop commissioning. Record actual delivery from a measured grid to a productive Circuit Bench. In Mechanized production, an Industrial Controller observes a linked line and reports successful repeated production and its handling of backpressure. A single machine's screen still works independently of the controller.
3. **Aerospace.** A valid flight project combines locally made structures and instruments. The Survey Plane demonstrates takeoff, a selected route, recovery, and service. Flight Telemetry is useful later and repeatable if lost.
4. **Atomic.** Use Flight Telemetry to unlock the Spectrum Analyzer and calibrate it with copper and steel reference samples. Characterize quartz under power to obtain Verified Instrument Data. Make Field Ceramic in a real production process. The resulting evidence and material enable certification even for a player using conventional generation.
5. **Fusion.** The Quantum Compute Rack runs defined design or validation jobs using advanced power and instrument results. Validate Nanofabricator applications and complete the Life Support Test Chamber run. Display whether a barrier is missing evidence, usable energy, field components, or a verified seal.
6. **Orbital and Cosmic.** Survey a destination, prove delivered supplies and safe site operation, then qualify local processing. Later use distinct sites and verified power/transport operations to commission a Phase Gate network. Site evidence references observed state and actual transfers, rather than a generic number of blocks placed.

### A productive laboratory

A factory with an existing power buffer and a return pipe builds a lab wing beside the Ceramic Kiln. The player uses their archived Flight Telemetry at the Research Bench, calibrates the Spectrum Analyzer, and starts a quartz study. It reports when the data or the grid is missing, and a controller with stock monitoring can request replacement material once that automation is available. A completed run gives Verified Instrument Data. The same ceramics line that supports complex certification later supplies protective parts to a Nanofabricator.

## Scope, spending, and modpack rules

- The first Workshop proposal keeps progress and new engineering evidence per player. A machine can be shared without making its output count as a different player's successful production. When an authorized player starts a job, the server records that scope. Proposed automated evidence binds to the player or supported scope that explicitly configures the qualifying trial. Team storage, operators, membership changes, and credit policy remain open.
- Define each research node with age, stable ID, prerequisite IDs, compatible station, cost, evidence predicate, and grant. Keep sample spending and first award idempotent. If a research attempt is already known, invalid, or otherwise missing prerequisites, show the barrier and preserve available resources. A progress event has a stable identity for deduplication.
- Show why a node is available or blocked. Distinguish a missing thing to bring, an observation to perform, a disconnected station, and permissions. Players should be able to re-open a bench to see past earned evidence even with a machine removed.
- Datapacks can offer alternatives via approved tags, sources, or data-defined conditions. Graph validation checks duplicate IDs, missing dependencies, prerequisite cycles, and impossible reference combinations before activation. Use conservative save and migration rules for formerly earned milestones. Keep the previous valid configuration available on a bad reload where the runtime supports it.

## Validation targets

Test browse, award, duplicate request, sample return, machine interruption, output or evidence substitution, forged client requests, recipe reload, and restart. On a dedicated server, have two players operate different jobs in shared machinery and verify that the owner of the authorized work gains credit. Run each proposed mandatory path from survival inputs and ability unlocked earlier in the same age. [Core](core.md) · [Industry](industry.md) · [Computing](computing.md)
