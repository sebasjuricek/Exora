package exora.core;

import exora.energy.PowerBuffer;
import net.neoforged.neoforge.energy.IEnergyStorage;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Common enclosure and electrical inlet. Subsystems decide their own sharing and command rules. */
public abstract class Station extends BlockEntity {
    public final StationBlock.Kind kind;
    public final PowerBuffer power;
    protected UUID owner;

    protected Station(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        kind = ((StationBlock) state.getBlock()).kind;
        power = new PowerBuffer(8000, 48, 0, () -> level == null ? 0 : level.getGameTime(), this::setChanged);
    }

    public final IEnergyStorage inlet = new IEnergyStorage() {
        @Override public int getEnergyStored() { return power.getEnergyStored(); }
        @Override public int getMaxEnergyStored() { return power.getMaxEnergyStored() - reservedRoom(); }
        @Override public boolean canReceive() { return !isRemoved(); }
        @Override public boolean canExtract() { return false; }
        @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
        @Override public int receiveEnergy(int amount, boolean simulate) {
            if (isRemoved()) return 0;
            return power.receiveEnergy(Math.min(amount, getMaxEnergyStored() - getEnergyStored()), simulate);
        }
    };

    protected int reservedRoom() { return 0; }

    public boolean owns(Player player) { return player.getUUID().equals(owner); }

    public static boolean permitted(ServerLevel world, BlockPos pos, Player player) {
        return player.level() == world && player.isAlive() && !player.isSpectator()
                && world.getWorldBorder().isWithinBounds(pos) && world.shouldTickBlocksAt(ChunkPos.asLong(pos))
                && LoadedBlocks.loadedState(world, pos) != null && world.mayInteract(player, pos);
    }

    public boolean accessible(Player player) {
        return !isRemoved() && level instanceof ServerLevel world && permitted(world, worldPosition, player)
                && world.getBlockEntity(worldPosition) == this && player.canInteractWithBlock(worldPosition, 1);
    }

    public void light(boolean on) {
        if (!isRemoved() && getBlockState().getValue(StationBlock.LIT) != on)
            level.setBlock(worldPosition, getBlockState().setValue(StationBlock.LIT, on), Block.UPDATE_ALL);
    }

    public static void tell(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("station.exora." + key, args), true);
    }

    public abstract void use(Player player, ItemStack hand);
    public void pulse(ServerLevel world) {}
    public void dismantle() {}

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putInt("Energy", power.getEnergyStored());
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        power.restore(tag.getInt("Energy"));
    }
}
