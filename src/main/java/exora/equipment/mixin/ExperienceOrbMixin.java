package exora.equipment.mixin;

import exora.equipment.EngineerEquipment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExperienceOrb.class)
abstract class ExperienceOrbMixin {
    // PickupXp precedes cancellation and merged orbs share a value. Use the committed XP remainder.
    @Inject(method = "repairPlayerItems", at = @At("RETURN"), cancellable = true)
    private void exora$mendWear(ServerPlayer player, int original, CallbackInfoReturnable<Integer> result) {
        int remaining = result.getReturnValueI();
        if (remaining > 0) result.setReturnValue(EngineerEquipment.mend(player, remaining));
    }
}
