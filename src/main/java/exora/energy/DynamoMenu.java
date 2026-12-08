package exora.energy;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class DynamoMenu extends AbstractContainerMenu {
    private final SimpleContainerData view = new SimpleContainerData(4);
    private final DynamoEntity dynamo;
    private final ContainerLevelAccess access;

    public DynamoMenu(int id, Inventory inventory) { this(id, inventory, null, ContainerLevelAccess.NULL); }

    DynamoMenu(int id, Inventory inventory, DynamoEntity dynamo, ContainerLevelAccess access) {
        super(ElectricalBlocks.DYNAMO_MENU.get(), id);
        this.dynamo = dynamo;
        this.access = access;
        addDataSlots(view);
        refresh();
    }

    private void refresh() {
        if (dynamo == null) return;
        view.set(0, dynamo.stored());
        view.set(1, dynamo.output());
        view.set(2, dynamo.condition());
        view.set(3, dynamo.outputLimit());
    }

    @Override public void broadcastChanges() { refresh(); super.broadcastChanges(); }
    public int stored() { return view.get(0); }
    public int output() { return view.get(1); }
    public int condition() { return view.get(2); }
    public int outputLimit() { return view.get(3); }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }

    @Override
    public boolean stillValid(Player player) {
        return !player.isSpectator() && stillValid(access, player, ElectricalBlocks.DYNAMO.get())
                && (dynamo == null || access.evaluate((level, pos) -> level.getBlockEntity(pos) == dynamo, false));
    }
}
