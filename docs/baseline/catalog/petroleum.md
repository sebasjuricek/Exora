# Age III B · Petroleum works inventory

**[First oil](../FIRST_OIL.md), [Gathering lines](../GATHERING_LINES.md) and [Gas House](../GAS_HOUSE.md) are implemented.** B3 adds Settled Oil, Wet Gas, Industrial Gas, Condensate and Petrochemical Feedstock. [Tower Yard](../TOWER_YARD.md) adds Naphtha, Motor Fuel, service and industrial power. [Conversion Works](../CONVERSION_WORKS.md) adds all three converter orders, Station Oil, bulk blending and paired generation. All twelve grades support both pipe tiers. [Power District](../POWER_DISTRICT.md) adds the turbine, its rotor and a bank relay. Optional building kits remain proposals. [Age III inventory](03-mechanized.md) · [Build sequence](../ages/03-mechanized.md#six-builds-in-survival) · [Fluid recipes and products](../systems/fuel.md#order-sheet) · [Art direction](../systems/visual-language.md#the-petroleum-works)

## Fabrication stock

Use existing [A orders](03-mechanized.md#machine-orders). Below, plate means Iron Pressed Plate, rod means Steel Rod, frame means Steel Frame, control means Control Assembly, drive means Drivetrain Assembly, motor means Electric Motor and circuit means Basic Circuit. Costs are **per craft**, yield one unless marked. A table craft fits nine individual items. Bench rows use at most four counted ingredients, with the listed FE in addition to part costs. Reserve uncharged components only where electrical stock is consumed. Show counts and any returned tools in JEI and the guide.

| Build | What to make | Bill and station | First job |
| --- | --- | --- | --- |
| 1 | Geological Scanner | Empty Level I Battery Cell, circuit, 2 Copper Wire, glass at table | Recharge the integral Level I store at a dock. Pin a head or mineral sample. |
| 1 | 4 Survey Stakes | 2 sticks, Copper Wire, paper at table | Copy one pinned reading to a visible, labeled arrow. Remove to clear. No site claim. |
| 1 | Sample Canister | Plate and glass at table | Manual Bauxite only in B. A filled sample is one unstackable item. [Sampling](../systems/resources.md#survey-and-throughput-targets) |
| 1 | Service Can | 2 plates, 2 rods, 2 glass at table | Carry one plain petroleum grade, including gas in the latched shell. Separate from mineral sampling. |
| 1 | 12 Works Sections | 2 plates and 1 rod at table | Structural steel, service faces and guarded voids for fixed structures. Each occupies one marked cell. |
| 1 | Heater Box | 4 bricks, 4 Ceramic Insulators, plate at table | A fitted solid and gas heat port on a still or tower. No autonomous combustion. |
| 2 | 2 Journal Bearings | 2 Bearing Grease, 2 rods, Formed Case at bench, 1,920 FE | Permanent drive fittings for transfer and separation. |
| 3 | 4 Seal Rings | 2 Synthetic Rubber and a rod at table | Service couplings, storage and tower seats. No wear meter. |
| 3 | 2 Lined Cases | 2 Formed Cases and 2 Polymer at table | Tower, higher current hardware and protected electronics. |
| 3 | 8 Insulated Cable, optional | 4 Copper Wire and 1 Polymer at table | Alternative to the paper and string route. Same output item. |
| 4 | 2 Tray Bundles | 2 Metal Grating, 2 Seal Rings and 2 Lined Cases at bench, 2,880 FE | Two fixed takeoff decks inside one tower. |
| 5 | Bulk Head | Conversion Liner, Journal Bearing and Linear Actuator at bench, 2,880 FE | Insert in a stopped Blend Drum to accept the whole tower's liquid pair. Recoverable fitting. |
| 5 | Compression Block | 2 Conversion Liners, drive, 2 Seal Rings and frame at bench, 4,800 FE | Converter and Station Diesel. |
| 6 | Turbine Rotor | 2 Carbon Inserts, 2 Driven Axles, 2 Journal Bearings and 4 rods at bench, 5,760 FE | Guarded central shaft in a turbine hall. |

**Materials key.** Keep one item each for Bearing Grease (tin icon), Polymer (stacked sheet), Synthetic Rubber (fold), Conversion Liner (sleeve), Carbon Insert (dark segmented arc), Bitumen Bale (bound block) and Asphalt (placeable). [Oil orders](../systems/fuel.md#order-sheet) own quantities. Bauxite and Aluminum Stock retain the [manual old-world path](../systems/resources.md#survey-and-throughput-targets). No isotope, new ore for bearings, replaceable filter consumable or separate lube network. Use one plain medium each for Crude Oil, Field Oil, Still Bottoms, Bitumen, Settled Oil, Wet Gas, Industrial Gas, Condensate, Petrochemical Feedstock, Naphtha, Motor Fuel and Station Oil. Each gets a distinct type, port glyph, service label, gauge sprite and fixed pipe variant. No fluid source blocks to scoop or duplicate.

## Machine bills and connections

Each line makes a single block at the Assembly Bench for **2,880 FE** unless marked heavy (**5,760 FE**). For a structure this buys the controller only. Add the sections and named parts in the plans below. The bench already uses FE up to 48 FE/t. No powered machine checks an age. Acquiring a fitting by trade works.

| Build and block | Controller or single block bill | Normal task and direct action |
| --- | --- | --- |
| 1 Pumpjack | frame, Linear Actuator, control, drive | Center the head on a valid anchor. Select one can, fill buffer or repeat. Inspect shared grade and grant. |
| 1 Field Still | 2 frames, control, motor, 3 plates | Select raw or settled. Choose heat supply at the box. A Field Oil, B Bottoms. |
| 1 Field Engine | frame, motor, 2 Wound Coils, circuit | Front stop lever, Field Oil in and FE out. Supply one well or field bench. |
| 2 Grease Mill | frame, motor, 2 plates, circuit | Choose bearings, paving, road, pack or unpack. Item chute handles grease, roads and bales. A Bitumen. |
| 2 Transfer Station | Journal Bearing, motor, circuit, 2 plates | Select one grade, run toward arrow, inspect accepted mB and paid lift. |
| 3 Separator | 2 Journal Bearings, drive, frame, control | Inspect Crude Oil in, A Settled Oil, B Wet Gas. One or repeat. |
| 3 Gas Dresser | Journal Bearing, motor, 2 Ceramic Insulators, control | Wet Gas in, A Industrial Gas, B Condensate. Check both catches at the gauge. |
| 3 Gas Engine | 2 Journal Bearings, drive, control, 3 Wound Coils | Industrial Gas only. Isolate at the wheel. |
| 3 Blend Drum | Journal Bearing, frame, motor, control | 01 Condensate, 02 Field Oil, A Feedstock. Naphtha orders and the Bulk Head socket come later. |
| 3 Materials Processor | frame, circuit, motor, 2 plates | Select a mold for Feedstock and collect at rear. Liner, stock intake and Naphtha come later. |
| 4 Fractionating Tower, heavy | 3 frames, 2 Seal Rings, control, 2 Lined Cases | Settled Oil in. Check upper A Naphtha, middle B Field Oil, low D Bottoms and heat port. |
| 4 Motor Generator | drive, Lined Case, control, 3 Wound Coils | Motor Fuel only. Choose demand or reserve stop to share with the depot. |
| 4 Fuel Service Port | Seal Ring, Lined Case, circuit, glass | Operator can tray, Motor Fuel inlet, protected future vehicle face. |
| 5 Residue Converter, heavy | Compression Block, 2 frames, control, 2 Lined Cases | 01 Bottoms, 02 Condensate. A Naphtha or Industrial Gas. Inspect insert tray before carbon mode. |
| 5 Station Diesel, heavy | Compression Block, 2 frames, control, 4 Wound Coils | Station Oil only. Use bank-backed production feeder. |
| 6 Gas Turbine Hall, heavy | 4 frames, 2 controls, 6 Wound Coils, 2 Lined Cases | Industrial Gas only. Enable each alternator independently. View common remaining allowance. |

**Single-block default** for Field Engine, Grease Mill, Transfer Station, Blend Drum, Materials Processor and Fuel Service Port. Front faces the player. FE below, 01 left, 02 right, A back, item input top, item output back if no fluid there. Mill uses right item output and left fluid input for either grade, with no 02. Transfer and service instead take fluid at back, transfer pushes front and service fills at front. Field Engine takes fuel left and exports FE below. Unused faces disconnected. Open the face empty-handed. Use the relevant tray for can transfers, including a gas charge for a heater. Direct can use at a marked fluid port follows its arrow. Liquid selection changes only while idle with affected tanks and reservations empty. A fixed order can retain unrelated stock.

### Fixed plans

Read layers bottom up. Each slash advances one row away from the operator. Read each row left to right. Repeat the named layer exactly. Rotate all parts with the controller, never mirror. A dot is free for construction. All other cells must be loaded. No overlap. The matching controller replaces **C**. Fit a Heater Box at **H**, Tray Bundle at **T** and Turbine Rotor at **R**. **Every other non-dot symbol costs one Works Section**, including numbered and lettered ports. On formation those sections take on the indicated shape, stamp and bounded face. No separate port inventory. One correctly oriented part per cell, no extra outer shell. The controller's Ports view lists totals, current layer, assembled count, first wrong cell and orientation. Give unformed sections a visible front notch. The installed rotor and trays are physical blocks. A Bulk Head is an inventory fitting.

| Structure, width × depth × height | Ground | Above ground, in order | Section count |
| --- | --- | --- | ---: |
| Pumpjack 5×1×3 | `A#C##` | `#.#.#`, `#####` | 12 |
| Field Still 3×2×2 | `1CH/A#B` | `###/###` | 10 |
| Separator 3×2×2 | `1C#/A#B` | `.##/.##` | 9 |
| Gas Dresser 2×2×3 | `1C/AB` | `##/##`, `.#/.#` | 9 |
| Gas Engine 3×1×2 | `1CE` | `###` | 5 |
| Motor Generator 3×2×2 | `1CE/###` | `###/.#.` | 9 |
| Storage Silo 3×3×4 | `1C#/###/#A#` | `###/###/###` twice, `.#./###/.#.` | 31 |
| Fractionating Tower 5×3×9 | `1#C#H/#####/##D##` | `#####/#####/#####`, then `...../.###./.....` six times, then `...../..#../.....`. Apply takeoffs below. | 45 |
| Residue Converter 4×2×3 | `1C2#/##A#` | `####/####`, `.##./.##.` | 19 |
| Station Diesel 5×2×3 | `1#C#E/#####` | `#####/#####`, `.###./.###.` | 25 |
| Gas Turbine Hall 7×3×4 | `E##C##F/#######/###1###` | `#######/###R###/#######`, `.#####./#######/.#####.`, `......./.#####./.......` | 62 |

At tower heights **y=3 and 6** (ground y=0) replace the middle occupied row with `.#TB.` and `.AT#.` respectively. B faces right and A left. Keep a side aisle to run two external downpipes or serve the upper fittings from a gallery. The top cap sits at x=2, y=8, z=1 from the front left. At ground level D faces rear. Read D as the third product throughout the UI. The tower contains 49 occupied positions including controller, heater and two trays. Its widest part is the service floor.

Front-row ports face front, rear-row ports face back, including the hall intake. Pumpjack A faces left and its head is the ground cell at the far right. Check the anchor there. Feed FE from below C on every powered structure. Heater H takes charcoal at front and gas from the right. Converter item output below its rear A. Generator E and F export FE at the front only. For one-input engines use 1 for the listed fuel. For other structures 1 and 2 follow the input order in the [order sheet](../systems/fuel.md#order-sheet). On the silo they denote inlet 1 and outlet A. Spare faces have no implicit capability.

A dot next to the moving beam stays outside the animated sweep. All section positions count even when rendering a narrow pipe, guard or sweep space. Use fixed collision outlines, protect the swept beam with side guards and leave walkable gaps outside the plan. No collision driven by client bones. Each player places the parts. No free blocks appear or disappear on formation. Changing a part pauses the same controller. Recover that individual part once. A missing section cannot be used to reach an inventory.

### The first shopping list

For scanner, Service Can, Pumpjack and raw Field Still buy two batches of sections (22 used, two spare), a Heater Box and the two controllers. Relative to the [historical first build](../PRE_PHASE_B_REVIEW.md#construction-and-first-fill) the new bill replaces two pump plates with the section runs, keeping the other non-bench ingredients. That is two additional plates and two rods after pooling. Add 5,760 FE at the bench. Exclude the meter, wiring, spare cans, marker, scanner charge and first charcoal. The field generator comes after this purchase. The [existing expansion helper](../../../tools/check_petroleum.py) can price common stock independently of its obsolete four-cut simulation.

With current electric pressing and wire drawing, whole crafts and pooled leftovers, `stock_cost(FIRST + Counter(iron_pressed_plate=2, steel_rod=2))` gives 36 iron ingots plus 12 nuggets, 8 copper ingots, 15 bricks, 6 coal, 5 redstone, 4 sticks, 3 glass and 43 hammer uses. Manufacturing is 98,400 + 5,760 = **104,160 FE**. This is a construction estimate from an existing shop, excluding smelting and gathering. At 24 FE/t even perfect supply takes at least 217 seconds. Manufacturing can span many charges. The one-bank promise concerns running the first batch only.

### A cost check through the tower

Price a small yard cumulatively using the same helper on the earlier ingredients of each bill. Round up whole batches of fittings and reuse spare sections. The FE column adds new bench work to earlier manufacturing. These are supply estimates, excluding petroleum operation, wiring, extra tanks, cosmetic work and everything outside the listed project. They are not a playtime conversion.

| Cumulative project from A | Iron ingots + nuggets | Copper ingots | Hammer uses | Earlier FE + new bench FE |
| --- | ---: | ---: | ---: | ---: |
| First shopping list | 36 + 12 | 8 | 43 | 98,400 + 5,760 |
| Add Field Engine, Grease Mill, six bearings, 96 Line Pipe, Storage Tank and Transfer Station | 79 + 26 | 11 | 80 | 173,760 + 20,160 |
| Add two more bearings, Separator, Gas Dresser, Gas Engine, Blend Drum and Materials Processor | 120 + 53 | 23 | 128 | 304,160 + 36,480 |
| Add tower including its heater and trays, four rings and four lined cases in total | 149 + 59 | 24 | 156 | 362,720 + 45,120 |

**Walk the material dependency.** The first 600 Bottoms yields six grease and 300 Bitumen in three mill jobs. Six bearings cover the transfer, Separator, dresser and drum with one spare. Use 200 of the first settled run's Bottoms to make the last bearing pair for the Gas Engine. One remains spare. Two rigid orders and one resilient order use three small blends to supply four Polymer and two Synthetic Rubber for the tower including its trays. Each pair of Lined Cases consumes two Polymer. Three separated barrels suffice for these fittings. Two more rigid orders give four spare Polymer for the next machines. Drain earlier stock before changing the still's input. Retain charcoal or reserve dresser gas. Eight total crafts of Works Sections cover 90 occupied section cells across these builds with six spare.

This example crosses two fresh Workshop Hammers even before decoration. Keep spare blanks on A's belts, use the Crusher where ore is scarce and compare manual handling time against the [survival criteria](../ROADMAP.md#review-questions-and-survival-evidence). If repeated handling dominates, test a bench alternative of four matching iron or copper ingots plus one Journal Bearing **as a reusable fitting** for four corresponding blanks, 1,920 FE. This option would require a retained-tool contract beyond today's bench. Keep it out of the base dependency graph.

## Field, pipe and station fittings

Table crafts except where marked. For table variants sharing ingredients, give distinct shaped layouts or one stonecutter choice from a common base. No two indistinguishable crafting inputs should compete. For multiple bench results show an explicit order selector as in A.

| Build | Product and yield | Bill | Use |
| --- | --- | --- | --- |
| 1 | 16 Line Pipe blanks | 2 plates, rod | Select one fixed grade per blank at a stonecutter, 1:1. Return a detached dry pipe to a blank there. Elbows and tees follow adjacent compatible faces. |
| 1 | Storage Tank | 2 plates, glass, rod | Local single-medium storage. Inspect float, select outlet and isolate. |
| 2 | 2 Stop Valves | 2 Line Pipe blanks, rod, redstone | Wheel toggles open. Redstone forces shut. Check orientation on the arrow. |
| 2 | 2 Check Valves | 2 blanks, Copper Wire, iron nugget | Forward only. Isolate a feed on a ring. |
| 2 | Priority Valve | 2 Stop Valves, Control Relay, glass | Left first, right surplus with adjustable floor. Swappable hands. |
| 2 | Flow Meter | blank, glass, Electrical Contact, circuit | Actual direction, average and stalled outlet. |
| 2 | Tank Switch | Control Relay, glass, rod | Adjacent tank low/high redstone latch. |
| 2 | 4 Line Crossings | 8 blanks, Metal Grating | Two isolated perpendicular circuits sharing one block. Optional compact rack. |
| 3 | 16 Header Pipe blanks | 16 Line Pipe blanks, 2 Seal Rings, plate at bench, 1,920 FE | Higher shared rating at busy inlets. Same grade selection and reversible dry blank conversion within tier. |
| 3 | Storage Silo | 2 frames, 2 Seal Rings, glass, control at bench, 2,880 FE | Large single-grade reserve with sight ladder. Add sections from plan. |
| 3 | 4 Isolation Pads | Synthetic Rubber, Metal Grating | Under an adjacent engine controller, damp its sound locally. No effect on output. |
| 4 | 8 Industrial Trunk | 4 Reinforced Cable, 2 Polymer, 2 rods | 256 FE/t per conductor. |
| 4 | Industrial Meter | Power Meter, Lined Case, 2 Electrical Contacts | Inline actual, limit, 20-tick mean and peak. |
| 4 | Feeder Breaker | Disconnect Switch, Control Relay, Lined Case | Isolate a full trunk with lever or redstone hold. Open on operator request. No higher fuse rating for old devices. |
| 4 | Level II Battery Cell | Formed Case, Ceramic Insulator, 2 Electrical Contacts, Polymer at bench, 1,920 FE | New empty cell. |
| 4 | Level II Portable Battery | 4 empty II cells, Lined Case, Insulated Cable at table | Detachable empty pack. |
| 4 | Level II Battery Bank | 4 empty II packs, frame, control, 2 Industrial Trunk at table | Empty stationary store with reserve selector. |
| 4 | Level II Charging Dock | circuit, 2 Electrical Contacts, Lined Case, Industrial Trunk | One service socket. Charge Bay remains in C. |
| 5 | Load Governor | 2 Industrial Meters, control, 2 Capacitors, Lined Case at bench, 2,880 FE | Match Gas Engine or turbine and Diesel draws. Left and right FE in, rear FE out. [Ratio and override](../systems/energy.md#petroleum-power-budgets) |
| 6 | Reserve Relay | Tank Switch, circuit, 2 Electrical Contacts | Read one bank's usable fraction and switch a standby engine by ordinary redstone. |

Treat empty cell and pack ingredients as explicit component predicates, with one item per crafting slot even when unstackable. Bench recipes consume ordinary stackable parts. Keep today's cable and battery recipes. Inspect every proposed data order for a named producer, valid tag, stack limit and no ambiguity before registering.

## Optional building set

Families below share materials and placement rules. Figures are target output **per alternative**. Each option should be useful by itself. Avoid a variant for each facing. Favor existing Industrial Flooring, Ash Aggregate, Tailings Aggregate and Metal Grating alongside these. Structural pieces never validate a process footprint. No decorative block presents a fake capability.

| Yard kit | Craft and choices | Placement and payoff |
| --- | --- | --- |
| Foundation | 4 cobblestone + 1 Furnace Slag → 8 plinths, or cut a plinth into 2 slab edges | Bolt pads align with section corners. Slab edges run along the tank bund. |
| Steel frame | 2 rods + 2 plates → 8 I-beams, box columns or diagonal braces | Axis placement, end caps, matching wall flange. Space supports to taste. |
| Pipe rack | 2 I-beams + 1 plate → 6 single saddles, double saddles or ceiling hangers | Floor, wall or roof mount. Adjacent faces line up with pipe center. Leave crossing clearance. |
| Walkways | 3 Metal Grating + rod → 6 grated decks, corner landings or grated stairs | Walkable tops, cutout mesh, no visible z-fighting against full flooring. |
| Access | 2 rods + orange dye → 8 safety rails, hinged gates or cage ladders | Rails join at corners. Gate opens by hand or redstone. Ladder climbs on the marked face with a clear exit. |
| Edge kit | plate + orange dye → 8 kick plates, chevron strips or corner guards | Thin edge or wall trim. Keep outside the collision path of a stair or valve. |
| Lighting | 2 lanterns + 2 iron bars → 2 caged lamps or hooded wall lights | Hanging or side mount. Vanilla light level 12. Redstone suppresses. Preserve the directional hood silhouette without shader assumptions. |
| Callouts | 2 signs + orange dye → 4 number plates, flow arrows or bay signs | Rotate arrow by use. Cycle fixed numbers 01–16, port letters or a small set of line icons. Use ordinary signs for free text. |
| Surface | 4 Asphalt + white or orange dye → 4 edge, stripe, crossing or parking tiles | Orient on placement. Roads have no required speed benefit. Ordinary terrain works. |
| Service edge | 2 plates + iron bars → 4 drain grates, trench covers or drip pans | Shallow drain illusion and stepped curb variants. No hidden spill inventory. |
| Yard furniture | 1 Formed Case + rod → 2 hose reels, closed tool lockers, cable spools or blind flanges | Hang beside bays or cap an unused decorative run. Give false flanges a solid disk without a port stamp. |
| Instrument trim | glass + plate → 4 blank panel plates, conduit covers or label frames | Frame a real gauge or an adjacent Electrical Status Indicator. No moving fake needles. |

A small owner can put a numbered stake, two rails and a lamp beside one well. A larger yard can repeat saddle bays across a river, run two levels of grated galleries, bring the silo gauge down to an operator shelter and mark buried crossings at the road. Keep navigation possible with vanilla blocks and all cosmetic recipes disabled.

[Distribution rules](../systems/logistics.md#petroleum-corridors) · [Generator limits](../systems/energy.md#petroleum-power-budgets) · [Storage forms](../systems/energy-storage.md)
