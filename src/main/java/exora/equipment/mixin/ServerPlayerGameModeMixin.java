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
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {
    @Shadow @Final protected ServerPlayer player;

    // BreakEvent and mineBlock both precede onDestroyedByPlayer, which can still veto removal.
    @WrapOperation(method = "destroyBlock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayerGameMode;removeBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Z"))
    private boolean exora$remove(ServerPlayerGameMode mode, BlockPos pos, BlockState state, boolean harvest,
                                 Operation<Boolean> original) {
        var tool = player.getMainHandItem();
        boolean removed = original.call(mode, pos, state, harvest);
        if (removed && tool.getItem() instanceof EngineerTool) EngineerEquipment.spend(tool, player);
        return removed;
    }
}
