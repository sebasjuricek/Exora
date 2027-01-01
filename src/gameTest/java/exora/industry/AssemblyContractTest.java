package exora.industry;

import exora.core.Exora;
import exora.materials.FoundryMaterials;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AssemblyContractTest {
    /** Configure an unobserved station in the isolated client study through the normal revision check. */
    public static void select(FoundryEntity bench, ResourceLocation id) {
        var view = bench.assemblyView();
        if (!view.recipe().orElseThrow().equals(id) && !bench.selectAssembly(view.instance(), view.revision(), id))
            throw new AssertionError("Selection " + id);
    }

    private static FoundryEntity bench(GameTestHelper h) {
        var pos = h.absolutePos(new BlockPos(1, 1, 1));
        h.getLevel().setBlockAndUpdate(pos, FoundryKind.BENCH.block().defaultBlockState());
        return (FoundryEntity) h.getLevel().getBlockEntity(pos);
    }

    private static AssemblyMenu open(FoundryEntity machine, Player player) {
        player.setPos(Vec3.atCenterOf(machine.getBlockPos()));
        var menu = (AssemblyMenu) machine.createMenu(3, player.getInventory(), player);
        player.containerMenu = menu;
        return menu;
    }

    // Snapshot the installed bills independently of the runtime recipe reader.
    private static final String DEFAULTS = """
            01_steel_frame 2880 1 4*#c:rods/steel 2*iron_pressed_plate
            02_linear_actuator 3840 1 1*#c:rods/steel 1*workshop_shaft_assembly 1*iron_pressed_plate 2*copper_wire
            03_control_assembly 2880 1 1*basic_circuit 1*control_relay 2*copper_wire 1*#c:ingots/steel
            04_drivetrain_assembly 4800 1 1*driven_axle 1*electric_motor 1*wound_coil 1*#c:rods/steel
            blend_drum 2880 1 1*journal_bearing 1*steel_frame 1*electric_motor 1*control_assembly
            bulk_head 2880 1 1*conversion_liner 1*journal_bearing 1*linear_actuator
            compression_block 4800 1 2*conversion_liner 1*drivetrain_assembly 2*seal_ring 1*steel_frame
            field_engine 2880 1 1*steel_frame 1*electric_motor 2*wound_coil 1*basic_circuit
            field_still 2880 1 2*steel_frame 1*control_assembly 1*electric_motor 3*iron_pressed_plate
            fractionating_tower 5760 1 3*steel_frame 2*seal_ring 1*control_assembly 2*lined_case
            fuel_service_port 2880 1 1*seal_ring 1*lined_case 1*basic_circuit 1*minecraft:glass
            gas_dresser 2880 1 1*journal_bearing 1*electric_motor 2*ceramic_insulator 1*control_assembly
            gas_engine 2880 1 2*journal_bearing 1*drivetrain_assembly 1*control_assembly 3*wound_coil
            gas_turbine_hall 5760 1 4*steel_frame 2*control_assembly 6*wound_coil 2*lined_case
            grease_mill 2880 1 1*steel_frame 1*electric_motor 2*iron_pressed_plate 1*basic_circuit
            header_pipe 1920 16 16*line_pipe 2*seal_ring 1*iron_pressed_plate
            journal_bearing 1920 2 2*bearing_grease 2*steel_rod 1*formed_case
            level_ii_battery_cell 1920 1 1*formed_case 1*ceramic_insulator 2*electrical_contact 1*polymer
            load_governor 2880 1 2*industrial_meter 1*control_assembly 2*capacitor 1*lined_case
            materials_processor 2880 1 1*steel_frame 1*basic_circuit 1*electric_motor 2*iron_pressed_plate
            motor_generator 2880 1 1*drivetrain_assembly 1*lined_case 1*control_assembly 3*wound_coil
            pumpjack 2880 1 1*steel_frame 1*linear_actuator 1*control_assembly 1*drivetrain_assembly
            residue_converter 5760 1 1*compression_block 2*steel_frame 1*control_assembly 2*lined_case
            separator 2880 1 2*journal_bearing 1*drivetrain_assembly 1*steel_frame 1*control_assembly
            station_diesel 5760 1 1*compression_block 2*steel_frame 1*control_assembly 4*wound_coil
            storage_silo 2880 1 2*steel_frame 2*seal_ring 1*minecraft:glass 1*control_assembly
            transfer_station 2880 1 1*journal_bearing 1*electric_motor 1*basic_circuit 2*iron_pressed_plate
            tray_bundle 2880 2 2*metal_grating 2*seal_ring 2*lined_case
            turbine_rotor 5760 1 2*carbon_insert 2*driven_axle 2*journal_bearing 4*steel_rod
            """;

    @GameTest(template = "steam_works_rig", timeoutTicks = 146)
    public static void allLoadedLotsPayAndReturn(GameTestHelper h) {
        var level = h.getLevel();
        var catalog = FoundryRecipe.choices(level.getRecipeManager(), FoundryKind.BENCH);
        var search = new AssemblySearch(catalog);
        var relay = search.find("ReLaY");
        h.assertTrue(catalog.size() == 29 && relay.size() == 1
                && relay.getFirst().value().result().is(FoundryMaterials.CONTROL_ASSEMBLY)
                && search.find("control_assembly relay").equals(relay) && search.find("absent123").isEmpty(),
                "Result or ingredient search");
        var bills = DEFAULTS.lines().toList();
        var ops = level.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        int[] total = {0};
        for (int i = 0; i < catalog.size(); i++) {
            var holder = catalog.get(i);
            var order = holder.value();
            var bill = bills.get(i).split(" ");
            String key = bill[0], result = key.replaceFirst("^0[1-4]_", "");
            var stack = order.result();
            h.assertTrue(holder.id().equals(ResourceLocation.parse("exora:mechanized_assembly/" + key))
                    && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("exora:" + result)
                    && stack.getCount() == Integer.parseInt(bill[2]) && order.energy() == Integer.parseInt(bill[1])
                    && order.parts().size() == bill.length - 3, "Changed bill " + key);
            var pos = h.absolutePos(new BlockPos(2 + i % 6, 2, 2 + i / 6));
            level.setBlockAndUpdate(pos, FoundryKind.BENCH.block().defaultBlockState());
            var station = (FoundryEntity) level.getBlockEntity(pos);
            select(station, holder.id());
            var feed = station.itemPort(Direction.UP);
            for (int slot = 0; slot < order.parts().size(); slot++) {
                var part = order.parts().get(slot);
                var json = net.minecraft.world.item.crafting.Ingredient.CODEC.encodeStart(ops, part.ingredient())
                        .getOrThrow().getAsJsonObject();
                String name = json.has("tag") ? "#" + json.get("tag").getAsString()
                        : json.get("item").getAsString().replaceFirst("^exora:", "");
                h.assertTrue(bill[3+slot].equals(part.count() + "*" + name)
                        && feed.insertItem(slot, part.examples().getFirst(), false).isEmpty(), "Bad lane " + key + "/" + slot);
            }
            int ticks = order.energy()/48;
            for (int t = 1; t <= ticks; t++)
                h.runAfterDelay(t, () -> total[0] += station.energyPort(Direction.DOWN).receiveEnergy(48, false));
            h.runAfterDelay(ticks+3, () -> {
                var ticket = station.lots().first();
                var out = station.itemPort(Direction.DOWN);
                h.assertTrue(ticket != null && ticket.recipe().equals(holder.id()) && ticket.count() == stack.getCount()
                        && station.completedBatches() == 1 && ItemStack.matches(out.extractItem(0, 99, false), stack)
                        && station.lots().pickup().id().equals(ticket.id()) && station.lots().pickup().left() == 0
                        && station.lots().tracked() == 0 && out.extractItem(0, 1, false).isEmpty(), "Settlement " + key);
                for (int slot = 0; slot < 4; slot++)
                    h.assertTrue(feed.getStackInSlot(slot).isEmpty(), "Unspent stock " + key);
            });
        }
        h.runAfterDelay(128, () -> {
            h.assertTrue(total[0] == 99840, "Changed catalog FE " + total[0]);
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 260)
    public static void oneWithdrawalCrossesTwoLots(GameTestHelper h) {
        var station = bench(h);
        var level = h.getLevel();
        var pipe = FoundryRecipe.choices(level.getRecipeManager(), FoundryKind.BENCH).stream()
                .filter(r -> r.value().result().getCount() == 16).findFirst().orElseThrow();
        select(station, pipe.id());
        var feed = station.itemPort(Direction.UP);
        for (int i = 0; i < pipe.value().parts().size(); i++) {
            var sample = pipe.value().parts().get(i).examples().getFirst();
            h.assertTrue(feed.insertItem(i, sample.copyWithCount(2 * sample.getCount()), false).isEmpty(), "Two lots");
        }
        int ticks = pipe.value().energy() / 48;
        for (int t = 1; t <= 2 * ticks; t++)
            h.runAfterDelay(t, () -> station.energyPort(Direction.DOWN).receiveEnergy(48, false));
        h.runAfterDelay(2 * ticks + 3, () -> {
            var registry = level.registryAccess();
            var out = station.itemPort(Direction.DOWN);
            var first = station.lots().first();
            h.assertTrue(first != null && station.traySize() == 32 && out.extractItem(0, 3, false).getCount() == 3
                    && station.lots().pickup().id().equals(first.id()), "First lot");
            var save = station.saveWithoutMetadata(registry);
            station.loadWithComponents(save, registry);
            h.assertTrue(!station.suspended() && station.lots().tracked() == 29
                    && out.extractItem(0, 17, false).getCount() == 17, "Combined withdrawal");
            var second = station.lots().pickup();
            h.assertTrue(!first.id().equals(second.id()) && second.port() == 4 && second.left() == 12
                    && station.lots().tracked() == 12 && second.equals(station.lots().first()), "Carry into second");
            var player = h.makeMockPlayer(GameType.SURVIVAL);
            var menu = open(station, player);
            menu.clicked(4, 0, ClickType.QUICK_MOVE, player);
            var last = station.lots().pickup();
            h.assertTrue(last.id().equals(second.id()) && last.port() == 4 && last.hand() == 12 && last.left() == 0
                    && player.getInventory().countItem(pipe.value().result().getItem()) == 12
                    && station.traySize() == 0 && station.lots().tracked() == 0, "Nested shift pickup");
            var bad = save.copy();
            var lots = bad.getCompound("Lots").getList("Tray", net.minecraft.nbt.Tag.TAG_COMPOUND);
            lots.getCompound(1).putUUID("Id", first.id());
            station.loadWithComponents(bad, registry);
            h.assertTrue(station.suspended() && out.extractItem(0, 64, false).isEmpty(), "Duplicate receipt accessible");
            h.succeed();
        });
    }

    @GameTest(template = "empty", batch = "bench_removed")
    public static void removalDuringWorkKeepsTheOriginalLot(GameTestHelper h) {
        var station = bench(h);
        var level = h.getLevel();
        var manager = level.getRecipeManager();
        var old = List.copyOf(manager.getRecipes());
        var frame = FoundryRecipe.choices(manager, FoundryKind.BENCH).getFirst();
        for (int i = 0; i < frame.value().parts().size(); i++)
            station.itemPort(Direction.UP).insertItem(i, frame.value().parts().get(i).examples().getFirst(), false);
        // Leave room for the last FE in the same world's tick allowance.
        station.energyPort(Direction.EAST).receiveEnergy(24, false);
        station.run(level, station.getBlockState());
        var admission = station.lots().active();
        var registry = level.registryAccess();
        var saved = station.saveWithoutMetadata(registry);
        h.assertTrue(admission != null && saved.getCompound("Job").getInt("Spent") == 24, "No admission");
        saved.getCompound("Job").putInt("Spent", 2879);
        try {
            manager.replaceRecipes(old.stream().filter(r -> !r.id().equals(frame.id())).toList());
            station.loadWithComponents(saved, registry);
            h.assertTrue(admission.equals(station.lots().active()) && station.read(5) == -1
                    && station.order().output().is(FoundryMaterials.STEEL_FRAME)
                    && station.energyPort(Direction.EAST).receiveEnergy(48, false) == 1, "Lost original terms");
            station.run(level, station.getBlockState());
            var take = station.itemPort(Direction.DOWN).extractItem(0, 64, false);
            h.assertTrue(ItemStack.matches(take, frame.value().result()) && station.lots().pickup().id().equals(admission)
                    && station.status() == FoundryEntity.Status.NO_RECIPE && station.completedBatches() == 1,
                    "Missing key rebound or credited twice");
        } finally {
            manager.replaceRecipes(old);
        }
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 65)
    public static void twoOperatorsAndAHopperShareOneLot(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(4, 3, 4));
        level.setBlockAndUpdate(pos, FoundryKind.BENCH.block().defaultBlockState());
        var station = (FoundryEntity) level.getBlockEntity(pos);
        var pipe = FoundryRecipe.choices(level.getRecipeManager(), FoundryKind.BENCH).stream()
                .filter(order -> order.value().result().getCount() == 16).findFirst().orElseThrow();
        var a = h.makeMockPlayer(GameType.SURVIVAL);
        var b = h.makeMockPlayer(GameType.SURVIVAL);
        var first = open(station, a);
        var second = open(station, b);
        var rival = second.selection().choose(pipe.id());
        h.assertTrue(first.apply(a, first.selection().choose(pipe.id())) && !second.apply(b, rival), "Competing selection");
        first.getSlot(4).set(pipe.value().result().copyWithCount(2)); // pre-existing, no credit
        var job = new FoundryOrder(pipe.id(), pipe.value().parts().stream().map(p -> p.examples().getFirst()).toList(),
                pipe.value().result(), ItemStack.EMPTY, pipe.value().energy());
        var registry = level.registryAccess();
        var nbt = station.saveWithoutMetadata(registry);
        nbt.put("Job", job.save(registry, job.energy()-1));
        station.loadWithComponents(nbt, registry);
        var id = station.lots().active();
        h.assertTrue(station.energyPort(null).receiveEnergy(48, false) == 1, "Remainder");
        station.run(level, station.getBlockState());
        var out = station.itemPort(Direction.DOWN);
        h.assertTrue(out.extractItem(0, 64, true).getCount() == 18 && out.extractItem(0, 2, false).getCount() == 2
                && station.lots().pickup() == null && station.lots().tracked() == 16, "Credited simulation or old stock");
        level.setBlockAndUpdate(pos.below(), Blocks.HOPPER.defaultBlockState());
        var hopper = (HopperBlockEntity) level.getBlockEntity(pos.below());
        h.runAfterDelay(5, () -> {
            h.assertTrue(!hopper.isEmpty(), "No hopper pickup");
            first.clicked(4, 1, ClickType.PICKUP, a);
            var split = station.lots().pickup();
            h.assertTrue(split.hand() == first.getCarried().getCount() && split.port() == hopper.getItem(0).getCount()
                    && split.left() == station.traySize() && split.id().equals(id), "Wrong split");
            station.loadWithComponents(station.saveWithoutMetadata(registry), registry);
            h.assertTrue(split.equals(station.lots().pickup()) && station.lots().first().equals(split), "Split lost on load");
            var moved = second.quickMoveStack(b, 4);
            h.assertTrue(!moved.isEmpty() && second.quickMoveStack(b, 4).isEmpty(), "Shift transfer");
        });
        h.runAfterDelay(18, () -> {
            var pickup = station.lots().pickup();
            int hand = first.getCarried().getCount() + b.getInventory().countItem(job.output().getItem());
            h.assertTrue(pickup.id().equals(id) && pickup.hand() == hand && pickup.port() == hopper.getItem(0).getCount()
                    && pickup.left() == 0 && station.lots().first() == null && station.completedBatches() == 1
                    && out.extractItem(0, 1, false).isEmpty(), "Credited more than one lot");
            h.succeed();
        });
    }

    @GameTest(template = "empty", batch = "assembly_reload")
    public static void reloadInvalidatesEvenIdenticalKeys(GameTestHelper h) {
        var bench = bench(h);
        var manager = h.getLevel().getRecipeManager();
        var choices = FoundryRecipe.choices(manager, FoundryKind.BENCH);
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var menu = open(bench, player);
        var target = choices.getLast().id();
        var old = menu.selection().choose(target);
        manager.replaceRecipes(List.copyOf(manager.getRecipes()));
        h.assertFalse(menu.apply(player, old) || menu.clickMenuButton(player, 1), "Stale action after reload");
        h.assertTrue(menu.apply(player, menu.selection().choose(target))
                && bench.assemblyView().recipe().orElseThrow().equals(target), "ID lost on reload");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void wideJobKeepsFeedAcrossRestart(GameTestHelper h) {
        var bench = bench(h);
        var registry = h.getLevel().registryAccess();
        var id = bench.assemblyView().recipe().orElseThrow();
        var rod = FoundryMaterials.STEEL_ROD.toStack();
        var feed = bench.itemPort(Direction.UP);
        h.assertTrue(feed.insertItem(0, rod.copy(), false).isEmpty(), "Queued input rejected");
        var save = bench.saveWithoutMetadata(registry);
        var job = new FoundryOrder(id, List.of(rod), FoundryMaterials.STEEL_FRAME.toStack(),
                ItemStack.EMPTY, Integer.MAX_VALUE);
        save.put("Job", job.save(registry, Integer.MAX_VALUE - 7));
        bench.loadWithComponents(save, registry);
        var view = bench.assemblyView();
        var menu = open(bench, h.makeMockPlayer(GameType.SURVIVAL));
        h.assertTrue(view.status().ordinal() == menu.value(0) && view.spent() == menu.value(1)
                && view.cost() == menu.value(2) && view.buffer() == menu.value(6) && view.draw() == menu.value(7)
                && view.spent() == Integer.MAX_VALUE - 7 && view.cost() == Integer.MAX_VALUE
                && view.remedy() == AssemblyView.Remedy.SUPPLY_POWER, "Wire words disagree with snapshot");
        for (var side : Direction.values()) {
            h.assertTrue((view.port(side) == AssemblyView.Port.INPUT) == (bench.itemPort(side) == feed), "Port " + side);
        }
        h.assertTrue(bench.energyPort(null).receiveEnergy(48, false) == 7, "Payment overflow");
        bench.run(h.getLevel(), bench.getBlockState());
        bench.loadWithComponents(bench.saveWithoutMetadata(registry), registry);
        bench.run(h.getLevel(), bench.getBlockState());
        var products = bench.itemPort(Direction.DOWN);
        h.assertTrue(products.extractItem(0, 64, false).is(FoundryMaterials.STEEL_FRAME)
                && products.extractItem(0, 1, false).isEmpty() && feed.getStackInSlot(0).getCount() == 1
                && bench.assemblyView().batches() == 1, "Lost queue or double product");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void viewerAndBlockBinding(GameTestHelper h) {
        var bench = bench(h);
        var level = h.getLevel();
        var pos = bench.getBlockPos();
        var a = h.makeMockPlayer(GameType.SURVIVAL);
        var b = h.makeMockPlayer(GameType.SURVIVAL);
        var first = open(bench, a);
        var other = open(bench, b);
        var recipes = FoundryRecipe.choices(level.getRecipeManager(), FoundryKind.BENCH);
        var target = recipes.get(1).id();
        var request = first.selection().choose(target);
        var rival = other.selection().choose(recipes.getLast().id());
        h.assertFalse(first.apply(b, request) || other.apply(b, request)
                || first.apply(a, request.choose(ResourceLocation.parse("minecraft:stick"))), "Foreign authority");
        h.assertTrue(first.apply(a, request) && !first.apply(a, request) && !other.apply(b, rival)
                && bench.assemblyView().recipe().orElseThrow().equals(target), "Lost race or accepted replay");
        var pending = first.selection().choose(recipes.getFirst().id());
        var reopened = open(bench, a);
        h.assertFalse(first.apply(a, pending) || reopened.apply(a, pending), "Reused menu number");
        var fresh = reopened.selection().choose(recipes.getFirst().id());
        reopened.getSlot(4).set(new ItemStack(Items.IRON_INGOT));
        a.setPos(Vec3.atCenterOf(pos.above(32)));
        reopened.clicked(4, 0, ClickType.PICKUP, a);
        h.assertTrue(!reopened.apply(a, fresh) && reopened.quickMoveStack(a, 4).isEmpty()
                && reopened.getSlot(4).hasItem() && reopened.getCarried().isEmpty(), "Distant access");
        a.setPos(Vec3.atCenterOf(pos));
        var oldPort = bench.itemPort(Direction.DOWN);
        level.removeBlock(pos, false);
        var replacement = bench(h);
        var menu = open(replacement, a);
        h.assertFalse(reopened.apply(a, fresh) || menu.apply(a, fresh) || oldPort.getStackInSlot(0).is(Items.IRON_INGOT)
                || replacement.selectAssembly(fresh.instance(), menu.selection().revision(), target)
                || replacement.assemblyView().instance().equals(fresh.instance()), "Replaced instance accepted request");
        var spectator = h.makeMockPlayer(GameType.SPECTATOR);
        spectator.setPos(Vec3.atCenterOf(pos));
        h.assertTrue(replacement.createMenu(3, spectator.getInventory(), spectator) == null, "Spectator opened bench");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void preserveUnknownWorkAndRecoverFromLegacy(GameTestHelper h) {
        var bench = bench(h);
        var level = h.getLevel();
        var registry = level.registryAccess();
        var legacy = bench.saveWithoutMetadata(registry);
        legacy.remove("BenchSchema");
        legacy.remove("BenchId");
        var job = new FoundryOrder(ResourceLocation.parse("exora:old/retired"),
                List.of(FoundryMaterials.STEEL_ROD.toStack()), FoundryMaterials.STEEL_FRAME.toStack(),
                ItemStack.EMPTY, 250);
        legacy.put("Job", job.save(registry, 241));
        bench.loadWithComponents(legacy, registry);
        var supported = bench.saveWithoutMetadata(registry);
        var before = bench.assemblyView();
        for (int i = 0; i < 6; i++) {
            var bad = supported.copy();
            switch (i) {
                case 0 -> bad.putInt("BenchSchema", 99);
                case 1 -> bad.getCompound("Job").putInt("Version", 9);
                case 2 -> bad.getCompound("Job").putInt("Spent", -1);
                case 3 -> bad.getCompound("Inventory").putInt("Size", 77);
                case 4 -> bad.getCompound("Lots").putInt("Version", 2);
                case 5 -> bad.getCompound("Lots").remove("Active");
            }
            bench.loadWithComponents(bad, registry);
            bench.run(level, bench.getBlockState());
            h.assertTrue(bench.suspended() && bench.energyPort(null).receiveEnergy(48, false) == 0
                    && bench.saveWithoutMetadata(registry).equals(bad), "Changed unsupported data " + i);
            var drops = Block.getDrops(bench.getBlockState(), level, bench.getBlockPos(), bench);
            h.assertTrue(drops.size() == 1 && drops.getFirst().has(DataComponents.BLOCK_ENTITY_DATA), "Unsealed drop");
        }
        level.removeBlock(bench.getBlockPos(), false);
        var restored = bench(h);
        restored.loadWithComponents(supported, registry);
        var menu = open(restored, h.makeMockPlayer(GameType.SURVIVAL));
        h.assertTrue(before.instance().equals(menu.observation().instance()) && menu.value(1) == 241
                && restored.energyPort(null).receiveEnergy(48, false) == 9, "Changed saved owner or payment");
        restored.run(level, restored.getBlockState());
        h.assertTrue(restored.completedBatches() == 1 && menu.getSlot(4).hasItem(), "Failed recovery");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 60)
    public static void vanillaHoppersAcrossInterruptedBatch(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(3, 2, 3));
        level.setBlockAndUpdate(pos, FoundryKind.BENCH.block().defaultBlockState());
        var bench = (FoundryEntity) level.getBlockEntity(pos);
        var saved = bench.saveWithoutMetadata(level.registryAccess());
        var job = new FoundryOrder(bench.assemblyView().recipe().orElseThrow(),
                List.of(FoundryMaterials.STEEL_ROD.toStack(4), exora.materials.WorkshopMaterials.IRON_PRESSED_PLATE.toStack(2)),
                FoundryMaterials.STEEL_FRAME.toStack(), ItemStack.EMPTY, 2880);
        saved.put("Job", job.save(level.registryAccess(), job.energy()-7));
        bench.loadWithComponents(saved, level.registryAccess());
        level.setBlockAndUpdate(pos.above(), Blocks.HOPPER.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.HOPPER.defaultBlockState());
        var top = (HopperBlockEntity) level.getBlockEntity(pos.above());
        var bottom = (HopperBlockEntity) level.getBlockEntity(pos.below());
        top.setItem(0, FoundryMaterials.STEEL_ROD.toStack());
        h.runAfterDelay(14, () -> {
            h.assertTrue(top.isEmpty() && bottom.isEmpty(), "Hopper feed or early product");
            bench.loadWithComponents(bench.saveWithoutMetadata(level.registryAccess()), level.registryAccess());
            h.assertTrue(bench.energyPort(null).receiveEnergy(48, false) == 7, "Remainder changed");
        });
        h.runAfterDelay(35, () -> {
            h.assertTrue(bottom.getItem(0).is(FoundryMaterials.STEEL_FRAME) && bottom.getItem(0).getCount() == 1
                    && bench.itemPort(Direction.UP).getStackInSlot(0).is(FoundryMaterials.STEEL_ROD)
                    && bench.completedBatches() == 1, "Hopper queue or product lost");
            h.succeed();
        });
    }
}
