package exora.energy;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class PowerMeterMenu extends AbstractContainerMenu {
    private final SimpleContainerData view = new SimpleContainerData(6);
    private final PowerMeterEntity meter;
    private final ContainerLevelAccess access;

    public PowerMeterMenu(int id, Inventory inventory) { this(id, inventory, null, ContainerLevelAccess.NULL); }

    PowerMeterMenu(int id, Inventory inventory, PowerMeterEntity meter, ContainerLevelAccess access) {
        super(ElectricalBlocks.METER_MENU.get(), id);
        this.meter = meter;
        this.access = access;
        addDataSlots(view);
        refresh();
    }

    private void refresh() {
        if (meter == null) return;
        view.set(0, meter.lastTransfer());
        view.set(1, meter.average());
        view.set(2, meter.direction());
        view.set(3, meter.limit());
        view.set(4, meter.currentTransfer());
        view.set(5, meter.peak());
    }

    @Override public void broadcastChanges() { refresh(); super.broadcastChanges(); }
    public int lastTransfer() { return view.get(0); }
    public int average() { return view.get(1); }
    public int direction() { return view.get(2); }
    public int limit() { return view.get(3); }
    public int currentTransfer() { return view.get(4); }
    public int peak() { return view.get(5); }

    @Override
    public boolean stillValid(Player player) {
        return !player.isSpectator() && stillValid(access, player, ElectricalBlocks.POWER_METER.get())
                && (meter == null || access.evaluate((level, pos) -> level.getBlockEntity(pos) == meter, false));
    }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
