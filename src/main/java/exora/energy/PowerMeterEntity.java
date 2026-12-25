package exora.energy;

import exora.core.MachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public final class PowerMeterEntity extends BlockEntity implements MenuProvider {
    public static final int WINDOW = 20;
    // Leave room for this tick while displaying the last twenty complete ticks.
    private static final int RING = WINDOW + 1;
    private final long[] times = new long[RING];
    private final int[] amounts = new int[RING];
    private final int[] directions = new int[RING];
    private long transferTick = Long.MIN_VALUE;
    private int current;
    private int flow;
    private int dial;
    private int dialLimit;
    private float needle;
    private int lastReading;
    private int lastDirection;
    private int peak;

    public PowerMeterEntity(BlockPos pos, BlockState state) { super(ElectricalBlocks.METER_ENTITY.get(), pos, state); }

    void record(int amount, BlockPos towards) {
        long now = level.getGameTime();
        if (transferTick != now) {
            transferTick = now;
            current = 0;
            flow = 0;
        }
        boolean right = worldPosition.relative(getBlockState().getValue(SupplyBlock.FACING).getCounterClockWise()).equals(towards);
        current += amount;
        flow |= right ? 1 : 2;
        int index = Math.floorMod(now, RING);
        times[index] = now;
        amounts[index] = current;
        lastReading = current;
        directions[index] = flow == 3 ? 0 : flow == 1 ? 1 : -1;
        lastDirection = directions[index];
        peak = Math.max(peak, current);
        level.blockEntityChanged(worldPosition);
    }

    private int rating() {
        return ((LocalPowerGrid.Conductor) getBlockState().getBlock()).lineRate(getBlockState());
    }

    public int measured() {
        if (level == null) return 0;
        long previous = level.getGameTime() - 1;
        int index = Math.floorMod(previous, RING);
        return times[index] == previous ? amounts[index] : 0;
    }

    private int activeDirection() {
        return measured() == 0 ? 0 : directions[Math.floorMod(level.getGameTime() - 1, RING)];
    }

    public int averageTenths() {
        if (level == null) return 0;
        long total = 0;
        long now = level.getGameTime();
        for (int i = 0; i < RING; i++)
            if (times[i] < now && times[i] >= now - WINDOW) total += amounts[i];
        return Math.clamp(total * 10 / WINDOW, 0, Integer.MAX_VALUE);
    }

    public int peakReading() {
        if (rating() != LocalPowerGrid.INDUSTRIAL_RATE || level == null) return peak;
        long now = level.getGameTime();
        int value = 0;
        for (int i = 0; i < RING; i++)
            if (times[i] < now && times[i] >= now - WINDOW) value = Math.max(value, amounts[i]);
        return value;
    }

    public int lastReading() { return lastReading; }
    public int direction() { return lastDirection; }
    void run(Level world, BlockState state) {
        int reading = measured();
        boolean lit = reading > 0;
        if (state.getValue(SupplyBlock.LIT) != lit)
            world.setBlock(worldPosition, state.setValue(SupplyBlock.LIT, lit), Block.UPDATE_CLIENTS);
        if (rating() == LocalPowerGrid.INDUSTRIAL_RATE || !(world instanceof ServerLevel server)) return;
        int limit = lit ? LocalPowerGrid.meterLineRate(server, worldPosition, state.getValue(SupplyBlock.FACING)) : 0;
        if (reading != dial || dialLimit != limit) {
            dial = reading;
            dialLimit = limit;
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public float needle() { return needle; }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("Load", dialLimit > 0 ? Math.min(1f, (float) dial / dialLimit) : 0f);
        return tag;
    }

    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        needle = tag.getFloat("Load");
    }

    @Override public void onDataPacket(net.minecraft.network.Connection connection, ClientboundBlockEntityDataPacket packet,
            HolderLookup.Provider registries) { handleUpdateTag(packet.getTag(), registries); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public MachineMenu createMenu(int id, Inventory inventory, Player player) {
        return new MachineMenu(ElectricalBlocks.METER_MENU.get(), id, inventory, MachineMenu.Layout.METER, this,
                new ItemStackHandler(0), index -> switch (index) {
                    case 0 -> measured();
                    case 1 -> averageTenths();
                    case 2 -> lastReading;
                    case 3 -> lastDirection;
                    case 4 -> peakReading();
                    case 5 -> level instanceof ServerLevel server
                            ? LocalPowerGrid.meterLineRate(server, worldPosition, getBlockState().getValue(SupplyBlock.FACING))
                            : rating();
                    case 6 -> level instanceof ServerLevel server
                            && LocalPowerGrid.exceedsLimit(server, worldPosition) ? 1 : 0;
                    case 7 -> activeDirection();
                    case 8 -> rating();
                    default -> 0;
                });
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("LastReading", lastReading);
        tag.putInt("LastDirection", lastDirection);
        tag.putInt("Peak", peak);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        java.util.Arrays.fill(times, Long.MIN_VALUE);
        transferTick = Long.MIN_VALUE;
        dial = dialLimit = 0;
        lastReading = Math.clamp(tag.getInt("LastReading"), 0, rating());
        peak = Math.clamp(tag.getInt("Peak"), lastReading, rating());
        lastDirection = Integer.compare(tag.getInt("LastDirection"), 0);
    }
}
