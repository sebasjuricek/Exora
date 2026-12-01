package exora.science;

import exora.core.WorkshopProgress;
import exora.core.WorkshopProgress.Stage;
import exora.materials.WorkshopMaterials;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ResearchBenchMenu extends AbstractContainerMenu {
    public static final int RESEARCH = 0, COMMISSION = 1, ROTARY_DRIVES = 2;
    private static final int STAGE = 0, HAND_TOOLING = 1, COPPER = 2, IRON = 3, ASSEMBLY = 4, ROTARY = 5;
    private final SimpleContainerData view = new SimpleContainerData(6);
    private final Player owner;
    private final ContainerLevelAccess access;

    public ResearchBenchMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public ResearchBenchMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(WorkshopResearch.MENU.get(), id);
        this.owner = inventory.player;
        this.access = access;
        addDataSlots(view);
        refresh();
    }

    private void refresh() {
        if (!(owner instanceof ServerPlayer player)) return;
        var progress = WorkshopProgress.get(player.serverLevel());
        view.set(STAGE, progress.stage(player.getUUID()).ordinal());
        view.set(ROTARY, progress.knowsRotaryDrives(player.getUUID()) ? 1 : 0);
        view.set(HAND_TOOLING, WorkshopResearch.shapedBlank(player) ? 1 : 0);
        view.set(COPPER, WorkshopResearch.carried(player, Items.COPPER_INGOT).isEmpty() ? 0 : 1);
        view.set(IRON, WorkshopResearch.carried(player, Items.IRON_INGOT).isEmpty() ? 0 : 1);
        view.set(ASSEMBLY, WorkshopResearch.carried(player, WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get()).isEmpty() ? 0 : 1);
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    public Stage stage() { return Stage.values()[view.get(STAGE)]; }
    public boolean shapedBlank() { return view.get(HAND_TOOLING) != 0; }
    public boolean hasCopper() { return view.get(COPPER) != 0; }
    public boolean hasIron() { return view.get(IRON) != 0; }
    public boolean hasAssembly() { return view.get(ASSEMBLY) != 0; }
    public boolean knowsRotaryDrives() { return view.get(ROTARY) != 0; }

    public boolean canResearch() {
        return stage() == Stage.NEW && shapedBlank() && hasCopper() && hasIron();
    }

    public boolean canCommission() {
        return stage() == Stage.POWERED_PRESSING && hasAssembly();
    }

    public boolean canLearnRotaryDrives() {
        return stage().includes(Stage.POWERED_PRESSING) && hasAssembly() && !knowsRotaryDrives();
    }

    @Override
    public boolean clickMenuButton(Player sender, int button) {
        if (!(sender instanceof ServerPlayer player) || sender != owner || sender.containerMenu != this
                || sender.isSpectator() || !stillValid(sender)) return false;
        // Inventory and evidence can change after the client's last snapshot.
        refresh();
        var progress = WorkshopProgress.get(player.serverLevel());
        switch (button) {
            case RESEARCH -> {
                if (!canResearch() || !progress.advance(player.getUUID(), Stage.MECHANICAL_WORKING)) return false;
                WorkshopResearch.carried(player, Items.COPPER_INGOT).shrink(1);
                WorkshopResearch.carried(player, Items.IRON_INGOT).shrink(1);
                player.getInventory().setChanged();
                WorkshopResearch.grantRecipes(player);
            }
            case COMMISSION -> {
                if (!canCommission() || !progress.advance(player.getUUID(), Stage.COMMISSIONED)) return false;
            }
            case ROTARY_DRIVES -> {
                if (!canLearnRotaryDrives() || !progress.learnRotaryDrives(player.getUUID())) return false;
                WorkshopResearch.grantRotaryRecipes(player);
            }
            default -> { return false; }
        }
        broadcastChanges();
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return player == owner && stillValid(access, player, WorkshopResearch.BENCH.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
