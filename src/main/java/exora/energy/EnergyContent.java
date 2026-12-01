package exora.energy;

import exora.core.Exora;
import exora.core.machine.MachineKinds;
import exora.core.machine.SimpleMachineBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Generation, distribution, storage, plumbing and diagnostics for the Electrical age. Manufacturing
 * machines live in {@code exora.industry}; this class owns everything that moves or holds charge
 * and steam.
 */
public final class EnergyContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);

    public static final DeferredBlock<CableBlock> LOCAL_CABLE = BLOCKS.register("local_cable",
            () -> new CableBlock(CableTier.LOCAL, cableProperties()));
    public static final DeferredBlock<CableBlock> REINFORCED_CABLE = BLOCKS.register("reinforced_cable",
            () -> new CableBlock(CableTier.REINFORCED, cableProperties().strength(1.0F)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableBlockEntity>> CABLE_ENTITY =
            ENTITIES.register("cable", () -> BlockEntityType.Builder
                    .of(CableBlockEntity::new, LOCAL_CABLE.get(), REINFORCED_CABLE.get()).build(null));

    public static final DeferredBlock<DynamoBlock> DYNAMO = BLOCKS.register("dynamo",
            () -> new DynamoBlock(machine(MapColor.METAL, 2.5F)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DynamoEntity>> DYNAMO_ENTITY =
            ENTITIES.register("dynamo", () -> BlockEntityType.Builder.of(DynamoEntity::new, DYNAMO.get()).build(null));

    public static final DeferredBlock<SimpleMachineBlock> COAL_GENERATOR = BLOCKS.register("coal_generator",
            () -> new SimpleMachineBlock(MachineKinds.COAL_GENERATOR, CoalGeneratorEntity::new, machine(MapColor.METAL, 3.0F)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoalGeneratorEntity>> COAL_GENERATOR_ENTITY =
            ENTITIES.register("coal_generator", () -> BlockEntityType.Builder
                    .of(CoalGeneratorEntity::new, COAL_GENERATOR.get()).build(null));

    public static final DeferredBlock<SimpleMachineBlock> BATTERY_BANK = BLOCKS.register("battery_bank",
            () -> new SimpleMachineBlock(MachineKinds.BATTERY_BANK, BatteryBankEntity::new, machine(MapColor.METAL, 3.0F)));
    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<BatteryBankEntity>> BATTERY_BANK_ENTITY =
            ENTITIES.register("battery_bank", () -> BlockEntityType.Builder
                    .of(BatteryBankEntity::new, BATTERY_BANK.get()).build(null));

    public static final DeferredBlock<SimpleMachineBlock> CHARGING_DOCK = BLOCKS.register("charging_dock",
            () -> new SimpleMachineBlock(MachineKinds.CHARGING_DOCK, ChargingDockEntity::new,
                    machine(MapColor.METAL, 2.5F)));
    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<ChargingDockEntity>> CHARGING_DOCK_ENTITY =
            ENTITIES.register("charging_dock", () -> BlockEntityType.Builder
                    .of(ChargingDockEntity::new, CHARGING_DOCK.get()).build(null));

    public static final DeferredBlock<WorkLightBlock> WORK_LIGHT = BLOCKS.register("work_light",
            () -> new WorkLightBlock(machine(MapColor.TERRACOTTA_WHITE, 0.8F)
                    .lightLevel(state -> state.getValue(WorkLightBlock.LIT) ? 14 : 0)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorkLightEntity>> WORK_LIGHT_ENTITY =
            ENTITIES.register("work_light", () -> BlockEntityType.Builder
                    .of(WorkLightEntity::new, WORK_LIGHT.get()).build(null));

    public static final DeferredBlock<BridgeBlock> POWER_METER = BLOCKS.register("power_meter",
            () -> new BridgeBlock(BridgeKind.METER, bridge()));
    public static final DeferredBlock<BridgeBlock> DISCONNECT_SWITCH = BLOCKS.register("disconnect_switch",
            () -> new BridgeBlock(BridgeKind.SWITCH, bridge()));
    public static final DeferredBlock<BridgeBlock> FUSE_BOX = BLOCKS.register("fuse_box",
            () -> new BridgeBlock(BridgeKind.FUSE, bridge()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BridgeEntity>> BRIDGE_ENTITY =
            ENTITIES.register("bridge", () -> BlockEntityType.Builder.of(BridgeEntity::new,
                    POWER_METER.get(), DISCONNECT_SWITCH.get(), FUSE_BOX.get()).build(null));

    public static final DeferredBlock<BoilerBlock> BOILER = BLOCKS.register("steam_boiler",
            () -> new BoilerBlock(BoilerBlock.boilerProperties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BoilerEntity>> BOILER_ENTITY =
            ENTITIES.register("steam_boiler", () -> BlockEntityType.Builder
                    .of(BoilerEntity::new, BOILER.get()).build(null));

    public static final DeferredBlock<SteamEngineBlock> STEAM_ENGINE = BLOCKS.register("steam_engine",
            () -> new SteamEngineBlock(machine(MapColor.METAL, 3.0F)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamEngineEntity>> STEAM_ENGINE_ENTITY =
            ENTITIES.register("steam_engine", () -> BlockEntityType.Builder
                    .of(SteamEngineEntity::new, STEAM_ENGINE.get()).build(null));

    public static final DeferredBlock<PumpBlock> PUMP = BLOCKS.register("electric_pump",
            () -> new PumpBlock(machine(MapColor.METAL, 2.5F)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpEntity>> PUMP_ENTITY =
            ENTITIES.register("electric_pump", () -> BlockEntityType.Builder
                    .of(PumpEntity::new, PUMP.get()).build(null));

    public static final DeferredBlock<PipeBlock> STEAM_PIPE = BLOCKS.register("steam_pipe",
            () -> new PipeBlock(pipe()));
    public static final DeferredBlock<PipeBlock> WATER_PIPE = BLOCKS.register("water_pipe",
            () -> new PipeBlock(pipe()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PipeEntity>> PIPE_ENTITY =
            ENTITIES.register("pipe", () -> BlockEntityType.Builder
                    .of(PipeEntity::new, STEAM_PIPE.get(), WATER_PIPE.get()).build(null));

    private EnergyContent() {}

    private static BlockBehaviour.Properties cableProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.4F)
                .sound(SoundType.WOOL).noOcclusion().pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties machine(MapColor color, float strength) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(strength).sound(SoundType.METAL)
                .noOcclusion().requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties bridge() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.2F).sound(SoundType.METAL)
                .noOcclusion();
    }

    private static BlockBehaviour.Properties pipe() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.6F)
                .sound(SoundType.METAL).noOcclusion();
    }

    public static void register(IEventBus modBus) {
        ITEMS.registerSimpleBlockItem(LOCAL_CABLE);
        ITEMS.registerSimpleBlockItem(REINFORCED_CABLE);
        ITEMS.registerSimpleBlockItem(DYNAMO);
        ITEMS.registerSimpleBlockItem(COAL_GENERATOR);
        ITEMS.registerSimpleBlockItem(BATTERY_BANK);
        ITEMS.registerSimpleBlockItem(CHARGING_DOCK);
        ITEMS.registerSimpleBlockItem(WORK_LIGHT);
        ITEMS.registerSimpleBlockItem(POWER_METER);
        ITEMS.registerSimpleBlockItem(DISCONNECT_SWITCH);
        ITEMS.registerSimpleBlockItem(FUSE_BOX);
        ITEMS.registerSimpleBlockItem(BOILER);
        ITEMS.registerSimpleBlockItem(STEAM_ENGINE);
        ITEMS.registerSimpleBlockItem(PUMP);
        ITEMS.registerSimpleBlockItem(STEAM_PIPE);
        ITEMS.registerSimpleBlockItem(WATER_PIPE);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        modBus.addListener(EnergyContent::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, DYNAMO_ENTITY.get(),
                (dynamo, side) -> side == null || dynamo.connectsEnergy(side) ? dynamo.store() : null);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, WORK_LIGHT_ENTITY.get(),
                (light, side) -> side == null || light.connectsEnergy(side) ? light.store() : null);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, COAL_GENERATOR_ENTITY.get(),
                (generator, side) -> generator.energy());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, BATTERY_BANK_ENTITY.get(),
                (bank, side) -> bank.energy());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CHARGING_DOCK_ENTITY.get(),
                (dock, side) -> dock.energy());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, PUMP_ENTITY.get(),
                (pump, side) -> pump.store());

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COAL_GENERATOR_ENTITY.get(),
                (generator, side) -> side == null ? null : new SidedInvWrapper(generator, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BATTERY_BANK_ENTITY.get(),
                (bank, side) -> side == null ? null : new SidedInvWrapper(bank, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CHARGING_DOCK_ENTITY.get(),
                (dock, side) -> side == null ? null : new SidedInvWrapper(dock, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BOILER_ENTITY.get(),
                (boiler, side) -> side == null ? null : new SidedInvWrapper(boiler, side));

        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BOILER_ENTITY.get(),
                (boiler, side) -> new FillOnlyFluidHandler(boiler.waterHandler()));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PUMP_ENTITY.get(),
                (pump, side) -> new DrainOnlyFluidHandler(pump.waterHandler()));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PIPE_ENTITY.get(),
                (pipe, side) -> pipe.waterHandler());
    }
}
