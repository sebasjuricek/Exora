package exora.industry;

import exora.core.machine.MachineKinds;
import exora.core.machine.MachineStatus;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stamps the same blanks the Workshop press accepts. One blank is reserved at the start of a job
 * and one plate is committed at the end, so an interruption never costs the player material.
 */
public final class ElectricPressEntity extends ProcessingMachineEntity {
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;
    public static final int RATE = 16;
    public static final int CAPACITY = 4000;

    public ElectricPressEntity(BlockPos pos, BlockState state) {
        super(ElectricMachines.PRESS_ENTITY.get(), pos, state, MachineKinds.ELECTRIC_PRESS, CAPACITY, RATE);
    }

    @Override
    protected void startJob() {
        if (level == null) return;
        ItemStack input = getItem(INPUT);
        if (input.isEmpty()) return;
        var found = level.getRecipeManager()
                .getRecipeFor(WorkshopMachines.PRESSING.get(), new SingleRecipeInput(input), level);
        if (found.isEmpty()) return;
        PressingRecipe recipe = found.get().value();
        ItemStack result = recipe.result().copy();
        if (!hasRoomFor(OUTPUT, result)) return;
        ItemStack reserved = input.split(1);
        setChanged();
        beginJob(List.of(reserved), List.of(result), recipe.energy());
    }

    @Override
    protected MachineStatus idleStatus() {
        ItemStack input = getItem(INPUT);
        if (input.isEmpty()) return getItem(OUTPUT).isEmpty() ? MachineStatus.IDLE : MachineStatus.COMPLETE;
        if (level == null) return MachineStatus.IDLE;
        boolean known = level.getRecipeManager()
                .getRecipeFor(WorkshopMachines.PRESSING.get(), new SingleRecipeInput(input), level).isPresent();
        return known ? MachineStatus.READY : MachineStatus.INVALID_INPUT;
    }

    @Override
    public boolean canPlaceIn(int slot, ItemStack stack) {
        return slot == INPUT;
    }
}
