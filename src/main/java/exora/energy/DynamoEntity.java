package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stores the electricity produced by hand or by an attached engine. The crank mounts on the hub
 * face; an engine shares the same port, so a manual starter dynamo grows into a steam one without
 * a second machine.
 */
public final class DynamoEntity extends BlockEntity implements CrankReceiver, EnergyPort, Spinning {
    public static final int STROKE_ENERGY = 80;
    public static final int STROKE_COOLDOWN = 8;
    public static final int CAPACITY = 1600;
    public static final int HAND_OUTPUT = 16;
    public static final int ENGINE_OUTPUT = 64;

    private final EnergyStore energy = new EnergyStore(CAPACITY, 0, HAND_OUTPUT);
    private long nextStroke;
    private int activeTicks;
    private boolean spinning;

    public DynamoEntity(BlockPos pos, BlockState state) {
        super(EnergyContent.DYNAMO_ENTITY.get(), pos, state);
        energy.onChange(this::setChanged);
    }

    public EnergyStore store() {
        return energy;
    }

    public Direction hub() {
        return getBlockState().getValue(DynamoBlock.FACING);
    }

    @Override
    public boolean connectsEnergy(Direction side) {
        return side != hub();
    }

    @Override
    public boolean acceptsCrank(Direction port) {
        return port == hub();
    }

    @Override
    public boolean crank(Direction port, Player operator) {
        if (!(level instanceof ServerLevel server) || !acceptsCrank(port)) return false;
        if (operator != null && operator.isSpectator()) return false;
        if (server.getGameTime() < nextStroke || energy.isFull()) return false;
        nextStroke = server.getGameTime() + STROKE_COOLDOWN;
        energy.insertInternal(STROKE_ENERGY);
        spin(20);
        DynamoBlock.playThunk(level, worldPosition);
        setChanged();
        return true;
    }

    /** Called by an adjacent steam engine with the work it accepted this tick. */
    public int acceptWork(int amount) {
        int accepted = energy.insertInternal(amount);
        if (accepted > 0) {
            spin(4);
            setChanged();
        }
        return accepted;
    }

    public int workRoom() {
        return CAPACITY - energy.getEnergyStored();
    }

    private void spin(int ticks) {
        activeTicks = Math.max(activeTicks, ticks);
        if (!spinning) {
            spinning = true;
            sync();
        }
    }

    private void sync() {
        if (level instanceof ServerLevel server) {
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public Component status() {
        return Component.translatable("dynamo.exora.status", energy.getEnergyStored(), CAPACITY);
    }

    public void serverTick() {
        if (!(level instanceof ServerLevel server)) return;
        Direction hub = hub();
        boolean coupled = server.isLoaded(worldPosition.relative(hub))
                && server.getBlockEntity(worldPosition.relative(hub)) instanceof MechanicalDrive drive
                && drive.isDriving();
        energy.setLimits(0, coupled ? ENGINE_OUTPUT : HAND_OUTPUT);
        if (activeTicks > 0) activeTicks--;
        boolean nowSpinning = activeTicks > 0;
        if (nowSpinning != spinning) {
            spinning = nowSpinning;
            sync();
        }
    }

    @Override
    public boolean isSpinning() {
        return spinning;
    }

    @Override
    public float spinAngle(float partialTick) {
        if (level == null) return 0.0F;
        return (level.getGameTime() + partialTick) * 9.0F;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putLong("NextStroke", nextStroke);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setEnergy(tag.getInt("Energy"));
        nextStroke = tag.getLong("NextStroke");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Spinning", spinning);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        spinning = tag.getBoolean("Spinning");
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection connection,
            net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket packet,
            HolderLookup.Provider registries) {
        handleUpdateTag(packet.getTag(), registries);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) CableNetworks.of(server).markDirty(worldPosition);
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel server) CableNetworks.of(server).markDirty(worldPosition);
        super.setRemoved();
    }

    static boolean isHubFacing(Level level, BlockPos pos, Direction direction) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof DynamoBlock && state.getValue(DynamoBlock.FACING) == direction;
    }
}
