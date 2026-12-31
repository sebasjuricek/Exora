package exora.industry;

import exora.core.Exora;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Shared keyed order picker for lathe and bench. The existing assembly payload stays unchanged. */
public final class AssemblyMenu extends FoundryMenu {
    private final FoundryEntity bench;
    private final Player viewer;
    private final UUID session;
    private Selection last;

    public AssemblyMenu(int id, Inventory inventory) {
        this(id, inventory, FoundryKind.BENCH);
    }

    AssemblyMenu(int id, Inventory inventory, FoundryKind kind) {
        this(id, inventory, kind, null, new ItemStackHandler(kind.layout.slots()));
    }

    AssemblyMenu(int id, Inventory inventory, FoundryEntity bench, ItemStackHandler slots) {
        this(id, inventory, bench.kind(), bench, slots);
    }

    private AssemblyMenu(int id, Inventory inventory, FoundryKind kind, FoundryEntity bench, ItemStackHandler slots) {
        super(id, inventory, kind, bench, slots);
        this.bench = bench;
        viewer = inventory.player;
        session = bench == null ? null : UUID.randomUUID();
    }

    /** Server publishes the current ID. A client echoes the binding with the desired ID. */
    public record Selection(int menu, UUID session, UUID instance, long revision,
            Optional<ResourceLocation> recipe) implements CustomPacketPayload {
        static final Type<Selection> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "assembly"));
        static final StreamCodec<FriendlyByteBuf, Selection> CODEC = CustomPacketPayload.codec(
                Selection::write, buf -> new Selection(buf.readVarInt(), buf.readUUID(), buf.readUUID(),
                        buf.readLong(), buf.readOptional(FriendlyByteBuf::readResourceLocation)));

        private void write(FriendlyByteBuf buf) {
            buf.writeVarInt(menu).writeUUID(session).writeUUID(instance).writeLong(revision);
            buf.writeOptional(recipe, FriendlyByteBuf::writeResourceLocation);
        }

        public Selection choose(ResourceLocation target) {
            return new Selection(menu, session, instance, revision, Optional.of(target));
        }

        @Override public Type<Selection> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playBidirectional(Selection.TYPE, Selection.CODEC, (msg, ctx) -> {
            var player = ctx.player();
            if (!(player.containerMenu instanceof AssemblyMenu menu) || menu.containerId != msg.menu()) return;
            if (player.level().isClientSide) menu.last = msg;
            else menu.apply(player, msg);
        });
    }

    public Selection selection() {
        if (bench == null) return last;
        var view = bench.assemblyView();
        return new Selection(containerId, session, view.instance(), view.revision(), view.recipe());
    }

    /** Null on the client until the first server binding arrives. */
    public AssemblyView observation() {
        if (bench != null) return bench.assemblyView();
        if (last == null) return null;
        return new AssemblyView(last.instance, last.revision, last.recipe, Direction.from3DDataValue(value(3)),
                FoundryEntity.Status.values()[value(0)], value(1), value(2), value(6), value(7), value(4));
    }

    boolean apply(Player player, Selection request) {
        if (bench == null || player != viewer || player.containerMenu != this || request.menu != containerId
                || !session.equals(request.session) || !stillValid(player) || request.recipe.isEmpty()) return false;
        boolean changed = bench.selectAssembly(request.instance, request.revision, request.recipe.get());
        broadcastChanges();
        return changed;
    }

    @Override public boolean stillValid(Player player) {
        return player == viewer && super.stillValid(player);
    }

    private boolean mayChange(Player player) {
        return player.containerMenu == this && stillValid(player);
    }

    @Override public void clicked(int slot, int button, ClickType type, Player player) {
        if (mayChange(player)) super.clicked(slot, button, type, player);
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        return mayChange(player) ? super.quickMoveStack(player, index) : ItemStack.EMPTY;
    }

    @Override public void broadcastChanges() {
        if (bench != null && !mayChange(viewer)) return;
        super.broadcastChanges();
        if (bench != null && viewer instanceof ServerPlayer player) {
            var current = selection();
            if (!current.equals(last)) {
                last = current;
                PacketDistributor.sendToPlayer(player, current);
            }
        }
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        // Index-only packets cannot identify the data pack revision.
        return false;
    }
}
