package exora.core;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/** Shared inventory layout and server-side menu validation for the repeat-production devices. */
public class MachineMenu extends AbstractContainerMenu {
    public enum Layout {
        GENERATOR(30, 53, 146, 53), METER(),
        FURNACE(30, 53, 146, 53), MILL(30, 53, 146, 53),
        CRUSHER(30, 53, 132, 53, 157, 53), BOILER(27, 54), ENGINE(), PUMP(), WATER_TANK(),
        BENCH(22, 53, 44, 53, 66, 53, 88, 53, 146, 53), BANK(26, 58, 48, 58), DOCK(26, 55), FUSE(26, 57),
        STEELWORKS(11, 60, 34, 60, 57, 60, 146, 60, 170, 60),
        LATHE(11, 48, 46, 48, 11, 72, 46, 72, 158, 60),
        FIELD(12, 59), STILL(10, 57, 32, 57), GAS(10,57), MOLD(10, 49, 32, 49, 10, 76, 32, 76),
        GREASE_MILL(11, 56, 33, 56, 11, 77, 33, 77), LINE(12, 59), SWITCH(),
        ASSEMBLY(11, 48, 46, 48, 11, 72, 46, 72, 158, 60),
        DRUM(10, 57, 32, 57), CONVERTER(10, 57, 32, 57), GOVERNOR();

        final int[] coordinates;
        Layout(int... coordinates) { this.coordinates = coordinates; }
        public int inputs() {
            return switch (this) {
                case CRUSHER, CONVERTER -> 1;
                case MOLD -> 3;
                case GREASE_MILL -> 2;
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
        default boolean slotUnlocked(int slot) { return true; }
        default boolean accessible(Player player) { return true; }
        default boolean control(Player player, int id) { return control(id); }
        default boolean control(int id) { return false; }
    }

    private final Layout layout;
    private final BlockEntity device;
    private final View source;
    private final ContainerLevelAccess access;
    private final int fields;
    private final MenuFields data;
    private long ventUntil = Long.MIN_VALUE;

    public MachineMenu(MenuType<?> type, int id, Inventory inventory, Layout layout) {
        this(type, id, inventory, layout, null, new ItemStackHandler(layout.slots()), null);
    }

    public MachineMenu(MenuType<?> type, int id, Inventory inventory, Layout layout,
            BlockEntity device, ItemStackHandler handler, View source) {
        super(type, id);
        this.layout = layout;
        fields = switch (layout) {
            case BANK -> 10;
            case METER -> 9;
            case FIELD -> 28;
            case STILL, GAS, MOLD, DRUM, CONVERTER, GOVERNOR -> 40;
            case GREASE_MILL, LINE, SWITCH -> 36;
            default -> 8;
        };
        data = new MenuFields(fields);
        this.device = device;
        this.source = source;
        this.access = device == null ? ContainerLevelAccess.NULL
                : ContainerLevelAccess.create(device.getLevel(), device.getBlockPos());
        for (int i = 0; i < layout.slots(); i++) {
            boolean output = i >= layout.inputs() || layout == Layout.MOLD && i == 1;
            addSlot(new SlotItemHandler(handler, i, layout.x(i), layout.y(i)) {
                private boolean unlocked() { return source == null || source.slotUnlocked(getSlotIndex()); }
                @Override public boolean mayPickup(Player player) { return unlocked() && super.mayPickup(player); }
                @Override public boolean mayPlace(ItemStack stack) { return !output && unlocked() && super.mayPlace(stack); }
                @Override public void setChanged() { if (device != null) device.setChanged(); }
            });
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 16 + col * 18, 121 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 16 + col * 18, 179));
        addDataSlots(data.words());
        refresh();
    }

    private void refresh() {
        if (source == null) return;
        for (int index = 0; index < fields; index++) {
            data.set(index, source.read(index));
        }
    }

    @Override public void broadcastChanges() { refresh(); super.broadcastChanges(); }
    public Layout layout() { return layout; }
    public int value(int index) {
        return data.get(index);
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        // Include the selected index in the client action so a stale viewer cannot skip a peer's selection.
        if (source == null || id < 0 || !stillValid(player)) return false;
        if (layout == Layout.BOILER) {
            // Confirmation belongs to this viewer and this menu, never the shared boiler.
            long now = player.level().getGameTime();
            if (id == 1 && source.read(3) > 0) {
                ventUntil = now + 60;
                return true;
            }
            if (id != 0 || now > ventUntil) return false;
            ventUntil = Long.MIN_VALUE;
        }
        boolean changed = switch (layout) {
            case BENCH, STEELWORKS, LATHE -> source.stepRecipe((id & 1) == 0 ? -1 : 1, id >>> 1);
            default -> source.control(player, id);
        };
        if (changed) broadcastChanges();
        return changed;
    }

    @Override public boolean stillValid(Player player) {
        return !player.isSpectator() && (device == null
                || (source.accessible(player) && stillValid(access, player, device.getBlockState().getBlock())
                && access.evaluate((level, pos) -> level.getBlockEntity(pos) == device, false)));
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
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
