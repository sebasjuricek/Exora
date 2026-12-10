# Content catalog · Age II · Electrical

**Phases A–F are implemented.** Unmarked future uses remain proposed. Quantities are the current baseline for the [Electrical specification](../ages/02-electrical.md). Physical devices, available materials and adequate supplies determine what the player can make.


The shipped cells, packs, banks and docks form Level I of the [storage hierarchy](../systems/energy-storage.md). Higher ratings are proposed in later ages.

## Materials and components

| Item | Proposed supply and baseline yield | First uses |
| --- | --- | --- |
| Copper Wire · Phase A | Workshop Hammer and Copper Pressed Plate make 2. The Phase B Wire Mill draws 6 from one copper plate for 480 FE. | Local Cable, contacts, coils, circuit traces. |
| Insulated Cable · Phase A | One Copper Wire, one paper and one string make 2. | Cable blocks, battery and machine wiring. |
| Ceramic Insulator · Phase A | Fire vanilla clay into a brick and shape it with the Workshop Hammer. Electric Furnace fires the same clay for 800 FE. | Terminals, maker trays, capacitor cores and fuse housings. |
| Formed Case · Phase B | One Iron Pressed Plate and one iron nugget in the Electric Press produce one case for 960 FE. | Reinforced Cable, Electric Motor, Battery Bank, Battery Cell and Portable Battery. Future pump housings. |
| Contact Strip · Phase B | Electric Press stamps one Copper Pressed Plate into two strips for 960 FE. | Wire Mill, Electronics Workbench and Electrical Contacts. |
| Electrical Contact · Phase B | One Contact Strip and one Copper Wire make two contacts for 320 FE. | Basic Circuit, Capacitor, Control Relay, Fuse Cartridge, Disconnect Switch, Charging Dock, Battery Cell and Field Meter. |
| Wound Coil · Phase B | Two Copper Wire and one iron nugget make one coil for 480 FE. | Electric Motor, capacitors and high-rate power hardware. |
| Capacitor · Phase B | One Ceramic Insulator, one Electrical Contact and one Copper Wire make one capacitor for 640 FE. | Battery Bank, Battery Cell and power smoothing on later machines. |
| Basic Circuit · Phase B | One Ceramic Insulator, one Copper Wire, one Electrical Contact and one redstone make one circuit for 800 FE. | Controls, docks, sensors and later machines. |
| Control Relay · Phase B | One Basic Circuit, one Wound Coil and one Electrical Contact make one relay for 1,280 FE. | Fuse Box and Mechanized controllers. |
| Electric Motor · Phase B | Wound Coil, Workshop Shaft Assembly and Formed Case at a crafting table. | Electric Pump and later actuators, motors and machine drives. |
| Ash · Phase B | One Ash per full Coal Generator burn. | Four Ash and one cobblestone make four Ash Aggregate blocks. |
| Crushed Copper and Crushed Iron · Phase D | Ore Crusher from matching raw ore. One raw iron or copper produces two matching crushed items and one Tailings for 960 FE. | Smelt each crushed item to one ingot in a vanilla or Electric Furnace; two ingots per raw ore. |
| Tailings · Phase D | Ore Crusher secondary output. | Four Tailings and one cobblestone make four Tailings Aggregate blocks. |

## Blocks and machines

| Block | Suggested recipe resources | Inventory and interfaces |
| --- | --- | --- |
| Dynamo · Phase A | One Shaft Assembly, two Iron Pressed Plates, two Copper Wire, two Ceramic Insulators, one iron nugget. | Front Hand Crank port, rear FE output, reserve and transfer panel. An aligned Steam Engine raises the rear rating to 64 FE/t. |
| Coal Generator · Phase B | Four Iron Pressed Plates, Workshop Shaft Assembly, Copper Wire, two Ceramic Insulators and a Furnace. | Fuel and ash slots, burn state, work reserve, sided FE export. |
| Local Cable · Phase A | Insulated Cable, one Ceramic Insulator and an iron nugget make 4. | Connected faces and 32 FE/t shared transfer per block. |
| Reinforced Cable · Phase B | Two Insulated Cable, one Copper Pressed Plate, one Ceramic Insulator and a Formed Case make 4. | 128 FE/t shared transfer per block. |
| Electric Press · Phase A | One Shaft Assembly, two Iron Pressed Plates, two Copper Wire, two Ceramic Insulators, one cobblestone. | Blank input, plate output, rear FE port, powered ram and status panel. Phase B adds a fitting slot and two forming recipes. |
| Electric Furnace · Phase B | Furnace, two Iron Pressed Plates, two Ceramic Insulators and two Copper Wire. | Recipe input and output, FE port, temperature indicator. |
| Ore Crusher · Phase D | Iron plates, Formed Case, Workshop Shaft Assembly, Electric Motor and stone jaw fixture. | Raw ore input, concentrate and tailings outputs, FE connection. |
| Wire Mill · Phase B | Two Iron Pressed Plates, Workshop Shaft Assembly, Contact Strip, Insulated Cable and two Ceramic Insulators. | Copper plate input and wire output, visible roller and FE port. |
| Electronics Workbench · Phase B | Two Copper Wire, Contact Strip, two Ceramic Insulators, paper and an Iron Pressed Plate. | Component inputs, output and simple recipe selector, FE port. |
| Power Meter · Phase B | Copper Wire, vanilla redstone, Ceramic Insulator, iron plate and glass. | Inline side terminals, actual FE flow, one-second average, limit, peak and direction. |
| Battery Bank · Phase C | Two Formed Cases, two Capacitors, Basic Circuit and two Ceramic Insulators. | Two reversible side terminals, two cell or pack trays, adjustable reserve. 32,000 FE and 64 FE/t shared. |
| Charging Dock · Phase C | Basic Circuit, Electrical Contact, Formed Case and Copper Wire. | One chargeable item slot, rear FE input or supply, 32 FE/t charging with configurable hopper retrieval. |
| Disconnect Switch · Phase C | Two Electrical Contacts, one Insulated Cable and a vanilla lever. | Face pair and explicit open/closed position. |
| Fuse Box · Phase C | Formed Case, Control Relay, two Reinforced Cables and one Ceramic Insulator. Fit a separate Fuse Cartridge to arm the box. | Side terminals, adjustable demand threshold and delay, persistent trip, fuse slot and reset. |
| Steam Boiler · Phase D | Copper and iron plates, Ceramic Insulators, vanilla Furnace and copper fittings. | Fuel slot, water and steam tanks, manual filling and dedicated fluid ports. |
| Steam Engine · Phase D | Workshop Shaft Assembly, iron plates, Formed Case and copper fittings. | Steam buffer, mechanical coupling at one face. |
| Steam Pipe · Phase D | Copper plates, Ceramic Insulators and fasteners; fluid-only and pressure-rated in gameplay. | Visible fluid connection with directional fittings. |
| Water Pipe · Phase D | Copper plates and iron fasteners. | Transfers water to local appliances or boiler. |
| Relief Valve · Phase D | Copper and iron fittings, vanilla lever and Ceramic Insulator. | Vents approved game steam, visible open or closed state. |
| Electric Pump · Phase D | Electric Motor, Formed Case, Copper Wire and glass or iron inlet fitting. | Water intake, fluid output, small inspection buffer and FE input. |
| Water Storage Tank · Phase F | Four Iron Pressed Plates, two Copper Pressed Plates, Formed Case, glass pane and Water Pipe. | 8,000 mB, rear inlet, bottom outlet, bucket service, sight glass and comparator. |
| Electrical Status Indicator · Phase F | Iron Pressed Plate, Ceramic Insulator, Electrical Contact, redstone dust and glass pane. | Shows FE availability, adjacent machine operation or rear redstone input. |

### Industrial construction

| Block | Crafting ingredients | Yield |
| --- | --- | --- |
| Iron Casing | Four Iron Pressed Plates and one iron nugget. | 8 |
| Copper Panel | Four Copper Pressed Plates and one iron nugget. | 8 |
| Metal Grating | Two Iron Pressed Plates, two iron bars and one iron nugget. | 6 |
| Ash Aggregate | Four Ash and one cobblestone. | 4 |
| Tailings Aggregate · Phase D | Four Tailings and one cobblestone. | 4 |
| Industrial Flooring | Four Tailings Aggregate and one Iron Pressed Plate. | 4 |

## Phase D ports and crafting quantities

The Boiler uses two copper plates, four iron plates, a Ceramic Insulator, a furnace and a Water Pipe. The Engine uses three iron plates, a copper plate, a shaft assembly, a Formed Case and a Steam Pipe. Each pipe pattern produces eight blocks. The Pump needs two Formed Cases, an Electric Motor, Copper Wire and glass. The Crusher needs two iron plates, two shaft assemblies, a Formed Case, an Electric Motor, two cobblestone and one iron ingot.

The Boiler has a rear water inlet, top steam outlet and front fuel service. The Engine accepts steam at the top and drives a matching front shaft. The Pump takes water from the source below, exports it above and accepts FE at the rear. A Relief Valve vents from a rear steam inlet when opened. A Crusher draws FE at the rear, takes raw ore above and exposes crushed stock and tailings below.

## Handheld and service parts

| Entry | Suggested recipe | Use |
| --- | --- | --- |
| Fuse Cartridge · Phase B | One Ceramic Insulator, Electrical Contact, redstone and iron nugget make one cartridge for 480 FE. | Replacement stock for the Fuse Box. |
| Battery Cell · Phase C | Formed Case, Capacitor, Ceramic Insulator and Electrical Contact in the Electronics Workbench for 960 FE. | Rechargeable 4,000 FE supply, manufactured empty. |
| Portable Battery · Phase C | Two empty Battery Cells, Formed Case and Insulated Cable. | 8,000 FE carried power and low-rate local backup through a Charging Dock or compatible port. |
| Rechargeable Work Light · Phase C | One empty Battery Cell, Basic Circuit, glass and a Copper Pressed Plate. | 20-second level-12 light beacon for 200 FE per placement. |
| Field Meter · Phase C | Basic Circuit, Electrical Contact, Ceramic Insulator, glass and one empty Battery Cell. | Local FE test and fault diagnosis at 20 FE per successful reading. |
| Engineer Tool Head / Armor Panel · Phase E | Press two Iron Pressed Plates with a Contact Strip for a head or a Ceramic Insulator for a panel, 960 FE. | Shared fittings for tools and armor. |
| Engineer Drive · Phase E | Assemble an Electric Motor, Basic Circuit, two Copper Wire and one empty Battery Cell at the Electronics Workbench for 1,280 FE. | One drive per finished piece. |
| Engineer’s equipment · Phase E | Assemble a drive, head and Workshop Shaft Assembly for a tool. Armor uses a drive, leather and two to four panels. | Five conventional tools and four independently powered armor pieces. |
| Workbench service · Phase E | Select Equipment Service and load one worn piece, one Contact Strip and one Iron Pressed Plate. | 640 FE restores capacity and preserves charge and fittings. |

The [Engineer’s equipment specification](../ages/02-electrical.md#engineers-equipment) defines all nine recipes, FE, wear, service and fallback rules. Defer battery backpacks, specialized tools, vehicles, extensive household utilities, large networks and remote orchestration. The current line uses components to make reinforced wiring and higher-order parts. Motors power Engineer Drives. Capacitors, relays and fuse cartridges support the first storage and branch protection line.
