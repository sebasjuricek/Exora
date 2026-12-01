# Existing saves

The Electrical age only adds registry entries. Workshop worlds keep their blocks, items and press jobs, and no existing ID, block state or saved field changed.

**Electrical additions.** The Dynamo, Coal Generator, Battery Bank, Charging Dock, Work Light, Power Meter, Disconnect Switch, Fuse Box, Steam Boiler, Steam Engine, Electric Pump, Steam Pipe, Water Pipe, the five powered stations and the Engineer's set are new IDs. A world that never placed them loads exactly as before. Machine state is stored in each block entity: its inventory, buffer, job snapshot and progress. A removed machine drops its inventory and returns a reserved job's inputs, so removing an Electrical machine cannot duplicate or strand stock. Cable runs store no charge, so splitting or reloading a run cannot create energy.

**Recipe format.** `exora:pressing` gained an optional `energy` field. Files that predate it still load and default to 640 FE, which is why the existing Workshop pressing recipes needed no change. The three new recipe types (`exora:crushing`, `exora:winding`, `exora:assembling`) are additive.

**Item charge.** Charge and wear live in each stack's custom data under stable keys. A piece made before this release has no charge and reports 0 FE, which is the same state as a freshly crafted piece.

Make a backup before replacing a build that contained the old Electrical starter grid or research blocks. Existing Workshop IDs are retained, including the hammer, blanks, crank, press, plates and shaft assembly.

Presses keep their inventories, recipe snapshot, reserved blank, operator and work count. The old eligibility field is ignored when reading a job. The operator UUID still limits cancellation of a reserved blank. Anyone can craft Workshop recipes, use the machine or collect finished output.

The old Research Bench and Electrical starter grid have been removed from the registries. Removed blocks and items have no replacement. Existing placements, their inventories and FE buffers, and any copies of their items can be discarded by Minecraft when the world loads. Retrieve any recoverable stock with the previous build before updating a world you want to keep. Exora leaves the old exora_workshop.dat file alone. The refactor does not load it or rely on its contents.

Patchouli is optional. A guidebook uses a Patchouli-owned item and needs Patchouli on both sides of a multiplayer game.

A disposable world from the old Electrical build opened with the new Workshop. The loader logged removed registry IDs and skipped the old Electrical blocks, block entities and circuit item. Keep a backup if your world uses that build. A saved legacy press job is also exercised by the server tests.
