# Development roadmap

[Transition](#transition) · [A · Foundry](#phase-a) · [B · Factory](#phase-b) · [C · Petroleum](#phase-c) · [Mobile tasks](#shared-robotics) · [D · Roads](#phase-d) · [E · Field](#phase-e) · [Release gates](#release-gates)

Electrical overhaul through [Phase F](https://github.com/sebasjuricek/Exora/pull/42) is merged. Keep the [II-F furnace plan and setter](PROGRESSION.md#ii-f--electrical-utilities-and-construction) in the regression route. Installed play extends further. [Progression](PROGRESSION.md#age-iii--mechanized) owns current stage evidence, physical prerequisites and gaps. [#37](https://github.com/sebasjuricek/Exora/pull/37) is a closed experiment. No package here is complete merely because a related feature exists there or on main.

## Package index

The 98 packages include 89 phase assignments, three transition checks and six shared robotics assignments. Read across a row to choose a stage. Follow its dependency links for execution order.

| Brief | Stage groups | Packages |
| --- | --- | ---: |
| [III-A](#phase-a) | [A1](#iii-a1) · [A2](#iii-a2) · [A3](#iii-a3) · [A4](#iii-a4) · [A5](#iii-a5) | 12 |
| [III-B](#phase-b) | [B1](#iii-b1) · [B2](#iii-b2) · [B3](#iii-b3) · [B4](#iii-b4) · [B5](#iii-b5) · [B6](#iii-b6) | 20 |
| [III-C](#phase-c) | [C1](#iii-c1) · [C2](#iii-c2) · [C3](#iii-c3) · [C4](#iii-c4) · [C5](#iii-c5) · [C6](#iii-c6) | 15 |
| [III-D](#phase-d) | [D1](#iii-d1) · [D2](#iii-d2) · [D3](#iii-d3) · [D4](#iii-d4) · [D5](#iii-d5) · [D6](#iii-d6) | 19 |
| [III-E](#phase-e) | [E1](#iii-e1) · [E2](#iii-e2) · [E3](#iii-e3) · [E4](#iii-e4) · [E5](#iii-e5) · [E6](#iii-e6) · [E7](#iii-e7) · [E8](#iii-e8) | 23 |

## Delivery sequence

1. **Baseline review.** Run the three transition packages in parallel. Use the grid result for III-A-HEAT-01 and the shop result for the dry bill review. Preserve a supported save before changes. Keep the Electrical interfaces stable. The setter-specific mobile task depends on II-F4.
2. **Manual shop.** Review the III-A-HEAT-02 wall, III-A-TOOL-01 cuts and III-A-JOB-01 pickups together. Branch to local handling and first oil checks. Test no-network steel and the two-pack well before depending on adapters. Review the first cut sheet with vehicles and art together.
3. **Independent vertical slices.** Deliver III-B-NET-01 through III-B-NET-03, physical indexing and wired craft while C verifies bearings, seals and the tower. Start the dock and basic credentials separately. Profile mobile custody, wired recovery and vessel isolation before adding automation. Protect the independent IV bill at C4.
4. **Production.** Bring up one real B4 lot before stock rules, join process and depot adapters later. Test C5 dispatch and C6 standby under real contention. Commission Works and a complete Juniper loop with the same recovery standard. Do not wait for the full car catalog to test a civilian Hangar.
5. **Specialization.** Expand road bodies only after the first trip. Review policy and practice receipts before moving effects. Crewed hulls wait for road service. Secure the manual yard first, then test it with the factory attached. Run III-E-BASE-03 as an integration review, never a civilian or player prerequisite.
6. **Beyond III.** Begin [civilian Aerospace](AEROSPACE.md) with the C4 handoff. Require local return and independent site recovery before later links. Add each [optional field extension](FIELD_SYSTEMS.md#later-optional-services) only after that age's civilian service and shutdown drill.

## Reading a package

Choose a stable heading below. Read its stage specification and inherited foundation, then the named dependencies. Each heading is one review unit. Dependencies name development interfaces or proofs. They never unlock content. Subsequent links are direct consumers, so independent branches can proceed concurrently. The existing foundations link supplies the code, prototype evidence and baseline status inherited by every package in that stage. Each package status describes the remaining assignment.

Every delivery includes the named implementation, relevant data and original presentation, automated fixtures, manual evidence and updated player help. Use the [server contracts](ARCHITECTURE.md#mechanized-integration), [art budgets](ART_AND_UX.md#mechanized-production) and [release gates](#release-gates) in addition to the specific tests. Approve the interaction and silhouette before final export. Treat custody, migration, permission and motion work as high risk requiring fault injection or two-client evidence. Content-only variants are lower risk only after the inherited controller passes.

## Transition

[I Workshop](WORKSHOP.md) already gives blanks, manual plates, hammer recovery and shafts. [II Electrical](ELECTRICAL.md) adds wire, coils, electric forming, motors, controls, metering, rated distribution, batteries and the survey kit. Preserve direct ingot forming and the manual alternative. A 24 FE/t source can pay a 48 FE/t machine more slowly. The [first shop](MECHANIZED.md#turn-and-assemble) spends 24,000 FE once earlier parts are ready. Scanner charging and site fabrication are separate. Belts are local A5 hardware. II-C4 clips, automated placement and the Guidebook are unnecessary for the first heat. Retain II machinery, save boundaries and native discovery. Only regression coverage and guidance need a bridge.

Use WorkshopRouteTest, FirstLocalCircuitTest, RepeatProductionTest, LocalPowerGrid and the installed Guidebook. Verify ordinary startup on default recipes and on a copy with optional integrations absent.

#### II-BRIDGE-SHOP-01

**Protect the handoff** · Workshop and Electrical transition · [Covered by the A1 tests](MECHANIZED.md#iii-a1--industrial-materials)

- **Purpose** · Prevent circular startup bills.
- **Prerequisites** · Installed Workshop and Electrical baseline
- **Scope and technical deliverables** · Extend recipe reachability fixtures from Workshop blanks through coils, relays, the lathe and first assembly.
- **Exclusions** · New components or press rebalance.
- **Gameplay, art and UX** · Show dry alternatives and the first unmet part in native help.
- **Validation** · Exclude III-B through III-E inputs and optional integrations.
- **Acceptance** · Make the first frame and actuator from ordinary materials.
- **Risk** · Tag aliases mask a late input.
- **Subsequent work** · [III-A-MAT-01](#iii-a-mat-01)

#### II-BRIDGE-GRID-01

**Verify early supply** · Workshop and Electrical transition · Furnace feed verified, wider supply review open

[Two heats on a metered burn](../src/gameTest/java/exora/industry/FoundryTest.java) now includes a physical outage. A Level I bank stops the furnace at its 1,600 FE reserve and resumes at 16 FE/t. [External supply](../src/gameTest/java/exora/energy/ExternalPowerTest.java) covers partial transactions and invalidation. The broader shared-line onboarding and portable reserve study remain separate.

- **Purpose** · Separate manufacturing energy from site startup.
- **Prerequisites** · Installed Workshop and Electrical baseline
- **Scope and technical deliverables** · Add metered shop, portable reserve and scanner regression fixtures using actual face budgets.
- **Exclusions** · New battery ratings or steam redesign.
- **Gameplay, art and UX** · Show simultaneous demand and the limiting cable in onboarding.
- **Validation** · Run coal then Level I supply, interrupt a partial draw.
- **Acceptance** · No reserve violation and the shop can restart at reduced rate.
- **Risk** · Double spending a shared feeder.
- **Subsequent work** · [III-A-HEAT-01](#iii-a-heat-01), [III-C-WELL-01](#iii-c-well-01)

#### II-BRIDGE-GUIDE-01

**Correct the Guidebook boundary** · Workshop and Electrical transition · [Updated in A1](../src/main/resources/assets/exora/patchouli_books/guidebook/en_us/entries/mechanized_overview.json)

- **Purpose** · Keep stage names useful to players.
- **Prerequisites** · Installed Workshop and Electrical baseline
- **Scope and technical deliverables** · Align installed overview and navigation with five phases and a shared dock cross-reference.
- **Exclusions** · Unshipped recipes or registered previews.
- **Gameplay, art and UX** · Use distinct planned labels and separate manual oil directions.
- **Validation** · Read native and Patchouli routes with missing optional pages.
- **Acceptance** · No III-B robotics heading or mandatory automation instruction.
- **Risk** · Guide content can imply availability.
- **Subsequent work** · [Stage review](#release-gates)

## Phase A

[Audit and installed bills](MECHANIZED.md#phase-a-audit) · [Stage plans](MECHANIZED.md#engineering-the-shop) · [Visual review](ART_AND_UX.md#phase-a-visual-review) · [Release evidence](MECHANIZED.md#release-evidence)

Keep all five stages. The six core packages below protect the installed line. The six extensions remain conditional. Carry model, sound, native controls and fault evidence inside each owning package.

1. A1 covers SHOP-01, GUIDE-01 and MAT-01. A2 covers the furnace feed in GRID-01 and fixes the [two reproduced cases](MECHANIZED.md#order-integrity) in HEAT-01.
2. HEAT-02 covers the wall and both port layouts. TOOL-01 and JOB-01 carry paid work through the lathe and all 29 bench orders. FLOW-01 exercises both exits, receiver contention and First Oil by hand and with handling attached.
3. Review TOOL-02 with a real vehicle panel application. TOOL-03 also depends on the C2 bearing proof. Review JOB-03 only after those profiles. MAT-02, JOB-02 and FLOW-02 each need a distinct benefit. If an extension is declined, revisit its listed downstream dependencies before scheduling them. A serviced line is a separate extension exit, never a condition for manual oil.

### III-A1

**[Industrial Materials](MECHANIZED.md#iii-a1--industrial-materials)** · [Existing foundations and gaps](PROGRESSION.md#iii-a1--industrial-materials)

#### III-A-MAT-01

**Bind industrial stock** · III-A / III-A1 · [Implemented in this change](MECHANIZED.md#iii-a1--industrial-materials)

- **Purpose** · Keep dry assembly accessible.
- **Prerequisites** · [II-BRIDGE-SHOP-01](#ii-bridge-shop-01)
- **Scope and technical deliverables** · Publish role-to-tag tests and ingredient lookup for case, shaft, plate, refractory and drive families.
- **Exclusions** · New fastener tiers.
- **Gameplay, art and UX** · Add Used by and substitution cues with stock silhouettes.
- **Validation** · Check tagged steel before and after reload, the literal Service Can, incorrect bearing and charged cells and packs.
- **Acceptance** · Allowed variants resolve and invalid components remain untouched.
- **Risk** · Broad tags swallow service items.
- **Subsequent work** · [III-A-MAT-02](#iii-a-mat-02), [III-A-HEAT-02](#iii-a-heat-02), [III-B-NET-01](#iii-b-net-01), [III-D-FLEET-01](#iii-d-fleet-01)

#### III-A-MAT-02

**Fit Foundry Steel equipment** · III-A / III-A1 · Proposed extension

- **Purpose** · Offer passive shop workwear.
- **Prerequisites** · [III-A-MAT-01](#iii-a-mat-01), [III-A-TOOL-02](#iii-a-tool-02)
- **Scope and technical deliverables** · Deliver head, panel and strap recipes, wear and bench repair tables for the tool and armor set.
- **Exclusions** · Field protection or life support.
- **Gameplay, art and UX** · Expose stance benefit and sprint cost on original steel icons.
- **Validation** · Compare worn tools and repaired pieces after reload.
- **Acceptance** · Every listed slot equips and preserves wear through service.
- **Risk** · Displacing charged Engineer tools.
- **Subsequent work** · [Stage review](#release-gates)

### III-A2

**[Metallurgy & Foundry](MECHANIZED.md#iii-a2--metallurgy--foundry)** · [Existing foundations and gaps](PROGRESSION.md#iii-a2--metallurgy--foundry)

#### III-A-HEAT-01

**Retain selection and heat** · III-A / III-A2 · [Implemented in this change](MECHANIZED.md#iii-a2--metallurgy--foundry)

- **Purpose** · Stop idle reload and callback races.
- **Prerequisites** · [II-BRIDGE-GRID-01](#ii-bridge-grid-01)
- **Scope and technical deliverables** · Cover absent selection on furnace, lathe and bench. Bind the lathe order across FE pulls. Test a two-order furnace pack and interrupted paid jobs before widening any fix.
- **Exclusions** · Wholesale save rewrite.
- **Gameplay, art and UX** · Distinguish an unset default, a missing named order and a paid result in the native panel.
- **Validation** · Reload untouched devices twice and change selection during power pull.
- **Acceptance** · Default works, missing ID stays visible, changed batch never starts.
- **Risk** · Coercing real pack IDs.
- **Subsequent work** · [III-A-HEAT-02](#iii-a-heat-02), [III-A-TOOL-01](#iii-a-tool-01)

#### III-A-HEAT-02

**Certify the rotated shell** · III-A / III-A2 · [Implemented in this change](MECHANIZED.md#iii-a2--metallurgy--foundry)

- **Purpose** · Make optional slag reliable.
- **Prerequisites** · [III-A-HEAT-01](#iii-a-heat-01), [III-A-MAT-01](#iii-a-mat-01)
- **Scope and technical deliverables** · Deliver structure probes, output interlock and a port regression rig. Trial batch history only if it informs shell placement.
- **Exclusions** · Higher yield or shared walls.
- **Gameplay, art and UX** · Rebuild the furnace face around the hot throat, distinguish cells 3 and 6 and label heat and carbon. Match II-F previews.
- **Validation** · Compare hand and Setter construction in four directions. Fill each tray, remove port six and cut FE. [Repair and restart a paid heat](ART_AND_UX.md#industrial-furnace).
- **Acceptance** · One heat debit, four steel and exactly the opted-in slag after repair.
- **Risk** · Duplicate shell inventory.
- **Subsequent work** · [III-B-CRAFT-04](#iii-b-craft-04)

### III-A3

**[Precision Machining](MECHANIZED.md#iii-a3--precision-machining)** · [Existing foundations and gaps](PROGRESSION.md#iii-a3--precision-machining)

#### III-A-TOOL-01

**Secure the turning path** · III-A / III-A3 · [Implemented in this change](MECHANIZED.md#iii-a3--precision-machining)

- **Purpose** · Guarantee a dry route into assembly.
- **Prerequisites** · [III-A-HEAT-01](#iii-a-heat-01)
- **Scope and technical deliverables** · Bind both dry orders to a persistent machine identity, session and recipe revision. Keep existing costs and pack lanes.
- **Exclusions** · Head swapping.
- **Gameplay, art and UX** · Seat a real blank and show rod and axle profiles. Match native and optional chuck travel to paid work.
- **Validation** · Swap identical blocks while a viewer quotes an axle. Check the [paired cuts and dense array](ART_AND_UX.md#precision-machining), process restart, both power rates and heat-to-drive handoff.
- **Acceptance** · Stale intent fails and a fresh batch yields the correct tray.
- **Risk** · Coordinate reuse.
- **Subsequent work** · [III-A-TOOL-02](#iii-a-tool-02), [III-A-JOB-01](#iii-a-job-01)

#### III-A-TOOL-02

**Form heavy sheet** · III-A / III-A3 · Proposed extension

- **Purpose** · Give road panels their own operation.
- **Prerequisites** · [III-A-TOOL-01](#iii-a-tool-01), [III-A-JOB-01](#iii-a-job-01)
- **Scope and technical deliverables** · Compare a heavy die with a dedicated Industrial Press for a real panel order. Deliver the chosen bill, guarded paired output and powered ram cycle if approved.
- **Exclusions** · Changing II press recipes.
- **Gameplay, art and UX** · Show paired ghost and full-tray stop before descent.
- **Validation** · Offer one free slot with room for one item then clear it.
- **Acceptance** · Two steel pay once for two sheets with no partial formation.
- **Risk** · Overlapping legacy press recipes.
- **Subsequent work** · [III-A-MAT-02](#iii-a-mat-02), [III-A-TOOL-03](#iii-a-tool-03)

#### III-A-TOOL-03

**Machine service profiles** · III-A / III-A3 · Proposed extension

- **Purpose** · Differentiate panels from continuous drives.
- **Prerequisites** · [III-A-TOOL-02](#iii-a-tool-02), [III-C-LINE-01](#iii-c-line-01)
- **Scope and technical deliverables** · Implement bed, cutter, mill and finishing head profiles with idle lock and escrow.
- **Exclusions** · Automatic head changer.
- **Gameplay, art and UX** · Preview two cut panels, keyed rough stock and final gauge.
- **Validation** · Swap head under load and dismantle mid-finish.
- **Acceptance** · Wrong head refuses, paid batch or returned stock resolves once.
- **Risk** · Head duplicated on drop.
- **Subsequent work** · [III-A-JOB-03](#iii-a-job-03), [III-E-SITE-02](#iii-e-site-02), [III-E-MOUNT-02](#iii-e-mount-02)

### III-A4

**[Industrial Assembly](MECHANIZED.md#iii-a4--industrial-assembly)** · [Existing foundations and gaps](PROGRESSION.md#iii-a4--industrial-assembly)

#### III-A-JOB-01

**Expose an assembly lot** · III-A / III-A4 · [Implemented in this change](MECHANIZED.md#iii-a4--industrial-assembly)

- **Purpose** · Establish the manual authority before queues.
- **Prerequisites** · [III-A-TOOL-01](#iii-a-tool-01)
- **Scope and technical deliverables** · Bind admission to the reserved order. Persist local lot IDs and actual quantities withdrawn from A in AssemblySave.
- **Exclusions** · Planner or wireless UI.
- **Gameplay, art and UX** · Fit visible parts on a low clamping table. Add native order search, paid output, pickup and recovery ownership.
- **Validation** · Run the installed bills, hand-build both early oil machines, race two viewers and a hopper, cross a lot boundary and restart with one FE left.
- **Acceptance** · Each delivered unit counts once against its own lot. Legacy and v1 saves still open.
- **Risk** · Stale menu binding.
- **Subsequent work** · [III-A-TOOL-02](#iii-a-tool-02), [III-A-JOB-02](#iii-a-job-02), [III-A-JOB-03](#iii-a-job-03), [III-A-FLOW-01](#iii-a-flow-01), [III-B-NET-01](#iii-b-net-01), [III-C-WELL-01](#iii-c-well-01), [III-ROB-DOCK-01](#iii-rob-dock-01), [III-E-SITE-01](#iii-e-site-01)

#### III-A-JOB-02

**Queue local runs** · III-A / III-A4 · Proposed extension

- **Purpose** · Reduce repeated order selection.
- **Prerequisites** · [III-A-JOB-01](#iii-a-job-01)
- **Scope and technical deliverables** · Deliver counted queue, skip and strict modes, local hold and alternating admission boundary.
- **Exclusions** · Recursive ingredient sourcing.
- **Gameplay, art and UX** · Show position, shortages, cancellation result and running lot separately.
- **Validation** · Remove wire in a two-control order then reload and cancel.
- **Acceptance** · First result stands, unpaid second order owns nothing.
- **Risk** · Queue starvation.
- **Subsequent work** · [III-B-CRAFT-01](#iii-b-craft-01)

#### III-A-JOB-03

**Fit assembly fixtures** · III-A / III-A4 · Proposed extension

- **Purpose** · Enable service without widening the legacy feed.
- **Prerequisites** · [III-A-JOB-01](#iii-a-job-01), [III-A-TOOL-03](#iii-a-tool-03)
- **Scope and technical deliverables** · Deliver rail, body and service jig profiles and checked return slots.
- **Exclusions** · Vehicle spawning and scenario effects.
- **Gameplay, art and UX** · Highlight mismatched jig and preview exact removed module.
- **Validation** · Fill return tray and remove fixture during paid work.
- **Acceptance** · Swap blocked before payment or both sides settle exactly once.
- **Risk** · Component loss.
- **Subsequent work** · [III-D-BUILD-01](#iii-d-build-01), [III-E-RANGE-01](#iii-e-range-01), [III-E-KIT-01](#iii-e-kit-01)

### III-A5

**[Mechanical Handling](MECHANIZED.md#iii-a5--mechanical-handling)** · [Existing foundations and gaps](PROGRESSION.md#iii-a5--mechanical-handling)

#### III-A-FLOW-01

**Diagnose local routing** · III-A / III-A5 · [Implemented in this change](MECHANIZED.md#iii-a5--mechanical-handling)

- **Purpose** · Keep hand recovery effective.
- **Prerequisites** · [III-A-JOB-01](#iii-a-job-01)
- **Scope and technical deliverables** · Identify the blocked outlet with bounded slot scans. The 24 to 0 feeder trace justified rotating the next opportunity after successful conveyor admission.
- **Exclusions** · Desk polling.
- **Gameplay, art and UX** · Show a physical diverter, separate jam stop and pickup hint. Distinguish crate reserve, fullness and local hold.
- **Validation** · Jam each branch, pull by hopper, remove during a transfer and restart at entry, midway and after a partial acceptance. Check both feeders over 24 admissions.
- **Acceptance** · Exact sample survives and no accepted cargo reappears.
- **Risk** · Alias extraction.
- **Subsequent work** · [III-A-FLOW-02](#iii-a-flow-02), [III-B-MOVE-01](#iii-b-move-01)

#### III-A-FLOW-02

**Meter local batches** · III-A / III-A5 · Proposed extension

- **Purpose** · Allow bounded unattended handoffs.
- **Prerequisites** · [III-A-FLOW-01](#iii-a-flow-01)
- **Scope and technical deliverables** · Deliver weigh stop, explicit overflow return and accepted-count persistence.
- **Exclusions** · Recipe planning.
- **Gameplay, art and UX** · Show four notches and a distinct reset click.
- **Validation** · Count four rods with a partial accept and disable the branch.
- **Acceptance** · Counter stops at four, an absent branch holds every item.
- **Risk** · Unintentional overflow.
- **Subsequent work** · [Stage review](#release-gates)

## Phase B

[Factory Networks](FACTORY.md#network-engineering) · Stationary systems only. Extend Logistics custody and menu guards. Use #37 as a small regression scenario, avoiding view-local authority. Pair a real chest and desk before writing a planner. Ship each operation with its own denial state and bounded UI. Exit with the two worked orders, mixed folios, simultaneous access, interrupted delivery, partition and stress trials and no unexplained stock delta.

### III-B1

**[Network Foundations](FACTORY.md#iii-b1--network-foundations)** · [Existing foundations and gaps](PROGRESSION.md#iii-b1--network-foundations)

#### III-B-NET-01

**Start a private desk** · III-B / III-B1 · Proposed extension

- **Purpose** · Make the first chest useful before oil.
- **Prerequisites** · [III-A-MAT-01](#iii-a-mat-01), [III-A-JOB-01](#iii-a-job-01)
- **Scope and technical deliverables** · Deliver desk, coupler, invitation, FE buffer and one-face deposit and take transaction.
- **Exclusions** · Racks or cable traversal.
- **Gameplay, art and UX** · Open Stock directly with take one, fee and outage feedback.
- **Validation** · Race local chest and two desk clicks, then cut FE.
- **Acceptance** · One winner per last item and physical chest remains usable.
- **Risk** · External slot race.
- **Subsequent work** · [III-B-NET-02](#iii-b-net-02)

#### III-B-NET-02

**Discover wired sites** · III-B / III-B1 · Proposed extension

- **Purpose** · Connect distant loaded stores safely.
- **Prerequisites** · [III-B-NET-01](#iii-b-net-01)
- **Scope and technical deliverables** · Deliver data cables, splices, probe, dirty-edge queue, reverse map and epoch checks.
- **Exclusions** · Inter-site transfer.
- **Gameplay, art and UX** · Show a marked break and reachable node count.
- **Validation** · Join a loop by two routes, unload one and replace a store.
- **Acceptance** · One canonical owner per slot and no stale-path write.
- **Risk** · Flood rebuild.
- **Subsequent work** · [III-B-NET-03](#iii-b-net-03), [III-B-STORE-01](#iii-b-store-01)

#### III-B-NET-03

**Recover the root** · III-B / III-B1 · Proposed extension

- **Purpose** · Prevent split authority.
- **Prerequisites** · [III-B-NET-02](#iii-b-net-02)
- **Scope and technical deliverables** · Implement stand-alone terminal joining, partition fencing, replacement claim and rebind receipts.
- **Exclusions** · Automatic takeover.
- **Gameplay, art and UX** · Expose separated, bridged and recovery states with local action.
- **Validation** · Split under load, present duplicate roots and reconnect in reverse order.
- **Acceptance** · Only the original generation admits until reconciled.
- **Risk** · Split brain.
- **Subsequent work** · [III-B-STORE-02](#iii-b-store-02), [III-B-TERM-03](#iii-b-term-03)

### III-B2

**[Unified Storage](FACTORY.md#iii-b2--unified-storage)** · [Existing foundations and gaps](PROGRESSION.md#iii-b2--unified-storage)

#### III-B-STORE-01

**Index real stock** · III-B / III-B2 · Proposed extension

- **Purpose** · Present one truthful count.
- **Prerequisites** · [III-B-NET-02](#iii-b-net-02)
- **Scope and technical deliverables** · Implement exact component comparison, canonical chest views, slot deltas and ordered priorities.
- **Exclusions** · Portable media.
- **Gameplay, art and UX** · Expand each row into variants, floor and location.
- **Validation** · Double-bind a chest and mix renamed, damaged and charged items.
- **Acceptance** · Distinct variants round-trip and shared slots count once.
- **Risk** · Colliding display names.
- **Subsequent work** · [III-B-STORE-02](#iii-b-store-02), [III-B-TERM-01](#iii-b-term-01), [III-B-MOVE-01](#iii-b-move-01)

#### III-B-STORE-02

**Mount ceramic storage** · III-B / III-B2 · Proposed extension

- **Purpose** · Offer compact mixed storage.
- **Prerequisites** · [III-B-STORE-01](#iii-b-store-01), [III-B-NET-03](#iii-b-net-03)
- **Scope and technical deliverables** · Deliver four-bay rack, folio capacity codec, byte guards and admission filters.
- **Exclusions** · Portable hot swaps.
- **Gameplay, art and UX** · Animate tab and show unit bar plus oversize remedy.
- **Validation** · Fill unit and byte limits independently, inject recursive cargo.
- **Acceptance** · Reject excess without mutation and preserve contents on a rating drop.
- **Risk** · Oversized stack state.
- **Subsequent work** · [III-B-STORE-03](#iii-b-store-03)

#### III-B-STORE-03

**Move mounted media** · III-B / III-B2 · Proposed extension

- **Purpose** · Recover goods during an outage.
- **Prerequisites** · [III-B-STORE-02](#iii-b-store-02)
- **Scope and technical deliverables** · Persist one custody generation per plate, isolate, eject, remount, hand-unpack and reconcile conflicts.
- **Exclusions** · Remote mirroring.
- **Gameplay, art and UX** · Show seal ID, recovery owner and manual extraction direction.
- **Validation** · Clone a handle, break occupied rack and reload both claims.
- **Acceptance** · At most one valid holder, reconciled items equal opening totals.
- **Risk** · Mismatched checkpoints.
- **Subsequent work** · [III-B-CRAFT-03](#iii-b-craft-03)

### III-B3

**[Terminals & Interfaces](FACTORY.md#iii-b3--terminals--interfaces)** · [Existing foundations and gaps](PROGRESSION.md#iii-b3--terminals--interfaces)

#### III-B-TERM-01

**Page the Stock view** · III-B / III-B3 · Proposed extension

- **Purpose** · Keep large stores navigable.
- **Prerequisites** · [III-B-STORE-01](#iii-b-store-01)
- **Scope and technical deliverables** · Deliver scoped row handles, search, filters, pins, split actions and cursor settlement.
- **Exclusions** · Recipe planning.
- **Gameplay, art and UX** · Implement keyboard navigation and detailed capacity sheet.
- **Validation** · Revoke mid-page and close on a partial deposit.
- **Acceptance** · No hidden rows and cursor plus store counts reconcile.
- **Risk** · Permission leak in cache.
- **Subsequent work** · [III-B-TERM-02](#iii-b-term-02), [III-B-TERM-03](#iii-b-term-03), [III-B-OPS-01](#iii-b-ops-01)

#### III-B-TERM-02

**Craft at a terminal** · III-B / III-B3 · Proposed extension

- **Purpose** · Use mixed physical and digital ingredients.
- **Prerequisites** · [III-B-TERM-01](#iii-b-term-01)
- **Scope and technical deliverables** · Implement manual grid, discovered deterministic fills, optional JEI adapter and checked returns.
- **Exclusions** · Background jobs.
- **Gameplay, art and UX** · Distinguish ghosts, actual inputs and blocked remainders.
- **Validation** · Shift-craft containers to last free slot then disconnect.
- **Acceptance** · Only complete crafts debit inputs and every container survives.
- **Risk** · Returned container duplication.
- **Subsequent work** · [III-B-CRAFT-01](#iii-b-craft-01)

#### III-B-TERM-03

**Extend access** · III-B / III-B3 · Proposed extension

- **Purpose** · Serve a second aisle and local handheld.
- **Prerequisites** · [III-B-TERM-01](#iii-b-term-01), [III-B-NET-03](#iii-b-net-03)
- **Scope and technical deliverables** · Add Access Terminal, range point, paired pack session and permission refresh.
- **Exclusions** · Cross-dimension access.
- **Gameplay, art and UX** · Show edge warning, link state and current access role.
- **Validation** · Walk across range during a take and revoke at the point.
- **Acceptance** · Stale session cannot mutate or display further stock.
- **Risk** · Stale wireless lease.
- **Subsequent work** · [III-B-OPS-03](#iii-b-ops-03)

### III-B4

**[Crafting & Automated Manufacturing](FACTORY.md#iii-b4--crafting--automated-manufacturing)** · [Existing foundations and gaps](PROGRESSION.md#iii-b4--crafting--automated-manufacturing)

#### III-B-CRAFT-01

**Define process orders** · III-B / III-B4 · Proposed extension

- **Purpose** · Make a request explainable.
- **Prerequisites** · [III-B-TERM-02](#iii-b-term-02), [III-A-JOB-02](#iii-a-job-02)
- **Scope and technical deliverables** · Deliver typed station advertisement, validated pattern preferences, Make screen and durable job state machine.
- **Exclusions** · Recursive expansion.
- **Gameplay, art and UX** · Expose approved alternatives, batch count, destination and manual-only reason.
- **Validation** · Remove a preferred recipe on reload.
- **Acceptance** · Unpaid quote invalidates while a paid lot retains original terms.
- **Risk** · Unsafe recipe inference.
- **Subsequent work** · [III-B-CRAFT-02](#iii-b-craft-02)

#### III-B-CRAFT-02

**Plan recursive deficits** · III-B / III-B4 · Proposed extension

- **Purpose** · Avoid hidden shortages.
- **Prerequisites** · [III-B-CRAFT-01](#iii-b-craft-01)
- **Scope and technical deliverables** · Implement bounded branch search, surplus tracking, tool wear and byproduct planning.
- **Exclusions** · Real debits.
- **Gameplay, art and UX** · Show dependency tree, limiting node and split option.
- **Validation** · Test a seeded cycle, impossible cycle and both worked orders.
- **Acceptance** · Exact FE and inputs match the spec with no inventory change.
- **Risk** · Combinatorial growth.
- **Subsequent work** · [III-B-CRAFT-03](#iii-b-craft-03)

#### III-B-CRAFT-03

**Reserve runnable steps** · III-B / III-B4 · Proposed extension

- **Purpose** · Prevent competing requests overselling.
- **Prerequisites** · [III-B-CRAFT-02](#iii-b-craft-02), [III-B-STORE-03](#iii-b-store-03)
- **Scope and technical deliverables** · Implement ordered native holds, staged shelf inputs, output capacity and fair retries.
- **Exclusions** · Machine control.
- **Gameplay, art and UX** · Expose held versus staged and safe release action.
- **Validation** · Two jobs and a player compete for one ingot.
- **Acceptance** · One allocation wins, losing attempt leaves no orphan holds.
- **Risk** · Deadlock.
- **Subsequent work** · [III-B-CRAFT-04](#iii-b-craft-04)

#### III-B-CRAFT-04

**Run real shop lots** · III-B / III-B4 · Proposed extension

- **Purpose** · Connect machine authority to the plan.
- **Prerequisites** · [III-B-CRAFT-03](#iii-b-craft-03), [III-A-HEAT-02](#iii-a-heat-02)
- **Scope and technical deliverables** · Deliver process interface and adapters for furnace, lathe and bench including heat and slag.
- **Exclusions** · Fluid processes.
- **Gameplay, art and UX** · Display current station, actual paid FE and collection owner.
- **Validation** · Run actuator and drivetrain examples with blocked slag and manual pickup.
- **Acceptance** · Only matching accepted lots advance the request.
- **Risk** · Unrelated output credited.
- **Subsequent work** · [III-B-CRAFT-05](#iii-b-craft-05)

#### III-B-CRAFT-05

**Recover interrupted orders** · III-B / III-B4 · Proposed extension

- **Purpose** · Prevent replay across owners.
- **Prerequisites** · [III-B-CRAFT-04](#iii-b-craft-04)
- **Scope and technical deliverables** · Implement cancellation, partial delivery, durable outgoing and receiver receipts and review drawer.
- **Exclusions** · Guaranteed foreign-handler rollback.
- **Gameplay, art and UX** · Show remaining quantity, last safe owner and remedy.
- **Validation** · Crash between each handoff, duplicate acknowledgement and replace endpoint.
- **Acceptance** · One final receipt per lot or explicit frozen discrepancy, no silent replay.
- **Risk** · Save skew.
- **Subsequent work** · [III-B-MOVE-02](#iii-b-move-02)

### III-B5

**[Industrial Logistics](FACTORY.md#iii-b5--industrial-logistics)** · [Existing foundations and gaps](PROGRESSION.md#iii-b5--industrial-logistics)

#### III-B-MOVE-01

**Fit logistics faces** · III-B / III-B5 · Proposed extension

- **Purpose** · Supply and collect without a planner.
- **Prerequisites** · [III-B-STORE-01](#iii-b-store-01), [III-A-FLOW-01](#iii-a-flow-01)
- **Scope and technical deliverables** · Ship intake, outlet, tray, exact and tag filters and shared face budget.
- **Exclusions** · Production scheduling.
- **Gameplay, art and UX** · Teach by sample and show accepted direction and local floor.
- **Validation** · Reverse faces and share slots with hopper on partial acceptance.
- **Acceptance** · Accepted quantity alone moves and floors remain intact.
- **Risk** · Feedback loop.
- **Subsequent work** · [III-B-MOVE-02](#iii-b-move-02)

#### III-B-MOVE-02

**Maintain distributed stock** · III-B / III-B5 · Proposed extension

- **Purpose** · Limit overfill and background contention.
- **Prerequisites** · [III-B-MOVE-01](#iii-b-move-01), [III-B-CRAFT-05](#iii-b-craft-05)
- **Scope and technical deliverables** · Add low/high rules, inbound accounting, priorities, origin check and aging.
- **Exclusions** · Remote freight.
- **Gameplay, art and UX** · Trace rule condition and pause an oscillating pair.
- **Validation** · Exercise the five-plus-three example and sustain competing priorities.
- **Acceptance** · Only eight new units promised and low priority progresses.
- **Risk** · Starvation.
- **Subsequent work** · [III-B-MOVE-03](#iii-b-move-03), [III-B-OPS-02](#iii-b-ops-02)

#### III-B-MOVE-03

**Serve process and depot trays** · III-B / III-B5 · Proposed extension

- **Purpose** · Integrate paid outputs across phases.
- **Prerequisites** · [III-B-MOVE-02](#iii-b-move-02), [III-C-TOWER-02](#iii-c-tower-02)
- **Scope and technical deliverables** · Expose grade-aware readout, charcoal staging, supported lot receipts and delivery adapter.
- **Exclusions** · Virtual fluid or vehicle operation.
- **Gameplay, art and UX** · Show accepted kit, rejected grade and remaining co-product space.
- **Validation** · Fill D, split the site and collect a polymer pair manually.
- **Acceptance** · No false fluid movement or duplicate product credit.
- **Risk** · Conflating telemetry with stock.
- **Subsequent work** · [III-B-OPS-03](#iii-b-ops-03)

### III-B6

**[Industrial Computing & Management](FACTORY.md#iii-b6--industrial-computing--management)** · [Existing foundations and gaps](PROGRESSION.md#iii-b6--industrial-computing--management)

#### III-B-OPS-01

**Report operating history** · III-B / III-B6 · Proposed extension

- **Purpose** · Explain idle capacity.
- **Prerequisites** · [III-B-TERM-01](#iii-b-term-01)
- **Scope and technical deliverables** · Ship operations board, event recorder, filtered counters, FE graph and rolling depletion estimate.
- **Exclusions** · Automatic policy changes.
- **Gameplay, art and UX** · Link a stall to its face and show warming or stale history.
- **Validation** · Compare manual tally against two windows and a power cut.
- **Acceptance** · Totals reconcile and offline gaps are labeled.
- **Risk** · False forecast.
- **Subsequent work** · [III-B-OPS-02](#iii-b-ops-02)

#### III-B-OPS-02

**Coordinate profiles** · III-B / III-B6 · Proposed extension

- **Purpose** · Make shared operation auditable.
- **Prerequisites** · [III-B-OPS-01](#iii-b-ops-01), [III-B-MOVE-02](#iii-b-move-02)
- **Scope and technical deliverables** · Add versioned grants, safe preset import, dwell, queue weights and redacted audit.
- **Exclusions** · Defense privileges and scripts.
- **Gameplay, art and UX** · Preview changed roles and last policy result.
- **Validation** · Revoke operator during refill, import a foreign template and shed load.
- **Acceptance** · No inherited authority and no oscillating reserve.
- **Risk** · Privilege inheritance.
- **Subsequent work** · [III-B-OPS-03](#iii-b-ops-03)

#### III-B-OPS-03

**Certify the connected factory** · III-B / III-B6 · Proposed extension

- **Purpose** · Bound mixed workloads.
- **Prerequisites** · [III-B-OPS-02](#iii-b-ops-02), [III-B-MOVE-03](#iii-b-move-03), [III-B-TERM-03](#iii-b-term-03)
- **Scope and technical deliverables** · Deliver stress rig, quotas, subscription fallback and reconnect diagnostics.
- **Exclusions** · Raising caps without evidence.
- **Gameplay, art and UX** · Show queue age and interrupted rebuild state.
- **Validation** · Run the published factory population with deliberate splits. Reserve the combined vehicle, dock and defense run for III-E-BASE-03.
- **Acceptance** · Meet performance gates and identical opening-to-closing accounting.
- **Risk** · Backlog growth.
- **Subsequent work** · [III-E-BASE-03](#iii-e-base-03)

## Phase C

[Petroleum and Industrial Power](PETROLEUM.md#operating-the-integrated-refinery) · Preserve FieldUnit, FieldSave, FieldPlan and all six order families. Review grade and throughput before extending a route. Use the linked stage rigs and independent offline audits. Exit after a cold hand start, obstructed co-products, recovery and a separately metered district run with legible A/B/D outlets and E/F feeders.

### III-C1

**[First Oil](PETROLEUM.md#c1--first-oil)** · [Existing foundations and gaps](PROGRESSION.md#iii-c1--first-oil)

#### III-C-WELL-01

**Audit surveyed head grants** · III-C / III-C1 · Planned verification

- **Purpose** · Keep discovery fair.
- **Prerequisites** · [II-BRIDGE-GRID-01](#ii-bridge-grid-01), [III-A-JOB-01](#iii-a-job-01)
- **Scope and technical deliverables** · Add two-head contention rig and per-lot grant diagnostics around Reserves.
- **Exclusions** · New deposits or depletion.
- **Gameplay, art and UX** · Show pinned cell, grade, missing support and shared grant.
- **Validation** · Try boundary cells, unload one head and restart.
- **Acceptance** · Combined accepted strokes stay within the site allowance.
- **Risk** · Stale anchors.
- **Subsequent work** · [III-C-WELL-02](#iii-c-well-02), [III-ROB-TRIP-01](#iii-rob-trip-01)

#### III-C-WELL-02

**Rehearse the portable start** · III-C / III-C1 · Planned verification

- **Purpose** · Guarantee manual commissioning.
- **Prerequisites** · [III-C-WELL-01](#iii-c-well-01)
- **Scope and technical deliverables** · Pin Pumpjack and Field Still cold-start checkpoints with Service Can recovery.
- **Exclusions** · Header or network requirement.
- **Gameplay, art and UX** · Label paid heat, A and B trays and next can action.
- **Validation** · Use low grade and two full packs, interrupt after payment.
- **Acceptance** · 13,760 FE, 400 Field Oil and 600 Bottoms from one lot.
- **Risk** · Counting scanner or fabrication FE twice.
- **Subsequent work** · [III-C-LINE-01](#iii-c-line-01)

### III-C2

**[Gathering Lines](PETROLEUM.md#c2--gathering-lines)** · [Existing foundations and gaps](PROGRESSION.md#iii-c2--gathering-lines)

#### III-C-LINE-01

**Prove the first bearings** · III-C / III-C2 · Planned verification

- **Purpose** · Keep the mill independent of its own upgrades.
- **Prerequisites** · [III-C-WELL-02](#iii-c-well-02)
- **Scope and technical deliverables** · Trace Bottoms into grease, bearings, paving and reversible bales.
- **Exclusions** · Header capacity changes.
- **Gameplay, art and UX** · Show output fork and wrong-grade warning.
- **Validation** · Run three bearing batches and independently pack and unpack Bitumen.
- **Acceptance** · Six grease plus 300 Bitumen, no regenerative conversion.
- **Risk** · Consumption loop.
- **Subsequent work** · [III-A-TOOL-03](#iii-a-tool-03), [III-C-LINE-02](#iii-c-line-02), [III-C-GAS-01](#iii-c-gas-01)

#### III-C-LINE-02

**Isolate typed routes** · III-C / III-C2 · Planned verification

- **Purpose** · Avoid stranded inventory.
- **Prerequisites** · [III-C-LINE-01](#iii-c-line-01)
- **Scope and technical deliverables** · Add branch tests and diagnostics for crossings, meters, valves, tank and transfer lift.
- **Exclusions** · New fluid currency.
- **Gameplay, art and UX** · Expose trapped amount, last accepted flow and drain direction.
- **Validation** · Split and reload a saturated 128-node route and a longer attempt.
- **Acceptance** · No cross-grade flow, shared limits hold, lift charges once.
- **Risk** · Cached stale path.
- **Subsequent work** · [III-C-GAS-02](#iii-c-gas-02), [III-C-GRID-03](#iii-c-grid-03)

### III-C3

**[Gas House](PETROLEUM.md#c3--gas-house)** · [Existing foundations and gaps](PROGRESSION.md#iii-c3--gas-house)

#### III-C-GAS-01

**Protect heat priority** · III-C / III-C3 · Planned verification

- **Purpose** · Avoid generator starvation of the still.
- **Prerequisites** · [III-C-LINE-01](#iii-c-line-01)
- **Scope and technical deliverables** · Validate separator, dresser, settled feed and local source latch under competing draws.
- **Exclusions** · Tower operation.
- **Gameplay, art and UX** · Show gas held for heat and charcoal fallback.
- **Validation** · Supply 24 then 25 gas, interrupt the paid run.
- **Acceptance** · One heat source paid, 800 settled and 200 wet from separation.
- **Risk** · Double heat charge.
- **Subsequent work** · [III-C-GAS-02](#iii-c-gas-02)

#### III-C-GAS-02

**Prove the first seals** · III-C / III-C3 · Planned verification

- **Purpose** · Break the molded-stock cycle.
- **Prerequisites** · [III-C-GAS-01](#iii-c-gas-01), [III-C-LINE-02](#iii-c-line-02)
- **Scope and technical deliverables** · Deliver small-blend and mold verification plus header and silo limits.
- **Exclusions** · Liner shortcut.
- **Gameplay, art and UX** · Show rigid versus resilient icons, hold floor and paired recovery.
- **Validation** · Run three separated barrels by hand and block a return.
- **Acceptance** · Four Polymer and two Rubber precede tower use, returns stay isolated.
- **Risk** · Premature lined case dependency.
- **Subsequent work** · [III-C-TOWER-01](#iii-c-tower-01), [III-E-RANGE-01](#iii-e-range-01), [III-E-KIT-01](#iii-e-kit-01), [III-E-SITE-02](#iii-e-site-02)

### III-C4

**[Tower Yard](PETROLEUM.md#c4--tower-yard)** · [Existing foundations and gaps](PROGRESSION.md#iii-c4--tower-yard)

#### III-C-TOWER-01

**Certify the column** · III-C / III-C4 · Planned verification

- **Purpose** · Make every fitting and cut legible.
- **Prerequisites** · [III-C-GAS-02](#iii-c-gas-02)
- **Scope and technical deliverables** · Reconcile FieldPlan, renderer, screen, optional recipe view and guide with rotated D.
- **Exclusions** · New fractions.
- **Gameplay, art and UX** · Show exact missing volume and blocked fitting in each view.
- **Validation** · Rotate, interrupt, test B at 3,850 and restore upper fitting.
- **Acceptance** · One 800 lot settles 250/350/200, hold clears only with room.
- **Risk** · Port orientation drift.
- **Subsequent work** · [III-C-TOWER-02](#iii-c-tower-02), [III-C-TOWER-03](#iii-c-tower-03), [III-C-CONV-01](#iii-c-conv-01)

#### III-C-TOWER-02

**Validate depot and feeder** · III-C / III-C4 · Planned verification

- **Purpose** · Support both road drives.
- **Prerequisites** · [III-C-TOWER-01](#iii-c-tower-01)
- **Scope and technical deliverables** · Exercise FuelService, Motor Generator, Level II packs, industrial meter and breaker sharing.
- **Exclusions** · Direct hull transfer.
- **Gameplay, art and UX** · Show accepted fill and limiting segment independently.
- **Validation** · Race a can against generator demand and charge on reduced rate.
- **Acceptance** · No grade substitution, no shared budget overrun, full pack holds 64,000 FE.
- **Risk** · Service bypass.
- **Subsequent work** · [III-B-MOVE-03](#iii-b-move-03), [III-C-CONV-02](#iii-c-conv-02), [III-D-BUILD-01](#iii-d-build-01)

#### III-C-TOWER-03

**Protect flight supply** · III-C / III-C4 · Planned verification

- **Purpose** · Keep the next age peaceful.
- **Prerequisites** · [III-C-TOWER-01](#iii-c-tower-01)
- **Scope and technical deliverables** · Add manual manifest regression with explicit forbidden dependency set and surplus balance.
- **Exclusions** · Flight gameplay.
- **Gameplay, art and UX** · Present an itemized handoff and separate furnace cost.
- **Validation** · Run the two-lot case without B, D, E, robots or C5/C6.
- **Acceptance** · Exact six-product manifest and leftovers match 39,760 FE trial.
- **Risk** · Hidden optional dependency.
- **Subsequent work** · [III-E-BASE-03](#iii-e-base-03)

### III-C5

**[Conversion Works](PETROLEUM.md#c5--conversion-works)** · [Existing foundations and gaps](PROGRESSION.md#iii-c5--conversion-works)

#### III-C-CONV-01

**Reconcile conversion forks** · III-C / III-C5 · Planned follow-up

- **Purpose** · Make the residue decision reversible before payment.
- **Prerequisites** · [III-C-TOWER-01](#iii-c-tower-01)
- **Scope and technical deliverables** · Check liner, converter, compression and bulk fit orders with frozen terms.
- **Exclusions** · Turbine or new fuels.
- **Gameplay, art and UX** · Show selected destination and both return paths.
- **Validation** · Switch pending and paid orders, fill insert output then cancel.
- **Acceptance** · Only unpaid terms change and each input has one owner.
- **Risk** · Lost co-product.
- **Subsequent work** · [III-C-CONV-02](#iii-c-conv-02), [III-C-CONV-03](#iii-c-conv-03)

#### III-C-CONV-02

**Balance paired dispatch** · III-C / III-C5 · Planned follow-up

- **Purpose** · Cope with variable demand.
- **Prerequisites** · [III-C-CONV-01](#iii-c-conv-01), [III-C-TOWER-02](#iii-c-tower-02)
- **Scope and technical deliverables** · Validate Governor, Diesel, Gas Engine and manual override using metered ratios.
- **Exclusions** · Global grid rewrite.
- **Gameplay, art and UX** · Show commanded ratio and measured divergence.
- **Validation** · Dry one side and restore both through relay boundaries.
- **Acceptance** · No phantom credit and 25:24 pair resumes under adequate supply.
- **Risk** · Governor chatter.
- **Subsequent work** · [III-C-GRID-01](#iii-c-grid-01)

#### III-C-CONV-03

**Make service consumables** · III-C / III-C5 · Proposed extension

- **Purpose** · Use surplus without closing the fuel loop.
- **Prerequisites** · [III-C-CONV-01](#iii-c-conv-01)
- **Scope and technical deliverables** · Add lubricant kit, carbon brush and marked paving orders with return case rules.
- **Exclusions** · Mandatory oil maintenance for dry tooling.
- **Gameplay, art and UX** · Identify applicable faults and distinguish marked lanes.
- **Validation** · Check used kit, full case slot and recipe graph.
- **Acceptance** · Case returned exactly once and no path back to fuel.
- **Risk** · Circular salvage.
- **Subsequent work** · [III-ROB-TASK-03](#iii-rob-task-03), [III-D-BAY-03](#iii-d-bay-03)

### III-C6

**[Power District](PETROLEUM.md#c6--power-district)** · [Existing foundations and gaps](PROGRESSION.md#iii-c6--power-district)

#### III-C-GRID-01

**Isolate hall feeders** · III-C / III-C6 · Planned follow-up

- **Purpose** · Keep utilities alive under one fault.
- **Prerequisites** · [III-C-CONV-02](#iii-c-conv-02)
- **Scope and technical deliverables** · Check rotor bill, turbine structure and physically labeled substation with independent breakers.
- **Exclusions** · Extra conductor throughput.
- **Gameplay, art and UX** · Show E and F needles, governor input and isolated flag.
- **Validation** · Run both terminals, disconnect E, then reconnect through governor.
- **Acceptance** · F maintains its allowed draw, no nameplate credit on E.
- **Risk** · Accidental bridge.
- **Subsequent work** · [III-C-GRID-02](#iii-c-grid-02)

#### III-C-GRID-02

**Restart a district** · III-C / III-C6 · Planned follow-up

- **Purpose** · Recover without external automation.
- **Prerequisites** · [III-C-GRID-01](#iii-c-grid-01)
- **Scope and technical deliverables** · Deliver standby outage rig with saved relay latch, failed co-product and reserve accounting.
- **Exclusions** · Atomic generation.
- **Gameplay, art and UX** · Guide starter, primer, shedding and reconnect order.
- **Validation** · Test both exact thresholds then one FE either side and a restart.
- **Acceptance** · Relay retains boundary decision and manual black start works without B.
- **Risk** · Starter shares failed spur.
- **Subsequent work** · [III-C-GRID-03](#iii-c-grid-03)

#### III-C-GRID-03

**Read a live shift** · III-C / III-C6 · Proposed extension

- **Purpose** · Locate plant bottlenecks at scale.
- **Prerequisites** · [III-C-GRID-02](#iii-c-grid-02), [III-C-LINE-02](#iii-c-line-02)
- **Scope and technical deliverables** · Build Shift Board subscriptions, bounded instrument history and hall profile rig.
- **Exclusions** · Remote tank writes.
- **Gameplay, art and UX** · Show sample age, next-lot deficit and aisle location.
- **Validation** · Invalidate a meter and compare loaded samples over a duty run.
- **Acceptance** · Stale row in two misses, no hidden grade changes, meets tick target.
- **Risk** · Polling overhead.
- **Subsequent work** · [III-E-BASE-03](#iii-e-base-03)

## Shared robotics

[Mobile tasks](ROBOTICS.md) · This cross-cutting service has no phase letter. Reuse loaded access, Level I charging, plan permission and Worlds grants. The chassis, fitting, dock and return cursor must be legible from the aisle. Prove a pre-oil courier and exactly one return before any specialized role. Use #37 Scout as a recall case only.

#### III-ROB-DOCK-01

**Bind one civilian dock** · Shared Robotics · Proposed extension

- **Purpose** · Prevent duplicate chassis.
- **Prerequisites** · [III-A-JOB-01](#iii-a-job-01)
- **Scope and technical deliverables** · Deliver ground body, pack, registered task module and recovery identity.
- **Exclusions** · Remote combat and flight.
- **Gameplay, art and UX** · Show home, tool, charge floor and one-trip preview.
- **Validation** · Remove dock during return and rebind after restart.
- **Acceptance** · One usable chassis and one charge record.
- **Risk** · Entity copy.
- **Subsequent work** · [III-ROB-PATH-01](#iii-rob-path-01), [III-ROB-TRIP-01](#iii-rob-trip-01)

#### III-ROB-PATH-01

**Move a kit** · Shared Robotics · Proposed extension

- **Purpose** · Prove a useful pre-oil route.
- **Prerequisites** · [III-ROB-DOCK-01](#iii-rob-dock-01)
- **Scope and technical deliverables** · Implement bounded loaded search, stops, courier receipt and recall.
- **Exclusions** · Off-screen simulation.
- **Gameplay, art and UX** · Mark obstruction, detour reserve and last safe position.
- **Validation** · Run the 12-block example, block return and reload.
- **Acceptance** · 88 FE nominal, 110 dispatch threshold and exact cargo.
- **Risk** · Runaway search.
- **Subsequent work** · [III-ROB-TASK-01](#iii-rob-task-01), [III-ROB-TASK-02](#iii-rob-task-02), [III-ROB-TASK-03](#iii-rob-task-03), [III-E-BOT-01](#iii-e-bot-01)

#### III-ROB-TASK-01

**Work an authorized plot** · Shared Robotics · Proposed extension

- **Purpose** · Supply farms and inspect the yard.
- **Prerequisites** · [III-ROB-PATH-01](#iii-rob-path-01)
- **Scope and technical deliverables** · Deliver crop checks, seed reservation and meter-reading module.
- **Exclusions** · Mining or placement.
- **Gameplay, art and UX** · Preview reachable cells and skipped work.
- **Validation** · Race two tools on a crop and revoke a meter face.
- **Acceptance** · One harvest at most and no unauthorized reading.
- **Risk** · Replant denial.
- **Subsequent work** · [Stage review](#release-gates)

#### III-ROB-TRIP-01

**Dispatch a paid expedition** · Shared Robotics · Proposed extension

- **Purpose** · Offer bounded common supplies.
- **Prerequisites** · [III-ROB-DOCK-01](#iii-rob-dock-01), [III-C-WELL-01](#iii-c-well-01)
- **Scope and technical deliverables** · Freeze profile result, berth, due tick and regional receipt using Worlds.
- **Exclusions** · Rare resources or oil creation.
- **Gameplay, art and UX** · Show paid departure and blocked return.
- **Validation** · Duplicate departure, unload and change world time.
- **Acceptance** · No time-of-day gain or reward reroll.
- **Risk** · Offline duplication.
- **Subsequent work** · [Stage review](#release-gates)

#### III-ROB-TASK-02

**Fit the builder** · Shared Robotics · Proposed extension

- **Purpose** · Reuse ordinary placement.
- **Prerequisites** · [III-ROB-PATH-01](#iii-rob-path-01)
- **Scope and technical deliverables** · After II-F4 setter support, bind pinned plan layers to ordinary paid placement and return excess.
- **Exclusions** · Demolition and arbitrary copying.
- **Gameplay, art and UX** · Mark disputed cells and remaining bill.
- **Validation** · Insert a conflicting block midway and recall.
- **Acceptance** · Valid placements cost once, conflict untouched.
- **Risk** · Bypassed placement events.
- **Subsequent work** · [Stage review](#release-gates)

#### III-ROB-TASK-03

**Service remote equipment** · Shared Robotics · Proposed extension

- **Purpose** · Bring spares without delegating control.
- **Prerequisites** · [III-ROB-PATH-01](#iii-rob-path-01), [III-D-BAY-02](#iii-d-bay-02), [III-C-CONV-03](#iii-c-conv-03)
- **Scope and technical deliverables** · Implement petroleum inspection and stopped-bay pack exchange with receipts.
- **Exclusions** · Operating valves or driving.
- **Gameplay, art and UX** · Display requested part and old pack charge.
- **Validation** · Deny bay access midway then unload dock.
- **Acceptance** · No remote restart and one exchanged or returned part.
- **Risk** · Service authority bleed.
- **Subsequent work** · [III-E-BASE-03](#iii-e-base-03)

## Phase D

[Road Mobility](VEHICLES.md#road-engineering) · Start a shared serial and seat record, integrate Works with existing FuelService and pack handling, then verify camera, rig and access on one Juniper. Benchmark class movement on the same test road. Exit launch only with four recoverable fleet profiles. Treat D1 expansion packages after FLEET-02 as separate collection reviews, each with the same service and visual gates.

### III-D1

**[Vehicle Catalog & Identity](VEHICLES.md#iii-d1--vehicle-catalog--identity)** · [Existing foundations and gaps](PROGRESSION.md#iii-d1--vehicle-catalog--identity)

#### III-D-FLEET-01

**Define one hull family** · III-D / III-D1 · Proposed extension

- **Purpose** · Keep variants data driven.
- **Prerequisites** · [III-A-MAT-01](#iii-a-mat-01)
- **Scope and technical deliverables** · Deliver bounded profile codec, anchor validator, Juniper base and manufacturer palette.
- **Exclusions** · Movement and catalog expansion.
- **Gameplay, art and UX** · Preview class, seat, service and clearance.
- **Validation** · Reload with bad seat and missing module.
- **Acceptance** · Invalid definitions cannot spawn or destroy an existing hull.
- **Risk** · Pack drift.
- **Subsequent work** · [III-D-BUILD-01](#iii-d-build-01), [III-D-SIM-01](#iii-d-sim-01), [III-D-ART-01](#iii-d-art-01)

#### III-D-FLEET-02

**Complete the launch quartet** · III-D / III-D1 · Proposed extension

- **Purpose** · Compare passenger, sport, electric and freight use.
- **Prerequisites** · [III-D-PLAY-01](#iii-d-play-01), [III-D-BAY-02](#iii-d-bay-02)
- **Scope and technical deliverables** · Author Facet, Relay and Kestrel profiles, distinct shells and handling fixtures.
- **Exclusions** · Collector or military content.
- **Gameplay, art and UX** · Show option tradeoffs beside Juniper in Works.
- **Validation** · Run town, hill and freight routes with equal load.
- **Acceptance** · Four distinct serviceable models and measured handling order.
- **Risk** · Cosmetic-only variance.
- **Subsequent work** · [III-D-FLEET-03](#iii-d-fleet-03), [III-D-FLEET-04](#iii-d-fleet-04), [III-D-FLEET-05](#iii-d-fleet-05), [III-D-PLAY-02](#iii-d-play-02)

#### III-D-FLEET-03

**Extend passenger bodies** · III-D / III-D1 · Proposed extension

- **Purpose** · Fill gaps in seat and cargo choices.
- **Prerequisites** · [III-D-FLEET-02](#iii-d-fleet-02), [III-D-FLEET-04](#iii-d-fleet-04)
- **Scope and technical deliverables** · Ship Belden, Reed, Thicket, Sedge, Flint Trek and Aster Court with reusable trim sets.
- **Exclusions** · Track and construction tooling.
- **Gameplay, art and UX** · Display cabin count, tire fit and ride class.
- **Validation** · Compare four-seat egress and equivalent routes on gravel.
- **Acceptance** · Each row meets advertised seat, cargo and terrain role.
- **Risk** · Clipped riders.
- **Subsequent work** · [Stage review](#release-gates)

#### III-D-FLEET-04

**Tune prestige drives** · III-D / III-D1 · Proposed extension

- **Purpose** · Earn premium bodies through driving differences.
- **Prerequisites** · [III-D-FLEET-02](#iii-d-fleet-02)
- **Scope and technical deliverables** · Deliver Halcyon, Aureline and Vanta with hybrid fallback and matched service.
- **Exclusions** · New energy tiers.
- **Gameplay, art and UX** · Show boost cost and low-clearance warning.
- **Validation** · Repeat circuit with empty pack and changed paint.
- **Acceptance** · Hybrid falls back, trim never changes performance.
- **Risk** · Unpaid boost.
- **Subsequent work** · [III-D-FLEET-03](#iii-d-fleet-03)

#### III-D-FLEET-05

**Expand commercial work** · III-D / III-D1 · Proposed extension

- **Purpose** · Justify multiple cargo bodies.
- **Prerequisites** · [III-D-FLEET-02](#iii-d-fleet-02), [III-D-BAY-03](#iii-d-bay-03)
- **Scope and technical deliverables** · Fit Bracken, Parcel, Causeway and Breakwater with rated service sockets.
- **Exclusions** · World editing.
- **Gameplay, art and UX** · Preview usable deck, winch and separate tank fill.
- **Validation** · Compare two van trips with one hauler and tow with a full tank.
- **Acceptance** · No shared fuel and cargo storage, each fit consumes deck.
- **Risk** · Tank alias.
- **Subsequent work** · [III-D-FLEET-06](#iii-d-fleet-06)

#### III-D-FLEET-06

**Operate construction equipment** · III-D / III-D1 · Proposed extension

- **Purpose** · Move stock and approved terrain.
- **Prerequisites** · [III-D-FLEET-05](#iii-d-fleet-05), [III-D-SIM-03](#iii-d-sim-03)
- **Scope and technical deliverables** · Deliver Pioneer and Terrace couplers, cell validation, parked tool action and load receipts.
- **Exclusions** · Ore extraction.
- **Gameplay, art and UX** · Preview selected cell, tool sweep and destination.
- **Validation** · Test occupied sweep, denied cell, full bucket and abort.
- **Acceptance** · Only one permitted paid action changes a cell or pallet.
- **Risk** · World rollback.
- **Subsequent work** · [Stage review](#release-gates)

### III-D2

**[Vehicle Manufacturing](VEHICLES.md#iii-d2--vehicle-manufacturing)** · [Existing foundations and gaps](PROGRESSION.md#iii-d2--vehicle-manufacturing)

#### III-D-BUILD-01

**Produce replaceable modules** · III-D / III-D2 · Proposed extension

- **Purpose** · Avoid bespoke parts per vehicle.
- **Prerequisites** · [III-D-FLEET-01](#iii-d-fleet-01), [III-A-JOB-03](#iii-a-job-03), [III-C-TOWER-02](#iii-c-tower-02)
- **Scope and technical deliverables** · Implement chassis, drive, steering, rolling groups, tank, tray and cabin bills with compatibility table.
- **Exclusions** · Deployment.
- **Gameplay, art and UX** · Show socket ghosts, components and actual charge.
- **Validation** · Try every class bill, charged ingredients and a mismatched tray.
- **Acceptance** · All launch bills reachable manually and wrong fits consume nothing.
- **Risk** · Circular tooling.
- **Subsequent work** · [III-D-BUILD-02](#iii-d-build-02)

#### III-D-BUILD-02

**Bind a Works serial** · III-D / III-D2 · Proposed extension

- **Purpose** · Turn real parts into one hull.
- **Prerequisites** · [III-D-BUILD-01](#iii-d-build-01), [III-D-SIM-01](#iii-d-sim-01)
- **Scope and technical deliverables** · Deliver pad, gantry, escrow, staged fitting, inspection and deploy handshake.
- **Exclusions** · Fleet dispatch.
- **Gameplay, art and UX** · Outline blocked cells and ready-to-place state.
- **Validation** · Fill pad at last FE, reload and click twice.
- **Acceptance** · One serial deployed or waiting, no double kit.
- **Risk** · World and bay skew.
- **Subsequent work** · [III-D-BAY-01](#iii-d-bay-01)

### III-D3

**[Shared Vehicle Architecture](VEHICLES.md#iii-d3--shared-vehicle-architecture)** · [Existing foundations and gaps](PROGRESSION.md#iii-d3--shared-vehicle-architecture)

#### III-D-SIM-01

**Establish hull custody** · III-D / III-D3 · Proposed extension

- **Purpose** · Protect state before motion.
- **Prerequisites** · [III-D-FLEET-01](#iii-d-fleet-01)
- **Scope and technical deliverables** · Deliver parked record, representation lease, component snapshot and seat arbitration.
- **Exclusions** · Movement or remote summoning.
- **Gameplay, art and UX** · Show occupied and recoverable state on plate.
- **Validation** · Race two driver claims then unload and rebind.
- **Acceptance** · Single driver and one persistent inventory.
- **Risk** · Stale seat.
- **Subsequent work** · [III-D-BUILD-02](#iii-d-build-02), [III-D-SIM-02](#iii-d-sim-02)

#### III-D-SIM-02

**Drive and brake** · III-D / III-D3 · Proposed extension

- **Purpose** · Make a loaded road trip credible.
- **Prerequisites** · [III-D-SIM-01](#iii-d-sim-01)
- **Scope and technical deliverables** · Implement server throttle, steering, suspension, traction, fuel residual, sweep and contact resolution.
- **Exclusions** · Tracked steering.
- **Gameplay, art and UX** · Expose loss of grip and brake feedback.
- **Validation** · Test bridge edge, slab, downhill unload, lag and empty tank.
- **Acceptance** · No tunneling or unpaid acceleration, safe coast on reserve loss.
- **Risk** · High speed geometry.
- **Subsequent work** · [III-D-SIM-03](#iii-d-sim-03), [III-D-SIM-04](#iii-d-sim-04), [III-D-BAY-01](#iii-d-bay-01), [III-D-ART-01](#iii-d-art-01)

#### III-D-SIM-03

**Add tracked propulsion** · III-D / III-D3 · Proposed extension

- **Purpose** · Support heavy and industrial frames.
- **Prerequisites** · [III-D-SIM-02](#iii-d-sim-02)
- **Scope and technical deliverables** · Deliver track controller, pivot sweep, differentiated wear and hill limits.
- **Exclusions** · Mounted effects.
- **Gameplay, art and UX** · Animate left and right tread separately.
- **Validation** · Reverse near a wall, climb and turn into a solid corner.
- **Acceptance** · No hull clipping and each track obeys traction cap.
- **Risk** · Pivot tunneling.
- **Subsequent work** · [III-D-FLEET-06](#iii-d-fleet-06), [III-E-HULL-02](#iii-e-hull-02)

#### III-D-SIM-04

**Synchronize occupancy** · III-D / III-D3 · Proposed extension

- **Purpose** · Maintain stable multiplayer motion.
- **Prerequisites** · [III-D-SIM-02](#iii-d-sim-02)
- **Scope and technical deliverables** · Implement input sequences, observer interpolation, safe egress and disconnect braking.
- **Exclusions** · Autopilot.
- **Gameplay, art and UX** · Show seat handoff and reconciled speed without camera jump.
- **Validation** · Replay old input after transfer and lose ten ticks of commands.
- **Acceptance** · Prior driver has no control and hull brakes by timeout.
- **Risk** · Prediction drift.
- **Subsequent work** · [III-D-ART-02](#iii-d-art-02)

### III-D4

**[Service Infrastructure](VEHICLES.md#iii-d4--service-infrastructure)** · [Existing foundations and gaps](PROGRESSION.md#iii-d4--service-infrastructure)

#### III-D-BAY-01

**Enable portable service** · III-D / III-D4 · Proposed extension

- **Purpose** · Finish a stranded trip.
- **Prerequisites** · [III-D-BUILD-02](#iii-d-build-02), [III-D-SIM-02](#iii-d-sim-02)
- **Scope and technical deliverables** · Bridge FuelService cans and Level II packs to stopped hulls with charge-preserving exchange.
- **Exclusions** · Fixed bays.
- **Gameplay, art and UX** · Show wrong grade and manual kit recovery.
- **Validation** · Swap with full return inventory and attempt fill in motion.
- **Acceptance** · No spill, no free charge and parked hull can resume.
- **Risk** · Residual rounding.
- **Subsequent work** · [III-D-BAY-02](#iii-d-bay-02), [III-D-PLAY-01](#iii-d-play-01)

#### III-D-BAY-02

**Commission a garage** · III-D / III-D4 · Proposed extension

- **Purpose** · Service damage and paint.
- **Prerequisites** · [III-D-BAY-01](#iii-d-bay-01)
- **Scope and technical deliverables** · Ship posts, island, charger, trim, repair exchange and stopped vehicle locks.
- **Exclusions** · Dispatch routes.
- **Gameplay, art and UX** · Show actual connector rate, removed part and paint preview.
- **Validation** · Disconnect hose, occupy two bays and block return.
- **Acceptance** · One bay owns lock, every removed module keeps its condition.
- **Risk** · Concurrent docking.
- **Subsequent work** · [III-ROB-TASK-03](#iii-rob-task-03), [III-D-FLEET-02](#iii-d-fleet-02), [III-D-BAY-03](#iii-d-bay-03), [III-E-HULL-01](#iii-e-hull-01)

#### III-D-BAY-03

**Handle heavy recovery** · III-D / III-D4 · Proposed extension

- **Purpose** · Recover trucks and load goods.
- **Prerequisites** · [III-D-BAY-02](#iii-d-bay-02), [III-C-CONV-03](#iii-c-conv-03)
- **Scope and technical deliverables** · Implement skid, depot docking, berth manifests and rated cargo operations.
- **Exclusions** · Remote teleport.
- **Gameplay, art and UX** · Indicate tow path, brakes and last confirmed quantity.
- **Validation** · Block tow, revoke load rights and retry partial shipment.
- **Acceptance** · Both hulls park safely and only remaining stock transfers.
- **Risk** · Towed chain duplication.
- **Subsequent work** · [III-D-FLEET-05](#iii-d-fleet-05), [III-D-PLAY-02](#iii-d-play-02), [III-E-HULL-01](#iii-e-hull-01)

### III-D5

**[Graphical & Audio Standards](VEHICLES.md#iii-d5--graphical--audio-standards)** · [Existing foundations and gaps](PROGRESSION.md#iii-d5--graphical--audio-standards)

#### III-D-ART-01

**Finish Juniper geometry** · III-D / III-D5 · Proposed extension

- **Purpose** · Set a reusable fleet standard.
- **Prerequisites** · [III-D-FLEET-01](#iii-d-fleet-01), [III-D-SIM-02](#iii-d-sim-02)
- **Scope and technical deliverables** · Deliver original shell, cabin rig, paint masks, wheel pivots and culling report.
- **Exclusions** · Extra vehicle definitions.
- **Gameplay, art and UX** · Readable lamps, instruments and actual spring travel.
- **Validation** · Inspect seats, reflective surfaces and wheel placement at three distances.
- **Acceptance** · No clipping or z-fighting, frame gate met.
- **Risk** · Overdraw.
- **Subsequent work** · [III-D-ART-02](#iii-d-art-02)

#### III-D-ART-02

**Tune driver feedback** · III-D / III-D5 · Proposed extension

- **Purpose** · Make service and wear readable while moving.
- **Prerequisites** · [III-D-ART-01](#iii-d-art-01), [III-D-SIM-04](#iii-d-sim-04)
- **Scope and technical deliverables** · Deliver chase and cabin cameras, dashboard, surface mix, captions and accessibility options.
- **Exclusions** · Stat upgrades.
- **Gameplay, art and UX** · Low-reserve warning and reduced motion survive GUI changes.
- **Validation** · Enter tunnel, reverse, mute and reconnect as passenger.
- **Acceptance** · No wall camera or repeated start cue, all warnings readable muted.
- **Risk** · Camera sickness.
- **Subsequent work** · [III-D-PLAY-01](#iii-d-play-01)

### III-D6

**[Driving, Ownership & Fleet Gameplay](VEHICLES.md#iii-d6--driving-ownership--fleet-gameplay)** · [Existing foundations and gaps](PROGRESSION.md#iii-d6--driving-ownership--fleet-gameplay)

#### III-D-PLAY-01

**Deliver a complete Juniper trip** · III-D / III-D6 · Proposed extension

- **Purpose** · Prove the smallest useful drive.
- **Prerequisites** · [III-D-BAY-01](#iii-d-bay-01), [III-D-ART-02](#iii-d-art-02)
- **Scope and technical deliverables** · Implement title, keys, revocation, parking, safe exit and empty-hull Hammer recovery.
- **Exclusions** · Other models.
- **Gameplay, art and UX** · Guide first fill through park, share and recovery.
- **Validation** · Two players exchange keys, disconnect and restart with cargo.
- **Acceptance** · One accessible vehicle retains load and denies revoked driver.
- **Risk** · Key cloning.
- **Subsequent work** · [III-D-FLEET-02](#iii-d-fleet-02), [III-D-PLAY-02](#iii-d-play-02), [III-E-HULL-01](#iii-e-hull-01)

#### III-D-PLAY-02

**Run a shared fleet** · III-D / III-D6 · Proposed extension

- **Purpose** · Make repeat deliveries manageable.
- **Prerequisites** · [III-D-PLAY-01](#iii-d-play-01), [III-D-BAY-03](#iii-d-bay-03), [III-D-FLEET-02](#iii-d-fleet-02)
- **Scope and technical deliverables** · Deliver temporary grants, dispatch list, sale handshake and actual arrival receipts.
- **Exclusions** · Unattended driving.
- **Gameplay, art and UX** · Show last update, maintenance and undelivered remainder.
- **Validation** · Simulate absent driver, title transfer and full receiving bay.
- **Acceptance** · Old credentials fail and no remote inventory appears.
- **Risk** · Stale dispatch.
- **Subsequent work** · [III-E-BASE-03](#iii-e-base-03)

## Phase E

[Field Systems](FIELD_SYSTEMS.md) · Use server policy, local holds and separate actor leases everywhere. Review #37’s restricted eligibility before extending an effect. Pair each working fixture with its inert silhouette and shutdown indication. Run authority tests in practice and on a supervised disposable server. Exit with the Night Shift and a peaceful rerun. The optional integration stress test must never enter a progression check.

### III-E1

**[Fortification & Access Security](FIELD_SYSTEMS.md#iii-e1--fortification--access-security)** · [Existing foundations and gaps](PROGRESSION.md#iii-e1--fortification--access-security)

#### III-E-SITE-01

**Issue site credentials** · III-E / III-E1 · Proposed extension

- **Purpose** · Define explicit security authority.
- **Prerequisites** · [III-A-JOB-01](#iii-a-job-01)
- **Scope and technical deliverables** · Implement owner, zone, holder and expiry records plus live protection checks and revocation.
- **Exclusions** · Military effects or industrial delegation.
- **Gameplay, art and UX** · Show badge scope and denied reason without private data.
- **Validation** · Copy a badge, remove a team member and replace a post.
- **Acceptance** · Invalid grants fail locally and remotely after reload.
- **Risk** · Cached authorization.
- **Subsequent work** · [III-E-SITE-02](#iii-e-site-02), [III-E-WATCH-01](#iii-e-watch-01), [III-E-RANGE-01](#iii-e-range-01), [III-E-CMD-01](#iii-e-cmd-01)

#### III-E-SITE-02

**Build a safe checkpoint** · III-E / III-E1 · Proposed extension

- **Purpose** · Secure public delivery access.
- **Prerequisites** · [III-E-SITE-01](#iii-e-site-01), [III-A-TOOL-03](#iii-a-tool-03), [III-C-GAS-02](#iii-c-gas-02)
- **Scope and technical deliverables** · Ship walls, shutters, gates, warning mesh, pass reader and protected storage faces.
- **Exclusions** · Area-wide claim replacement.
- **Gameplay, art and UX** · Animate occupancy reversal, inside release and locked drawer.
- **Validation** · Cut power on a vehicle, revoke a visitor and probe hopper sides.
- **Acceptance** · Egress works and unauthorized extraction remains zero.
- **Risk** · Trapping players.
- **Subsequent work** · [III-E-WATCH-02](#iii-e-watch-02), [III-E-KIT-01](#iii-e-kit-01), [III-E-BASE-01](#iii-e-base-01)

### III-E2

**[Surveillance, Detection & Early Warning](FIELD_SYSTEMS.md#iii-e2--surveillance-detection--early-warning)** · [Existing foundations and gaps](PROGRESSION.md#iii-e2--surveillance-detection--early-warning)

#### III-E-WATCH-01

**Report a crossing** · III-E / III-E2 · Proposed extension

- **Purpose** · Make early warning independently useful.
- **Prerequisites** · [III-E-SITE-01](#iii-e-site-01)
- **Scope and technical deliverables** · Deliver Watch Post, strips, pucks, perimeter pair and contact classifier with shared scan budget.
- **Exclusions** · Weapon activation.
- **Gameplay, art and UX** · Use distinct observed, confirmed and stale signs with one bell edge.
- **Validation** · Present a named mob, occlusion, lost power and repeated alarm.
- **Acceptance** · No forbidden classification and stale data clears on schedule.
- **Risk** · Privacy exposure.
- **Subsequent work** · [III-E-WATCH-02](#iii-e-watch-02), [III-E-MOUNT-01](#iii-e-mount-01), [III-E-BOT-01](#iii-e-bot-01), [III-E-CMD-01](#iii-e-cmd-01), [III-E-KIT-03](#iii-e-kit-03)

#### III-E-WATCH-02

**Review camera and radar reports** · III-E / III-E2 · Proposed extension

- **Purpose** · Cover a larger facility.
- **Prerequisites** · [III-E-WATCH-01](#iii-e-watch-01), [III-E-SITE-02](#iii-e-site-02)
- **Scope and technical deliverables** · Deliver masked sector camera, monitoring terminal, sweep, alarm latches and bounded history.
- **Exclusions** · Live remote chunk rendering.
- **Gameplay, art and UX** · Show four bookmarks, observed age and saturation glyph.
- **Validation** · Deny a sector, revoke mid-view and overload the scan list.
- **Acceptance** · No concealed data transmitted or forced load, feed ages visibly.
- **Risk** · Unbounded scanning.
- **Subsequent work** · [III-E-MOUNT-03](#iii-e-mount-03), [III-E-BOT-02](#iii-e-bot-02)

### III-E3

**[Automated Defensive Platforms](FIELD_SYSTEMS.md#iii-e3--automated-defensive-platforms)** · [Existing foundations and gaps](PROGRESSION.md#iii-e3--automated-defensive-platforms)

#### III-E-MOUNT-01

**Prove the Pulse Sentry** · III-E / III-E3 · Proposed extension

- **Purpose** · Establish a narrow safe platform.
- **Prerequisites** · [III-E-WATCH-01](#iii-e-watch-01), [III-E-RANGE-01](#iii-e-range-01)
- **Scope and technical deliverables** · Implement local supervision, candidate recheck, redstone veto, hit receipt and cooling.
- **Exclusions** · Additional hostile types.
- **Gameplay, art and UX** · Show raised safety, current magazine and inhibited state.
- **Validation** · Toggle rule or Peaceful between samples and replay a successful pulse.
- **Acceptance** · Disabled means zero cost, one valid hit costs one tile and 120 FE.
- **Risk** · Late denial.
- **Subsequent work** · [III-E-MOUNT-02](#iii-e-mount-02), [III-E-MOUNT-03](#iii-e-mount-03), [III-E-CMD-02](#iii-e-cmd-02)

#### III-E-MOUNT-02

**Fit role-specific cradles** · III-E / III-E3 · Proposed extension

- **Purpose** · Trade cadence against maintenance.
- **Prerequisites** · [III-E-MOUNT-01](#iii-e-mount-01), [III-A-TOOL-03](#iii-a-tool-03)
- **Scope and technical deliverables** · Deliver Turnwheel, Anvil, Lantern, wear and safe module exchange.
- **Exclusions** · Interception.
- **Gameplay, art and UX** · Show distinct charge, vent and service indicators.
- **Validation** · Revoke after first beat and remove a warm module.
- **Acceptance** · No extra discharge and old module survives with wear.
- **Risk** · Burst replay.
- **Subsequent work** · [III-E-HULL-02](#iii-e-hull-02)

#### III-E-MOUNT-03

**Intercept eligible tokens** · III-E / III-E3 · Proposed extension

- **Purpose** · Provide visible counterplay.
- **Prerequisites** · [III-E-MOUNT-01](#iii-e-mount-01), [III-E-RANGE-02](#iii-e-range-02), [III-E-WATCH-02](#iii-e-watch-02)
- **Scope and technical deliverables** · Deliver Catchlight and atomic token resolution across competing defenders.
- **Exclusions** · Ordinary projectile interception.
- **Gameplay, art and UX** · Show paid cancel ring and denied target class.
- **Validation** · Run two interceptors against one token on its arrival tick.
- **Acceptance** · One terminal result and at most one interceptor debit.
- **Risk** · Ordering conflict.
- **Subsequent work** · [III-E-HULL-03](#iii-e-hull-03)

### III-E4

**[Conventional Ordnance & Missile Systems](FIELD_SYSTEMS.md#iii-e4--conventional-ordnance--missile-systems)** · [Existing foundations and gaps](PROGRESSION.md#iii-e4--conventional-ordnance--missile-systems)

#### III-E-RANGE-01

**Define the range ledger** · III-E / III-E4 · Proposed extension

- **Purpose** · Separate harmless practice from supervised effects.
- **Prerequisites** · [III-E-SITE-01](#iii-e-site-01), [III-A-JOB-03](#iii-a-job-03), [III-C-GAS-02](#iii-c-gas-02)
- **Scope and technical deliverables** · Deliver fixture, console, prop, stock families, reviewed profiles and server defaults.
- **Exclusions** · Moving launches.
- **Gameplay, art and UX** · Preview cost and denial, separate practice symbols from live badges.
- **Validation** · Forge a profile, disable policy and duplicate a release.
- **Acceptance** · Only reviewed actions settle once, practice changes no terrain or actors.
- **Risk** · Client authority.
- **Subsequent work** · [III-E-MOUNT-01](#iii-e-mount-01), [III-E-RANGE-02](#iii-e-range-02), [III-E-KIT-02](#iii-e-kit-02), [III-E-BASE-01](#iii-e-base-01), [III-E-BOT-02](#iii-e-bot-02)

#### III-E-RANGE-02

**Launch bounded game tokens** · III-E / III-E4 · Proposed extension

- **Purpose** · Enable logistics and counterplay.
- **Prerequisites** · [III-E-RANGE-01](#iii-e-range-01)
- **Scope and technical deliverables** · Implement pedestal, Ribbon, Signal, Glasswing, Haven and Marker Bomb with capped lifetimes.
- **Exclusions** · Airframes and physical ballistics.
- **Gameplay, art and UX** · Show warning ring, permitted beacon and expired outcome.
- **Validation** · Close zone, unload, restart and double-click with one carrier.
- **Acceptance** · Each accepted launch spends once and never resolves beyond boundary.
- **Risk** · Orphaned token.
- **Subsequent work** · [III-E-MOUNT-03](#iii-e-mount-03), [III-E-RANGE-03](#iii-e-range-03), [III-E-HULL-02](#iii-e-hull-02)

#### III-E-RANGE-03

**Score artillery events** · III-E / III-E4 · Proposed extension

- **Purpose** · Support team exercises.
- **Prerequisites** · [III-E-RANGE-02](#iii-e-range-02)
- **Scope and technical deliverables** · Deliver Bellfounder and Frostline tables with delayed prop scoring and shelter occupancy.
- **Exclusions** · Mobile carriage.
- **Gameplay, art and UX** · Mark affected flags, chime countdown and protected edge.
- **Validation** · Move a flag out, cancel before release and stack shelters.
- **Acceptance** · Only enrolled props score, one shelter per zone.
- **Risk** · Delayed action bypass.
- **Subsequent work** · [III-E-HULL-03](#iii-e-hull-03)

### III-E5

**[Reconnaissance & Military Robotics](FIELD_SYSTEMS.md#iii-e5--reconnaissance--military-robotics)** · [Existing foundations and gaps](PROGRESSION.md#iii-e5--reconnaissance--military-robotics)

#### III-E-BOT-01

**Operate a Patrol Dock** · III-E / III-E5 · Proposed extension

- **Purpose** · Reuse civilian recovery for recon.
- **Prerequisites** · [III-ROB-PATH-01](#iii-rob-path-01), [III-E-WATCH-01](#iii-e-watch-01)
- **Scope and technical deliverables** · Deliver Kite and Treadlight fittings, pilot lease and home reserve.
- **Exclusions** · Armed automation and long-range flight.
- **Gameplay, art and UX** · Show lane preview, battery margin and return control.
- **Validation** · Disconnect pilot, block lane and restore dock.
- **Acceptance** · One scout returns or parks safely, no copied observation.
- **Risk** · Lost pilot.
- **Subsequent work** · [III-E-BOT-02](#iii-e-bot-02), [III-E-CMD-02](#iii-e-cmd-02)

#### III-E-BOT-02

**Extend patrol roles** · III-E / III-E5 · Proposed extension

- **Purpose** · Support uneven terrain and maintenance.
- **Prerequisites** · [III-E-BOT-01](#iii-e-bot-01), [III-E-WATCH-02](#iii-e-watch-02), [III-E-RANGE-01](#iii-e-range-01)
- **Scope and technical deliverables** · Add Ibex gait, Mote parked scans and Warden sealed delivery with role validation.
- **Exclusions** · Civilian sensor inheritance.
- **Gameplay, art and UX** · Animate gait, stopped scan and closed case latch.
- **Validation** · Swap to civilian role mid-task and deny the final hatch.
- **Acceptance** · No retained feed and exact sealed cargo remains recoverable.
- **Risk** · Permission crossover.
- **Subsequent work** · [III-E-BASE-02](#iii-e-base-02)

### III-E6

**[Command, Control & Defense Networking](FIELD_SYSTEMS.md#iii-e6--command-control--defense-networking)** · [Existing foundations and gaps](PROGRESSION.md#iii-e6--command-control--defense-networking)

#### III-E-CMD-01

**Supervise a local zone** · III-E / III-E6 · Proposed extension

- **Purpose** · Coordinate alarms without a factory.
- **Prerequisites** · [III-E-SITE-01](#iii-e-site-01), [III-E-WATCH-01](#iii-e-watch-01)
- **Scope and technical deliverables** · Deliver adjacent Command Post, scoped views, grouping and audit events.
- **Exclusions** · Remote activation.
- **Gameplay, art and UX** · Separate acknowledge from stop, show poll fee.
- **Validation** · Poll a mixed-owner yard and expire a credential.
- **Acceptance** · Only permitted reports shown and one poll costs 4 FE.
- **Risk** · Private device enumeration.
- **Subsequent work** · [III-E-CMD-02](#iii-e-cmd-02), [III-E-BASE-01](#iii-e-base-01)

#### III-E-CMD-02

**Propagate safe commands** · III-E / III-E6 · Proposed extension

- **Purpose** · Coordinate recall and shutdown.
- **Prerequisites** · [III-E-CMD-01](#iii-e-cmd-01), [III-E-BOT-01](#iii-e-bot-01), [III-E-MOUNT-01](#iii-e-mount-01)
- **Scope and technical deliverables** · Implement dedicated links, repeater, expiring actions, local stop latch and one-way supply feed.
- **Exclusions** · Remote re-arm and shared industrial roles.
- **Gameplay, art and UX** · Display per-unit denial, stale age and offline controls.
- **Validation** · Drop a command, sever a line and submit factory credentials.
- **Acceptance** · Old actions expire and factory owner has no command rights.
- **Risk** · Confused authority.
- **Subsequent work** · [III-E-BASE-02](#iii-e-base-02)

### III-E7

**[Ground Combat Equipment & Armored Warfare](FIELD_SYSTEMS.md#iii-e7--ground-combat-equipment--armored-warfare)** · [Existing foundations and gaps](PROGRESSION.md#iii-e7--ground-combat-equipment--armored-warfare)

#### III-E-KIT-01

**Issue five armor sets** · III-E / III-E7 · Proposed extension

- **Purpose** · Provide differentiated protection and service.
- **Prerequisites** · [III-E-SITE-02](#iii-e-site-02), [III-C-GAS-02](#iii-c-gas-02), [III-A-JOB-03](#iii-a-job-03)
- **Scope and technical deliverables** · Deliver modular Wayfinder, Rampart, Bulwark, Linekeeper and Nightglass pieces plus field tools.
- **Exclusions** · Life support and PvP bonuses.
- **Gameplay, art and UX** · Show burden, guard pips, visor state and depleted lining.
- **Validation** · Mix sets, interrupt service and try tight cockpit eligibility.
- **Acceptance** · No excess guard stacking or free repair after reload.
- **Risk** · Equipment stat stacking.
- **Subsequent work** · [III-E-HULL-01](#iii-e-hull-01)

#### III-E-KIT-02

**Supply sidearms and longarms** · III-E / III-E7 · Proposed extension

- **Purpose** · Give ground crews distinct practice roles.
- **Prerequisites** · [III-E-RANGE-01](#iii-e-range-01)
- **Scope and technical deliverables** · Implement Wink, Ember, Laurel, Briar, Bellows and Rangeglass profiles with stock, cooldown and wear.
- **Exclusions** · Automatic targeting.
- **Gameplay, art and UX** · Display counter type, ready state and blocked reload.
- **Validation** · Swap mid-delay, deny a use and exhaust counters.
- **Acceptance** · Delay persists and only accepted eligible uses spend stock.
- **Risk** · Switch reset.
- **Subsequent work** · [III-E-KIT-03](#iii-e-kit-03)

#### III-E-KIT-03

**Add sniper and observer play** · III-E / III-E7 · Proposed extension

- **Purpose** · Reward deliberate scoped practice.
- **Prerequisites** · [III-E-KIT-02](#iii-e-kit-02), [III-E-WATCH-01](#iii-e-watch-01)
- **Scope and technical deliverables** · Deliver Farbell and Snowline with stationary focus, glint and redacted color report.
- **Exclusions** · Tracking hidden players.
- **Gameplay, art and UX** · Offer focus ring without zoom and clear exit cue.
- **Validation** · Move during focus, block sight and revoke observers.
- **Acceptance** · No protected information or effect outside approved range.
- **Risk** · Scope privacy leak.
- **Subsequent work** · [III-E-BASE-02](#iii-e-base-02)

#### III-E-HULL-01

**Deploy the first armored convoy** · III-E / III-E7 · Proposed extension

- **Purpose** · Prove shared service and crew custody.
- **Prerequisites** · [III-D-PLAY-01](#iii-d-play-01), [III-D-BAY-03](#iii-d-bay-03), [III-E-KIT-01](#iii-e-kit-01), [III-D-BAY-02](#iii-d-bay-02)
- **Scope and technical deliverables** · Implement field cradle, Bastion, Reedcat and Longhouse with role seats and wear bands.
- **Exclusions** · Active turret systems.
- **Gameplay, art and UX** · Show ramp clearance, plate state and cargo restriction.
- **Validation** · Compare collision with Juniper and reject unsafe passenger exit.
- **Acceptance** · One recoverable hull per serial and all crew positions validated.
- **Risk** · Crew entrapment.
- **Subsequent work** · [III-E-HULL-02](#iii-e-hull-02), [III-E-BASE-01](#iii-e-base-01)

#### III-E-HULL-02

**Crew scout and heavy tanks** · III-E / III-E7 · Proposed extension

- **Purpose** · Apply tracks and guarded sockets.
- **Prerequisites** · [III-E-HULL-01](#iii-e-hull-01), [III-D-SIM-03](#iii-d-sim-03), [III-E-MOUNT-02](#iii-e-mount-02), [III-E-RANGE-02](#iii-e-range-02)
- **Scope and technical deliverables** · Deliver Pebble and Cairn tank variants, role switching, ring clearance and module exchange.
- **Exclusions** · Separate tank physics.
- **Gameplay, art and UX** · Show occupied ring, inhibit flag and solo park requirement.
- **Validation** · Race seat changes, obstruct ring and start tow.
- **Acceptance** · No invalid operator use and one socket at a time.
- **Risk** · Stale operator packet.
- **Subsequent work** · [III-E-HULL-03](#iii-e-hull-03)

#### III-E-HULL-03

**Fit support vehicles** · III-E / III-E7 · Proposed extension

- **Purpose** · Complete the convoy choices.
- **Prerequisites** · [III-E-HULL-02](#iii-e-hull-02), [III-E-RANGE-03](#iii-e-range-03), [III-E-MOUNT-03](#iii-e-mount-03)
- **Scope and technical deliverables** · Deliver field carriage, Hearth recovery and Lark defensive fit with service reserve.
- **Exclusions** · Autonomous convoy combat.
- **Gameplay, art and UX** · Expose deployed supports, tow limit and range home.
- **Validation** · Attempt mobile artillery, link two tows and drain reserve.
- **Acceptance** · Each unsafe request fails before payment.
- **Risk** · Conflicting service locks.
- **Subsequent work** · [III-E-BASE-02](#iii-e-base-02)

### III-E8

**[Military Infrastructure & Field Operations](FIELD_SYSTEMS.md#iii-e8--military-infrastructure--field-operations)** · [Existing foundations and gaps](PROGRESSION.md#iii-e8--military-infrastructure--field-operations)

#### III-E-BASE-01

**Commission training infrastructure** · III-E / III-E8 · Proposed extension

- **Purpose** · Make the base useful in Peaceful.
- **Prerequisites** · [III-E-SITE-02](#iii-e-site-02), [III-E-RANGE-01](#iii-e-range-01), [III-E-CMD-01](#iii-e-cmd-01), [III-E-HULL-01](#iii-e-hull-01)
- **Scope and technical deliverables** · Deliver depot, range checklist, maintenance bay, forward post and staff roles.
- **Exclusions** · Hostile encounters.
- **Gameplay, art and UX** · Post exit path, stock floor and manual shutdown instructions.
- **Validation** · Run practice delivery with a denied visitor and no desk.
- **Acceptance** · No scenario setting required for training or repairs.
- **Risk** · Implicit combat gate.
- **Subsequent work** · [III-E-BASE-02](#iii-e-base-02)

#### III-E-BASE-02

**Run the Night Shift** · III-E / III-E8 · Proposed extension

- **Purpose** · Prove the self-supplied optional branch.
- **Prerequisites** · [III-E-BASE-01](#iii-e-base-01), [III-E-CMD-02](#iii-e-cmd-02), [III-E-BOT-02](#iii-e-bot-02), [III-E-HULL-03](#iii-e-hull-03), [III-E-KIT-03](#iii-e-kit-03)
- **Scope and technical deliverables** · Deliver supervised refill receipts, compound drill, recovery evidence and policy tests.
- **Exclusions** · Required civilian reward.
- **Gameplay, art and UX** · Show a shift balance, spent stock and missing operator.
- **Validation** · Run two replenishment cycles, outage and protected restart.
- **Acceptance** · Every item balances, local stand-down persists and civil output continues.
- **Risk** · Hidden infinite supply.
- **Subsequent work** · [III-E-BASE-03](#iii-e-base-03)

#### III-E-BASE-03

**Review joined and isolated yards** · III-E / III-E8 · Proposed extension

- **Purpose** · Protect long-term compatibility.
- **Prerequisites** · [III-E-BASE-02](#iii-e-base-02), [III-B-OPS-03](#iii-b-ops-03), [III-C-GRID-03](#iii-c-grid-03), [III-D-PLAY-02](#iii-d-play-02), [III-ROB-TASK-03](#iii-rob-task-03), [III-C-TOWER-03](#iii-c-tower-03)
- **Scope and technical deliverables** · Add combined load fixture and disconnected peaceful campaign regression.
- **Exclusions** · Mandatory network, road or military progression.
- **Gameplay, art and UX** · Show service-only publication and denied role audit.
- **Validation** · Attempt a depot-to-defense privilege escalation then disable all optional branches.
- **Acceptance** · Zero authority leakage, performance gate met, independent IV manifest unchanged.
- **Risk** · Integration dependency creep.
- **Subsequent work** · [Stage review](#release-gates)

## Release gates

Use [focused validation](../CONTRIBUTING.md#choose-evidence-for-the-change). A stage passes when each in-scope package meets its own acceptance row and these checks. Record deferred expansion separately. Registration, a recipe, working GUI, test pass, study render or design text alone cannot close a package.

| Review | Evidence required before closing |
| --- | --- |
| First use and value | Timed fresh survival path through the relevant inputs, first useful result, repeat operation, visible constraint, upgrade and manual fallback. Demonstrate an informed choice against the earlier route. |
| Authority and failure | Dedicated server with two simultaneous actors, denied role, altered payload, stale menu and disconnect. Inject full destination, mid-action power cut, chunk unload, same-position replacement, pack reload and server restart. Prove the correct owner and remedy after each. |
| Custody | Before/after ledger for exact components, every fluid, fuel credit and FE. Record committed losses separately. Reorder acknowledgements and old/new save checkpoints on disposable copies. A duplicated item, invisible liability or unresolved data loss blocks release. |
| Compatibility | Verify supported-world copy, missing definition and mismatched client behavior. Inspect packaged JAR. Run native and supported optional combinations. Include applicable GameTests, recipe audits, generated asset checks and documentation checks. |
| Presentation | Original editable masters and exports. Show hand, aisle, close-up, dark and distance views, all interaction states, audio transitions, captions, reduced motion and keyboard navigation. Reject placeholders, clipped seats and hidden blockers. |
| Scale | Attach baseline, stress population, measured latency, tick and rendering distributions and largest queue. Reproduce churn and steady state against [server targets](ARCHITECTURE.md#tick-and-network-trials) and [client targets](ART_AND_UX.md#mechanized-production). |
| Integration and handoff | Rerun direct dependents, disabled optional branches, manual oil and appropriate civilian supply path. Update owning spec, stage evidence, help and changelog for actual player changes. Document remaining risk and reproduction steps. |

Preserve original worlds. Keep implementation PRs scoped to named packages. Report actual results, runtime configuration and unknowns. A limited fixture cannot substitute for sustained multiplayer, accessibility, performance or a release migration trial.
