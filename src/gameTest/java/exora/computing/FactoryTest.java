package exora.computing;

import com.mojang.authlib.GameProfile;
import exora.core.*;
import exora.industry.*;
import exora.materials.FoundryMaterials;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;
import static exora.core.StationBlock.Kind.*;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FactoryTest {
    private static final class Rig {
        final BlockPos pos;
        final Player player;
        final FactoryNode desk;
        final Container chest;
        Rig(GameTestHelper h) {
            var world = h.getLevel();
            pos = h.absolutePos(new BlockPos(2,2,2));
            player = new FakePlayer(world, new GameProfile(UUID.randomUUID(), "Planner"));
            player.setPos(pos.getCenter());
            desk = (FactoryNode) place(player, pos, FACTORY_DESK);
            desk.power.restore(800);
            world.setBlockAndUpdate(pos.east(), Blocks.CHEST.defaultBlockState());
            chest = (Container) world.getBlockEntity(pos.east());
        }
        FactoryMenu open() {
            var m = (FactoryMenu) desk.createMenu(2, player.getInventory(), player);
            player.containerMenu = m;
            return m;
        }
    }

    public static Station place(Player player, BlockPos pos, StationBlock.Kind kind) {
        var level = player.level();
        var block = Stations.block(kind);
        level.setBlockAndUpdate(pos, block.defaultBlockState());
        block.setPlacedBy(level,pos,block.defaultBlockState(),player, ItemStack.EMPTY);
        return (Station) level.getBlockEntity(pos);
    }

    @GameTest(template="empty")
    public static void stationDropRetainsOnlyEnergy(GameTestHelper h) {
        var r = new Rig(h);
        var l = h.getLevel();
        var drops = net.minecraft.world.level.block.Block.getDrops(r.desk.getBlockState(),l,r.pos,r.desk);
        var block = Stations.block(FACTORY_DESK);
        var pos = r.pos.above();
        l.setBlockAndUpdate(pos,block.defaultBlockState());
        block.setPlacedBy(l,pos,block.defaultBlockState(),r.player,drops.getFirst());
        var placed = (FactoryNode) l.getBlockEntity(pos);
        h.assertTrue(placed.power.getEnergyStored()==800 && placed.status()==0 && placed.owns(r.player),"Desk recovery");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void chestCraftAndWithdraw(GameTestHelper h) {
        var r = new Rig(h);
        var stock = new ItemStack(Items.OAK_LOG, 3);
        r.player.getInventory().setItem(9, stock);
        var m = r.open();
        m.quickMoveStack(r.player,10);
        h.assertTrue(r.chest.countItem(Items.OAK_LOG) == 3 && m.quantity(0) == 3 && stock.isEmpty(),"Deposit");
        int take = m.button(FactoryMenu.LIMIT);
        h.assertTrue(m.clickMenuButton(r.player,take) && !m.clickMenuButton(r.player,take),"Replay");
        m.clicked(1,0,ClickType.PICKUP,r.player);
        h.assertTrue(m.getSlot(0).getItem().is(Items.OAK_PLANKS),"Craft preview");
        m.clicked(0,0,ClickType.PICKUP,r.player);
        h.assertTrue(m.getCarried().getCount() == 4 && r.chest.countItem(Items.OAK_LOG) == 2,"Grid settlement");
        h.assertTrue(r.desk.power.getEnergyStored() == 784,"Transfer bill");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void rackSplitRejoinAndPowerCut(GameTestHelper h) {
        var r = new Rig(h);
        var l = h.getLevel();
        var cable = r.pos.west();
        place(r.player, cable, DATA_CABLE);
        var rack = (FactoryNode) place(r.player,cable.west(), FOLIO_RACK);
        var parcel = new ItemStack(Items.PAPER, 18);
        parcel.set(DataComponents.CUSTOM_NAME, Component.literal("North"));
        rack.folios.setItem(3,parcel);
        var save = rack.saveWithoutMetadata(l.registryAccess());
        rack.folios.clearContent();
        rack.loadWithComponents(save,l.registryAccess());
        var m = r.open();
        h.assertTrue(m.quantity(0) == 18, "Rack save");
        l.removeBlock(cable,false);
        m.clickMenuButton(r.player,m.button(0));
        h.assertTrue(m.getCarried().isEmpty() && rack.folios.countItem(Items.PAPER) == 18, "Split");
        place(r.player,cable,DATA_CABLE);
        var connected = r.open();
        r.desk.power.restore(0);
        h.assertFalse(connected.clickMenuButton(r.player,connected.button(0)), "Unpowered");
        r.desk.power.restore(8);
        connected.clickMenuButton(r.player, connected.button(0));
        h.assertTrue(ItemStack.matches(parcel,connected.getCarried()) && rack.folios.isEmpty(), "Exact components");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void competingViewsAndFullStore(GameTestHelper h) {
        var r = new Rig(h);
        for (int i=0; i<27; i++) r.chest.setItem(i,new ItemStack(i == 0 ? Items.FEATHER : Items.STONE,64));
        var denied = h.makeMockPlayer(GameType.SURVIVAL);
        denied.setPos(r.pos.getCenter());
        h.assertFalse(r.desk.canUse(denied),"Implicit access");
        var second = (FactoryNode) place(r.player,r.pos.east(2),FACTORY_DESK);
        second.power.restore(80);
        var a = r.open();
        var b = (FactoryMenu) second.createMenu(4,r.player.getInventory(),r.player);
        r.player.getInventory().setItem(9,new ItemStack(Items.APPLE,2));
        a.quickMoveStack(r.player,10);
        h.assertTrue(r.player.getInventory().getItem(9).getCount()==2,"Full store");
        a.clickMenuButton(r.player,a.button(0));
        b.clickMenuButton(r.player,b.button(0));
        h.assertTrue(a.getCarried().getCount()==64 && b.getCarried().isEmpty(),"Double take");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void idleMachinesKeepDefaultAfterTwoSaves(GameTestHelper h) {
        var world = h.getLevel();
        var pos = h.absolutePos(new BlockPos(2,2,2));
        for (var kind : FoundryKind.values()) {
            world.setBlockAndUpdate(pos,kind.block().defaultBlockState());
            var machine = (FoundryEntity) world.getBlockEntity(pos);
            for (int i=0; i<2; i++) {
                var tag = machine.saveWithoutMetadata(world.registryAccess());
                machine.loadWithComponents(tag,world.registryAccess());
                h.assertTrue(machine.requestedRecipe() != null,"Stranded default " + kind);
            }
        }
        h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=270)
    public static void minimumStockSurvivesSplitRestartAndCancel(GameTestHelper h) {
        var r = new Rig(h);
        var l = h.getLevel();
        var wire = r.pos.south();
        place(r.player,wire,DATA_CABLE);
        var pos = wire.south();
        l.setBlockAndUpdate(pos,FoundryMachines.POWER_LATHE.get().defaultBlockState());
        var lathe = (FoundryEntity)l.getBlockEntity(pos);
        r.chest.setItem(0,FoundryMaterials.STEEL_INGOT.toStack(8));
        var menu = r.open();
        menu.clickMenuButton(r.player,menu.button(FactoryMenu.KEEP));
        var save = r.desk.saveWithoutMetadata(l.registryAccess());
        r.desk.loadWithComponents(save,l.registryAccess());
        l.removeBlock(wire,false);
        r.desk.dispatch(r.player);
        h.assertTrue(r.chest.countItem(FoundryMaterials.STEEL_INGOT.get()) == 8,"Order crossed split");
        place(r.player,wire,DATA_CABLE);
        h.onEachTick(() -> {
            r.desk.dispatch(r.player);
            l.getCapability(Capabilities.EnergyStorage.BLOCK,pos,Direction.UP).receiveEnergy(48,false);
        });
        h.succeedWhen(() -> {
            h.assertTrue(r.chest.countItem(FoundryMaterials.STEEL_ROD.get())==8,"Waiting for replenishment");
            r.desk.dispatch(r.player);
            h.assertTrue(r.desk.status()==StockRule.State.STOCKED.ordinal() && lathe.completedBatches()==4,
                    "Overproduction");
            r.desk.toggle(null);
            r.chest.clearContent();
            r.chest.setItem(0,FoundryMaterials.STEEL_INGOT.toStack());
            r.desk.dispatch(r.player);
            h.assertTrue(lathe.emptyFeed() && !r.chest.isEmpty(),"Cancellation restaged");
        });
    }

    @GameTest(template="empty",batch="desk_order")
    public static void latheCannotSettleUntilPaid(GameTestHelper h) {
        var r = new Rig(h);
        var l = h.getLevel();
        var pos = r.pos.south();
        l.setBlockAndUpdate(pos, FoundryMachines.POWER_LATHE.get().defaultBlockState());
        var lathe = (FoundryEntity)l.getBlockEntity(pos);
        r.chest.setItem(0,FoundryMaterials.STEEL_INGOT.toStack());
        var m = r.open();
        var manager = l.getRecipeManager();
        var old = List.copyOf(manager.getRecipes());
        var recipes = old.stream().filter(row -> !row.id().getPath().equals("turning/01_steel_rod")).toList();
        try {
            manager.replaceRecipes(recipes);
            m.clickMenuButton(r.player,m.button(FactoryMenu.STAGE));
            h.assertFalse(r.chest.isEmpty(),"Stale order");
        } finally { manager.replaceRecipes(old); }
        var current = r.open();
        current.clickMenuButton(r.player,current.button(FactoryMenu.STAGE));
        h.assertTrue(r.chest.isEmpty() && lathe.status() == FoundryEntity.Status.NO_POWER,"Unfunded work");
        var site = new FactorySite(r.desk,r.player);
        h.assertTrue(site.collect(lathe,r.player)==0,"Fabricated output");
        h.onEachTick(() -> {
            if (lathe.completedBatches() == 0) l.getCapability(Capabilities.EnergyStorage.BLOCK,pos,Direction.UP).receiveEnergy(48,false);
        });
        h.succeedWhen(() -> {
            h.assertTrue(lathe.completedBatches()==1,"Lathe pending");
            h.assertTrue(site.collect(lathe,r.player)==2 && site.collect(lathe,r.player)==0 && r.chest.countItem(FoundryMaterials.STEEL_ROD.get())==2,"Settlement");
        });
    }
}
