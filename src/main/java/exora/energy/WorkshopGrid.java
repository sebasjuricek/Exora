package exora.energy;

import exora.core.Exora;
import java.util.ArrayDeque;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WorkshopGrid {
    private static final int MAX_DISTANCE = 16;
    private static final int MAX_CONDUCTORS = 64;
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);

    public static final DeferredBlock<DynamoBlock> DYNAMO = BLOCKS.register("mechanical_dynamo",
            () -> new DynamoBlock(BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.METAL)));
    public static final DeferredBlock<LowVoltageCableBlock> CABLE = BLOCKS.register("low_voltage_cable",
            () -> new LowVoltageCableBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.COPPER).noOcclusion()));
    public static final DeferredBlock<PowerMeterBlock> METER = BLOCKS.register("power_meter",
            () -> new PowerMeterBlock(BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.METAL)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DynamoEntity>> DYNAMO_ENTITY =
            ENTITIES.register("mechanical_dynamo", () -> BlockEntityType.Builder.of(DynamoEntity::new, DYNAMO.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerMeterBlock.MeterEntity>> METER_ENTITY =
            ENTITIES.register("power_meter", () -> BlockEntityType.Builder.of(METER.get()::newBlockEntity, METER.get()).build(null));

    private WorkshopGrid() {}

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(DYNAMO);
        ITEMS.registerSimpleBlockItem(CABLE);
        ITEMS.registerSimpleBlockItem(METER);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        bus.addListener((net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) ->
                event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, DYNAMO_ENTITY.get(),
                        (dynamo, face) -> dynamo.exportsTo(face) ? dynamo : null));
    }

    static boolean isConductor(BlockState state) { return state.is(CABLE.get()) || state.is(METER.get()); }

    public enum Supply { DISCONNECTED, EMPTY, DELIVERED }
    public record Delivery(Supply supply, int amount, boolean metered) {}
    private record Node(BlockPos pos, Node previous, int depth) {}

    public static Delivery draw(ServerLevel level, BlockPos sink, int requested) {
        var visited = new HashSet<BlockPos>();
        var pending = new ArrayDeque<Node>();
        for (Direction direction : Direction.values()) enqueue(level, sink.relative(direction), null, pending, visited);
        boolean hasSource = false;
        while (!pending.isEmpty()) {
            Node node = pending.remove();
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = node.pos().relative(direction);
                if (!level.isLoaded(neighbor) || !level.shouldTickBlocksAt(neighbor)) continue;
                if (level.getBlockEntity(neighbor) instanceof DynamoEntity dynamo && dynamo.exportsTo(direction.getOpposite())) {
                    hasSource = true;
                    int received = dynamo.extractEnergy(requested, false);
                    if (received > 0) return new Delivery(Supply.DELIVERED, received, observe(level, node, received));
                }
                if (node.depth() < MAX_DISTANCE) enqueue(level, neighbor, node, pending, visited);
            }
        }
        return new Delivery(hasSource ? Supply.EMPTY : Supply.DISCONNECTED, 0, false);
    }

    private static void enqueue(ServerLevel level, BlockPos pos, Node previous, ArrayDeque<Node> pending, HashSet<BlockPos> visited) {
        if (visited.size() < MAX_CONDUCTORS && level.isLoaded(pos) && level.shouldTickBlocksAt(pos)
                && isConductor(level.getBlockState(pos)) && visited.add(pos)) {
            pending.add(new Node(pos, previous, previous == null ? 1 : previous.depth() + 1));
        }
    }

    private static boolean observe(ServerLevel level, Node end, int amount) {
        boolean metered = false;
        for (Node node = end; node != null; node = node.previous()) {
            if (level.getBlockEntity(node.pos()) instanceof PowerMeterBlock.MeterEntity meter) {
                meter.observe(level.getGameTime(), amount);
                metered = true;
            }
        }
        return metered;
    }
}
