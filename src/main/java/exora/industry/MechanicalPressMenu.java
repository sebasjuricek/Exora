package exora.industry;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class MechanicalPressMenu extends AbstractContainerMenu {
    public static final int CANCEL_JOB = 0;
    private static final int PLAYER_START = 2;
    private static final int HOTBAR_START = PLAYER_START + 27;
    private static final int PLAYER_END = HOTBAR_START + 9;
    private static final int CONDITION = 0, PROGRESS = 1, REQUIRED = 2, CAN_CANCEL = 3;

    private final SimpleContainerData view = new SimpleContainerData(4);
    private final ContainerLevelAccess access;
    private final MechanicalPressEntity press;
    private final Player viewer;

    public MechanicalPressMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(2), null, ContainerLevelAccess.NULL);
    }

    MechanicalPressMenu(int id, Inventory inventory, MechanicalPressEntity press, ContainerLevelAccess access) {
        this(id, inventory, press, press, access);
    }

    private MechanicalPressMenu(int id, Inventory inventory, Container slots, MechanicalPressEntity press,
            ContainerLevelAccess access) {
        super(WorkshopMachines.PRESS_MENU.get(), id);
        this.press = press;
        this.access = access;
        this.viewer = inventory.player;
        addSlot(new Slot(slots, MechanicalPressEntity.INPUT, 29, 54) {
            @Override
            public boolean mayPlace(ItemStack stack) { return slots.canPlaceItem(getContainerSlot(), stack); }
        });
        addSlot(new Slot(slots, MechanicalPressEntity.OUTPUT, 147, 54) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + (row + 1) * 9, 16 + column * 18, 120 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) addSlot(new Slot(inventory, column, 16 + column * 18, 178));
        addDataSlots(view);
        refresh();
    }

    private void refresh() {
        if (press == null) return;
        view.set(CONDITION, press.condition().ordinal());
        view.set(PROGRESS, press.progress());
        view.set(REQUIRED, press.required());
        view.set(CAN_CANCEL, press.ownsJob(viewer) ? 1 : 0);
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    public int progress() { return view.get(PROGRESS); }
    public int required() { return view.get(REQUIRED); }
    public boolean canCancel() { return view.get(CAN_CANCEL) != 0; }
    public MechanicalPressEntity.Condition condition() { return MechanicalPressEntity.Condition.values()[view.get(CONDITION)]; }

    public Component status() {
        return switch (condition()) {
            case EMPTY -> Component.translatable("press.exora.empty");
            case LOADED -> Component.translatable("press.exora.loaded");
            case WORKING -> Component.translatable("press.exora.turn");
            case BLOCKED -> Component.translatable("press.exora.blocked");
            case PAUSED -> Component.translatable("press.exora.paused");
            case NO_CRANK -> Component.translatable("press.exora.no_crank");
            case INVALID -> Component.translatable("press.exora.missing_recipe");
            case OUTPUT -> Component.translatable("press.exora.collect");
        };
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != CANCEL_JOB || press == null || player.containerMenu != this || !stillValid(player)) return false;
        ItemStack returned = press.cancelJob(player);
        if (returned.isEmpty()) return false;
        player.getInventory().placeItemBackInInventory(returned);
        broadcastChanges();
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return player == viewer && !player.isSpectator() && stillValid(access, player, WorkshopMachines.MECHANICAL_PRESS.get())
                && (press == null || access.evaluate((level, pos) -> level.getBlockEntity(pos) == press, false));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < PLAYER_START) {
            if (!moveItemStackTo(stack, PLAYER_START, PLAYER_END, index == MechanicalPressEntity.OUTPUT)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, MechanicalPressEntity.INPUT, MechanicalPressEntity.INPUT + 1, false)) {
            int start = index < HOTBAR_START ? HOTBAR_START : PLAYER_START;
            int end = index < HOTBAR_START ? PLAYER_END : HOTBAR_START;
            if (!moveItemStackTo(stack, start, end, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setByPlayer(stack);
        slot.onTake(player, stack);
        return original;
    }
}
