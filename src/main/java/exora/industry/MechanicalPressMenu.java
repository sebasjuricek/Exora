package exora.industry;

import exora.core.MenuFields;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class MechanicalPressMenu extends AbstractContainerMenu {
    private static final int PLAYER_START = 2;
    private static final int HOTBAR_START = PLAYER_START + 27;
    private static final int PLAYER_END = HOTBAR_START + 9;
    private static final int CONDITION = 0, PROGRESS = 1, REQUIRED = 2, CAN_CANCEL = 3;

    private static final int RESULT = 4, COUNT = 5, KEY = 6;
    private final MenuFields view = new MenuFields(KEY + 4);
    private Object observed;
    private UUID confirmation;
    private final MechanicalPressEntity press;
    private final Player viewer;

    public MechanicalPressMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(2), null);
    }

    MechanicalPressMenu(int id, Inventory inventory, MechanicalPressEntity press) {
        this(id, inventory, press, press);
    }

    private MechanicalPressMenu(int id, Inventory inventory, Container slots, MechanicalPressEntity press) {
        super(WorkshopMachines.PRESS_MENU.get(), id);
        this.press = press;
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
        addDataSlots(view.words());
        refresh();
    }

    private void refresh() {
        if (press == null) return;
        view.set(CONDITION, press.condition().ordinal());
        view.set(PROGRESS, press.progress());
        view.set(REQUIRED, press.required());
        var result = press.expectedProduct();
        view.set(RESULT, result.isEmpty() ? 0 : Item.getId(result.getItem()));
        view.set(COUNT, result.getCount());
        if (observed != press.reservation()) {
            observed = press.reservation();
            confirmation = press.ownsJob(viewer) ? UUID.randomUUID() : null;
            view.set(CAN_CANCEL, confirmation == null ? 0 : 1);
            long hi = confirmation == null ? 0 : confirmation.getMostSignificantBits();
            long lo = confirmation == null ? 0 : confirmation.getLeastSignificantBits();
            view.set(KEY, (int)(hi >>> 32));
            view.set(KEY+1, (int)hi);
            view.set(KEY+2, (int)(lo >>> 32));
            view.set(KEY+3, (int)lo);
        }
    }

    @Override
    public void broadcastChanges() {
        if (press != null && !stillValid(viewer)) return;
        refresh();
        super.broadcastChanges();
    }

    public ItemStack expectedProduct() {
        return new ItemStack(Item.byId(view.get(RESULT)), view.get(COUNT));
    }

    public PressActions.Recover recovery() {
        long hi = ((long)view.get(KEY) << 32) | Integer.toUnsignedLong(view.get(KEY+1));
        long lo = ((long)view.get(KEY+2) << 32) | Integer.toUnsignedLong(view.get(KEY+3));
        return new PressActions.Recover(containerId, new UUID(hi, lo));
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

    boolean recover(Player player, PressActions.Recover request) {
        if (request.menu() != containerId || press == null || player.containerMenu != this || !stillValid(player)
                || confirmation == null || !confirmation.equals(request.confirmation())
                || press.reservation() != observed) return false;
        ItemStack returned = press.cancelJob(player);
        if (returned.isEmpty()) return false;
        player.getInventory().placeItemBackInInventory(returned);
        broadcastChanges();
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return player == viewer && !player.isSpectator() && (press == null || press.accessible(player));
    }

    @Override public void clicked(int slot, int button, ClickType type, Player player) {
        if (player.containerMenu == this && stillValid(player)) super.clicked(slot, button, type, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (player.containerMenu != this || !stillValid(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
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
