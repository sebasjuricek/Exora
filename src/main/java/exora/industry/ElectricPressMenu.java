package exora.industry;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public final class ElectricPressMenu extends AbstractContainerMenu {
    private static final int PLAYER_START = 2;
    private static final int ADDITION_SLOT = 38;
    private static final int HOTBAR_START = PLAYER_START + 27;
    private static final int PLAYER_END = HOTBAR_START + 9;

    private final SimpleContainerData view = new SimpleContainerData(4);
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
        addSlot(new SlotItemHandler(handler, ElectricPressEntity.INPUT, 30, 55) {
            @Override public void setChanged() { if (press != null) press.inventoryChanged(ElectricPressEntity.INPUT); }
        });
        addSlot(new SlotItemHandler(handler, ElectricPressEntity.OUTPUT, 146, 55) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public void setChanged() { if (press != null) press.inventoryChanged(ElectricPressEntity.OUTPUT); }
        });
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 16 + col * 18, 122 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 16 + col * 18, 180));
        // Appended after the player slots so existing menu indices and saved inventories stay stable.
        addSlot(new SlotItemHandler(handler, ElectricPressEntity.ADDITION, 50, 55) {
            @Override public void setChanged() { if (press != null) press.inventoryChanged(ElectricPressEntity.ADDITION); }
        });
        addDataSlots(view);
        refresh();
    }

    private void refresh() {
        if (press == null) return;
        view.set(0, press.condition().ordinal());
        view.set(1, press.spent());
        view.set(2, press.needed());
        view.set(3, press.stored());
    }

    @Override public void broadcastChanges() { refresh(); super.broadcastChanges(); }
    public ElectricPressEntity.Condition condition() { return ElectricPressEntity.Condition.values()[view.get(0)]; }
    public int spent() { return view.get(1); }
    public int needed() { return view.get(2); }
    public int stored() { return view.get(3); }

    @Override
    public boolean stillValid(Player player) {
        return !player.isSpectator() && stillValid(access, player, ElectricalMachines.ELECTRIC_PRESS.get())
                && (press == null || access.evaluate((level, pos) -> level.getBlockEntity(pos) == press, false));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < PLAYER_START || index == ADDITION_SLOT) {
            if (!moveItemStackTo(stack, PLAYER_START, PLAYER_END, index == ElectricPressEntity.OUTPUT)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, ElectricPressEntity.INPUT, ElectricPressEntity.INPUT + 1, false)
                && !moveItemStackTo(stack, ADDITION_SLOT, ADDITION_SLOT + 1, false)) {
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