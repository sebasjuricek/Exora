# Visual language by age

> **Archive · 1e3ce30.** This page uses the original phases and may include unbuilt proposals. Use the [2.0 guide](../../README.md) for design and development.

**Status:** Ages I, II and III through B6 describe the current assets. Later phases and ages are proposed. The same slot positions, machine states, control vocabulary and accessibility conventions carry between ages.

## Palettes and signatures

| Age | Primary | Secondary | Accent | Emissive | Shape, finish and identifying motif |
| --- | --- | --- | --- | --- | --- |
| I · Workshop | Dark iron `#3D3B39` | Oiled timber `#70503B` | Worn bronze `#B08149` | Hearth amber `#FFB069` | Timber frames, hand-cut joints, square anvils and exposed shafts. Hammered faces and worn edges. Hearth glow is local; ordinary Workshop components do not emit light. |
| II · Electrical | Charcoal iron `#33383A` | Cream ceramic `#E0D2AE` | Copper `#B66A40` | Warm amber `#FFC658` | Riveted boxes, copper windings, recessed gauges and ceramic terminals. Retain blue water markings and pale steam fittings, the current port vocabulary and existing assets. |
| III · Mechanized | Gunmetal `#363E45` | Brushed steel `#929DA3` | Industrial orange `#E27532` | Signal orange `#FFAB64` | Welded beams, guard rails, numbered valve plates and faceted steel housings. Use soot or oil at serviceable edges and controlled highlights on moving assemblies. |
| IV · Aerospace | Aluminum silver `#AEBBC3` | Ceramic white `#EAF0EF` | Aviation blue `#315EA8` | Ice blue `#83DEFF` | Smooth composite skins, swept fairings, flush fasteners and modular instrument racks. Layer seams and airflow lines give equipment direction. |
| V · Atomic | Graphite `#272C2E` | Shield ceramic `#E4E4D5` | Moss green `#52764B` | Luminous green `#A9ED70` | Dense square shields, keyed clamps, thick sight glass and segmented lab trays. Use a short, labeled interlock signal alongside containment gauges. |
| VI · Fusion | Titanium `#74818D` | Deep navy `#17253D` | Electric blue `#4088CD` | Cyan `#6DF4FF` | Continuous rings and precision ribs around removable service cartridges. Smoother metal and tight geometric lines, with a narrow active trace. |
| VII · Orbital and Planetary | Pearl `#E5E5F2` | Indigo `#353958` | Violet `#8C67D6` | Orchid violet `#C3A4FF` | Rounded pressure shells, segmented berth collars, hardpoints and clean replaceable panels. Exterior viewing lights mark orientation or confirmed service. |
| VIII · Cosmic Engineering | Obsidian `#1C1725` | Iridescent alloy `#756884` | Magenta `#C04BA6` | Prismatic pink `#FF7CE3` | Open lattices, offset rings and floating field elements with visible supports. Prismatic effects stay associated with active fields, with a clear resting silhouette. |

Color values are a material palette, not exact status colors. Use shared icons and labels for ready, no input, connection missing, output blocked, service and unsafe. Make palettes distinguishable in grayscale and under cave light. Paint changes on cars or aircraft do not recolor charge/service fittings, warning glyphs or instruments. Model recognizable vehicle types with original bodywork, lighting, interiors and proportions.

## Asset and interaction rules

| Surface | Apply the age visually | Preserve usable cues |
| --- | --- | --- |
| Machinery | Carry primary and secondary materials into housing, panel seams and movable parts. Give large assemblies an identifiable controller, working body and visible service side. | Shape and label each port. Show what moves and why. Energy, material input, output, byproduct and fluid grades need distinct icons and roles. |
| Tools, armor and components | Repeat a small shape motif and material finish on grips, plates, connectors and cartridge bodies. Add emissive material only to a visible powered or active feature. Use distinct silhouettes at inventory size. | Do not obscure hands, crosshair, armor outline, wear, tier or charge. Use labeled electrical level plates and rated mating connectors. |
| Cables and pipes | Use the origin age's sleeve and mounting style. Make an industrial feeder visibly more substantial than a local wire. | Endpoint shape, stripes and labels identify media and connection type. Do not use one hue as the only way to identify a compatible fluid or link. |
| Interfaces | Use the age palette in bezels, graphs, active accents and diagrams. Workshop favors physical work indicators, Mechanized numbered ports and compact line maps, Aerospace instruments, and Cosmic local/remote views. | Preserve text contrast, slots, tab order, unit formatting, keyboard hints and actual values. Show reserve, limit, current flow and status as distinct fields. |
| Texture and light | Mix a clear material base, directional wear and low-noise shading. Keep small lights local and let occupied bays or trusted endpoints communicate state. | Assets must read by day and night without relying on shaders. Avoid full-bright noise and do not animate danger using flashes alone. |
| Motion, sound and particles | A pumpjack rocks per accepted batch, a filter gate signals its chosen lane, an arm follows a committed transfer, and a reactor ring changes state with actual operation. Show latency with a small transition rather than simulating every hidden part. | Drive animation from approved state or events. Use sound cues for start, rhythm, stop and failure with a bounded nearby range. Cap particles and distant effects; offer reduced motion and flashing. |

For cross-age builds, preserve a visually distinct service face and shared interaction conventions. A texture or recolor alone does not justify a new tier. Screen captures should show idle, active and blocked states, mixed-age factories, representative tools and vehicles, daylight and darkness, and multiple GUI scales. Compare moving machines in a loaded dedicated-server fixture before scaling the number of effects.

[Machine interaction](machine-interaction.md) · [Storage grades](energy-storage.md) · [Vehicle families](../catalog/vehicle-families.md)

## The petroleum works

**[B1 artwork](../FIRST_OIL.md), [B2 operating views](../GATHERING_LINES.md) and the [B3 yard](../GAS_HOUSE.md) follow this brief alongside [Tower Yard](../TOWER_YARD.md).** Later builds remain proposed. Start from the [foundry in daylight](../../images/mechanized-foundry.png) and its [controller panel](../../images/mechanized-panel.png). Match the brick held between narrow steel mullions, orange bands along operating edges, inset black instrument wells and paired arrows. Stand at the front of the first plant. A moving beam breaks the skyline. The orange line on the still leads to a low rack of pipes. Follow it to the taller separator pair and then the tower. Behind it, the station reads as a long horizontal machine, with one meter on each side of the aisle. Make the progression legible even in silhouette.

### Paint and connection vocabulary

Keep gunmetal `#363E45` on mass, brushed steel `#929DA3` on wear faces, industrial orange `#E27532` on grips and service lines and signal orange `#FFAB64` only on active details. From [foundry paint](../../../art/foundry/paint.py) retain edge `#CCDBDF`, alloy `#596773`, rim `#242B32`, shadow `#141B22`, oxide `#90462B`, ceramic `#F7E3C6`, brick `#74493A` and belt `#29333A`. Use the existing half-block weld pitch and shallow steel grain. Welded vertical seams on vessels, short dark streaks below fill necks, a polished arc on the handwheel, soot confined to the brick heater. Keep broad faces quiet. Use the assembly's edge for highlights. Never outline an entire tower in luminous orange.

Read from the operator side. Inputs have a pale inward arrow and two-digit number. Products carry an orange outward arrow and letter. Heat has a brick brow and flame. FE has ceramic lugs, a bolt and on Level II a double notch. In-line meters repeat flow arrows. Use a plain round collar for oils, angular double rim for gas, a ribbed collar for material cuts. Run matching stripes through elbows and place a label plate at junctions. Keep the pipe spine thin enough for a second parallel grade to read. A header has a visibly heavier sleeve. Avoid a text label on every block.

| Plain oil | Gas | Material and service |
| --- | --- | --- |
| Crude Oil · solid drop | Wet Gas · bubble and drop | Bottoms · three low bars |
| Settled Oil · divided drop | Industrial Gas · paired bubbles | Bitumen · paving tile |
| Field Oil · drop and tool | — | Condensate · small drop under arch |
| Motor Fuel · wheel | — | Feedstock · folded sheet |
| Station Oil · piston | — | Naphtha · open diamond |

A port tooltip gives full name, accepted grade, direction, held quantity, rated access and committed last-second rate. A dry socket still shows the expected type. Keep markings independent of resource-pack dye. Validate monochrome signs from several blocks away and icons at inventory size.

### Movement sheet

Each row is an asset and interaction request. Match the [fixed plans](../catalog/petroleum.md#fixed-plans). Interpolate accepted progress between updates. Completion and flow indications follow settlement. A sound is local feedback, never the only signal.

| Build and silhouette | What moves and why | Operator cue, sound and particles |
| --- | --- | --- |
| 1 · Scanner and stake | Fold-up ceramic viewer, weighted needle turns to the last confirmed bearing. Pin extends the sight. | One dry tick on a paid scan, two at a pin. Text shows distance band and grade even with motion off. |
| 1 · Pumpjack | Five-block open trestle, asymmetric horsehead, offset crank and narrow vertical rod. Advance a full beam cycle per 120 mB accepted, roughly 3/1.5/1 s across grades. Tie crank, connecting link, beam and polished rod to one phase. | Stroke total at base, last grant under the dial. Counterweight clack on a completed visible cycle, no liquid spray. Mid-stroke hold fixes the crank. |
| 1 · Field Still | Squat brick belly, offset steel pot, folded return tube, two visible sight slits. Shutter opens on paid heat. Two catches drop together on settlement. | Small heat band during paid work. One muffled latch and a brief heat mote. A stopped heat retains a mechanical token, not a live glow. |
| 1 · Field Engine | Guarded spoked flywheel proud of a short skid. Piston pin follows the crank with revolutions proportional to FE delivered. | Thud in short groups under load. A raised flag exposes the stop lever when isolated. |
| 2 · Mill and transfer | Low paired rollers and open grease chute, parallel plunger and check disk on the pump. Mill nip closes during paid work. Plunger follows actual internal lift. | Tray flap only on product. Two scales distinguish stock lifted from stock delivered. A click on meeting a parcel target. |
| 2–3 · Tank farm | Local tank with outside float, silo with faceted shoulders, welded bands, vertical sight ladder and a sliding pointer. Wheel spokes show isolation. | Pointer follows owned stock in sixteenths. Show exact amount on use. Shallow meter swing on real transfers. Silence for passive pipes. |
| 3 · Separator and Gas Dresser | Low horizontal drum in saddles beside two upright cans. Guarded eccentric follows paid separation. Twin vanes turn toward separate dresser receivers at commit. | Low rolling sound, then two short valve taps. A protruding letter tab indicates the full side. No vent plume for stored gas. |
| 3 · Gas Engine | Paired narrow cylinders and shared rocker above a long base. Alternate strokes with actual delivered FE. | Softer paired beats than the Field Engine. The intake pointer reaches zero on a closed supply. |
| 3 · Drum and processor | Angled paddle shaft under a split lid. A small bearing cap becomes a broad collar with Bulk Head installed. Processor uses a framed moving platen and visible selected die. | Drum motion follows paid blend. A single press, retract and tray slide span a mold order. Show the real committed stack at the end. |
| 4 · Tower | Square service plinth, nine-block stepped column with two exposed takeoffs and a narrow cap. Use static bands and an occasional half-turn linkage at each takeoff. | Three work bands climb with paid progress. Product flags latch together at settlement. Only then pulse outlet needles on delivery. A distant single release note and two brief heater motes. |
| 4 · Depot and Motor Generator | Short covered block with orange belt guard. Reel handle lifts with an inserted can. A near-side counter tracks actual delivery. | Refill clink once per completed request. Fitted reserve flag on the generator. Stop the belt when no FE leaves. |
| 5 · Converter and Diesel | Low arched paired chambers with indexed return gate. Taller bank of cylinder covers, side rods and heavy ribbed generator housings on the Diesel. | The gate points to the selected order before work. Carbon ejection only on commit. Diesel gives a slow loaded knock and a thin heat wisp. |
| 6 · Turbine and distribution | Long split shell, exposed guarded shaft window, two alternator ends. Turbine spins with combined draw. Separate needle on each end. Bank uses a visible rack with twin notches. | One rising tone under load. Opening one breaker drops only its needle. Relay flag and pack tray show actual mode. |
| All · optional detailing | Hand-operated gate hinge, ladder hoops, kick strips, capped hoses, bolted beam ends. | One latch when a gate is used. Keep a clear line of sight to the working machinery. |

### Reading the floor

- **Idle** shows neutral handles, lamp off and stock pointers still readable. **Working** shows only the driven assemblies, a small activity dash and rate. **Held** shows a transverse bar. **Blocked** exposes the affected letter beside a filled square. Stop work sounds, keep the held pose and show the shortfall. **No FE** lowers the bolt flag and darkens powered elements. Distinguish an idle generator with no requested load from a consumer without supply. **Incomplete** exposes the section notch and first invalid cell. Rejoining shows current state without replaying a completion. Never simulate spills when a line is full.
- Open the face for the established orange title strip, **Ports** at right and order arrows above. Use slots 01 and 02 at left, recessed FE progress in the middle and labeled outputs at right. Keep the inventory and bottom status strip stationary. On the tower, page the larger tank detail beside a compact vertical layer diagram. The header shows order and one-shot/repeat. Show a dark ghost for the next lot and a solid mark for committed fill. A paid heat token remains until the job clears. Input, fitting, fuel and service trays have distinct rims.
- Example status text is **B · Field Oil needs 200 mB free**. Focus B to highlight the right-hand takeoff on layer y=3 and show 3,850 / 4,000 with 350 due. Give a local remedy such as **Open outlet or fill a can**. When a line is missing show the last verified boundary. Keep blocked, paused, no input and no heat distinct. Show all unmet requirements in detail even when one has headline priority.
- Generator panel shows current/rated FE/t, retained conversion credit, tank and optional protected floor. The turbine adds two branch rows. Meter peaks cover a labeled observation window. Press the recipe bar for JEI when present. Keep the same recipe facts and port diagram accessible without it. Use localized text, narration, keyboard focus, scalable tooltips and stable hit targets.
- For Patchouli plan spreads for the first crossing, one-can bootstrap, reusing the still, reading the cut tree, the tower by layer, reserve wiring and diagnosing a stopped yard. JEI shows alternate jobs individually, exact liquids, heat choices, time at rated FE, byproducts, construction parts, inverse packing, fuel values and service compatibility. Link all blocks and intermediate items from their source and use. Include a no-integration walkthrough.

**Environment.** Put caged warm lights on crossings and service landings, let the rest fall into shadow. Keep an aisle between moving silhouettes, a clear place to stand at the valve and at least one view down the line to the tank. Use low equipment under pipe bridges and mark grade changes at eye level. Let a quiet, fully stocked plant sound different from one with a closed outlet. Minimize overlapping drone with distance falloff, one loop per controller, a nearby loudest-source budget and subtitles. Isolation Pads halve affected loop volume. [Production checklist](../ASSETS.md#petroleum-asset-plan)
