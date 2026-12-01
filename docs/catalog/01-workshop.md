# Content catalog · Age I · Workshop

The Workshop Hammer, Metal Blanks, Hand Crank, Mechanical Press, Pressed Plates, Research Bench, Workshop Shaft Assembly, Shaft Segment, Shaft Coupler and Water Wheel are **Implemented**. The press crafting recipe and both plate processes load from base data, and JEI lists them when installed. **Route** identifies pieces used by the first Workshop completion path. **Technology unlock** identifies standard Workshop content unlocked through research. **Reused** identifies vanilla content used by the design. Milestone IDs resolve in the [age specification](../ages/01-workshop.md#progression).

## Materials and fabrication

| Entry | Status and unlock | Inputs or source | Outputs and users |
| --- | --- | --- | --- |
| Wood, stone, copper, iron, fuel, and clay | Reused · survival | Trees, stone, Overworld ores, vanilla fuel sources, and river or cave clay | Starter structures, copper and iron ingots, firing, and clay ceramics. Clay supplies the ceramic recipes in Age I. |
| Workshop Hammer | Implemented · Route I-1 | Two iron ingots and two sticks at a crafting table | A reusable tool for manual blank recipes. Later shapes Fired Ceramic Tile from a vanilla Brick. |
| Metal Blank · copper and iron | Implemented · Route I-1 | One matching ingot with the Workshop Hammer | One Copper Metal Blank or Iron Metal Blank. Both feed the Mechanical Press. |
| Mechanical Press | Implemented · Route I-2 | Five cobblestone, two planks, one iron ingot and one iron nugget | Reserves a blank and stamps its matching plate. Mechanical Working unlocks the crafting recipe and authorizes new press jobs. |
| Pressed Plate · copper and iron | Implemented · Route I-3 | One matching Metal Blank and four crank turns | Planned uses include iron structural parts, couplers and housings, and copper contacts and wire stock. |
| Workshop Shaft Assembly | Implemented · Route I-4 | One Iron Pressed Plate, one iron nugget and one stick, shapeless | Bench commissioning proof retained as a drive component in Shaft Segments, the Mechanical Dynamo, and later machinery. |
| Die Set and mounting bracket | Proposed · Technology unlock · Workshop Forming | Pressed Plate and iron stock for the durable tool. Blank and a powered press for each bracket. | Tool selects formed profiles. Brackets mount machines, pipes, and shaft supports without adding a different input for every casing. |
| Metal Offcuts | Proposed · Technology unlock · Workshop Forming | Co-output of selected forming jobs | Feed the Workshop Kiln's recovery recipe as material-specific scrap. |
| Workshop Kiln | Proposed · Technology unlock · Material Recovery | Clay or vanilla Brick, copper fittings, fuel | Fires ceramics and recovers corresponding copper or iron stock from offcuts. Returns are capped below fresh input value. |
| Millstone and Ore Concentrate | Proposed · Technology unlock · Material Recovery | Stone wheel, shaft hardware, sustained work and ore. Additional inputs support dyes and mineral additives. | Grind for bulk processing. Ore Concentrate smelts through a vanilla Furnace and can feed the Age II Ore Washer. |

### Manual crafting (P1)

- **Workshop Hammer.** Place an iron ingot, a stick, and an iron ingot across one row of a crafting table. Place the second stick directly below the first. Picking up iron unlocks the recipe in the recipe book.
- **Copper Metal Blank and Iron Metal Blank.** Picking up the hammer unlocks both shapeless recipes. Put the hammer and one matching ingot anywhere in the grid. Taking the blank returns the worn tool to its slot. A new hammer makes 64 blanks, including the one on the use that breaks it.
- **Provisional balance.** Two ingots and two sticks buy 64 uses. Each ingot yields one blank at a cost of one use. Make a new hammer when the head wears out. Combining two hammers in the repair recipe is disabled to prevent returning both tools alongside a repaired tool.
- **Data packs.** Override the recipes at `exora:workshop_hammer`, `exora:copper_metal_blank`, and `exora:iron_metal_blank`. They use the common `c:ingots/iron`, `c:ingots/copper`, and `c:rods/wooden` item tags, supplied by vanilla ingredients in a base install. Use `#exora:metal_blanks` for recipes that accept either variant and the individual item IDs when the output depends on the metal.

[P1 survival playthrough and remaining checks](../ages/01-workshop.md#p1-playthrough)

### Hand pressing (P2)

| Provisional recipe | Crafting table rows or machine input | Yield |
| --- | --- | --- |
| Hand Crank | Copper ingot and stick side by side, iron nugget directly under the copper | One crank |
| Mechanical Press | Cobblestone / iron ingot / cobblestone, then plank / iron nugget / plank, then three cobblestone | One press |
| Copper or iron Pressed Plate | One blank of the matching metal and four work units | One plate |

A stroke supplies one work unit. The press accepts one stroke every four server ticks across all operators. Holding use works. Each accepted stroke turns the handle a quarter revolution over four ticks, so holding use produces a continuous turn; the mount and axle stay fixed while the arm and handle rotate. The crank angle is cosmetic and starts at rest after a reload. The short first job lets a player see each stroke and stop halfway. One stack of feedstock and one stack of output are enough to try a small batch and to feel when a hopper would help. Costs, work and cooldown are playtest values.

The base recipes are `exora:hand_crank`, `exora:mechanical_press`, `exora:pressing/copper_plate` and `exora:pressing/iron_plate`. The last two use recipe type `exora:pressing` with an `ingredient`, a stack-valued `result` and integer `work` (1–32767). Packs can replace these recipes and use `#exora:pressed_plates` where either metal serves. Existing jobs keep the result and work cost they started with when data changes. When JEI is installed, the press appears in the standard crafting category and both jobs appear under **Mechanical Pressing** with the press as the workstation. [Survival test route](../ages/01-workshop.md#p2-survival-test)

## Power, movement, and storage

| Entry | Status and unlock | Inputs or source | Outputs and users |
| --- | --- | --- | --- |
| Hand Crank | Implemented · Route I-1 | One stick, one copper ingot and one iron nugget | Turns the adjacent press by hand; the arm and handle animate on each accepted stroke. A later slice adds a compatible Age II Dynamo. |
| Shaft Segment | Implemented · Technology unlock · Rotary Drives | Workshop Shaft Assembly, two planks and one iron nugget | Transfers work along a straight axis. Yields four segments. |
| Shaft Coupler | Implemented · Technology unlock · Rotary Drives | Two Shaft Segments, one Iron Pressed Plate and one iron nugget | Carries work around a corner and allows a manual disconnect. Redstone control is planned. |
| Water Wheel | Implemented · Technology unlock · Rotary Drives | Workshop Shaft Assembly, four planks, four sticks and flowing water at the site | Supplies sustained work to the press. The Age II Dynamo and Electrical Fundamentals catch-up are planned. |
| Windmill | Proposed · Technology unlock · Wind Power | Cloth sails, wooden frame, Workshop Shaft Assembly, open sweep | Sustained mechanical work for dry or elevated sites. |
| Flywheel | Proposed · Technology unlock · Load Buffering | Iron Pressed Plates and Workshop Shaft Assembly | Stores brief bursts of mechanical work to smooth crank or rotor input and bridge a short competing load. |
| Chute | Proposed · Technology unlock · Workshop Forming | Pressed Plates and fasteners | Vertical item delivery to a chest or machine. Provides a passive transfer alternative when layout permits. |
| Chest, Furnace, hopper, and crafting table | Reused · survival | Vanilla crafting and smelting | Initial storage and manufacturing. Hoppers support machine feeding and removal under slot rules. |

### Rotary Drives (P4)

| Crafting rows | Output |
| --- | --- |
| Plank / iron nugget / plank, then empty / Workshop Shaft Assembly / empty | Four Shaft Segments |
| Shaft Segment / Iron Pressed Plate / Shaft Segment, then empty / iron nugget / empty | One Shaft Coupler |
| Plank / stick / plank, then stick / Workshop Shaft Assembly / stick, then plank / stick / plank | One Water Wheel |

- A segment's axle follows the face clicked during placement. The coupler's first arm meets the clicked face. Look toward the intended exit as you place it to select the closest perpendicular direction. Use the arms to check alignment. Sneak-use with an empty hand to raise or lower its disconnect handle.
- The Water Wheel's copper hub faces the player on placement. A flowing water block directly beneath it turns the wheel. The route can include up to 16 connectors and ends at one rotary input. The wheel offers one work unit every eight ticks while flowing. A base four-unit plate takes four offers when the press can accept them.
- Use a Workshop Shaft Assembly on the press to toggle automatic feed after Mechanical Working. This does not spend the assembly. The press keeps its work when the source stops or a connector is removed. Space in the output is required to commit any finished plate.

The gated recipe IDs are `exora:shaft_segment`, `exora:shaft_coupler` and `exora:water_wheel`. [Survival walkthrough](../ages/01-workshop.md#p4-survival-walkthrough)

## Research and commissioning

| Entry | Status and unlock | Inputs or source | Outputs and users |
| --- | --- | --- | --- |
| Research Bench | Implemented · Route I-1 | Three cobblestone across the top, plank / copper ingot / plank in the middle, planks in both bottom corners | Shows sample costs, pressing evidence and commissioning requirements for the player using it. |
| Copper and iron research samples | Implemented · Route I-2 | One vanilla copper ingot and one vanilla iron ingot | A cost for Mechanical Working. They share the existing material items. |
| Mechanical Working | Implemented · Route I-2 | A previously crafted Metal Blank and both samples paid at the Research Bench | Unlocks the press, plate recipes, and assembly recipe. |
| Powered Pressing and Workshop Commissioned | Implemented · Route I-3 and I-4 | Server-verified completed press work, Mechanical Working, and a Workshop Shaft Assembly | Records operational capability and opens Age II. The credited player can keep using the assembly. |
| Rotary Drives | Implemented · Elective discovery | A completed pressing job and a carried Workshop Shaft Assembly | Unlocks recipes for all three rotary blocks. The player retains the assembly. |

Packs can override the crafting ingredients at `exora:research_bench`, `exora:mechanical_press` and `exora:workshop_shaft_assembly`. The last two recipe IDs and the rotary recipes require personal research in the crafting grid. A vanilla Crafter has no operator for those recipes. Both base pressing recipes use the P2 data format. A researched job that consumes a `#exora:metal_blanks` item and commits a `#exora:pressed_plates` result qualifies for evidence. [Survival walkthrough](../ages/01-workshop.md#p3-survival-walkthrough)
