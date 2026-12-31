# Engineering and construction

[II-F3 guidance](PROGRESSION.md#ii-f3--construction-guidance) and the [II-F4 Setter](PROGRESSION.md#ii-f4--assisted-construction) cover the [Industrial Furnace](MECHANIZED.md#form-the-industrial-furnace). The first furnace needs no steel, powered tool, guide mod, blueprint or discovery flag. A [shared builder](ROBOTICS.md#teach-by-doing) remains future work.

## One plan, three ways to build

1. **Inspect for free.** Aim at the floor under the lower controller or at an existing controller. Press **K** (rebindable), choose **Plans** in survival inventory or open Plans over the furnace panel. An empty sight line starts three blocks ahead. Rotate the front toward the aisle. **Aim here** retargets an existing drawing. Choose **Standard** for nine Refractory Casings, a Fuel Hatch, a Furnace Controller and an Item Port. Switch to **Recover slag** for eight casings and two ports.
2. **Read the [bill](images/construction/bill.png).** All is the total. In counts parts at their correct positions including fittings to turn. Get is outstanding, Bag counts plain stacks in your hotbar and backpack, and Gap is the shortfall. A question mark defers the count until the site loads. No stock is reserved. Click a cell or step with left and right. Next fault follows support order. Check the aisle arrow, world direction, layer, number, coordinates and instruction. Cycle all, lower, upper, cutaway or faults. Only single-layer views limit assisted work.
3. **Build by hand.** Pin a [local drawing](images/construction/preview.png) or just place ordinary parts. Stand in the aisle so the fittings face you. Replace wrong parts by hand. Inspect the indicated cell before repairing an interrupted batch. Breaking a wall leaves the controller job paused. Remove the drawing with **Unpin**. Re-pin after leaving the world or changing dimension. The furnace checks itself independently.
4. **Assist with a Setter.** In a crafting table put the Iron Pressed Plate above the Electric Motor and an empty Battery Cell below it. Put the Workshop Shaft Assembly on the left and Basic Circuit on the right. [Charge on a Level I dock](images/construction/charging.png). Each placement uses one plain inventory part and 40 FE. Tap Use for one outlined cell or hold to repeat. Release to stop. Sneak-use to turn a disconnected hatch or port for 10 FE without another part. The Setter cannot rotate a controller, empty a container, void fluids or clear blocks. Move closer or fix the indicated fault, then resume. A full 4,000 FE covers 100 placements. One complete furnace takes 480 FE. The four-tick minimum, capacity and costs are trial balance values.
5. **Future delegation.** A supervised builder could take one confirmed layer and a named supply bin. A connected desk could offer **Collect here**, **Send kit**, reservations, batches and surplus. These are outside Electrical. Keep manual completion possible between steps. Bind a confirmed plan, revision, allowed cells and supply source to each operation. Return surplus on cancellation. A builder must never be required for its own dock.

**Repair the installed wall.** Open the panel from any working fitting. Use P for the cell map. Choose **Plans** above the panel to open the controller's actual site, even after turning away. A paid recovery batch still requests a second Item Port when cell 6 is missing. Pin the [repair drawing](images/foundry/repair.png). Supply one port and 40 FE in the Setter or place it by hand. The shutter resolves into a chute on formation. The controller keeps the paid balance. A port fitted late cannot add slag to the current heat.

## Make the diagram the rule

The versioned [FurnacePlan](../src/main/java/exora/industry/FurnacePlan.java) supplies both [formation](../src/main/java/exora/industry/FurnaceStructure.java) and [preview](../src/main/java/exora/industry/client/ConstructionPlans.java). It defines the two bills, bounds, four horizontal orientations and a stable support order. Place the lower rear, lower front, upper rear and upper front in that order. Each cell takes one item. Installed controllers infer the variant at cell 6. Keep one definition per structure until a second example demonstrates which fields are shared. For later shapes validate unique coordinates and IDs, support order, controller count, allowed substitutions, orientation transforms and explicit clearance. Decorative gaps remain unconstrained.

From the aisle, `x` increases to the viewer's right, `y` up and `z` into the machine. The anchor is the lower front controller. Rotate positions **and** normals. Keep the furnace's familiar cell numbers while stepping through horizontal layers.

~~~text
                    Front row                 Back row
Upper layer    4 casing  5 casing  6 option    10 casing  11 casing  12 casing
Lower layer    1 fuel    2 control 3 item       7 casing   8 casing   9 casing
~~~

The preview distinguishes a missing part (+), incorrect part (x), reversed fitting (>), shared wall (#), obstruction or boundary (!) and unloaded cell (?). Correct cells carry a check mark. A second formed controller cannot share the rear wall. No inventory or owner identity is exposed.

## Server-side placement and recovery

- [SetterActions](../src/main/java/exora/industry/SetterActions.java) issues a short-lived single-use grant tied to the player, physical hand stack, slot and dimension. Each request identifies one revision, position, variant, facing, layer, expected cell and charge. The server recomputes the next cell. It holds no job across requests. A client can have one stroke in flight when Use is released.
- [ConstructionWork](../src/main/java/exora/industry/ConstructionWork.java) checks loaded bounds, conflicts, reach, permission, player state, support, collision, plain inventory stock, FE and the fitting. It fires right-click and cancellable block-place hooks. It rechecks the held tool, charge and exact source stack after permission callbacks. Only an accepted placement settles the price. A clean denial restores the cell with no debit. A callback editing the cell stops work without rolling back unrelated changes.
- [ConstructionTest](../src/gameTest/java/exora/industry/ConstructionTest.java) exercises both variants and all four fronts, charges, replay, swapped tools, inventory movement, competing players, veto, reach, unloaded chunks and alignment. [FoundryTest](../src/gameTest/java/exora/industry/FoundryTest.java) exercises the existing chamber and port ownership.

## Client fixture

The [fixture](../src/gameTest/java/exora/client/ConstructionStudy.java) supplies recipe ingredients and metered energy in a marked disposable world under `run/construction`. It places crafted finishes, installs utilities, fills five buckets, charges the Setter, forms a [standard furnace by hand](images/construction/manual.png), diagnoses a wrong port and stops after eleven assisted placements. Restart with the same world. Re-pin at the [last cell](images/construction/restart.png) and verify the [slag configuration](images/construction/slag.png), 3,520 FE, no spare parts and the original water. Optional book checks run if Patchouli is present.

~~~sh
python -B art/construction/generate.py --check
./gradlew runClient -PconstructionStudy=capture -PwithoutGeckoLib
./gradlew runClient -PconstructionStudy=restore -PwithJei -PwithPatchouli
python -B art/electrical/encode.py --construction
~~~

[Inventory and tool state](images/construction/inventory.png) · [JEI crafting](images/construction/jei.png) · [Guidebook](images/construction/guide-3.png)

The [review clip](images/construction/motion.mp4) uses 156 client frames at 20 fps. The encoder mixes the original Setter sound at the scripted stroke times. Screenshots and frames land under `run/construction/studies`. The video goes to `build/construction.mp4`. No capture code ships in the mod.
