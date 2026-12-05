package exora.materials;

import exora.core.Exora;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OreMaterials {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    public static final DeferredItem<Item> CRUSHED_IRON = ITEMS.registerSimpleItem("crushed_iron");
    public static final DeferredItem<Item> CRUSHED_COPPER = ITEMS.registerSimpleItem("crushed_copper");
    public static final DeferredItem<Item> TAILINGS = ITEMS.registerSimpleItem("tailings");
    public static final DeferredBlock<Block> AGGREGATE = BLOCKS.registerSimpleBlock("tailings_aggregate",
            BlockBehaviour.Properties.of().strength(1.8F, 5F).sound(SoundType.STONE).requiresCorrectToolForDrops());

    private OreMaterials() {}

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(AGGREGATE);
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}
