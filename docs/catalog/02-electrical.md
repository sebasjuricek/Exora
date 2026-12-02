# Content catalog · Age II · Electrical

**Phases A and B are implemented.** Unmarked entries and future uses remain proposed. These are the initial entries for the [Electrical specification](../ages/02-electrical.md). Quantities are starting balance targets. Physical devices, available materials and adequate supplies determine what the player can make.

## Materials and components

| Item | Proposed supply and baseline yield | First uses |
| --- | --- | --- |
| Copper Wire · Phases A and B | Workshop Hammer and Copper Pressed Plate make 2. Wire Mill and a copper plate make 6. | Local Cable, contacts, coils, circuit traces. |
| Insulated Cable · Phase A | One Copper Wire, one paper and one string make 2. | Cable blocks, battery and machine wiring. |
| Ceramic Insulator · Phase A | Fire vanilla clay into a brick and shape it with the Workshop Hammer. Electric Furnace can fire the same clay into bricks. | Terminals, maker trays, capacitor cores and fuse housings. |
| Formed Case · Phase B | Electric Press shapes an Iron Pressed Plate with a vanilla iron nugget as an assembly fitting for 960 FE. | Battery, pump and machine housings. |
| Contact Strip · Phase B | Electric Press stamps one Copper Pressed Plate into two strips for 960 FE. | Relays, portable tool sockets, contacts and fuse stock. |
| Electrical Contact · Phase B | Electronics Workbench uses a Contact Strip and copper wire to make two contacts. | Fuse Box, switches, battery and Basic Circuit. |
| Wound Coil · Phase B | Two Copper Wire and an iron nugget on the Electronics Workbench. | Electric Motor, capacitors and high-rate power hardware. |
| Capacitor · Phase B | Ceramic Insulator, Electrical Contact and Copper Wire on the Electronics Workbench. | Battery Bank, Control Relay, power smoothing on later machines. |
| Basic Circuit · Phase B | Ceramic Insulator, Copper Wire, Electrical Contact and vanilla redstone on the Electronics Workbench. | Controls, docks, sensors and later machines. |
| Control Relay · Phase B | Basic Circuit, Wound Coil and Electrical Contact on the Electronics Workbench. | Fuse Box and Mechanized controllers. |
| Electric Motor · Phase B | Wound Coil, Workshop Shaft Assembly and Formed Case at a crafting table. | Electric Pump and later actuators, motors and machine drives. |
| Ash · Phase B | Coal Generator byproduct, one per completed burn. | Stored byproduct; a vanilla-compatible aggregate use can follow Tailings. |
| Crushed Copper and Crushed Iron | Ore Crusher from matching raw ore. One raw iron or copper produces two matching crushed items and one Tailings for 960 FE. | Smelt each crushed item to one ingot in a vanilla or Electric Furnace; two ingots per raw ore. |
| Tailings | Ore Crusher secondary output. | Compact construction aggregate with ordinary stone or ash. |

Phase B implementation uses 24 FE/t for the Coal Generator, 20 FE/t for the Electric Furnace, 16 FE/t for the Wire Mill and Electronics Workbench, and 128 FE/t for Reinforced Cable and the inline Power Meter. Processing machines reserve exactly one of each matched input, persist spent FE and progress, accept FE only at the rear, take input from the top and expose extraction-only output at the bottom. Workbench matching counts the occupied trays rather than ignoring extras, so a second ingredient of the same type must use another tray. [Electrical specification](../ages/02-electrical.md#phase-b-repeat-production)

## Blocks and machines

| Block | Suggested recipe resources | Inventory and interfaces |
| --- | --- | --- |
| Dynamo · Phase A | One Shaft Assembly, two Iron Pressed Plates, two Copper Wire, two Ceramic Insulators, one iron nugget. | Front Hand Crank port, rear FE output, reserve and transfer panel. Steam Engine coupling remains proposed. |
| Coal Generator · Phase B | Iron plates, Workshop Shaft Assembly, Copper Wire, ceramic and vanilla Furnace. | 24 FE/t, 2,400 FE reserve, coal or charcoal input, ash output, saved burn and rear FE export. |
| Local Cable · Phase A | Insulated Cable, one Ceramic Insulator and an iron nugget make 4. | Connected faces and 32 FE/t shared transfer per block. |
| Reinforced Cable · Phase B | Two Insulated Cable, one Copper Pressed Plate, one Ceramic Insulator and a Formed Case make 4. | 128 FE/t shared transfer per block, compatible with Local Cable. |
| Electric Press · Phase A | One Shaft Assembly, two Iron Pressed Plates, two Copper Wire, two Ceramic Insulators, one cobblestone. | Blank input, plate output, fitting slot, rear FE port, powered ram and status panel. Phase B adds Formed Case and Contact Strip jobs. |
| Electric Furnace · Phase B | Furnace, iron plates, two Ceramic Insulators and Copper Wire. | Vanilla smelting for 800 FE at 20 FE/t; rear FE, top input, bottom output. |
| Ore Crusher | Iron plates, Formed Case, Workshop Shaft Assembly, Electric Motor and stone jaw fixture. | Raw ore input, concentrate and tailings outputs, FE connection. |
| Wire Mill · Phase B | Iron plates, Workshop Shaft Assembly, Contact Strip, insulated cable and ceramic fixture. | One copper plate to six Copper Wire for 480 FE at 16 FE/t; rear FE, top input, bottom output. |
| Electronics Workbench · Phase B | Copper Wire, Contact Strip, a Ceramic Insulator, paper and iron plates. | Four exact-match trays, output, recipe selector, 16 FE/t and 320–960 FE by assembly. |
| Power Meter · Phase B | Copper Wire, vanilla redstone, Ceramic Insulator, iron plate and glass make one. | Horizontal inline pair, 128 FE/t, current flow, 20-tick average, supplying face, last successful reading and peak. |
| Battery Bank | Formed Cases, Capacitors, Basic Circuit and Ceramic Insulators. | Sided FE I/O, optional cell slots, adjustable reserve. |
| Charging Dock | Basic Circuit, Electrical Contact, Formed Case and Copper Wire. | One chargeable item slot with extract rule, FE input. |
| Disconnect Switch | Electrical Contacts, Insulated Cable and vanilla lever. | Face pair and explicit open/closed position. |
| Fuse Box | Formed Case, Control Relay, reinforced terminal components and Fuse Cartridge. | Branch protection, selected limit, trip/reset panel and fuse slot. |
| Steam Boiler | Copper and iron plates, Ceramic Insulators, vanilla Furnace and copper fittings. | Fuel slot, water and steam tanks, manual filling and dedicated fluid ports. |
| Steam Engine | Workshop Shaft Assembly, iron plates, Formed Case and copper fittings. | Steam buffer, mechanical coupling at one face. |
| Steam Pipe | Copper plates, Ceramic Insulators and fasteners; fluid-only and pressure-rated in gameplay. | Visible fluid connection with directional fittings. |
| Water Pipe | Copper plates and iron fasteners. | Transfers water to local appliances or boiler. |
| Relief Valve | Copper and iron fittings, vanilla lever and Ceramic Insulator. | Vents approved game steam, visible open or closed state. |
| Electric Pump | Electric Motor, Formed Case, Copper Wire and glass or iron inlet fitting. | Water intake, fluid output, small inspection buffer and FE input. |

## Handheld and service parts

| Entry | Suggested recipe | Use |
| --- | --- | --- |
| Fuse Cartridge | Ceramic Insulator, Electrical Contact, vanilla redstone and iron nugget in the Electronics Workbench. | Reset or service a tripped Fuse Box. |
| Battery Cell | Formed Case, Capacitor, Ceramic Insulator and Electrical Contact in the Electronics Workbench. | Rechargeable 4,000 FE supply, manufactured empty. |
| Portable Battery | Two empty Battery Cells, Formed Case and Insulated Cable. | 8,000 FE carried power and low-rate local backup through a Charging Dock or compatible port. |
| Rechargeable Work Light | Battery Cell, Basic Circuit, glass and copper parts. | Short-range work light for installation, repairs and outposts. |
| Field Meter | Basic Circuit, Electrical Contact, Ceramic Insulator and Battery Cell. | Local FE test and fault diagnosis. |

The [Engineer’s equipment specification](../ages/02-electrical.md#engineers-equipment--proposed-balance) defines all nine recipes, FE, wear, service and fallback rules. Defer battery backpacks, specialized tools, vehicles, extensive household utilities, large networks and remote orchestration. The catalog uses each new component in a buildable early device before asking the player to produce it in quantity.
