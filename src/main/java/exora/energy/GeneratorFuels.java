package exora.energy;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Burn values for the Coal Generator. Kept explicit and small: a generator that accepts a fuel must
 * produce a predictable number of loaded ticks, and the player only needs the common fuels.
 */
public final class GeneratorFuels {
    private GeneratorFuels() {}

    public static int burnTicks(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) return 400;
        if (stack.is(Items.COAL_BLOCK)) return 4000;
        if (stack.is(Items.BLAZE_ROD)) return 480;
        if (stack.is(Items.DRIED_KELP_BLOCK)) return 480;
        if (stack.is(Items.BAMBOO_BLOCK)) return 200;
        return 0;
    }

    public static boolean isFuel(ItemStack stack) {
        return burnTicks(stack) > 0;
    }
}
