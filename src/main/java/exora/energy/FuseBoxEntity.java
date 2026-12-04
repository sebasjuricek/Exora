package exora.energy;

import exora.materials.ElectricalMaterials;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class FuseBoxEntity extends UtilityDevice {
    private static final int[] LIMITS = {16, 32, 64, 128};
    private static final int[] DELAYS = {10, 20, 40};
    private int selectedLimit = 1;
    private int selectedDelay = 1;
    private int overload;
    private int requested;
    private boolean tripped;
    private long lastForwardTick = Long.MIN_VALUE;


    public FuseBoxEntity(BlockPos pos, BlockState state) { super(UtilityBlocks.FUSE_ENTITY.get(), pos, state, 1); }

    @Override boolean accepts(ItemStack stack) { return stack.is(ElectricalMaterials.FUSE_CARTRIDGE.get()); }
    private boolean hasFuse() { return accepts(slots.getStackInSlot(0)); }
    public int limit() { return LIMITS[selectedLimit]; }
    public int delay() { return DELAYS[selectedDelay]; }
    public boolean tripped() { return tripped; }
    public boolean open() { return !hasFuse() || tripped; }
    public int demand() { return requested; }
    Direction lineIn() {
        Direction left = UtilityBlock.left(getBlockState());
        return getBlockState().getValue(UtilityBlock.REVERSED) ? left.getOpposite() : left;
    }

    @Override void run(ServerLevel server) {
        updateOpen();
        if (!open()) LocalPowerGrid.scheduleFuse(server, worldPosition);
    }

    void recordFlow(BlockPos towards) {
        if (worldPosition.relative(lineIn().getOpposite()).equals(towards))
            lastForwardTick = level.getGameTime();
    }

    void inspectDemand(ServerLevel server) {
        if (open()) return;
        Direction supply = lineIn();
        requested = LocalPowerGrid.branchDemand(server, worldPosition, supply.getOpposite(), limit() + 1);
        boolean recentlyPowered = lastForwardTick >= server.getGameTime() - 1;
        if (requested <= limit() || (!recentlyPowered && !LocalPowerGrid.hasSupply(server, worldPosition, supply))) {
            if (overload > 0) {
                overload = 0;
                setChanged();
            }
            return;
        }
        if (++overload >= delay()) {
            tripped = true;
            slots.extractItem(0, 1, false);
            updateOpen();
            server.playSound(null, worldPosition, SoundEvents.COPPER_BULB_TURN_OFF, SoundSource.BLOCKS, 0.65F, 0.65F);
        }
        setChanged();
    }

    private void updateOpen() {
        BlockState state = getBlockState();
        var next = state.setValue(UtilityBlock.OPEN, open()).setValue(UtilityBlock.LIT, tripped);
        if (state != next) UtilityBlock.updateConnection(level, worldPosition, next);
        updateSignal();
    }

    @Override void inventoryChanged() {
        super.inventoryChanged();
        if (level instanceof ServerLevel) {
            if (!hasFuse() && !tripped) {
                overload = 0;
                requested = 0;
            }
            updateOpen();
        }
    }

    @Override int signal() { return tripped ? 15 : 0; }

    @Override public boolean control(int id) {
        switch (id) {
            case 0 -> selectedLimit = (selectedLimit + 1) % LIMITS.length;
            case 1 -> selectedDelay = (selectedDelay + 1) % DELAYS.length;
            case 2 -> {
                if (!tripped || !hasFuse()) return false;
                tripped = false;
                updateOpen();
            }
            case 3 -> UtilityBlock.updateConnection(level, worldPosition, getBlockState().cycle(UtilityBlock.REVERSED));
            default -> { return false; }
        }
        requested = 0;
        overload = 0;
        lastForwardTick = Long.MIN_VALUE;
        setChanged();
        return true;
    }

    @Override public int read(int index) {
        return switch (index) {
            case 0 -> limit();
            case 1 -> delay();
            case 2 -> requested;
            case 3 -> overload;
            case 4 -> tripped ? 2 : hasFuse() ? 1 : 0;
            case 5 -> getBlockState().getValue(UtilityBlock.REVERSED) ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Limit", selectedLimit);
        tag.putInt("Delay", selectedDelay);
        tag.putInt("Overload", overload);
        tag.putBoolean("Tripped", tripped);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Limit")) selectedLimit = Math.clamp(tag.getInt("Limit"), 0, LIMITS.length - 1);
        if (tag.contains("Delay")) selectedDelay = Math.clamp(tag.getInt("Delay"), 0, DELAYS.length - 1);
        overload = Math.clamp(tag.getInt("Overload"), 0, delay());
        tripped = tag.getBoolean("Tripped");
    }
}
