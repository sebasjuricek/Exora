package exora.industry;

import exora.core.Exora;
import exora.core.LoadedBlocks;
import exora.energy.HandCrankBlock;
import exora.energy.HandCrankBlockEntity;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** One grant per accepted hand stroke. No work timer and no client-selected amount. */
public final class PressActions {
    public record Turn(BlockPos handle, UUID grant) implements CustomPacketPayload {
        static final Type<Turn> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "press_turn"));
        static final StreamCodec<FriendlyByteBuf, Turn> CODEC = CustomPacketPayload.codec(
                (msg, buf) -> buf.writeBlockPos(msg.handle).writeUUID(msg.grant),
                buf -> new Turn(buf.readBlockPos(), buf.readUUID()));

        @Override public Type<Turn> type() { return TYPE; }
    }

    public record Recover(int menu, UUID confirmation) implements CustomPacketPayload {
        static final Type<Recover> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "press_recover"));
        static final StreamCodec<FriendlyByteBuf, Recover> CODEC = CustomPacketPayload.codec(
                (msg, buf) -> buf.writeVarInt(msg.menu).writeUUID(msg.confirmation),
                buf -> new Recover(buf.readVarInt(), buf.readUUID()));

        @Override public Type<Recover> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var channel = event.registrar("1");
        channel.playBidirectional(Turn.TYPE, Turn.CODEC, (msg, ctx) -> {
            if (ctx.player() instanceof ServerPlayer player) continueTurn(player, msg);
            else if (ctx.player().level().getBlockEntity(msg.handle) instanceof HandCrankBlockEntity crank)
                crank.offer(msg.grant);
        });
        channel.playToServer(Recover.TYPE, Recover.CODEC, (msg, ctx) -> {
            if (ctx.player().containerMenu instanceof MechanicalPressMenu menu) menu.recover(ctx.player(), msg);
        });
    }

    static boolean continueTurn(ServerPlayer player, Turn msg) {
        var level = player.serverLevel();
        var handle = msg.handle;
        if (player.containerMenu != player.inventoryMenu || !player.getMainHandItem().isEmpty()
                || player.isUsingItem() || !player.canInteractWithBlock(handle, 0)
                || LoadedBlocks.loadedState(level, handle) == null || !level.mayInteract(player, handle)
                || !(level.getBlockEntity(handle) instanceof HandCrankBlockEntity crank)) return false;
        var face = crank.getBlockState().getValue(HandCrankBlock.FACING);
        var pos = handle.relative(face.getOpposite());
        if (LoadedBlocks.loadedState(level, pos) == null
                || !(level.getBlockEntity(pos) instanceof MechanicalPressEntity press)
                || !press.consumeTurn(player, crank, msg.grant)) return false;
        var hit = player.pick(player.blockInteractionRange(), 1, false);
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK
                || !block.getBlockPos().equals(handle)) return false;
        // Re-enter ordinary use so the server's right-click events, protection and block logic still apply.
        player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, block);
        return true;
    }

    private PressActions() {}
}
