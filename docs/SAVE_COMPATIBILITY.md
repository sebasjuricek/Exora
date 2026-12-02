# Existing saves

Make a backup before replacing a build that contained the old Electrical starter grid or research blocks. Existing Workshop IDs are retained, including the hammer, blanks, crank, press, plates and shaft assembly.

Presses keep their inventories, recipe snapshot, reserved blank, operator and work count. The old eligibility field is ignored when reading a job. The operator UUID still limits cancellation of a reserved blank. Anyone can craft Workshop recipes, use the machine or collect finished output.

The old Research Bench and Electrical starter grid have been removed from the registries. Removed blocks and items have no replacement. Existing placements, their inventories and FE buffers, and any copies of their items can be discarded by Minecraft when the world loads. Retrieve any recoverable stock with the previous build before updating a world you want to keep. Exora leaves the old exora_workshop.dat file alone. The refactor does not load it or rely on its contents.

Electrical Phase A adds new device IDs, `exora:dynamo` and `exora:electric_press`, and a new `exora:local_cable` implementation. Dynamo FE and Electric Press inventory, reserved stock, energy and progress are saved with the block entities. The earlier Workshop block IDs and stored fields are unchanged. The pre-Workshop-refactor Electrical world format is unsupported.

Electrical Phase B adds `exora:coal_generator`, `exora:electric_furnace`, `exora:wire_mill`, `exora:electronics_workbench`, `exora:reinforced_cable` and `exora:power_meter`, plus their block entities, menus and component items. The generator saves its reserve, fuel and ash inventories, total and remaining burn and pending ash settlement; comparator output is recomputed on load. Processing machines save their shared inventory, stored FE, selected recipe, job result, reserved inputs and spent FE. The meter saves the last successful transfer and peak. Its live 20-tick window starts empty after loading.

An existing Electric Press inventory loads into the expanded three-slot handler with an empty fitting slot. Old jobs have no fitting item and load with an empty addition. Existing menu slot indices 0 (input) and 1 (output) are unchanged; the fitting slot is appended at menu index 38 and handler index 2. Phase A plate recipes, the 640 FE job cost, dynamo values, Local Cable behavior and all Workshop IDs remain unchanged. [Electrical Phase B](ages/02-electrical.md#phase-b-repeat-production)

Patchouli is optional. A guidebook uses a Patchouli-owned item and needs Patchouli on both sides of a multiplayer game.

A disposable world from the old Electrical build opened with the new Workshop. The loader logged removed registry IDs and skipped the old Electrical blocks, block entities and circuit item. Keep a backup if your world uses that build. A saved legacy press job is also exercised by the server tests.
