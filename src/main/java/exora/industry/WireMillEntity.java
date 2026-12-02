package exora.industry;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;

public final class WireMillEntity extends ProcessingEntity {
    public WireMillEntity(BlockPos pos, BlockState state) {
        super(ElectricalMachines.MILL_ENTITY.get(), pos, state, ProcessingKind.WIRE_MILL);
    }

    @Override
    protected boolean accepts(int slot, ItemStack stack) {
        return slot == 0 && level != null && level.getRecipeManager()
                .getRecipeFor(ElectricalMachines.WIRE_MILLING.get(), new SingleRecipeInput(stack), level).isPresent();
    }

    @Override
    protected List<Match> matches() {
        ItemStack input = slots.getStackInSlot(0);
        if (input.isEmpty() || level == null) return List.of();
        return level.getRecipeManager().getRecipeFor(ElectricalMachines.WIRE_MILLING.get(), new SingleRecipeInput(input), level)
                .map(holder -> List.of(new Match(holder.value().assemble(new SingleRecipeInput(input), level.registryAccess()),
                        holder.value().energy(), new int[] {0})))
                .orElse(List.of());
    }
}
