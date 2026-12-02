package exora.energy;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Explicit burn values keep generator batches predictable. */
public final class GeneratorFuels {
    private GeneratorFuels() {}

    public static int burnTicks(ItemStack stack) {
        return stack.is(Items.COAL) || stack.is(Items.CHARCOAL) ? 400 : 0;
    }

    public static boolean isFuel(ItemStack stack) { return burnTicks(stack) > 0; }
}
