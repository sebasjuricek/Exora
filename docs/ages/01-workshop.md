# Age I · Workshop

**Status** — The manual crafting and mechanical press line is playable. Start with vanilla mining, smelting and a crafting table. Shape a blank, stamp a plate and make a mechanical assembly that can supply larger machines. [Recipes](../catalog/01-workshop.md) · [Machine interaction standard](../systems/machine-interaction.md)

Workshop has no Exora electrical storage. Hand work and physical stock carry the first manufacturing steps. Electrical introduces [Level I](../systems/energy-storage.md).

## From ingot to plate

1. Use two iron ingots and two sticks to craft a Workshop Hammer. Use it in the grid with one copper or iron ingot to make the corresponding Metal Blank. The hammer remains in the grid until its 64th use.
2. Craft a Mechanical Press and Hand Crank. Place the press with its copper socket reachable, and use the crank item on that face. The crank turns the mounted shaft and the ram follows each accepted stroke.
3. Use an empty hand on the press to see input, output and job status. Insert a blank in the input slot, or use a stack of blanks directly on the frame. Turn the crank four times. Further strokes on an empty or stalled press do not store work.
4. Take the finished plate from the output slot. Use an Iron Pressed Plate, stick and iron nugget in a crafting grid to make a Workshop Shaft Assembly. Use it in Electrical machinery and as the handle assembly in each Engineer’s tool.

A blank changes into its matching plate and retains its saved job through interruptions. If the output fills or holds the wrong type, the finished job waits. Remove output manually or with a hopper below to let it settle. The person who started the job can cancel and recover the reserved blank. Other players can turn the crank, load the machine and collect finished plates.

## Controls and troubleshooting

| Message or condition | What to do |
| --- | --- |
| Load a Metal Blank | Put a valid blank in the input. Hoppers feed from above. |
| Mount crank on copper socket | Place the crank on the press's copper face. |
| Paused by redstone | Remove the neighboring redstone signal to resume strokes. |
| Output blocked | Empty the output slot or create room below. |
| Cancel and recover blank | Use the menu action as the job starter. Queued input remains in its own slot. |
| Move the press | Mine it with a pickaxe. Pick up the press, detached crank, queued stock, reserved blank and finished plates. |

Sneak-use with an empty hand unloads queued input. Once the queue is empty it can recover the reserved blank for the job starter. A comparator reads committed output fullness. Hoppers leave the crank under player control.

## Guide and testing

Craft the optional Exora Guidebook from a book and copper ingot with Patchouli installed. The Workshop chapter has the hand recipes and a press illustration. JEI lists the vanilla crafting recipes as well as both pressing recipes, accessible from the press progress indicator.

The server suite covers unrestricted crafting, hammer wear, press mounting, direct and menu loading, shared operation, owner-only cancellation, a full output, hopper recovery, block-entity reload and dismantling. [Existing saves](../SAVE_COMPATIBILITY.md)
