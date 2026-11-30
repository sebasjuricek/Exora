# Content catalog · Age I · Workshop

The Workshop Hammer and both Metal Blanks are **Implemented**. The remaining Exora entries are **Proposed** standard content for later slices. **Route** identifies pieces used by the first Workshop completion path. **Technology unlock** identifies standard Workshop content unlocked through research. **Reused** identifies vanilla content used by the design. Milestone IDs resolve in the [age specification](../ages/01-workshop.md#progression).

## Materials and fabrication

| Entry | Status and unlock | Inputs or source | Outputs and users |
| --- | --- | --- | --- |
| Wood, stone, copper, iron, fuel, and clay | Reused · survival | Trees, stone, Overworld ores, vanilla fuel sources, and river or cave clay | Starter structures, copper and iron ingots, firing, and clay ceramics. Clay supplies the ceramic recipes in Age I. |
| Workshop Hammer | Implemented · Route I-1 | Two iron ingots and two sticks at a crafting table | A reusable tool for manual blank recipes. Later shapes Fired Ceramic Tile from a vanilla Brick. |
| Metal Blank · copper and iron | Implemented · Route I-1 | One matching ingot with the Workshop Hammer | One Copper Metal Blank or Iron Metal Blank. P2 will introduce their first use in the Mechanical Press. |
| Mechanical Press | Proposed · Route I-2 | Stone frame, iron stock and fasteners, wood | Accepts a blank, a known recipe, and work to make a Pressed Plate, with dies for shaped profiles. |
| Pressed Plate · copper and iron | Proposed · Route I-3 | Matching Metal Blank + crank or compatible shaft work | Iron makes structural parts, couplers, and housings. Copper makes contacts and the stock for Copper Wire. |
| Workshop Shaft Assembly | Proposed · Route I-4 | Pressed Plate, iron fastener, wooden spindle | Bench commissioning proof retained as a drive component in Shaft Segments, the Mechanical Dynamo, and later machinery. |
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

## Power, movement, and storage

| Entry | Status and unlock | Inputs or source | Outputs and users |
| --- | --- | --- | --- |
| Hand Crank | Proposed · Route I-1 | Wood, iron fasteners, copper or iron grip | Bounded manual work to an adjacent press or Age II Dynamo. |
| Shaft Segment | Proposed · Technology unlock · Rotary Drives | Workshop Shaft Assembly, wood and fasteners | Transfers mechanical work between source, coupling, and machine. |
| Shaft Coupler | Proposed · Technology unlock · Rotary Drives | Shaft Segment, Pressed Plate and bracket-compatible hardware | Provides a corner or adjustable disconnect, with redstone clutch control after Load Buffering. |
| Water Wheel | Proposed · Technology unlock · Rotary Drives | Wood frame and buckets or paddles, Workshop Shaft Assembly, suitable flow | Sustained mechanical work for a workshop or Age II Dynamo. Age II has a catch-up unlock through Electrical Fundamentals. |
| Windmill | Proposed · Technology unlock · Wind Power | Cloth sails, wooden frame, Workshop Shaft Assembly, open sweep | Sustained mechanical work for dry or elevated sites. |
| Flywheel | Proposed · Technology unlock · Load Buffering | Iron Pressed Plates and Workshop Shaft Assembly | Stores brief bursts of mechanical work to smooth crank or rotor input and bridge a short competing load. |
| Chute | Proposed · Technology unlock · Workshop Forming | Pressed Plates and fasteners | Vertical item delivery to a chest or machine. Provides a passive transfer alternative when layout permits. |
| Chest, Furnace, hopper, and crafting table | Reused · survival | Vanilla crafting and smelting | Initial storage and manufacturing. Hoppers support machine feeding and removal under slot rules. |

## Research and commissioning

| Entry | Status and unlock | Inputs or source | Outputs and users |
| --- | --- | --- | --- |
| Research Bench | Proposed · Route I-1 | Wood, stone surface, copper or iron stock | Shows samples and missing conditions. Records research and age milestones, and starts Electrical Fundamentals in Age II. |
| Copper and iron research samples | Proposed recipe inputs · Route I-2 | Vanilla copper and iron stock accepted by the Research Bench | A cost for Mechanical Working. They share the existing material items. |
| Mechanical Working | Proposed · Route I-2 | Samples paid at the Research Bench | Unlocks the press, plate recipes, and assembly recipe. |
| Powered Pressing and Workshop Commissioned | Proposed · Route I-3 and I-4 | Server-verified completed press work, Mechanical Working, and a Workshop Shaft Assembly | Records operational capability and opens Age II. The credited player can keep using the assembly. |
