package exora.industry;

import exora.core.Exora;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ElectricalMachines {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);

    public static final DeferredHolder<Item, Item> COPPER_WIRE = ITEMS.registerSimpleItem("copper_wire");
    public static final DeferredHolder<Item, Item> INSULATED_CABLE = ITEMS.registerSimpleItem("insulated_cable");
    public static final DeferredHolder<Item, Item> FIRED_CERAMIC_TILE = ITEMS.registerSimpleItem("fired_ceramic_tile");
    public static final DeferredHolder<Item, Item> BASIC_CIRCUIT = ITEMS.registerSimpleItem("basic_circuit");
    public static final DeferredBlock<CircuitBenchBlock> CIRCUIT_BENCH = BLOCKS.register("circuit_bench",
            () -> new CircuitBenchBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CircuitBenchEntity>> CIRCUIT_ENTITY =
            ENTITIES.register("circuit_bench", () -> BlockEntityType.Builder.of(CircuitBenchEntity::new, CIRCUIT_BENCH.get()).build(null));

    private ElectricalMachines() {}

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(CIRCUIT_BENCH);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
    }
}
