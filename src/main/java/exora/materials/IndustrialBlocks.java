package exora.materials;

import exora.core.Exora;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class IndustrialBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);

    public static final DeferredBlock<Block> IRON_CASING = BLOCKS.registerSimpleBlock("iron_casing",
            BlockBehaviour.Properties.of().strength(2.5F, 6F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> COPPER_PANEL = BLOCKS.registerSimpleBlock("copper_panel",
            BlockBehaviour.Properties.of().strength(2F, 6F).sound(SoundType.COPPER).requiresCorrectToolForDrops());
    public static final DeferredBlock<TransparentBlock> METAL_GRATING = BLOCKS.register("metal_grating", () ->
            new TransparentBlock(BlockBehaviour.Properties.of().strength(2F, 5F).sound(SoundType.METAL).noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false).requiresCorrectToolForDrops()));
    public static final DeferredBlock<Block> INDUSTRIAL_FLOORING = BLOCKS.registerSimpleBlock("industrial_flooring",
            BlockBehaviour.Properties.of().strength(2.4F, 6F).sound(SoundType.STONE).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> ASH_AGGREGATE = BLOCKS.registerSimpleBlock("ash_aggregate",
            BlockBehaviour.Properties.of().strength(1.8F, 5F).sound(SoundType.STONE).requiresCorrectToolForDrops());

    private IndustrialBlocks() {}

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(IRON_CASING);
        ITEMS.registerSimpleBlockItem(COPPER_PANEL);
        ITEMS.registerSimpleBlockItem(METAL_GRATING);
        ITEMS.registerSimpleBlockItem(INDUSTRIAL_FLOORING);
        ITEMS.registerSimpleBlockItem(ASH_AGGREGATE);
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}
