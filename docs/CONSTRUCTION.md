# Engineering and construction

[II-F3 guidance](PROGRESSION.md#ii-f3--construction-guidance), [II-F4 setter](PROGRESSION.md#ii-f4--assisted-construction) and the [builder under the current III-B7 grouping](PROGRESSION.md#iii-b7--construction-automation) are planned. Preserve the [manual furnace](MECHANIZED.md#form-the-industrial-furnace) and its existing validation.

**Target experience.** Open the free Plans action from Exora's built-in inventory control or a rebindable key. Choose *Industrial Furnace*, pin its front against the aisle and rotate the translucent footprint. The panel says **12 cells · 9 casings · 1 hatch · 1 controller · 1 item port**. Select *Recover slag* and watch the bill change to eight casings and two ports. Build by hand, with a charged tool or later with a builder. No guide mod, consumable blueprint, FE, XP or discovery flag is required to inspect any plan.

## One plan, three ways to build

1. **Inspect.** A pocket model shows size, purpose, controller, accepted power faces, clearance and the next recipe. Pin, rotate in quarter turns, flip between full, one layer, cutaway and faults only. Allow stepping by keyboard. Display front arrow, local left/right, world direction, layer/total and cell number even with effects off. Keep speculative placement client-side. The server only quotes loaded, authorized cells in reach.
2. **Prepare.** For each variant show total, correct in place, needed, available here, reserved elsewhere and short. Count actual items after alternatives are selected. An unknown or hidden cell prevents a definitive quote. Shift from aggregate to the next cell, display its accepted substitutions, highlight the appropriate face, and pin a shopping list. Show the next missing part first. Offer **Collect here** at a connected desk and **Send kit** for a designated crate. List craft batches, surplus and remaining hand work on demand. Pinning alone never reserves stock.
3. **Place manually.** Place ordinary blocks in any valid order, even without an active plan. Bring up the same inspection from a controller or held matching part. Skip correct cells. Tell the player what to turn, move or load. The controller validates independently of the ghost before enabling ports. On breaking a wall, pause and show the affected job and exact repair. Never auto-consume a repair part.
4. **Place with the Electrical setter.** Use the [ordinary dock and dry bill](MECHANIZED.md#first-builds). Tap for one reachable cell. Hold to step through the chosen layer in support order, with a visible next outline and a release-to-stop control. Trial 40 FE per successful placement, one cell every four ticks, using a 4,000 FE tool. Nine casings cost nine items and 360 FE. If only six casings are available, pause with three still needed. Show remaining charge and placements for the current material. A second alignment mode turns an authorized empty, disconnected fitting in place for a displayed 10 FE trial cost. Tune cost and pace after measuring time saved and recovery. Never empty or rotate an active controller.
5. **Delegate.** A [builder](ROBOTICS.md) takes one confirmed plan instance, allowed cells and named supply bin. Require the same checks and actual materials per cell. Let the player finish manually mid-job. The next validation skips the finished cells. A robot cannot be required to construct its own dock.

## Make the diagram the rule

Store one versioned shape with an anchor, legal rotations, bounds and stable local coordinates. Each cell names an allowed state or tag, orientation transform, variant, material count, support order, port direction, occupancy or mandatory clearance and a short instruction. A decorative gap is unconstrained unless declared clear. Validate IDs, duplicate coordinates, substitutions, frame bounds, cycles and required controller count. Start with a concrete furnace definition. Use a second tower or turbine plan to prove the format before generalizing it.

From the aisle, `x` increases to the viewer's right, `y` up and `z` into the machine. The anchor is the lower front controller. Rotate positions **and** normals. Keep the furnace's familiar cell numbers while stepping through horizontal layers.

~~~text
                    Front row                 Back row
Upper layer    4 casing  5 casing  6 option    10 casing  11 casing  12 casing
Lower layer    1 fuel    2 control 3 item       7 casing   8 casing   9 casing
~~~

A wrong fitting at 6 should say “Upper front right · turn the item port toward the aisle, or fit a casing.” A second controller claiming the rear row should outline the overlap on both. Apply distinct shape, text and tone to correct, missing, wrong part, wrong direction, obstructed, contested, denied and unknown. Never show concealed inventory or protected owner identity. If ghost rendering is unavailable, the numbered list and layer diagrams remain sufficient.

## Server-side placement and recovery

- Pinning records a dimension, anchor, facing, variant and plan revision. A confirmed operation also binds the operator, tool or dock identity, supply source and expected step. Invalidate on changed plan, tool swap, rotation, dimension change or expired authorization.
- Before a powered run check the occupied bounds and legal footprint. For each step recheck loaded state, support, protection, reach or dock area, entity collision, replaceability, selected component, FE and placement rules. Only place into a permitted empty target. Never mine, void fluids, break a container or silently replace a player's work. Pause at the first obstruction and point to it.
- Stage one exact item and the FE locally under guard, execute ordinary placement with its normal permission hooks and verify the resulting state. Finalize the debit once. A clean denial restores both. If a callback leaves an ambiguous world change, stop and reconcile the recorded step before refund or retry. Never overwrite a concurrent edit to roll back a layer. Disconnection leaves completed blocks in the world.
- Derive ghost, bill, server match, in-panel instructions, guide diagrams and export tests from identical cells. Invalidate affected owners on changes. Require a single formed owner and fresh bindings before routing. Missing chunks suspend actions. Recognize a correct manual structure with no active plan.

**Proof.** Assemble both furnace variants facing all four directions, manually and powered. Compare material and FE deltas. Interrupt at the last cell, deny a placement across a claim, move the tool, reload a changed plan, add a competing player and unload a rear chunk. Rebuild a reversed rotor in the [four-layer hall](PETROLEUM.md#c6--power-district) with motion disabled. Every route must converge on the same operable state or a specific recoverable fault.
