package exora.equipment.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import exora.equipment.EngineerEquipment;
import exora.equipment.EngineerTool;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
abstract class ItemStackMixin {
    // NeoForge fires the cancellable placement event after the hoe/axe/shovel changes the block.
    @WrapOperation(method = "useOn", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/common/CommonHooks;onPlaceItemIntoWorld(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult exora$settleToolUse(UseOnContext context, Operation<InteractionResult> original) {
        var stack = context.getItemInHand();
        if (!(stack.getItem() instanceof EngineerTool) || context.getPlayer() == null) return original.call(context);
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var before = level.getBlockState(pos);
        var result = original.call(context);
        if (result.consumesAction() && before != level.getBlockState(pos))
            EngineerEquipment.spend(stack, context.getPlayer());
        return result;
    }
}
