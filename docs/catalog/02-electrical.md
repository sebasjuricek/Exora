# Content catalog · Age II · Electrical

All Exora content below is **Proposed**. **Route** identifies the required electrical commissioning path and its alternate mechanical source. **Technology unlock** identifies a standard age technology available through its listed prerequisites. **Reused** entries are earlier or vanilla inputs. See the [age specification](../ages/02-electrical.md#progression) for checkpoint definitions.

## Materials, components, and machines

| Entry | Status and unlock | Inputs or source | Outputs and users |
| --- | --- | --- | --- |
| Redstone, clay, paper, string, fuel | Reused · survival | Overworld mining, clay deposits, crafted paper, vanilla thread and fuel | Electrical research and circuits, insulators, cable wraps, and fuel-burning systems. |
| Pressed Plates and Workshop Shaft Assembly | Reused proposed Age I content · Workshop Commissioned | Metal Blank in a Mechanical Press, and early shaft assembly crafting | Dynamo, wire, housings, machinery, and shaft connections. |
| Wire Jig | Proposed · Route II-1 | Iron stock, Workshop Hammer during forming, copper plate guides | Unpowered tool for drawing wire. A manual coil option uses wire and iron fittings. |
| Copper Wire | Proposed · Route II-1 | Copper Pressed Plate and a Wire Jig or Winding Station | Contacts, Basic Circuits, cable, meters, and coils. |
| Insulated Cable | Proposed · Route II-1 | Copper Wire wrapped with paper and string | A crafting component for machine wiring and Low-Voltage Cable. |
| Fired Ceramic Tile | Proposed · Route II-1 | Vanilla Brick and Workshop Hammer, or a bulk batch in the Workshop Kiln | Insulating substrate for Basic Circuits, cells, and instrumentation. |
| Circuit Bench | Proposed · Route II-1 | Pressed Plate, Insulated Cable, Fired Ceramic Tile, redstone | Low-voltage workstation for Basic Circuits and later small electrical components. |
| Basic Circuit | Proposed · Route II-3 | Copper Wire, redstone, Fired Ceramic Tile, powered Circuit Bench | Grid commissioning proof and basic electronic control in Age III and beyond. |
| Wound Coil | Proposed · Technology unlock · Electromechanical Drives | Copper Wire and iron fittings at a crafting table or Winding Station | Motor drives, pump actuators, probe heads, and later controls. The manual route avoids a dependency on making the machine first. |
| Winding Station | Proposed · Technology unlock · Electromechanical Drives | Basic Circuit, shaft hardware, coil, plates, electrical power | Draws wire in batches and winds coils for repeated manufacturing. |
| Ore Washer, Washed Ore and Settled Grit | Proposed · Technology unlock · Wet Processing | Raw ore or Ore Concentrate, clean water, low-voltage work | Washed Ore smelts in a Furnace. Settled Grit can supplement aggregate for Mechanized road blocks and repaired refractory casings. |
| Intake Pump and Fluid Pipe | Proposed · Technology unlock · Wet Processing or Steam Services | Copper or iron plates for pipe, plus Wound Coil or vanilla-workable pump parts for the intake | Carries water from a suitable source to washers or boilers. The two branches provide an alternate coil or simple intake recipe if Electromechanical Drives is skipped. |

## Generation, distribution, and storage

| Entry | Status and unlock | Inputs or source | Outputs and users |
| --- | --- | --- | --- |
| Mechanical Dynamo | Proposed · Route II-1 | Workshop Shaft Assembly, Copper Wire, Pressed Plates, and fasteners | Converts Hand Crank or shaft work to low-voltage power. A short integrated reserve supports the first metered job. |
| Hand Crank or Water Wheel and shaft line | Reused proposed Age I content · alternate drive | Crank input or a wheel sited with usable flow. Use Rotary Drives or the II-1 catch-up. | Provides genuine mechanical work to the Dynamo and mechanical machines. |
| Low-Voltage Cable | Proposed · Route II-1 | Insulated Cable and iron fittings | Placeable electrical link from a source to a supported sink. Compatible with the meter and grid accessories. |
| Power Meter | Proposed · Route II-1 | Copper Wire, redstone, and housing | Shows voltage, generation, transfer, and draw. Records a qualifying route under useful load. |
| Lead-Free Cell | Proposed · Technology unlock · Stored Charge | Pressed Plate case, Fired Ceramic Tile, redstone, Copper Wire in Circuit Bench | Rechargeable capacity for Battery Banks and removable equipment or vehicle cells. Assembles empty. |
| Battery Bank and Charging Dock | Proposed · Technology unlock · Stored Charge | Pressed Plate housing, Basic Circuit, cell contacts, and a live supply | The bank adds grid capacity; the dock charges portable cells. |
| Circuit Breaker and Load Priority Relay | Proposed · Technology unlock · Grid Protection | Insulated Cable, Basic Circuit, and metal housing | Isolates unsafe or overloaded segments and allocates constrained throughput deliberately. |
| Electric Drive Motor | Proposed · Technology unlock · Electromechanical Drives | Wound Coil, Basic Circuit, Pressed Plates, Shaft Assembly, low-voltage input | Drives existing Workshop press, Millstone, or shaft network under a load budget. |
| Steam Boiler, Rated Steam Pipe, and Relief Valve | Proposed · Technology unlock · Steam Services | Ceramic and copper structure, water, vanilla burnable fuel | Makes and delivers game steam, buffers small interruptions, and safely vents surplus pressure. |
| Steam Engine | Proposed · Technology unlock · Steam Services | Workshop Shaft Assembly, Pressed Plates, steam supply | Provides sustained mechanical work to Workshop machines or the Mechanical Dynamo. |
| Compact Fuel Generator | Proposed · Technology unlock · Backup Generation | Pressed Plates, Copper Wire, insulated fittings, burnable vanilla fuel | Standalone low-voltage generation for temporary or backup use. |

## Research, instrumentation, and transport

| Entry | Status and unlock | Inputs or source | Outputs and users |
| --- | --- | --- | --- |
| Electrical Fundamentals | Proposed · Route II-1 | Research Bench, Workshop Commissioned, copper Pressed Plate, vanilla redstone | Unlocks starter grid equipment, electronics, and Water Wheel and shaft catch-up recipes. |
| Metered Power and Circuit Production | Proposed · Route II-2 and II-3 | Recorded route draw and completed Basic Circuit job | Evidence for work, electrical branches, and commissioning. |
| Grid Commissioned | Proposed · Route II-4 | Qualifying metered route and completed circuit, evaluated at the Research Bench | Opens Age III while leaving the player with a usable grid and controller stock. |
| Electrical Test Stand | Proposed · Technology unlock · Electrical Instrumentation | Basic Circuit, Power Meter, Pressed Plates, electrical supply, component under test | Tests cells, circuits, and motors; manufactures Probe Heads and generates Load Trace reports. |
| Probe Head and Load Trace | Proposed · Technology unlock · Electrical Instrumentation | Contact and coil for probe; measured component under load for report | Probe serves as a diagnostic or later sensor input. Trace supports elective research. |
| Powered Cart | Proposed · Technology unlock · Local Haulage | Iron frame, Basic Circuit, shaft assembly, removable charged cell, existing rail | Local bulk transport on rail. A hopper loads or unloads a parked cart. |

## Rechargeable tools, armor and field equipment

The Copper-Ceramic Electric set begins the [material equipment progression](tool-and-armor-sets.md). The [industrial product catalog](industrial-products.md) lists site power, water and service variants.

**Portable Power** follows Stored Charge and a completed charging cycle. The Circuit Bench makes a common control board with a Basic Circuit and Wound Coil. Fit it with a Lead-Free Cell socket and a Pressed Plate housing at the Electrical Test Stand. Vanilla tools and charger-independent spares remain useful far from a grid.

| Content | Manufacturing route | Utility and trade-off |
| --- | --- | --- |
| Electric pickaxe, axe, shovel and hoe | Fit interchangeable iron heads and the shared powered grip at the Test Stand. | Select single-block, vein-assist, felling, clearing or tilling profiles as appropriate. Range and charge cost are shown before activation. A depleted grip keeps basic manual use. |
| Electric sword | Fit an iron blade and a protected powered grip. | Optional pulse mode trades charge for a short game-only knockback effect against mobs. |
| Electric helmet, chestplate, leggings and boots | Copper wiring, ceramic tiles and Pressed Plates become four independently serviceable frames with cell sockets. | Helmet powers a lamp, chest distributes charge, leggings assist sprinting and boots soften falls. Each piece works independently. Extra frames increase carrying weight and consume cells when active. |
| Jobsite battery, work light and portable pump | House cells, a Basic Circuit and coil or lamp in the Test Stand's portable fixtures. | Light a site and transfer water or low-voltage power in bounded amounts. Priority cutoffs leave the reserve required for retrieval. |
| Diagnostic probe and portable charger | Add Probe Heads or Insulated Cable to the service frame. | Inspect a cable or charge one compatible cell from a carried pack. Both ends meter charge. |
