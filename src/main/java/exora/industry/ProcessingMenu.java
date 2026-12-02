package exora.industry;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public final class ProcessingMenu extends AbstractContainerMenu {
    public static final int PREVIEW_X = 146;
    public static final int PREVIEW_Y = 76;
    private final SimpleContainer preview = new SimpleContainer(1);
    private final ProcessingKind kind;
    private final ProcessingEntity machine;
    private final ContainerLevelAccess access;
    private final SimpleContainerData view = new SimpleContainerData(7);

    public ProcessingMenu(ProcessingKind kind, int id, Inventory inventory) {
        this(kind, id, inventory, null, ContainerLevelAccess.NULL);
    }

    public ProcessingMenu(ProcessingKind kind, int id, Inventory inventory, ProcessingEntity machine,
            ContainerLevelAccess access) {
        super(kind.menu(), id);
        this.kind = kind;
        this.machine = machine;
        this.access = access;
        IItemHandler handler = machine == null ? new ItemStackHandler(kind.inputCount() + 1) : machine.slots();
        for (int input = 0; input < kind.inputCount(); input++) {
            int[] position = kind.inputPosition(input);
            addSlot(new SlotItemHandler(handler, input, position[0], position[1]) {
                @Override public void setChanged() { if (machine != null) machine.inventoryChanged(); }
            });
        }
        addSlot(new SlotItemHandler(handler, kind.inputCount(), kind.outputX(), kind.outputY()) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public void setChanged() { if (machine != null) machine.inventoryChanged(); }
        });
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, 16 + col * 18, kind.playerY() + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, 16 + col * 18, kind.playerY() + 58));
        if (kind.selector()) addSlot(new Slot(preview, 0, PREVIEW_X, PREVIEW_Y) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public boolean mayPickup(Player player) { return false; }
        });
        addDataSlots(view);
        refresh();
    }

    public ProcessingKind kind() { return kind; }
    public int stored() { return view.get(3); }
    public int spent() { return view.get(1); }
    public int needed() { return view.get(2); }
    public int selected() { return view.get(4); }
    public int matches() { return view.get(5); }
    public int cost() { return view.get(6); }
    public ProcessingCondition condition() {
        int index = view.get(0);
        return index < 0 || index >= ProcessingCondition.values().length
                ? ProcessingCondition.EMPTY : ProcessingCondition.values()[index];
    }

    public void refresh() {
        if (machine == null) return;
        view.set(0, machine.condition().ordinal());
        view.set(1, machine.spent());
        view.set(2, machine.needed());
        view.set(3, machine.stored());
        view.set(4, machine.selected());
        view.set(5, machine.matchCount());
        view.set(6, machine.cost());
        if (kind.selector()) preview.setItem(0, machine.preview());
    }

    @Override
    public void broadcastChanges() { refresh(); super.broadcastChanges(); }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (machine == null || !kind.selector() || !stillValid(player)) return false;
        if (button != 0 && button != 1) return false;
        machine.cycleRecipe(button == 0 ? -1 : 1);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= kind.inputCount() + 1 + 36) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int machineSlots = kind.inputCount() + 1;
        int playerStart = machineSlots;
        int playerEnd = playerStart + 36;
        int hotbarStart = playerStart + 27;
        if (index < machineSlots) {
            if (!moveItemStackTo(stack, playerStart, playerEnd, index == kind.inputCount())) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(stack, 0, kind.inputCount(), false)) {
                int start = index < hotbarStart ? hotbarStart : playerStart;
                int end = index < hotbarStart ? playerEnd : hotbarStart;
                if (!moveItemStackTo(stack, start, end, false)) return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return !player.isSpectator() && stillValid(access, player, kind.block())
                && (machine == null || access.evaluate((level, pos) -> level.getBlockEntity(pos) == machine, false));
    }

    /** Kept for tests that inspect the machine's live handler. */
    ContainerData view() { return view; }
}