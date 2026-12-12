package exora.core;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/** Shared inventory layout and server-side menu validation for the repeat-production devices. */
public final class MachineMenu extends AbstractContainerMenu {
    public enum Layout {
        GENERATOR(30, 53, 146, 53), METER(),
        FURNACE(30, 53, 146, 53), MILL(30, 53, 146, 53),
        CRUSHER(30, 53, 132, 53, 157, 53), BOILER(27, 54), ENGINE(), PUMP(), WATER_TANK(),
        BENCH(22, 53, 44, 53, 66, 53, 88, 53, 146, 53), BANK(26, 58, 48, 58), DOCK(26, 55), FUSE(26, 57),
        STEELWORKS(11, 60, 34, 60, 57, 60, 146, 60, 170, 60),
        LATHE(11, 48, 46, 48, 11, 72, 46, 72, 158, 60),
        ASSEMBLY(11, 48, 46, 48, 11, 72, 46, 72, 158, 60);

        final int[] coordinates;
        Layout(int... coordinates) { this.coordinates = coordinates; }
        public int inputs() {
            return switch (this) {
                case CRUSHER -> 1;
                case STEELWORKS -> 3;
                case GENERATOR, FURNACE, MILL, BENCH, LATHE, ASSEMBLY -> slots() - 1;
                default -> slots();
            };
        }
        public int slots() { return coordinates.length / 2; }
        public int x(int slot) { return coordinates[slot * 2]; }
        public int y(int slot) { return coordinates[slot * 2 + 1]; }
    }

    public interface View {
        int read(int index);
        default boolean stepRecipe(int direction, int expected) { return false; }
        default boolean control(int id) { return false; }
    }

    private final Layout layout;
    private final BlockEntity device;
    private final View source;
    private final ContainerLevelAccess access;
    private static final int VIEW_FIELDS = 8;
    private final SimpleContainerData data;

    public MachineMenu(MenuType<?> type, int id, Inventory inventory, Layout layout) {
        this(type, id, inventory, layout, null, new ItemStackHandler(layout.slots()), null);
    }

    public MachineMenu(MenuType<?> type, int id, Inventory inventory, Layout layout,
            BlockEntity device, ItemStackHandler handler, View source) {
        super(type, id);
        this.layout = layout;
        data = new SimpleContainerData(layout == Layout.BANK ? 2 * VIEW_FIELDS : VIEW_FIELDS);
        this.device = device;
        this.source = source;
        this.access = device == null ? ContainerLevelAccess.NULL
                : ContainerLevelAccess.create(device.getLevel(), device.getBlockPos());
        for (int i = 0; i < layout.slots(); i++) {
            boolean output = i >= layout.inputs();
            addSlot(new SlotItemHandler(handler, i, layout.x(i), layout.y(i)) {
                @Override public boolean mayPlace(ItemStack stack) { return !output && super.mayPlace(stack); }
                @Override public void setChanged() { if (device != null) device.setChanged(); }
            });
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 16 + col * 18, 121 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 16 + col * 18, 179));
        addDataSlots(data);
        refresh();
    }

    private void refresh() {
        if (source == null) return;
        for (int index = 0; index < VIEW_FIELDS; index++) {
            int value = source.read(index);
            data.set(index, layout == Layout.BANK ? (short) value : value);
            // Vanilla synchronizes signed shorts. Only the bank uses wide fields.
            if (layout == Layout.BANK) data.set(index + VIEW_FIELDS, value >>> 16);
        }
    }

    @Override public void broadcastChanges() { refresh(); super.broadcastChanges(); }
    public Layout layout() { return layout; }
    public int value(int index) {
        int value = data.get(index);
        return layout == Layout.BANK ? (value & 0xffff) | (data.get(index + VIEW_FIELDS) << 16) : value;
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        // Include the selected index in the client action so a stale viewer cannot skip a peer's selection.
        if (source == null || id < 0 || !stillValid(player)) return false;
        boolean changed = switch (layout) {
            case BENCH, STEELWORKS, LATHE, ASSEMBLY -> source.stepRecipe((id & 1) == 0 ? -1 : 1, id >>> 1);
            default -> source.control(id);
        };
        if (changed) broadcastChanges();
        return changed;
    }

    @Override public boolean stillValid(Player player) {
        return !player.isSpectator() && (device == null
                || (stillValid(access, player, device.getBlockState().getBlock())
                && access.evaluate((level, pos) -> level.getBlockEntity(pos) == device, false)));
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        int start = layout.slots();
        int hotbar = start + 27;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < start) {
            if (!moveItemStackTo(stack, start, hotbar + 9, index >= layout.inputs())) return ItemStack.EMPTY;
        } else if (start == 0 || !moveItemStackTo(stack, 0, layout.inputs(), false)) {
            if (!(index < hotbar ? moveItemStackTo(stack, hotbar, hotbar + 9, false)
                    : moveItemStackTo(stack, start, hotbar, false))) return ItemStack.EMPTY;
        }
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
