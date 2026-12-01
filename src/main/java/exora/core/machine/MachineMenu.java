package exora.core.machine;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * One menu for every machine panel in the mod. The server constructor binds the real block entity;
 * the client constructor binds a placeholder container of the same size and receives the gauge
 * values through {@link SimpleContainerData}, exactly like a vanilla furnace.
 */
public final class MachineMenu extends AbstractContainerMenu {
    public static final int DATA_ENERGY = 0;
    public static final int DATA_CAPACITY = 1;
    public static final int DATA_PROGRESS = 2;
    public static final int DATA_REQUIRED = 3;
    public static final int DATA_STATUS = 4;
    public static final int DATA_CANCEL = 5;
    /** Button id used by every panel that can return a reserved job. */
    public static final int CANCEL_JOB = 64;
    private static final int DATA_SIZE = 6;

    private final MachineKind kind;
    private final Container container;
    private final ContainerLevelAccess access;
    private final BlockEntity machine;
    private final Player viewer;
    private final SimpleContainerData data = new SimpleContainerData(DATA_SIZE);
    private final int playerStart;

    /** Client constructor used by the registered menu type factory. */
    public MachineMenu(MachineKind kind, int id, Inventory inventory) {
        this(kind, id, inventory, new SimpleContainer(kind.slotCount()), ContainerLevelAccess.NULL, null);
    }

    /** Server constructor that binds the real machine inventory. */
    public MachineMenu(MachineKind kind, int id, Inventory inventory, Container container, ContainerLevelAccess access) {
        this(kind, id, inventory, container, access, container instanceof BlockEntity entity ? entity : null);
    }

    private MachineMenu(MachineKind kind, int id, Inventory inventory, Container container,
            ContainerLevelAccess access, BlockEntity machine) {
        super(kind.menuType(), id);
        this.kind = kind;
        this.container = container;
        this.access = access;
        this.machine = machine;
        this.viewer = inventory.player;

        for (int index = 0; index < kind.slotCount(); index++) {
            final int slotIndex = index;
            MachineKind.SlotSpec spec = kind.slots().get(index);
            addSlot(new Slot(container, index, spec.x(), spec.y()) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    if (spec.output()) return false;
                    return !(container instanceof MachineContainer machineContainer)
                            || machineContainer.canPlaceIn(slotIndex, stack);
                }
            });
        }
        this.playerStart = kind.slotCount();
        int invY = kind.inventoryY();
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + (row + 1) * 9, 16 + column * 18, invY + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 16 + column * 18, invY + 58));
        }
        addDataSlots(data);
        refresh();
    }

    public MachineKind kind() {
        return kind;
    }

    private void refresh() {
        if (!(container instanceof MachineContainer view)) return;
        data.set(DATA_ENERGY, view.energyStored());
        data.set(DATA_CAPACITY, view.energyCapacity());
        data.set(DATA_PROGRESS, view.progress());
        data.set(DATA_REQUIRED, view.required());
        data.set(DATA_STATUS, view.status().ordinal());
        data.set(DATA_CANCEL, view.canCancel() ? 1 : 0);
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    public int energy() {
        return data.get(DATA_ENERGY);
    }

    public int capacity() {
        return data.get(DATA_CAPACITY);
    }

    public int progress() {
        return data.get(DATA_PROGRESS);
    }

    public int required() {
        return data.get(DATA_REQUIRED);
    }

    public MachineStatus status() {
        return MachineStatus.byIndex(data.get(DATA_STATUS));
    }

    public boolean canCancel() {
        return data.get(DATA_CANCEL) != 0;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (player.containerMenu != this || !stillValid(player)) return false;
        if (!(container instanceof MachineContainer view)) return false;
        if (id == CANCEL_JOB) {
            if (!view.canCancel()) return false;
            view.cancel(player);
        } else {
            view.runAction(player, id);
        }
        broadcastChanges();
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        if (player != viewer || player.isSpectator()) return false;
        if (machine == null) return !(container instanceof MachineContainer);
        return stillValid(access, player, machine.getBlockState().getBlock());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int playerEnd = slots.size();
        if (index < playerStart) {
            if (!moveItemStackTo(stack, playerStart, playerEnd, true)) return ItemStack.EMPTY;
        } else {
            boolean moved = false;
            for (int target = 0; target < playerStart && !moved; target++) {
                if (!kind.isOutput(target)) moved = moveItemStackTo(stack, target, target + 1, false);
            }
            if (!moved) {
                int hotbarStart = playerEnd - 9;
                int start = index < hotbarStart ? hotbarStart : playerStart;
                int end = index < hotbarStart ? playerEnd : hotbarStart;
                if (!moveItemStackTo(stack, start, end, false)) return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setByPlayer(stack);
        slot.onTake(player, stack);
        return original;
    }
}
