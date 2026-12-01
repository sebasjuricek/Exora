package exora.energy;

import exora.core.Exora;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WorkshopDrives {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);

    public static final DeferredBlock<ShaftSegmentBlock> SHAFT_SEGMENT = BLOCKS.register("shaft_segment",
            () -> new ShaftSegmentBlock(BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredBlock<ShaftCouplerBlock> SHAFT_COUPLER = BLOCKS.register("shaft_coupler",
            () -> new ShaftCouplerBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<WaterWheelBlock> WATER_WHEEL = BLOCKS.register("water_wheel",
            () -> new WaterWheelBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterWheelEntity>> WATER_WHEEL_ENTITY =
            ENTITIES.register("water_wheel", () -> BlockEntityType.Builder.of(WaterWheelEntity::new, WATER_WHEEL.get()).build(null));

    private WorkshopDrives() {}

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(SHAFT_SEGMENT);
        ITEMS.registerSimpleBlockItem(SHAFT_COUPLER);
        ITEMS.registerSimpleBlockItem(WATER_WHEEL);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
    }
}
