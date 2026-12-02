package exora.industry;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;

public final class ElectricFurnaceEntity extends ProcessingEntity {
    public static final int SMELT_ENERGY = 800;

    public ElectricFurnaceEntity(BlockPos pos, BlockState state) {
        super(ElectricalMachines.FURNACE_ENTITY.get(), pos, state, ProcessingKind.ELECTRIC_FURNACE);
    }

    @Override
    protected boolean accepts(int slot, ItemStack stack) {
        return slot == 0 && level != null && level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(stack), level).isPresent();
    }

    @Override
    protected List<Match> matches() {
        ItemStack input = slots.getStackInSlot(0);
        if (input.isEmpty() || level == null) return List.of();
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), level)
                .map(holder -> List.of(new Match(holder.value().assemble(new SingleRecipeInput(input), level.registryAccess()),
                        SMELT_ENERGY, new int[] {0})))
                .orElse(List.of());
    }
}
