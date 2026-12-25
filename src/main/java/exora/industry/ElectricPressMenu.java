package exora.industry;

import exora.core.MenuFields;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public final class ElectricPressMenu extends AbstractContainerMenu {
    private static final int PLAYER_START = 2;
    private static final int HOTBAR_START = PLAYER_START + 27;
    private static final int PLAYER_END = HOTBAR_START + 9;

    private final MenuFields view = new MenuFields(5);
    // Append the preview after both halves of the original five fields.
    private final MenuFields preview = new MenuFields(2);
    private final ElectricPressEntity press;
    private final ContainerLevelAccess access;

    public ElectricPressMenu(int id, Inventory inventory) {
        this(id, inventory, null, ContainerLevelAccess.NULL);
    }

    ElectricPressMenu(int id, Inventory inventory, ElectricPressEntity press, ContainerLevelAccess access) {
        super(ElectricalMachines.PRESS_MENU.get(), id);
        this.press = press;
        this.access = access;
        var handler = press == null ? new ItemStackHandler(3) : press.slots();
        addSlot(new SlotItemHandler(handler, ElectricPressEntity.INPUT, 19, 55) {
            @Override public void setChanged() { if (press != null) press.inventoryChanged(ElectricPressEntity.INPUT); }
        });
        addSlot(new SlotItemHandler(handler, ElectricPressEntity.OUTPUT, 146, 55) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public void setChanged() { if (press != null) press.inventoryChanged(ElectricPressEntity.OUTPUT); }
        });
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 16 + col * 18, 122 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 16 + col * 18, 180));
        addSlot(new SlotItemHandler(handler, ElectricPressEntity.FITTING, 45, 55) {
            @Override public void setChanged() { if (press != null) press.inventoryChanged(ElectricPressEntity.FITTING); }
        });
        addDataSlots(view.words());
        addDataSlots(preview.words());
        refresh();
    }

    private void refresh() {
        if (press == null) return;
        view.set(0, press.condition().ordinal());
        view.set(1, press.spent());
        view.set(2, press.needed());
        view.set(3, press.stored());
        view.set(4, press.runningRate());
        var product = press.product();
        preview.set(0, Item.getId(product.getItem()));
        preview.set(1, product.getCount());
    }

    @Override public void broadcastChanges() { refresh(); super.broadcastChanges(); }
    public ElectricPressEntity.Condition condition() { return ElectricPressEntity.Condition.values()[view.get(0)]; }
    public ItemStack product() { return new ItemStack(Item.byId(preview.get(0)), preview.get(1)); }
    public int spent() { return view.get(1); }
    public int needed() { return view.get(2); }
    public int stored() { return view.get(3); }
    public int runningRate() { return view.get(4); }

    @Override
    public boolean stillValid(Player player) {
        return !player.isSpectator() && stillValid(access, player, ElectricalMachines.ELECTRIC_PRESS.get())
                && (press == null || access.evaluate((level, pos) -> level.getBlockEntity(pos) == press, false));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (player.containerMenu != this || !stillValid(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < PLAYER_START || index == PLAYER_END) {
            if (!moveItemStackTo(stack, PLAYER_START, PLAYER_END, index == ElectricPressEntity.OUTPUT)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 1, false) && !moveItemStackTo(stack, PLAYER_END, PLAYER_END + 1, false)) {
            int start = index < HOTBAR_START ? HOTBAR_START : PLAYER_START;
            int end = index < HOTBAR_START ? PLAYER_END : HOTBAR_START;
            if (!moveItemStackTo(stack, start, end, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }
}
