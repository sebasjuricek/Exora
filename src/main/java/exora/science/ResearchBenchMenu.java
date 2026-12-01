package exora.science;

import exora.core.WorkshopProgress;
import exora.core.WorkshopProgress.Stage;
import exora.materials.WorkshopMaterials;
import exora.industry.ElectricalMachines;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ResearchBenchMenu extends AbstractContainerMenu {
    public static final int RESEARCH = 0, COMMISSION = 1, ELECTRICAL = 2, COMMISSION_GRID = 3;
    private static final int STAGE = 0, HAND_TOOLING = 1, COPPER = 2, IRON = 3, ASSEMBLY = 4, PLATE = 5, REDSTONE = 6, CIRCUIT = 7;
    private final SimpleContainerData view = new SimpleContainerData(8);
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
        view.set(STAGE, WorkshopProgress.get(player.serverLevel()).stage(player.getUUID()).ordinal());
        view.set(HAND_TOOLING, WorkshopResearch.shapedBlank(player) ? 1 : 0);
        view.set(COPPER, WorkshopResearch.carried(player, Items.COPPER_INGOT).isEmpty() ? 0 : 1);
        view.set(IRON, WorkshopResearch.carried(player, Items.IRON_INGOT).isEmpty() ? 0 : 1);
        view.set(ASSEMBLY, WorkshopResearch.carried(player, WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get()).isEmpty() ? 0 : 1);
        view.set(PLATE, WorkshopResearch.carried(player, WorkshopMaterials.COPPER_PRESSED_PLATE.get()).isEmpty() ? 0 : 1);
        view.set(REDSTONE, WorkshopResearch.carried(player, Items.REDSTONE).isEmpty() ? 0 : 1);
        view.set(CIRCUIT, WorkshopResearch.carried(player, ElectricalMachines.BASIC_CIRCUIT.get()).isEmpty() ? 0 : 1);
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
    public boolean hasPlate() { return view.get(PLATE) != 0; }
    public boolean hasRedstone() { return view.get(REDSTONE) != 0; }
    public boolean hasCircuit() { return view.get(CIRCUIT) != 0; }

    public boolean canLearnElectrical() { return stage() == Stage.COMMISSIONED && hasPlate() && hasRedstone(); }
    public boolean canCommissionGrid() { return stage() == Stage.METERED_CIRCUIT && hasCircuit(); }

    public boolean canResearch() {
        return stage() == Stage.NEW && shapedBlank() && hasCopper() && hasIron();
    }

    public boolean canCommission() {
        return stage() == Stage.POWERED_PRESSING && hasAssembly();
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
            case ELECTRICAL -> {
                if (!canLearnElectrical() || !progress.advance(player.getUUID(), Stage.ELECTRICAL_FUNDAMENTALS)) return false;
                WorkshopResearch.carried(player, WorkshopMaterials.COPPER_PRESSED_PLATE.get()).shrink(1);
                WorkshopResearch.carried(player, Items.REDSTONE).shrink(1);
                player.getInventory().setChanged();
                WorkshopResearch.grantElectricalRecipes(player);
            }
            case COMMISSION_GRID -> {
                if (!canCommissionGrid() || !progress.advance(player.getUUID(), Stage.GRID_COMMISSIONED)) return false;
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
