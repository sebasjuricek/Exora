package exora.energy;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public final class CoalGeneratorMenu extends AbstractContainerMenu {
    private static final int PLAYER_START = 2;
    private static final int HOTBAR_START = PLAYER_START + 27;
    private static final int PLAYER_END = HOTBAR_START + 9;

    private final SimpleContainerData view = new SimpleContainerData(5);
    private final CoalGeneratorEntity generator;
    private final ContainerLevelAccess access;

    public CoalGeneratorMenu(int id, Inventory inventory) { this(id, inventory, null, ContainerLevelAccess.NULL); }

    CoalGeneratorMenu(int id, Inventory inventory, CoalGeneratorEntity generator, ContainerLevelAccess access) {
        super(ElectricalBlocks.GENERATOR_MENU.get(), id);
        this.generator = generator;
        this.access = access;
        ItemStackHandler handler = generator == null ? new ItemStackHandler(2) : generator.slots();
        addSlot(new SlotItemHandler(handler, CoalGeneratorEntity.FUEL, 30, 55) {
            @Override public void setChanged() { if (generator != null) generator.setChanged(); }
        });
        addSlot(new SlotItemHandler(handler, CoalGeneratorEntity.ASH, 146, 55) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public void setChanged() { if (generator != null) generator.setChanged(); }
        });
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 16 + col * 18, 122 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 16 + col * 18, 180));
        addDataSlots(view);
        refresh();
    }

    private void refresh() {
        if (generator == null) return;
        view.set(0, generator.condition().ordinal());
        view.set(1, generator.burnTime());
        view.set(2, generator.totalBurn());
        view.set(3, generator.stored());
        view.set(4, 0);
    }

    @Override public void broadcastChanges() { refresh(); super.broadcastChanges(); }
    public GeneratorCondition condition() { return GeneratorCondition.values()[Math.clamp(view.get(0), 0, GeneratorCondition.values().length - 1)]; }
    public int burnTime() { return view.get(1); }
    public int totalBurn() { return view.get(2); }
    public int stored() { return view.get(3); }

    @Override
    public boolean stillValid(Player player) {
        return !player.isSpectator() && stillValid(access, player, ElectricalBlocks.COAL_GENERATOR.get())
                && (generator == null || access.evaluate((level, pos) -> level.getBlockEntity(pos) == generator, false));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < PLAYER_START) {
            if (!moveItemStackTo(stack, PLAYER_START, PLAYER_END, index == 1)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 1, false)) {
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
