package exora.industry;

import static exora.equipment.ConstructionSetter.*;
import static exora.industry.FurnacePlan.Fault.*;

import exora.core.Exora;
import exora.energy.ElectricalSound;
import exora.equipment.ElectricalEquipment;
import exora.industry.FurnacePlan.Fault;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** One server nonce per stroke, bound to the actual hand, slot and dimension. No queued work. */
@EventBusSubscriber(modid = Exora.MOD_ID)
public final class SetterActions {
    private static final Map<ServerPlayer, Hand> HANDS = new WeakHashMap<>();
    private static Grant clientGrant;

    private record Hand(ItemStack tool, int slot, ResourceLocation dimension, long expiry, UUID nonce) {
        boolean valid(ServerPlayer player) {
            return player.getMainHandItem() == tool && tool.getCount() == 1 && player.getInventory().selected == slot
                    && player.level().dimension().location().equals(dimension) && player.level().getGameTime() < expiry;
        }
    }

    public record Grant(UUID nonce, boolean stop) implements CustomPacketPayload {
        static final Type<Grant> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "setter_grant"));
        static final StreamCodec<FriendlyByteBuf, Grant> CODEC = CustomPacketPayload.codec(
                (msg, buf) -> buf.writeUUID(msg.nonce).writeBoolean(msg.stop),
                buf -> new Grant(buf.readUUID(), buf.readBoolean()));
        @Override public Type<Grant> type() { return TYPE; }
    }

    public record Step(UUID nonce, int revision, ResourceLocation dimension, BlockPos anchor, int face,
                       boolean slag, int layer, int cell, boolean align, int energy) implements CustomPacketPayload {
        static final Type<Step> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "setter_step"));
        static final StreamCodec<FriendlyByteBuf, Step> CODEC = CustomPacketPayload.codec(
                (msg, buf) -> {
                    buf.writeUUID(msg.nonce).writeVarInt(msg.revision).writeResourceLocation(msg.dimension).writeBlockPos(msg.anchor);
                    buf.writeByte(msg.face).writeBoolean(msg.slag).writeByte(msg.layer).writeByte(msg.cell)
                            .writeBoolean(msg.align).writeInt(msg.energy);
                }, buf -> new Step(buf.readUUID(), buf.readVarInt(), buf.readResourceLocation(), buf.readBlockPos(),
                        buf.readByte(), buf.readBoolean(), buf.readByte(), buf.readByte(), buf.readBoolean(), buf.readInt()));
        @Override public Type<Step> type() { return TYPE; }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var channel = event.registrar("1");
        channel.playToClient(Grant.TYPE, Grant.CODEC, (msg, ctx) -> clientGrant = msg);
        channel.playToServer(Step.TYPE, Step.CODEC, (msg, ctx) -> {
            if (ctx.player() instanceof ServerPlayer player) handle(player, msg);
        });
    }

    public static Grant takeGrant() {
        var current = clientGrant;
        clientGrant = null;
        return current;
    }

    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) arm(player, false);
    }

    static UUID arm(ServerPlayer player, boolean stop) {
        var tool = player.getMainHandItem();
        if (!player.isAlive() || !tool.is(ElectricalEquipment.SETTER.get()) || tool.getCount() != 1) {
            HANDS.remove(player);
            return null;
        }
        var old = HANDS.get(player);
        if (old != null && old.valid(player)) return old.nonce;
        var nonce = UUID.randomUUID();
        HANDS.put(player, new Hand(tool, player.getInventory().selected, player.level().dimension().location(),
                player.level().getGameTime() + 200, nonce));
        if (!(player instanceof FakePlayer)) PacketDistributor.sendToPlayer(player, new Grant(nonce, stop));
        return nonce;
    }

    public static Component explain(Fault fault) {
        return Component.translatable("plan.exora." + fault.name().toLowerCase(Locale.ROOT));
    }

    static Fault handle(ServerPlayer player, Step step) {
        var hand = HANDS.get(player);
        if (hand == null || !hand.nonce.equals(step.nonce)) return STALE;
        HANDS.remove(player);
        var result = execute(player, hand, step);
        if (result == READY) {
            player.getCooldowns().addCooldown(ElectricalEquipment.SETTER.get(), INTERVAL);
            player.swing(InteractionHand.MAIN_HAND, true);
            ElectricalSound.play(player.level(), step.anchor, step.align ? ElectricalSound.SELECTOR : ElectricalSound.SETTER, .42f);
        } else player.displayClientMessage(explain(result), true);
        arm(player, result != READY);
        return result;
    }

    private static Fault execute(ServerPlayer player, Hand hand, Step step) {
        if (step.revision != FurnacePlan.REVISION || !hand.dimension.equals(step.dimension)
                || step.face < 0 || step.face > 3 || step.layer < 0 || step.layer > 2
                || step.cell < 1 || step.cell > FurnacePlan.SIZE || !hand.valid(player)
                || charge(hand.tool) != step.energy) return STALE;
        var plan = new FurnacePlan(step.anchor, Direction.from2DDataValue(step.face), step.slag);
        return ConstructionWork.apply(player, plan, step.layer, step.cell, step.align,
                () -> hand.valid(player) && charge(hand.tool) == step.energy);
    }

    private SetterActions() {}
}
