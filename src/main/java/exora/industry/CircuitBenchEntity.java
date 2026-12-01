package exora.industry;

import exora.core.WorkshopProgress;
import exora.core.WorkshopProgress.Stage;
import exora.energy.DynamoEntity;
import exora.energy.WorkshopGrid;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;

public final class CircuitBenchEntity extends BlockEntity {
    private static final int COST = 128;
    private static final int INTERVAL = 4;
    private static final int REQUIRED_METERED_PULSES = 4;
    private final NonNullList<ItemStack> reserved = NonNullList.withSize(3, ItemStack.EMPTY);
    private UUID operator;
    private int work;
    private boolean circuitReady;
    private int meteredPulses;
    private long lastPulse = -INTERVAL - 1;
    private WorkshopGrid.Supply supply = WorkshopGrid.Supply.DISCONNECTED;

    public CircuitBenchEntity(BlockPos pos, BlockState state) {
        super(ElectricalMachines.CIRCUIT_ENTITY.get(), pos, state);
    }

    Component interact(Player player) {
        if (!(level instanceof ServerLevel server)) return Component.empty();
        if (circuitReady) {
            circuitReady = false;
            setChanged();
            player.getInventory().placeItemBackInInventory(new ItemStack(ElectricalMachines.BASIC_CIRCUIT.get()));
            return Component.translatable("grid.exora.collected");
        }
        if (operator != null) {
            if (player.isShiftKeyDown() && operator.equals(player.getUUID())) {
                for (ItemStack stack : reserved) if (!stack.isEmpty()) player.getInventory().placeItemBackInInventory(stack.copy());
                clearJob();
                return Component.translatable("grid.exora.cancelled");
            }
            return status();
        }
        if (player.isShiftKeyDown()) return Component.translatable("grid.exora.ingredients");
        if (!WorkshopProgress.get(server).stage(player.getUUID()).includes(Stage.ELECTRICAL_FUNDAMENTALS))
            return Component.translatable("grid.exora.locked");
        var inputs = List.of(ElectricalMachines.COPPER_WIRE.get(), ElectricalMachines.FIRED_CERAMIC_TILE.get(), Items.REDSTONE);
        var inventory = player.getInventory();
        var found = inputs.stream().map(item -> findInput(player, item)).toList();
        if (found.stream().anyMatch(ItemStack::isEmpty)) return Component.translatable("grid.exora.ingredients");
        for (int i = 0; i < reserved.size(); i++) reserved.set(i, found.get(i).split(1));
        inventory.setChanged();
        operator = player.getUUID();
        setChanged();
        schedule();
        return Component.translatable("grid.exora.started");
    }

    private static ItemStack findInput(Player player, Item item) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(item)) return stack;
        }
        return ItemStack.EMPTY;
    }

    private Component status() {
        String key = switch (supply) {
            case DISCONNECTED -> "grid.exora.disconnected";
            case EMPTY -> "grid.exora.no_charge";
            case DELIVERED -> "grid.exora.progress";
        };
        if (level != null && supply == WorkshopGrid.Supply.DELIVERED && level.getGameTime() - lastPulse > 2 * INTERVAL)
            key = "grid.exora.disconnected";
        return Component.translatable(key, work, COST, meteredPulses, REQUIRED_METERED_PULSES);
    }

    private void schedule() {
        if (operator != null && level instanceof ServerLevel server) server.scheduleTick(worldPosition, getBlockState().getBlock(), INTERVAL);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        schedule();
    }

    void work(ServerLevel server) {
        if (operator == null) return;
        int requested = Math.min(DynamoEntity.TRANSFER, COST - work);
        var delivery = WorkshopGrid.draw(server, worldPosition, requested);
        long now = server.getGameTime();
        supply = delivery.supply();
        if (now - lastPulse != INTERVAL) meteredPulses = 0;
        if (delivery.amount() == DynamoEntity.TRANSFER && delivery.metered()) {
            meteredPulses = Math.min(REQUIRED_METERED_PULSES, meteredPulses + 1);
        } else {
            meteredPulses = 0;
        }
        lastPulse = now;
        work += delivery.amount();
        if (work == COST) {
            UUID finished = operator;
            boolean qualified = meteredPulses == REQUIRED_METERED_PULSES;
            circuitReady = true;
            clearJob();
            if (qualified) NeoForge.EVENT_BUS.post(new CircuitProductionEvent(server, finished));
        } else {
            if (delivery.amount() > 0) setChanged();
            schedule();
        }
    }

    private void clearJob() {
        operator = null;
        work = 0;
        reserved.clear();
        meteredPulses = 0;
        lastPulse = -INTERVAL - 1;
        supply = WorkshopGrid.Supply.DISCONNECTED;
        setChanged();
    }

    void dropContents(Level world) {
        Containers.dropContents(world, worldPosition, reserved);
        if (circuitReady) {
            Containers.dropItemStack(world, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    new ItemStack(ElectricalMachines.BASIC_CIRCUIT.get()));
            circuitReady = false;
        }
        clearJob();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        operator = tag.hasUUID("Operator") ? tag.getUUID("Operator") : null;
        circuitReady = tag.getBoolean("CircuitReady");
        work = operator == null ? 0 : Mth.clamp(tag.getInt("Work"), 0, COST - 1);
        meteredPulses = 0;
        lastPulse = -INTERVAL - 1;
        supply = WorkshopGrid.Supply.DISCONNECTED;
        reserved.clear();
        ContainerHelper.loadAllItems(tag, reserved, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (operator != null) tag.putUUID("Operator", operator);
        tag.putInt("Work", work);
        tag.putBoolean("CircuitReady", circuitReady);
        ContainerHelper.saveAllItems(tag, reserved, registries);
    }
}
