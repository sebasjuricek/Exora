package exora.industry;

import static exora.equipment.ElectricalEquipment.*;
import static exora.industry.FurnacePlan.Fault.*;
import static exora.industry.FurnacePlan.Part.*;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.equipment.ConstructionSetter;
import exora.materials.FoundryMaterials;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ConstructionTest {
    private static FakePlayer operator(GameTestHelper h, FurnacePlan plan) {
        var player = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "Fitter"));
        player.setPos(Vec3.atBottomCenterOf(plan.anchor().relative(plan.front(), 2)));
        var inventory = player.getInventory();
        var setter = SETTER.toStack();
        var battery = setter.getCapability(Capabilities.EnergyStorage.ITEM);
        h.assertTrue(battery.receiveEnergy(5000, false) == 4000 && !battery.canExtract(), "Level I load");
        inventory.setItem(0, setter);
        inventory.setItem(1, CASING.item().copyWithCount(plan.slag() ? 8 : 9));
        inventory.setItem(2, CONTROL.item());
        inventory.setItem(3, HATCH.item());
        inventory.setItem(4, PORT.item().copyWithCount(plan.slag() ? 2 : 1));
        return player;
    }

    private static FurnacePlan site(GameTestHelper h, Direction front, boolean slag) {
        var plan = new FurnacePlan(h.absolutePos(new BlockPos(4, 2, 4)), front, slag);
        for (int i : FurnacePlan.ORDER) {
            h.getLevel().setBlockAndUpdate(plan.pos(i), Blocks.AIR.defaultBlockState());
            if (FurnacePlan.layer(i) == 1) h.getLevel().setBlockAndUpdate(plan.pos(i).below(), Blocks.STONE.defaultBlockState());
        }
        return plan;
    }

    private static SetterActions.Step quote(FakePlayer player, FurnacePlan plan, int id, boolean align) {
        return new SetterActions.Step(SetterActions.arm(player, false), FurnacePlan.REVISION,
                player.level().dimension().location(), plan.anchor(), plan.front().get2DDataValue(), plan.slag(), 0, id,
                align, ConstructionSetter.charge(player.getMainHandItem()));
    }

    private static FurnacePlan.Fault place(FakePlayer player, FurnacePlan plan, int id) {
        return SetterActions.handle(player, quote(player, plan, id, false));
    }

    @GameTest(template = "steam_works_rig")
    public static void bothBillsAllDirections(GameTestHelper h) {
        for (var front : Direction.Plane.HORIZONTAL) for (boolean slag : new boolean[]{false, true}) {
            var plan = site(h, front, slag);
            var player = operator(h, plan);
            var furnace = new FurnaceStructure(plan.anchor());
            for (int id : FurnacePlan.ORDER) {
                var result = place(player, plan, id);
                h.assertTrue(result == READY, front + " cell " + id + " got " + result);
                if (id == 7) h.assertTrue(place(player, plan, 8) == STOP, "Pace bypass");
                player.getCooldowns().removeCooldown(SETTER.get());
            }
            h.assertTrue(furnace.check(h.getLevel(), front) == 0 && furnace.recovery() == slag
                    && ConstructionSetter.charge(player.getMainHandItem()) == 3520, "Formation or cost");
            var controller = (FoundryEntity) h.getLevel().getBlockEntity(plan.anchor());
            var inlet = FurnacePort.view(h.getLevel(), plan.pos(3), plan.expected(3), null, front);
            h.assertTrue(controller.formed() && controller.read(4) == (slag ? 1 : 0)
                    && inlet.isItemValid(0, new ItemStack(Items.IRON_INGOT))
                    && !inlet.isItemValid(2, new ItemStack(Items.COAL)),
                    "Setter lanes disagree with plan " + front);
            for (var part : FurnacePlan.Part.values()) h.assertTrue(part.inventory(player) == 0, "Leftover " + part);
            for (int id : FurnacePlan.ORDER) h.getLevel().setBlockAndUpdate(plan.pos(id), Blocks.AIR.defaultBlockState());
            for (int id = 12; id > 0; id--) h.getLevel().setBlockAndUpdate(plan.pos(id), plan.expected(id));
            h.assertTrue(furnace.check(h.getLevel(), front) == 0 && furnace.recovery() == slag
                    && plan.next(h.getLevel(), 0) == 0, "Manual formation");
            for (int id : FurnacePlan.ORDER) h.getLevel().setBlockAndUpdate(plan.pos(id), Blocks.AIR.defaultBlockState());
        }
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 240)
    public static void setterBasicHeat(GameTestHelper h) { heat(h, Direction.EAST, false); }

    @GameTest(template = "steam_works_rig", timeoutTicks = 240)
    public static void setterRecoveryHeat(GameTestHelper h) { heat(h, Direction.WEST, true); }

    private static void heat(GameTestHelper h, Direction front, boolean slag) {
        var plan = site(h, front, slag);
        var player = operator(h, plan);
        for (int id : FurnacePlan.ORDER) {
            h.assertTrue(place(player, plan, id) == READY, "Setter failed at " + id);
            player.getCooldowns().removeCooldown(SETTER.get());
        }
        var level = h.getLevel();
        var machine = (FoundryEntity) level.getBlockEntity(plan.anchor());
        var port = level.getCapability(Capabilities.ItemHandler.BLOCK, plan.pos(3), Direction.UP);
        var hatch = level.getCapability(Capabilities.ItemHandler.BLOCK, plan.pos(1), front);
        var upper = level.getCapability(Capabilities.ItemHandler.BLOCK, plan.pos(6), front);
        var power = level.getCapability(Capabilities.EnergyStorage.BLOCK, plan.anchor(), Direction.DOWN);
        h.assertTrue((upper != null) == slag && port.insertItem(0, new ItemStack(Items.IRON_INGOT, 4), false).isEmpty()
                && port.insertItem(1, new ItemStack(Items.COAL), false).isEmpty()
                && hatch.insertItem(0, new ItemStack(Items.CHARCOAL), false).isEmpty(), "Wrong port map");
        for (int i = 1; i <= 200; i++)
            h.runAfterDelay(i, () -> h.assertTrue(power.receiveEnergy(48, false) == 24, "Heat rate"));
        h.runAfterDelay(202, () -> {
            int returns = Hearth.STEEL | (slag ? Hearth.SLAG : 0);
            h.assertTrue(machine.hearth() == (Hearth.FORMED | returns | (slag ? Hearth.UPPER : 0)), "Trays");
            var steel = port.extractItem(2, 64, false);
            h.assertTrue(machine.completedBatches() == 1 && steel.is(FoundryMaterials.STEEL_INGOT)
                    && steel.getCount() == 4 && port.getStackInSlot(2).isEmpty(), "Steel settlement");
            if (slag) {
                var waste = upper.extractItem(0, 64, false);
                h.assertTrue(waste.is(FoundryMaterials.FURNACE_SLAG) && waste.getCount() == 1, "Recovery settlement");
            }
            h.assertTrue(ConstructionSetter.charge(player.getMainHandItem()) == 3520, "Debited setter for a heat");
        });
        h.runAfterDelay(204, () -> {
            h.assertTrue(machine.signal() == 0 && (machine.hearth() & (Hearth.STEEL | Hearth.SLAG)) == 0,
                    "Output remained on empty tray");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig")
    public static void invalidQuotesAndFooting(GameTestHelper h) {
        var plan = site(h, Direction.WEST, false);
        var player = operator(h, plan);
        var level = h.getLevel();
        var tool = player.getMainHandItem();
        var q = quote(player, plan, 7, false);
        var old = new SetterActions.Step(q.nonce(), 0, q.dimension(), q.anchor(), q.face(), false, 0, 7, false, 4000);
        h.assertTrue(SetterActions.handle(player, old) == STALE && place(player, plan, 12) == STALE, "Old or skipped cell");
        level.removeBlock(plan.pos(7).below(),false);
        h.assertTrue(place(player, plan, 7) == SUPPORT, "Floating back row");
        player.setPos(Vec3.atCenterOf(plan.anchor().east(12)));
        h.assertTrue(place(player, plan, 7) == REACH, "Remote construction");
        h.assertTrue(CASING.inventory(player) == 9 && ConstructionSetter.charge(tool) == 4000, "Failed quote charged");
        var edge = plan.anchor().east(15 - (plan.anchor().getX() & 15));
        for (int i = 0; i < 128 && FurnacePlan.loaded(level, edge.east()) != null; i++) edge = edge.east(16);
        var border = new FurnacePlan(edge,Direction.WEST,false);
        player.setPos(Vec3.atBottomCenterOf(edge.west(2)));
        h.assertTrue(place(player, border, 7) == UNKNOWN && FurnacePlan.loaded(level,edge.east()) == null,
                "Setter requested an unloaded back row");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig")
    public static void interveningEditsAndDenials(GameTestHelper h) {
        var plan = site(h, Direction.NORTH, true);
        var player = operator(h, plan);
        var other = operator(h, plan);
        var level = h.getLevel();
        var delayed = quote(player, plan, 7, false);
        var tool = player.getMainHandItem();
        player.getInventory().setItem(0, tool.copy());
        h.assertTrue(SetterActions.handle(player, delayed) == STALE, "Different physical setter");
        player.getInventory().setItem(0, tool);
        tool.set(CHARGE.get(), 39);
        h.assertTrue(place(player, plan, 7) == POWER, "Low charge");
        tool.set(CHARGE.get(), 4000);
        var stock = player.getInventory().removeItemNoUpdate(1);
        h.assertTrue(place(player, plan, 7) == MATERIAL, "Missing stock");
        player.getInventory().setItem(1, stock);
        level.setBlockAndUpdate(plan.pos(7), Blocks.WATER.defaultBlockState());
        h.assertTrue(place(player, plan, 7) == BLOCKED && !level.getFluidState(plan.pos(7)).isEmpty(), "Displaced water");
        level.setBlockAndUpdate(plan.pos(7), Blocks.AIR.defaultBlockState());
        Consumer<BlockEvent.EntityPlaceEvent> veto = event -> {
            if (event.getEntity() == player) event.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(veto);
        try {
            h.assertTrue(place(player, plan, 7) == DENIED && level.isEmptyBlock(plan.pos(7)), "Claim rollback");
        } finally {
            NeoForge.EVENT_BUS.unregister(veto);
        }
        Consumer<BlockEvent.EntityPlaceEvent> move = event -> {
            if (event.getEntity() == player) player.getInventory().setItem(5,player.getInventory().removeItemNoUpdate(1));
        };
        NeoForge.EVENT_BUS.addListener(move);
        try {
            h.assertTrue(place(player, plan, 7) == STALE && level.isEmptyBlock(plan.pos(7))
                    && player.getInventory().getItem(5) == stock, "Inventory changed during placement");
        } finally {
            NeoForge.EVENT_BUS.unregister(move);
        }
        var race = quote(player, plan, 7, false);
        var winner = quote(other, plan, 7, false);
        h.assertTrue(SetterActions.handle(other, winner) == READY && SetterActions.handle(other, winner) == STALE
                && SetterActions.handle(player, race) == STALE, "Replay or competing request");
        h.assertTrue(CASING.inventory(other) == 7 && CASING.inventory(player) == 8
                && ConstructionSetter.charge(tool) == 4000, "Denial consumed materials");
        for (int i : new int[]{8,9,1,2,3,10,11,12,4,5}) level.setBlockAndUpdate(plan.pos(i), plan.expected(i));
        level.setBlockAndUpdate(plan.pos(6), plan.expected(6).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        h.assertTrue(place(player, plan, 6) == TURN && SetterActions.handle(player, quote(player, plan, 6, true)) == READY
                && ConstructionSetter.charge(tool) == 3990 && PORT.inventory(player) == 2
                && plan.next(level, 0) == 0, "Last-cell alignment");
        h.succeed();
    }
}
