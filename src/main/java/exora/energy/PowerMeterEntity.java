package exora.energy;

import exora.core.MachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
    private final long[] times = new long[WINDOW];
    private final int[] amounts = new int[WINDOW];
    private final int[] directions = new int[WINDOW];
    private long transferTick = Long.MIN_VALUE;
    private int current;
    private int signed;
    private int lastReading;
    private int lastDirection;
    private int peak;

    public PowerMeterEntity(BlockPos pos, BlockState state) { super(ElectricalBlocks.METER_ENTITY.get(), pos, state); }

    void record(int amount, BlockPos towards) {
        long now = level.getGameTime();
        if (transferTick != now) {
            transferTick = now;
            current = 0;
            signed = 0;
        }
        boolean right = worldPosition.relative(getBlockState().getValue(SupplyBlock.FACING).getCounterClockWise()).equals(towards);
        current += amount;
        signed += right ? amount : -amount;
        int index = Math.floorMod(now, WINDOW);
        times[index] = now;
        amounts[index] = current;
        lastReading = current;
        directions[index] = Integer.compare(signed, 0);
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
        int index = Math.floorMod(previous, WINDOW);
        return times[index] == previous ? amounts[index] : 0;
    }

    private int activeDirection() {
        return measured() == 0 ? 0 : directions[Math.floorMod(level.getGameTime() - 1, WINDOW)];
    }

    public int averageTenths() {
        if (level == null) return 0;
        long total = 0;
        long now = level.getGameTime();
        for (int i = 0; i < WINDOW; i++)
            if (times[i] < now && times[i] >= now - WINDOW) total += amounts[i];
        return Math.clamp(total * 10 / WINDOW, 0, Integer.MAX_VALUE);
    }

    public int lastReading() { return lastReading; }
    public int direction() { return lastDirection; }
    void run(Level world, BlockState state) {
        boolean lit = measured() > 0;
        if (state.getValue(SupplyBlock.LIT) != lit)
            world.setBlock(worldPosition, state.setValue(SupplyBlock.LIT, lit), Block.UPDATE_CLIENTS);
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public MachineMenu createMenu(int id, Inventory inventory, Player player) {
        return new MachineMenu(ElectricalBlocks.METER_MENU.get(), id, inventory, MachineMenu.Layout.METER, this,
                new ItemStackHandler(0), index -> switch (index) {
                    case 0 -> measured();
                    case 1 -> averageTenths();
                    case 2 -> lastReading;
                    case 3 -> lastDirection;
                    case 4 -> peak;
                    case 5 -> level instanceof ServerLevel server
                            ? LocalPowerGrid.meterLineRate(server, worldPosition, getBlockState().getValue(SupplyBlock.FACING))
                            : rating();
                    case 6 -> level instanceof ServerLevel server
                            && LocalPowerGrid.exceedsLimit(server, worldPosition) ? 1 : 0;
                    case 7 -> activeDirection();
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
        lastReading = Math.clamp(tag.getInt("LastReading"), 0, rating());
        peak = Math.clamp(tag.getInt("Peak"), lastReading, rating());
        lastDirection = Integer.compare(tag.getInt("LastDirection"), 0);
    }
}
