package exora.vehicles;

import static exora.computing.FactoryTest.place;
import static exora.core.StationBlock.Kind.*;
import exora.core.*;
import exora.industry.*;
import exora.equipment.*;
import exora.materials.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FleetTest {
    @GameTest(template="empty")
    public static void blockedBayThenPackAndRecover(GameTestHelper h) {
        var l = h.getLevel();
        var p = h.makeMockPlayer(GameType.SURVIVAL);
        var pos = h.absolutePos(new BlockPos(3,2,5));
        p.setPos(pos.getCenter());
        var works = place(p,pos,VEHICLE_WORKS);
        works.power.restore(2400);
        var bay = pos.north(3);
        l.setBlockAndUpdate(bay.below(),Blocks.STONE.defaultBlockState());
        l.setBlockAndUpdate(bay,Blocks.GLASS.defaultBlockState());
        p.getInventory().setItem(9,FoundryMaterials.DRIVEN_AXLE.toStack());
        var chassis = new ItemStack(Stations.CHASSIS.get());
        works.use(p,chassis);
        h.assertFalse(chassis.isEmpty() || works.power.getEnergyStored()!=2400,"Blocked assembly debit");
        l.removeBlock(bay,false);
        works.use(p,chassis);
        var result = l.getEntitiesOfClass(RoadVehicle.class,new AABB(bay).inflate(2));
        h.assertTrue(result.size()==1 && chassis.isEmpty() && works.power.getEnergyStored()==0
                && p.getInventory().getItem(9).isEmpty(),"Assembly failed");
        var car = result.getFirst();
        var can = new ItemStack(FieldWorks.CAN.get());
        ServiceCan.write(can, Petroleum.MOTOR, 500);
        p.setItemInHand(InteractionHand.MAIN_HAND,can);
        car.interact(p,InteractionHand.MAIN_HAND);
        h.assertTrue(car.reserve()==500 && ServiceCan.read(can).amount()==0,"Can balance");
        p.setItemInHand(InteractionHand.MAIN_HAND,WorkshopEquipment.WORKSHOP_HAMMER.toStack());
        car.interact(p,InteractionHand.MAIN_HAND);
        var crate = p.getInventory().items.stream().filter(s -> s.is(Fleet.CRATE.get())).findFirst().orElseThrow();
        h.assertTrue(car.isRemoved(),"Live vehicle after recovery");
        works.use(p,crate);
        var returned = l.getEntitiesOfClass(RoadVehicle.class,new AABB(bay).inflate(2));
        h.assertTrue(crate.isEmpty() && returned.size()==1 && returned.getFirst().reserve()==500,"Cradle duplicated or lost stock");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void fleetSaveAccessAndService(GameTestHelper h) {
        var l = h.getLevel();
        var p = h.makeMockPlayer(GameType.SURVIVAL);
        var other = h.makeMockPlayer(GameType.SURVIVAL);
        var pos = h.absolutePos(new BlockPos(2,2,2));
        p.setPos(pos.getCenter());
        other.setPos(pos.getCenter());
        for (var model : Fleet.Body.values()) {
            var car = new RoadVehicle(Fleet.VEHICLE.get(),l);
            car.setPos(pos.getCenter());
            car.configure(model,p.getUUID(),new CompoundTag());
            var can = new ItemStack(FieldWorks.CAN.get());
            ServiceCan.write(can,Petroleum.MOTOR,200);
            other.setItemInHand(InteractionHand.MAIN_HAND,can);
            car.interact(other, InteractionHand.MAIN_HAND);
            h.assertTrue(car.reserve()==0 && !car.isVehicle(),"Stranger access");
            var battery = ElectricalEquipment.PORTABLE_BATTERY.toStack();
            battery.set(ElectricalEquipment.CHARGE.get(),8000);
            p.setItemInHand(InteractionHand.MAIN_HAND,model.electric()?battery:can);
            car.interact(p,InteractionHand.MAIN_HAND);
            h.assertTrue(car.reserve()==(model.electric()?8000:200),"Fuel grade or charge");
            car.hurt(l.damageSources().generic(),20);
            h.assertTrue(car.damage()==20/model.tune().armor(),"Plating ignored");
            var n = car.saveWithoutId(new CompoundTag());
            var restored = new RoadVehicle(Fleet.VEHICLE.get(),l);
            restored.load(n);
            h.assertTrue(restored.body()==model && restored.reserve()==car.reserve() && restored.damage()==car.damage(),"Save");
        }
        h.succeed();
    }

    @GameTest(template="empty")
    public static void loadedTruckCannotBePacked(GameTestHelper h) {
        var world = h.getLevel();
        var p = h.makeMockPlayer(GameType.SURVIVAL);
        var pos = h.absolutePos(new BlockPos(2,2,2));
        p.setPos(pos.getCenter());
        var truck = new RoadVehicle(Fleet.VEHICLE.get(),world);
        truck.configure(Fleet.Body.RELAY,p.getUUID(),new CompoundTag());
        truck.setPos(pos.getCenter());
        var manifest = NonNullList.withSize(27,ItemStack.EMPTY);
        manifest.set(26,FoundryMaterials.STEEL_FRAME.toStack(5));
        var n = truck.saveWithoutId(new CompoundTag());
        ContainerHelper.saveAllItems(n,manifest,world.registryAccess());
        truck.load(n);
        p.setItemInHand(InteractionHand.MAIN_HAND,WorkshopEquipment.WORKSHOP_HAMMER.toStack());
        truck.interact(p,InteractionHand.MAIN_HAND);
        h.assertFalse(truck.isRemoved(),"Packed loaded vehicle");
        var back = NonNullList.withSize(27,ItemStack.EMPTY);
        ContainerHelper.loadAllItems(truck.saveWithoutId(new CompoundTag()),back,world.registryAccess());
        h.assertTrue(ItemStack.matches(back.get(26),manifest.get(26)),"Lost freight in final slot");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void steeringBrakingAndParking(GameTestHelper h) {
        var l = h.getLevel();
        var p = h.makeMockPlayer(GameType.SURVIVAL);
        var pos = h.absolutePos(new BlockPos(3,2,2));
        for (var floor : BlockPos.betweenClosed(pos.offset(-2,-1,-1),pos.offset(2,-1,4)))
            l.setBlockAndUpdate(floor,Blocks.STONE.defaultBlockState());
        p.setPos(pos.getCenter());
        var car = new RoadVehicle(Fleet.VEHICLE.get(),l);
        var n = new CompoundTag();
        n.putInt("Reserve",500);
        car.configure(Fleet.Body.JUNIPER,p.getUUID(),n);
        car.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);
        car.interact(p,InteractionHand.MAIN_HAND);
        h.assertTrue(car.hasPassenger(p),"Boarding");
        p.zza = 1;
        p.xxa = 1;
        for (int i=0;i<8;i++) car.tick();
        h.assertTrue(car.getYRot()!=0 && car.speed()>0 && car.reserve()<500,"Steer and power");
        float before = car.speed();
        p.zza = -1;
        car.tick();
        h.assertTrue(car.speed()<before,"Braking");
        p.stopRiding();
        car.tick();
        h.assertTrue(car.speed()==0,"Parking");
        h.succeed();
    }
}
