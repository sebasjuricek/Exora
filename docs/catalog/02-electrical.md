# Content catalog · Age II · Electrical

**Phases A and B are implemented.** Unmarked entries and future uses remain proposed. These are the initial entries for the [Electrical specification](../ages/02-electrical.md). Quantities are starting balance targets. Physical devices, available materials and adequate supplies determine what the player can make.

## Materials and components

| Item | Proposed supply and baseline yield | First uses |
| --- | --- | --- |
| Copper Wire · Phase A | Workshop Hammer and Copper Pressed Plate make 2. The Phase B Wire Mill draws 6 from one copper plate for 480 FE. | Local Cable, contacts, coils, circuit traces. |
| Insulated Cable · Phase A | One Copper Wire, one paper and one string make 2. | Cable blocks, battery and machine wiring. |
| Ceramic Insulator · Phase A | Fire vanilla clay into a brick and shape it with the Workshop Hammer. Electric Furnace fires the same clay for 800 FE. | Terminals, maker trays, capacitor cores and fuse housings. |
| Formed Case · Phase B | One Iron Pressed Plate and one iron nugget in the Electric Press produce one case for 960 FE. | Reinforced Cable and Electric Motor. Future battery and pump housings. |
| Contact Strip · Phase B | Electric Press stamps one Copper Pressed Plate into two strips for 960 FE. | Wire Mill, Electronics Workbench and Electrical Contacts. |
| Electrical Contact · Phase B | One Contact Strip and one Copper Wire make two contacts for 320 FE. | Basic Circuit, Capacitor, Control Relay and Fuse Cartridge. Future switches and storage. |
| Wound Coil · Phase B | Two Copper Wire and one iron nugget make one coil for 480 FE. | Electric Motor, capacitors and high-rate power hardware. |
| Capacitor · Phase B | One Ceramic Insulator, one Electrical Contact and one Copper Wire make one capacitor for 640 FE. | Battery Bank, Control Relay, power smoothing on later machines. |
| Basic Circuit · Phase B | One Ceramic Insulator, one Copper Wire, one Electrical Contact and one redstone make one circuit for 800 FE. | Controls, docks, sensors and later machines. |
| Control Relay · Phase B | One Basic Circuit, one Wound Coil and one Electrical Contact make one relay for 1,280 FE. | Fuse Box and Mechanized controllers. |
| Electric Motor · Phase B | Wound Coil, Workshop Shaft Assembly and Formed Case at a crafting table. | Electric Pump and later actuators, motors and machine drives. |
| Ash · Phase B | One Ash per full Coal Generator burn. | Stockpile for the proposed aggregate recipe alongside Tailings. |
| Crushed Copper and Crushed Iron | Ore Crusher from matching raw ore. One raw iron or copper produces two matching crushed items and one Tailings for 960 FE. | Smelt each crushed item to one ingot in a vanilla or Electric Furnace; two ingots per raw ore. |
| Tailings | Ore Crusher secondary output. | Compact construction aggregate with ordinary stone or ash. |

## Blocks and machines

| Block | Suggested recipe resources | Inventory and interfaces |
| --- | --- | --- |
| Dynamo · Phase A | One Shaft Assembly, two Iron Pressed Plates, two Copper Wire, two Ceramic Insulators, one iron nugget. | Front Hand Crank port, rear FE output, reserve and transfer panel. Steam Engine coupling remains proposed. |
| Coal Generator · Phase B | Four Iron Pressed Plates, Workshop Shaft Assembly, Copper Wire, two Ceramic Insulators and a Furnace. | Fuel and ash slots, burn state, work reserve, sided FE export. |
| Local Cable · Phase A | Insulated Cable, one Ceramic Insulator and an iron nugget make 4. | Connected faces and 32 FE/t shared transfer per block. |
| Reinforced Cable · Phase B | Two Insulated Cable, one Copper Pressed Plate, one Ceramic Insulator and a Formed Case make 4. | 128 FE/t shared transfer per block. |
| Electric Press · Phase A | One Shaft Assembly, two Iron Pressed Plates, two Copper Wire, two Ceramic Insulators, one cobblestone. | Blank input, plate output, rear FE port, powered ram and status panel. Phase B adds a fitting slot and two forming recipes. |
| Electric Furnace · Phase B | Furnace, two Iron Pressed Plates, two Ceramic Insulators and two Copper Wire. | Recipe input and output, FE port, temperature indicator. |
| Ore Crusher | Iron plates, Formed Case, Workshop Shaft Assembly, Electric Motor and stone jaw fixture. | Raw ore input, concentrate and tailings outputs, FE connection. |
| Wire Mill · Phase B | Two Iron Pressed Plates, Workshop Shaft Assembly, Contact Strip, Insulated Cable and two Ceramic Insulators. | Copper plate input and wire output, visible roller and FE port. |
| Electronics Workbench · Phase B | Two Copper Wire, Contact Strip, two Ceramic Insulators, paper and an Iron Pressed Plate. | Component inputs, output and simple recipe selector, FE port. |
| Power Meter · Phase B | Copper Wire, vanilla redstone, Ceramic Insulator, iron plate and glass. | Inline side terminals, actual FE flow, one-second average, limit, peak and direction. |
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
| Fuse Cartridge · Phase B | One Ceramic Insulator, Electrical Contact, redstone and iron nugget make one cartridge for 480 FE. | Replacement stock for the proposed Fuse Box. |
| Battery Cell | Formed Case, Capacitor, Ceramic Insulator and Electrical Contact in the Electronics Workbench. | Rechargeable 4,000 FE supply, manufactured empty. |
| Portable Battery | Two empty Battery Cells, Formed Case and Insulated Cable. | 8,000 FE carried power and low-rate local backup through a Charging Dock or compatible port. |
| Rechargeable Work Light | Battery Cell, Basic Circuit, glass and copper parts. | Short-range work light for installation, repairs and outposts. |
| Field Meter | Basic Circuit, Electrical Contact, Ceramic Insulator and Battery Cell. | Local FE test and fault diagnosis. |

The [Engineer’s equipment specification](../ages/02-electrical.md#engineers-equipment--proposed-balance) defines all nine recipes, FE, wear, service and fallback rules. Defer battery backpacks, specialized tools, vehicles, extensive household utilities, large networks and remote orchestration. The current line uses components to make reinforced wiring and higher-order parts. Stockpile motors, capacitors, relays, ash and fuse cartridges for later equipment.
