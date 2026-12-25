package exora.industry;

import exora.core.Exora;
import exora.equipment.WorkshopEquipment;
import exora.materials.WorkshopMaterials;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/** A short stack on the frame uses the same two inputs and tool remainder as the installed grid recipe. */
final class FrameForming {
    private static final int LIMIT = 16;

    static boolean equipped(Player player) {
        return player.getOffhandItem().is(WorkshopEquipment.WORKSHOP_HAMMER);
    }

    static void load(ServerLevel level, MechanicalPressEntity press, Player player) {
        if (!press.accessible(player) || !equipped(player)) return;
        var stock = player.getMainHandItem();
        var hammer = player.getOffhandItem();
        var grid = CraftingInput.of(2, 1, List.of(hammer.copy(), stock.copyWithCount(1)));
        var queued = press.getItem(MechanicalPressEntity.INPUT);
        for (var item : List.of(WorkshopMaterials.IRON_METAL_BLANK, WorkshopMaterials.COPPER_METAL_BLANK)) {
            var id = ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, item.getId().getPath());
            var holder = level.getRecipeManager().byKey(id).orElse(null);
            if (holder == null || !(holder.value() instanceof ShapelessRecipe recipe)
                    || !recipe.matches(grid, level)) continue;
            var blank = recipe.assemble(grid, level.registryAccess());
            if (!blank.is(item) || blank.getCount() != 1 || !press.canPlaceItem(MechanicalPressEntity.INPUT, blank)
                    || !recipe.getRemainingItems(grid).get(1).isEmpty()) break;
            int space = blank.getMaxStackSize() - queued.getCount();
            if (space <= 0 || !queued.isEmpty() && !ItemStack.isSameItemSameComponents(queued, blank)) {
                player.displayClientMessage(Component.translatable("press.exora.input_occupied"), true);
                return;
            }
            int count = Math.min(LIMIT, Math.min(space, stock.getCount()));
            var remaining = hammer.copy();
            if (!player.isCreative()) {
                int i = 0;
                while (i < count && !remaining.isEmpty()) {
                    remaining = remaining.getCraftingRemainingItem();
                    i++;
                }
                count = i;
                stock.shrink(count);
                player.setItemInHand(InteractionHand.OFF_HAND, remaining);
            }
            press.setItem(MechanicalPressEntity.INPUT, blank.copyWithCount(queued.getCount() + count));
            WorkshopSound.play(level, press.getBlockPos(), WorkshopSound.FORM, .46f);
            player.displayClientMessage(Component.translatable(remaining.isEmpty() ? "press.exora.broken"
                    : "press.exora.formed", count), true);
            return;
        }
        player.displayClientMessage(Component.translatable("press.exora.form_hint"), true);
    }

    private FrameForming() {}
}
