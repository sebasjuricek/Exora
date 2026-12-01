package exora.industry;

import exora.core.machine.MachineKinds;
import exora.core.machine.MachineStatus;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fires and smelts from the local line. It reads the vanilla smelting definitions, so a pack author
 * changes ore processing in one place and both the furnace and the guidebook stay correct.
 */
public final class ElectricFurnaceEntity extends ProcessingMachineEntity {
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;
    public static final int RATE = 20;
    public static final int ENERGY = 800;
    public static final int CAPACITY = 4000;

    public ElectricFurnaceEntity(BlockPos pos, BlockState state) {
        super(ElectricMachines.FURNACE_ENTITY.get(), pos, state, MachineKinds.ELECTRIC_FURNACE, CAPACITY, RATE);
    }

    @Override
    protected void startJob() {
        if (level == null) return;
        ItemStack input = getItem(INPUT);
        if (input.isEmpty()) return;
        var found = level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), level);
        if (found.isEmpty()) return;
        ItemStack result = found.get().value().assemble(new SingleRecipeInput(input), level.registryAccess());
        if (result.isEmpty() || !hasRoomFor(OUTPUT, result)) return;
        ItemStack reserved = input.split(1);
        setChanged();
        beginJob(List.of(reserved), List.of(result), ENERGY);
    }

    @Override
    protected MachineStatus idleStatus() {
        ItemStack input = getItem(INPUT);
        if (input.isEmpty()) return getItem(OUTPUT).isEmpty() ? MachineStatus.IDLE : MachineStatus.COMPLETE;
        if (level == null) return MachineStatus.IDLE;
        boolean known = level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), level).isPresent();
        return known ? MachineStatus.READY : MachineStatus.INVALID_INPUT;
    }

    @Override
    public boolean canPlaceIn(int slot, ItemStack stack) {
        return slot == INPUT;
    }
}
