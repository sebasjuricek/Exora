package exora.client;

import static exora.client.FoundationStudy.*;
import static exora.core.StationBlock.Kind.*;
import exora.computing.*;
import exora.core.*;
import exora.industry.FoundryMachines;
import exora.materials.*;
import exora.vehicles.RoadVehicle;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class MechanizedStudy {
    private static final BlockPos DESK = new BlockPos(0,100,-1);
    private static boolean started, restart;
    private static int tick;
    private static RoadVehicle driverTest;

    private static Station place(ServerPlayer p, BlockPos pos, StationBlock.Kind kind) {
        var block = Stations.block(kind);
        var level = p.serverLevel();
        var state = block.defaultBlockState().setValue(StationBlock.FACING, Direction.SOUTH);
        level.setBlockAndUpdate(pos, state);
        block.setPlacedBy(level,pos,state,p,ItemStack.EMPTY);
        var station = (Station) level.getBlockEntity(pos);
        station.power.restore(6000);
        station.setChanged();
        return station;
    }

    private static void prepare(ServerPlayer p) {
        var level = p.serverLevel();
        courtyard(p);
        if (!restart) {
            place(p, DESK, FACTORY_DESK);
            place(p, DESK.west(), FOLIO_RACK);
            place(p, DESK.east(), DATA_CABLE);
            level.setBlockAndUpdate(DESK.east(2), FoundryMachines.POWER_LATHE.get().defaultBlockState());
            level.setBlockAndUpdate(DESK.north(), Blocks.CHEST.defaultBlockState());
            var chest = (Container) level.getBlockEntity(DESK.north());
            int i = 0;
            for (var item : new Item[]{FoundryMaterials.STEEL_INGOT.get(), FoundryMaterials.STEEL_ROD.get(),
                    Stations.WHEELS.get(), Stations.CHASSIS.get(), ElectricalMaterials.ELECTRIC_MOTOR.get(),
                    FoundryMaterials.CONTROL_ASSEMBLY.get(), FoundryMaterials.STEEL_FRAME.get(), Items.IRON_INGOT,
                    Items.OAK_PLANKS, Items.COPPER_INGOT, Items.CHARCOAL, Stations.PULSE.get()})
                chest.setItem(i++,new ItemStack(item, i+4));
            place(p, DESK.west(2), WATCH_POST);
            place(p, DESK.west(3), COMMAND_POST);
            place(p, DESK.west(4), PULSE_SENTRY);
            var parts = new Item[]{FoundryMaterials.DRIVEN_AXLE.get(), FoundryMaterials.DRIVETRAIN_ASSEMBLY.get(),
                    ElectricalMaterials.ELECTRIC_MOTOR.get(), FoundryMaterials.STEEL_FRAME.get(), Stations.PLATING.get()};
            for (int j=0; j<5; j++) {
                var pos = new BlockPos(-5+3*j,100,2);
                pose(p,pos.getX()+.5,100,3.5,180,0);
                var works = place(p,pos,VEHICLE_WORKS);
                p.setShiftKeyDown(true);
                for (int k=0;k<j;k++) works.use(p,ItemStack.EMPTY);
                p.setShiftKeyDown(false);
                p.getInventory().setItem(10,new ItemStack(parts[j],4));
                works.use(p,new ItemStack(Stations.CHASSIS.get()));
            }
            p.getInventory().clearContent();
        }
        var dock = DESK.east(4);
        pose(p,3.5,100,0.5,180,0);
        var unit = place(p, dock, PATROL_DOCK);
        unit.use(p, ItemStack.EMPTY);
        if (unit.power.getEnergyStored() != 5760) throw new AssertionError("Scout did not launch");
        pose(p,-5.4,103.3,13.1,214,21);
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) throws IOException {
        if (!Boolean.getBoolean("exora.mechanized")) return;
        var mc = Minecraft.getInstance();
        if (!started) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            started = true;
            restart = ElectricalStudy.open(mc, "mechanized", "Mechanized");
            return;
        }
        var server = mc.getSingleplayerServer();
        if (mc.player == null || mc.level == null || server == null || mc.getOverlay() != null) return;
        if (tick == 0 && mc.screen != null) return;
        var id = mc.player.getUUID();
        var p = server.getPlayerList().getPlayer(id);
        if (++tick == 1) server.submit(() -> prepare(p)).join();
        if (tick == 15) server.submit(() -> {
            pose(p,4.5,100,0.5,180,0);
            ElectricalStudy.use(p,DESK.east(4));
            pose(p,-5.4,103.3,13.1,214,21);
        }).join();
        if (tick == 65) {
            int cars = mc.level.getEntitiesOfClass(RoadVehicle.class, new AABB(DESK).inflate(15)).size();
            if (cars != 5) throw new AssertionError("Fleet " + cars);
            capture("fleet");
            server.submit(() -> {
                var dock = (Station) server.overworld().getBlockEntity(DESK.east(4));
                if (dock.power.getEnergyStored() <= 5760 || dock.power.getEnergyStored() >= 6000)
                    throw new AssertionError("Scout failed to return after recall");
            }).join();
            server.submit(() -> pose(p,-2.35,101.2,2.4,199,28)).join();
        }
        if (tick == 100) {
            capture("floor");
            mc.options.hideGui = false;
            mc.getToasts().clear();
            server.submit(() -> ElectricalStudy.use(p,DESK)).join();
        }
        if (tick == 126) {
            if (!(mc.player.containerMenu instanceof FactoryMenu menu) || menu.value(1) < 12)
                throw new AssertionError("Missing desk stock");
            if (menu.sample(FactoryMenu.LIMIT + 1).isEmpty()) throw new AssertionError("Missing default lathe order");
            capture("desk");
            System.out.println("MECHANIZED verified 5 vehicles and " + menu.value(1) + " stock lines, restart=" + restart);
            var machine = mc.level.getBlockState(DESK.east(2));
            if (!machine.is(FoundryMachines.POWER_LATHE.get())) throw new AssertionError("Wrong machine");
            var search = mc.screen.children().stream().filter(net.minecraft.client.gui.components.EditBox.class::isInstance)
                    .map(net.minecraft.client.gui.components.EditBox.class::cast).findFirst().orElseThrow();
            search.setValue("#ingots/steel");
        }
        if (tick == 134) {
            capture("query");
            var menu = (FactoryMenu)mc.player.containerMenu;
            int idx = 0;
            while (idx < menu.value(1) && !menu.sample(idx).is(Items.OAK_PLANKS)) idx++;
            if (idx == menu.value(1)) throw new AssertionError("No planks");
            mc.gameMode.handleInventoryButtonClick(menu.containerId,menu.button(FactoryMenu.LIMIT + idx));
        }
        if (tick == 146) {
            var menu = (FactoryMenu)mc.player.containerMenu;
            if (!menu.getCarried().is(Items.OAK_PLANKS)) throw new AssertionError("Failed live withdrawal");
            mc.gameMode.handleInventoryMouseClick(menu.containerId,10,0,net.minecraft.world.inventory.ClickType.PICKUP,mc.player);
            mc.gameMode.handleInventoryMouseClick(menu.containerId,10,0,net.minecraft.world.inventory.ClickType.QUICK_MOVE,mc.player);
        }
        if (tick == 158) {
            if (!mc.player.containerMenu.getCarried().isEmpty() || !mc.player.containerMenu.getSlot(10).getItem().isEmpty())
                throw new AssertionError("Failed live deposit");
            mc.player.closeContainer();
        }
        if (tick == 168) server.submit(() -> {
            var world = server.overworld();
            for (var cell : BlockPos.betweenClosed(new BlockPos(-7,99,10),new BlockPos(-2,99,26)))
                world.setBlockAndUpdate(cell, Blocks.STONE.defaultBlockState());
            driverTest = world.getEntitiesOfClass(RoadVehicle.class,new AABB(DESK).inflate(25))
                    .stream().filter(v -> v.body() == exora.vehicles.Fleet.Body.JUNIPER).findFirst().orElseThrow();
            driverTest.moveTo(-4.5,100,5.5,0,0);
            pose(p,-4.5,100,7,0,0);
            var can = new ItemStack(exora.industry.FieldWorks.CAN.get());
            exora.industry.ServiceCan.write(can, Petroleum.MOTOR,1000);
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,can);
            driverTest.interact(p,net.minecraft.world.InteractionHand.MAIN_HAND);
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            driverTest.interact(p,net.minecraft.world.InteractionHand.MAIN_HAND);
        }).join();
        if (tick == 178) mc.options.keyUp.setDown(true);
        if (tick == 198) {
            mc.options.keyUp.setDown(false);
            mc.options.keyDown.setDown(true);
            server.submit(() -> {
                System.out.println("MECHANIZED drive " + driverTest.position() + " reserve " + driverTest.reserve());
                if (driverTest.getZ()<7 || driverTest.reserve()>=1000) throw new AssertionError("No authoritative movement");
            }).join();
        }
        if (tick == 204) {
            mc.options.keyDown.setDown(false);
            mc.options.keyShift.setDown(true);
        }
        if (tick == 214) {
            mc.options.keyShift.setDown(false);
            server.submit(() -> {
                if (driverTest.isVehicle() || driverTest.speed()!=0) throw new AssertionError("Dismount failed");
                driverTest.moveTo(-4.5,100,5.5,0,0);
            }).join();
        }
        if (tick == 225) finish();
    }
}
