package exora.energy;

import exora.core.MenuFields;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Read-only client mirrors, including the filter. No slot is an inventory endpoint. */
public final class StockMenu extends AbstractContainerMenu {
    private final MenuFields data = new MenuFields(7);
    private final LocalStockEntity device;
    private final Player viewer;
    private long refreshed = Long.MIN_VALUE;

    public StockMenu(int id, Inventory inventory) { this(id, inventory, null); }

    StockMenu(int id, Inventory inventory, LocalStockEntity device) {
        super(UtilityBlocks.STOCK_MENU.get(), id);
        this.device = device;
        viewer = inventory.player;
        var mirror = new SimpleContainer(55);
        for (int i = 0; i < 55; i++) {
            int x = i == 54 ? 13 : 16 + (i % 9) * 18;
            int y = i == 54 ? 46 : 69 + (i / 9) * 18;
            addSlot(new Slot(mirror, i, x, y) {
                @Override public boolean mayPickup(Player player) { return false; }
                @Override public boolean mayPlace(ItemStack stack) { return false; }
            });
        }
        addDataSlots(data.words());
        refresh();
    }

    public LocalStockEntity.State state() { return LocalStockEntity.State.values()[data.get(0)]; }
    public int count() { return data.get(1); }
    public int size() { return data.get(2); }
    public int setting(int id) { return LocalStockEntity.COUNTS[data.get(3 + id)]; }
    public int action(int id) { return id | (id == 2 ? source() ? 1 : 0 : data.get(3 + id)) << 2; }
    public boolean source() { return data.get(5) == 2; }
    public boolean paired() { return data.get(5) != 0; }
    public int energy() { return data.get(6); }

    private void refresh() {
        if (device == null || !stillValid(viewer)) return;
        refreshed = viewer.level().getGameTime();
        var chest = device.chest(viewer);
        int size = chest == null ? 0 : chest.stock().getContainerSize();
        int count = 0;
        for (int i = 0; i < 54; i++) {
            var item = i < size ? chest.stock().getItem(i) : ItemStack.EMPTY;
            if (!ItemStack.matches(item, getSlot(i).getItem())) getSlot(i).set(item.copy());
            if (device.filter().isEmpty() || ItemStack.isSameItemSameComponents(item, device.filter()))
                count += item.getCount();
        }
        getSlot(54).set(device.filter().copy());
        data.set(0, (chest == null ? LocalStockEntity.State.ACCESS : device.status()).ordinal());
        data.set(1, count);
        data.set(2, size);
        data.set(3, device.reserve());
        data.set(4, device.target());
        data.set(5, device.source() ? 2 : device.free() ? 0 : 1);
        data.set(6, device.energy());
    }

    @Override public boolean stillValid(Player player) {
        return viewer == player && (device == null || device.accessible(player));
    }

    @Override public void broadcastChanges() {
        if (device != null && viewer.level().getGameTime() - refreshed >= LocalStockEntity.PERIOD) refresh();
        super.broadcastChanges();
    }

    @Override public boolean clickMenuButton(Player player, int button) {
        if (device == null || !stillValid(player) || !device.control(player, button)) return false;
        refresh();
        broadcastChanges();
        return true;
    }

    @Override public void clicked(int slot, int button, ClickType type, Player player) {}
    @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
}
