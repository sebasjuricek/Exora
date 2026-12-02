# Existing saves

Make a backup before replacing a build that contained the old Electrical starter grid or research blocks. Existing Workshop IDs are retained, including the hammer, blanks, crank, press, plates and shaft assembly.

Presses keep their inventories, recipe snapshot, reserved blank, operator and work count. The old eligibility field is ignored when reading a job. The operator UUID still limits cancellation of a reserved blank. Anyone can craft Workshop recipes, use the machine or collect finished output.

The old Research Bench and Electrical starter grid have been removed from the registries. Removed blocks and items have no replacement. Existing placements, their inventories and FE buffers, and any copies of their items can be discarded by Minecraft when the world loads. Retrieve any recoverable stock with the previous build before updating a world you want to keep. Exora leaves the old exora_workshop.dat file alone. The refactor does not load it or rely on its contents.

Electrical Phase A adds new device IDs, `exora:dynamo` and `exora:electric_press`, and a new `exora:local_cable` implementation. Dynamo FE and Electric Press inventory, reserved stock, energy and progress are saved with the block entities. The earlier Workshop block IDs and stored fields are unchanged. The pre-Workshop-refactor Electrical world format is unsupported.

Phase B extends the Electric Press inventory with a fitting slot. Phase A input and output slot IDs and in-flight blank, output, energy and progress fields retain their meaning. The new slot loads empty for older presses. Coal burn time and reserve, manufacturing orders and workbench selection, and the meter’s last reading and peak are saved on their respective blocks. Cable transfer and recent meter averages reset on reload.

Patchouli is optional. A guidebook uses a Patchouli-owned item and needs Patchouli on both sides of a multiplayer game.

A disposable world from the old Electrical build opened with the new Workshop. The loader logged removed registry IDs and skipped the old Electrical blocks, block entities and circuit item. Keep a backup if your world uses that build. A saved legacy press job is also exercised by the server tests.
