package exora.industry;

import exora.core.Exora;
import exora.core.MachineMenu;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Keep the wide menu fields and old selection messages. Only viewers need the locked returns. */
public class FoundryMenu extends MachineMenu {
    private final FoundryEntity device;
    private final Player operator;
    private FoundryOrder observed;
    private Returns snapshot;
    private ResourceLocation key;
    private Direction front;

    FoundryMenu(int id, Inventory inventory, FoundryKind kind) {
        this(id, inventory, kind, null, new ItemStackHandler(kind.layout.slots()));
    }

    FoundryMenu(int id, Inventory inventory, FoundryKind kind, FoundryEntity device, ItemStackHandler slots) {
        super(FoundryMachines.MENUS.get(kind).get(), id, inventory, kind.layout, device, slots, device);
        this.device = device;
        operator = inventory.player;
    }

    public record Returns(int menu, BlockPos anchor, Direction front, Optional<ResourceLocation> key,
                          ItemStack result, ItemStack slag) implements CustomPacketPayload {
        static final Type<Returns> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "paid_returns"));
        static final StreamCodec<RegistryFriendlyByteBuf, Returns> CODEC = CustomPacketPayload.codec(
                Returns::write, buf -> new Returns(buf.readVarInt(), buf.readBlockPos(), buf.readEnum(Direction.class),
                        buf.readOptional(b -> b.readResourceLocation()), ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                        ItemStack.OPTIONAL_STREAM_CODEC.decode(buf)));

        private void write(RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(menu).writeBlockPos(anchor).writeEnum(front);
            buf.writeOptional(key, (b, id) -> b.writeResourceLocation(id));
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, result);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, slag);
        }

        @Override public Type<Returns> type() { return TYPE; }
    }

    public Returns snapshot() { return snapshot; }

    public ItemStack paid(boolean secondary) {
        return snapshot == null ? ItemStack.EMPTY : secondary ? snapshot.slag() : snapshot.result();
    }

    static void registerReturns(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(Returns.TYPE, Returns.CODEC, (msg, ctx) -> {
            if (ctx.player().containerMenu instanceof FoundryMenu menu && menu.containerId == msg.menu())
                menu.snapshot = msg;
        });
    }

    @Override public void broadcastChanges() {
        super.broadcastChanges();
        if (device == null || operator.containerMenu != this
                || !(operator instanceof ServerPlayer player) || !stillValid(player)) return;
        if (device.order() == observed && front == device.front() && Objects.equals(key, device.selection())) return;
        observed = device.order();
        front = device.front();
        key = device.selection();
        if (!(player instanceof FakePlayer) && player.connection != null && player.connection.hasChannel(Returns.TYPE))
            PacketDistributor.sendToPlayer(player, new Returns(containerId, device.getBlockPos(), front, Optional.ofNullable(key),
                    observed == null ? ItemStack.EMPTY : observed.output().copy(),
                    observed == null ? ItemStack.EMPTY : observed.slag().copy()));
    }
}
