package exora.energy;

import exora.core.Exora;
import exora.core.MachineMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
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
    public static final DeferredBlock<DynamoBlock> DYNAMO =
            BLOCKS.register("dynamo", () -> new DynamoBlock(BlockBehaviour.Properties.of()
                    .strength(3.5F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DynamoEntity>> DYNAMO_ENTITY =
            ENTITIES.register("dynamo", () -> BlockEntityType.Builder.of(DynamoEntity::new, DYNAMO.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<DynamoMenu>> DYNAMO_MENU =
            MENUS.register("dynamo", () -> new MenuType<>(DynamoMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredBlock<LocalCableBlock> REINFORCED_CABLE =
            BLOCKS.register("reinforced_cable", () -> new LocalCableBlock(BlockBehaviour.Properties.of()
                    .strength(1.2F).sound(SoundType.COPPER).noOcclusion().pushReaction(PushReaction.DESTROY), true));
    public static final DeferredBlock<LocalCableBlock> INDUSTRIAL_TRUNK =
            BLOCKS.register("industrial_trunk", () -> new LocalCableBlock(BlockBehaviour.Properties.of()
                    .strength(1.2F).sound(SoundType.COPPER).noOcclusion().pushReaction(PushReaction.DESTROY), true, LocalPowerGrid.INDUSTRIAL_RATE));
    public static final DeferredBlock<SupplyBlock> COAL_GENERATOR = BLOCKS.register("coal_generator", () ->
            new SupplyBlock(false, BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.METAL).noOcclusion()
                    .requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> state.getValue(SupplyBlock.LIT) ? 5 : 0)));
    public static final DeferredBlock<SupplyBlock> POWER_METER = BLOCKS.register("power_meter", () ->
            new SupplyBlock(true, BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.METAL).noOcclusion()
                    .requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<SupplyBlock> INDUSTRIAL_METER = BLOCKS.register("industrial_meter", () ->
            new SupplyBlock(true, LocalPowerGrid.INDUSTRIAL_RATE, BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.METAL).noOcclusion()
                    .requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<StatusIndicatorBlock> STATUS_INDICATOR = BLOCKS.register("electrical_status_indicator", () ->
            new StatusIndicatorBlock(BlockBehaviour.Properties.of().strength(2F).sound(SoundType.METAL).noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false).requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> state.getValue(StatusIndicatorBlock.LIT) ? 7 : 0)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoalGeneratorEntity>> GENERATOR_ENTITY =
            ENTITIES.register("coal_generator", () -> BlockEntityType.Builder.of(CoalGeneratorEntity::new, COAL_GENERATOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerMeterEntity>> METER_ENTITY =
            ENTITIES.register("power_meter", () -> BlockEntityType.Builder.of(PowerMeterEntity::new, POWER_METER.get(), INDUSTRIAL_METER.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> GENERATOR_MENU =
            machineMenu("coal_generator", MachineMenu.Layout.GENERATOR);
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> METER_MENU =
            machineMenu("power_meter", MachineMenu.Layout.METER);

    private static DeferredHolder<MenuType<?>, MenuType<MachineMenu>> machineMenu(String name, MachineMenu.Layout layout) {
        return MENUS.register(name, () -> new MenuType<>((id, inventory) -> new MachineMenu(
                layout == MachineMenu.Layout.METER ? METER_MENU.get() : GENERATOR_MENU.get(),
                id, inventory, layout), FeatureFlags.DEFAULT_FLAGS));
    }

    private ElectricalBlocks() {}

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(LOCAL_CABLE);
        ITEMS.registerSimpleBlockItem(DYNAMO);
        ITEMS.registerSimpleBlockItem(REINFORCED_CABLE);
        ITEMS.registerSimpleBlockItem(COAL_GENERATOR);
        ITEMS.registerSimpleBlockItem(POWER_METER);
        ITEMS.registerSimpleBlockItem(INDUSTRIAL_METER);
        ITEMS.registerSimpleBlockItem(INDUSTRIAL_TRUNK);
        ITEMS.registerSimpleBlockItem(STATUS_INDICATOR);
        ElectricalSound.EVENTS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, DYNAMO_ENTITY.get(), DynamoEntity::port);
            event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, entity, side) ->
                    side != null && level instanceof ServerLevel server ? LocalPowerGrid.port(server, pos, side) : null,
                    LOCAL_CABLE.get(), REINFORCED_CABLE.get(), INDUSTRIAL_TRUNK.get());
            event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, entity, side) ->
                    level instanceof ServerLevel server && SupplyBlock.onMeterAxis(state, side)
                            ? LocalPowerGrid.port(server, pos, side) : null, POWER_METER.get(), INDUSTRIAL_METER.get());
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, GENERATOR_ENTITY.get(), CoalGeneratorEntity::port);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, GENERATOR_ENTITY.get(), CoalGeneratorEntity::items);
        });
    }
}
