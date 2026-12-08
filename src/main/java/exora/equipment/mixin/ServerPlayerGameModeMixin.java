package exora.equipment.mixin;

import exora.equipment.EngineerEquipment;
import exora.equipment.EngineerTool;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {
    @Shadow @Final protected ServerPlayer player;

    // BreakEvent and mineBlock both precede onDestroyedByPlayer, which can still veto removal.
    @Inject(method = "removeBlock", at = @At("RETURN"))
    private void exora$afterRemoval(BlockPos pos, BlockState state, boolean harvest, CallbackInfoReturnable<Boolean> result) {
        var stack = player.getMainHandItem();
        if (result.getReturnValueZ() && stack.getItem() instanceof EngineerTool)
            EngineerEquipment.spend(stack, player);
    }
}
