package exora.vehicles;

import exora.core.*;
import exora.vehicles.Fleet.Body;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/** An empty hand quotes the installed profile. Only a chassis or a recovery cradle commits. */
public final class VehicleWorks extends Station {
    private Body selected = Body.JUNIPER;
    private boolean assembling;

    public VehicleWorks(BlockPos pos, BlockState state) { super(Stations.GARAGE.get(), pos, state); }
    @Override public void pulse(ServerLevel world) { light(power.getEnergyStored() >= 2400); }

    @Override public void use(Player player, ItemStack hand) {
        if (!owns(player)) { tell(player, "locked"); return; }
        if (assembling || !accessible(player)) return;
        if (hand.isEmpty()) {
            if (player.isShiftKeyDown()) {
                selected = Body.values()[(selected.ordinal()+1) % Body.values().length];
                setChanged();
            }
            tell(player, "quote", Component.translatable("vehicle.exora." + selected.id()), selected.count,
                    selected.fitting.get().getDescription(), power.getEnergyStored());
            return;
        }
        boolean recover = hand.is(Fleet.CRATE.get()) && hand.has(DataComponents.CUSTOM_DATA);
        var data = recover ? hand.get(DataComponents.CUSTOM_DATA).copyTag() : new CompoundTag();
        var body = recover ? Body.read(data.getString("Body")) : selected;
        int fee = recover ? 0 : 2400;
        if (body == null || !recover && !hand.is(Stations.CHASSIS.get())) { tell(player, "chassis"); return; }
        if (power.getEnergyStored() < fee) { tell(player, "works_fe"); return; }
        var inv = player.getInventory();
        ItemStack fitting = ItemStack.EMPTY;
        if (!recover) {
            for (var stack : inv.items) {
                if (stack.is(body.fitting.get()) && stack.getCount() >= body.count) { fitting = stack; break; }
            }
            if (fitting.isEmpty()) { tell(player, "parts", body.count, body.fitting.get().getDescription()); return; }
        }
        var server = (ServerLevel) level;
        var face = getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        var pos = worldPosition.relative(face, 3);
        for (var cell : BlockPos.betweenClosed(pos.offset(-1,0,-1), pos.offset(1,1,1))) {
            if (!permitted(server, cell, player) || !server.getBlockState(cell).isAir()) { tell(player, "bay"); return; }
        }
        if (!server.getBlockState(pos.below()).isFaceSturdy(server, pos.below(), Direction.UP)) { tell(player, "bay"); return; }
        var car = new RoadVehicle(Fleet.VEHICLE.get(), server);
        car.configure(body, player.getUUID(), data);
        car.moveTo(pos.getX()+.5, pos.getY(), pos.getZ()+.5, face.toYRot(), 0);
        if (!server.noCollision(car) || !server.getEntities(car, car.getBoundingBox()).isEmpty()) { tell(player, "bay"); return; }
        assembling = true;
        try {
            if (!server.addFreshEntity(car)) { tell(player, "bay"); return; }
            hand.shrink(1);
            if (!recover) fitting.shrink(body.count);
            power.spend(fee);
            server.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, .45f, .82f);
            tell(player, body.electric() ? "charge" : "fuel");
        } finally { assembling = false; }
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putString("Design", selected.id());
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        var next = Body.read(tag.getString("Design"));
        selected = next == null ? Body.JUNIPER : next;
    }
}
