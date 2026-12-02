package exora.energy;

import exora.core.Exora;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ElectricalBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Exora.MOD_ID);

    public static final DeferredBlock<LocalCableBlock> LOCAL_CABLE =
            BLOCKS.register("local_cable", () -> new LocalCableBlock(BlockBehaviour.Properties.of()
                    .strength(0.8F).sound(SoundType.COPPER).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<ReinforcedCableBlock> REINFORCED_CABLE =
            BLOCKS.register("reinforced_cable", () -> new ReinforcedCableBlock(BlockBehaviour.Properties.of()
                    .strength(1.2F).sound(SoundType.COPPER).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<PowerMeterBlock> POWER_METER =
            BLOCKS.register("power_meter", () -> new PowerMeterBlock(BlockBehaviour.Properties.of()
                    .strength(1.5F).sound(SoundType.COPPER).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<DynamoBlock> DYNAMO =
            BLOCKS.register("dynamo", () -> new DynamoBlock(BlockBehaviour.Properties.of()
                    .strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<CoalGeneratorBlock> COAL_GENERATOR =
            BLOCKS.register("coal_generator", () -> new CoalGeneratorBlock(BlockBehaviour.Properties.of()
                    .strength(4.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(CoalGeneratorBlock.LIT) ? 7 : 0)
                    .pushReaction(PushReaction.BLOCK)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DynamoEntity>> DYNAMO_ENTITY =
            ENTITIES.register("dynamo", () -> BlockEntityType.Builder.of(DynamoEntity::new, DYNAMO.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoalGeneratorEntity>> GENERATOR_ENTITY =
            ENTITIES.register("coal_generator", () -> BlockEntityType.Builder.of(CoalGeneratorEntity::new, COAL_GENERATOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerMeterEntity>> METER_ENTITY =
            ENTITIES.register("power_meter", () -> BlockEntityType.Builder.of(PowerMeterEntity::new, POWER_METER.get()).build(null));

    public static final DeferredHolder<MenuType<?>, MenuType<DynamoMenu>> DYNAMO_MENU =
            MENUS.register("dynamo", () -> new MenuType<>(DynamoMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<CoalGeneratorMenu>> GENERATOR_MENU =
            MENUS.register("coal_generator", () -> new MenuType<>(CoalGeneratorMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<PowerMeterMenu>> METER_MENU =
            MENUS.register("power_meter", () -> new MenuType<>(PowerMeterMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ElectricalBlocks() {}

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(LOCAL_CABLE);
        ITEMS.registerSimpleBlockItem(REINFORCED_CABLE);
        ITEMS.registerSimpleBlockItem(POWER_METER);
        ITEMS.registerSimpleBlockItem(DYNAMO);
        ITEMS.registerSimpleBlockItem(COAL_GENERATOR);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, DYNAMO_ENTITY.get(), DynamoEntity::port);
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, GENERATOR_ENTITY.get(), CoalGeneratorEntity::port);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, GENERATOR_ENTITY.get(), (generator, side) ->
                    side == Direction.UP ? generator.feedPort() : side == Direction.DOWN ? generator.ashPort() : null);
            for (Block conductor : List.of(LOCAL_CABLE.get(), REINFORCED_CABLE.get(), POWER_METER.get())) {
                event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, entity, side) ->
                        side != null && level instanceof ServerLevel server ? LocalPowerGrid.port(server, pos, side) : null,
                        conductor);
            }
        });
    }
}
