# Content catalog · Age I · Workshop

All entries in the main table are implemented. Workshop introduces no electrical storage. [Storage levels](../systems/energy-storage.md) Common ingredients come from vanilla survival. [Workshop walkthrough](../ages/01-workshop.md)

| Entry | Ingredients or source | Result and use |
| --- | --- | --- |
| Workshop Hammer | Iron ingot / stick / iron ingot, with a stick below the first stick. | 64 shaping uses. One use is spent when a blank is taken. |
| Metal Blank · copper and iron | Workshop Hammer and a matching ingot, shapeless. | One blank. Metal variants remain distinct. |
| Hand Crank | Copper ingot / stick, then an iron nugget below the copper. | Mount on the copper press socket and turn by hand. |
| Mechanical Press | Cobblestone / iron ingot / cobblestone, plank / iron nugget / plank, then three cobblestone. | Press pairs with a Hand Crank. The top accepts input and the bottom exposes committed output. |
| Pressed Plate · copper and iron | One matching blank and four accepted crank strokes. | One plate. Iron forms mechanical parts and copper is planned conductor stock. |
| Workshop Shaft Assembly | Iron Pressed Plate, stick and iron nugget, shapeless. | Component for proposed machines including the Electrical Dynamo. |
| Exora Guidebook | Vanilla book and copper ingot, shapeless, with Patchouli installed. | Illustrated playable Workshop pages and informational chapters for each later age. |

## Data packs and balancing

Shaping uses the common iron, copper and wooden-rod tags. Press recipes use exora:pressing and define an ingredient, result stack and work count between 1 and 2,147,483,647. Base IDs are exora:pressing/copper_plate and exora:pressing/iron_plate. Active jobs retain their snapshot when definitions change. Use #exora:metal_blanks and #exora:pressed_plates where a recipe accepts either metal.

The Workshop forms early plates by hand and supports hopper-assisted stocking and collection. Proposed forming, material recovery and other expansion ideas can be revisited when they have a distinct use alongside the new Electrical machinery. [Electrical catalog](02-electrical.md)
