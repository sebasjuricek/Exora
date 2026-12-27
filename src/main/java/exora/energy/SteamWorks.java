package exora.energy;

import exora.core.Exora;
import exora.core.LoadedBlocks;
import exora.core.MachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class SteamWorks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Exora.MOD_ID);
    private static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Exora.MOD_ID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, Exora.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> STEAM_TYPE = FLUID_TYPES.register("steam",
            () -> new FluidType(FluidType.Properties.create().density(-100).viscosity(100)));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> STEAM =
            FLUIDS.register("steam", () -> new BaseFlowingFluid.Source(steamProperties()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_STEAM =
            FLUIDS.register("flowing_steam", () -> new BaseFlowingFluid.Flowing(steamProperties()));

    public static final DeferredBlock<FluidPipeBlock> WATER_PIPE = BLOCKS.register("water_pipe",
            () -> new FluidPipeBlock(() -> Fluids.WATER, FluidRoutes.RATE, pipeProperties()));
    public static final DeferredBlock<FluidPipeBlock> STEAM_PIPE = BLOCKS.register("steam_pipe",
            () -> new FluidPipeBlock(STEAM, FluidRoutes.RATE, pipeProperties()));
    public static final DeferredBlock<SteamMachineBlock> BOILER = machine(SteamMachineBlock.Kind.BOILER);
    public static final DeferredBlock<SteamMachineBlock> ENGINE = machine(SteamMachineBlock.Kind.ENGINE);
    public static final DeferredBlock<SteamMachineBlock> PUMP = machine(SteamMachineBlock.Kind.PUMP);
    public static final DeferredBlock<SteamMachineBlock> WATER_STORAGE_TANK = machine(SteamMachineBlock.Kind.WATER_TANK);
    public static final DeferredBlock<SteamMachineBlock> RELIEF_VALVE = machine(SteamMachineBlock.Kind.VALVE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BoilerEntity>> BOILER_ENTITY =
            ENTITIES.register("steam_boiler", () -> BlockEntityType.Builder.of(BoilerEntity::new, BOILER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamEngineEntity>> ENGINE_ENTITY =
            ENTITIES.register("steam_engine", () -> BlockEntityType.Builder.of(SteamEngineEntity::new, ENGINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricPumpEntity>> PUMP_ENTITY =
            ENTITIES.register("electric_pump", () -> BlockEntityType.Builder.of(ElectricPumpEntity::new, PUMP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterStorageTankEntity>> WATER_TANK_ENTITY =
            ENTITIES.register("water_storage_tank", () -> BlockEntityType.Builder.of(
                    WaterStorageTankEntity::new, WATER_STORAGE_TANK.get()).build(null));

    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> BOILER_MENU = menu(SteamMachineBlock.Kind.BOILER);
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> ENGINE_MENU = menu(SteamMachineBlock.Kind.ENGINE);
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> PUMP_MENU = menu(SteamMachineBlock.Kind.PUMP);
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> WATER_TANK_MENU = menu(SteamMachineBlock.Kind.WATER_TANK);

    private SteamWorks() {}

    private static BaseFlowingFluid.Properties steamProperties() {
        // Steam exists in handlers and recipe views. It has no bucket or fluid block.
        return new BaseFlowingFluid.Properties(STEAM_TYPE, STEAM, FLOWING_STEAM);
    }

    private static BlockBehaviour.Properties pipeProperties() {
        return BlockBehaviour.Properties.of().strength(1.2F).sound(SoundType.COPPER).noOcclusion()
                .requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK);
    }

    private static DeferredBlock<SteamMachineBlock> machine(SteamMachineBlock.Kind kind) {
        return BLOCKS.register(kind.getSerializedName(), () -> new SteamMachineBlock(kind,
                BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.METAL).noOcclusion()
                        .requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK)
                        .lightLevel(state -> kind == SteamMachineBlock.Kind.BOILER && state.getValue(SteamMachineBlock.LIT) ? 6 : 0)));
    }

    private static DeferredHolder<MenuType<?>, MenuType<MachineMenu>> menu(SteamMachineBlock.Kind kind) {
        return MENUS.register(kind.getSerializedName(), () -> new MenuType<>(
                (id, inventory) -> new MachineMenu(menuType(kind), id, inventory, kind.layout()), FeatureFlags.DEFAULT_FLAGS));
    }

    static MenuType<MachineMenu> menuType(SteamMachineBlock.Kind kind) {
        return switch (kind) {
            case BOILER -> BOILER_MENU.get();
            case ENGINE -> ENGINE_MENU.get();
            case PUMP -> PUMP_MENU.get();
            case WATER_TANK -> WATER_TANK_MENU.get();
            case VALVE -> throw new IllegalArgumentException("The relief valve has no menu");
        };
    }

    public static void register(IEventBus bus) {
        for (var block : new DeferredBlock<?>[]{WATER_PIPE, STEAM_PIPE, BOILER, ENGINE, PUMP, WATER_STORAGE_TANK, RELIEF_VALVE})
            ITEMS.registerSimpleBlockItem(block);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        FLUID_TYPES.register(bus);
        FLUIDS.register(bus);
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BOILER_ENTITY.get(), BoilerEntity::fluidPort);
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ENGINE_ENTITY.get(), SteamEngineEntity::fluidPort);
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PUMP_ENTITY.get(), ElectricPumpEntity::fluidPort);
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WATER_TANK_ENTITY.get(), WaterStorageTankEntity::fluidPort);
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, PUMP_ENTITY.get(), ElectricPumpEntity::energyPort);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BOILER_ENTITY.get(), BoilerEntity::itemPort);
            event.registerBlock(Capabilities.FluidHandler.BLOCK, (level, pos, state, entity, side) ->
                    side != null && level instanceof ServerLevel server
                            ? FluidRoutes.pipePort(server, pos, side, (FluidPipeBlock) state.getBlock()) : null,
                    WATER_PIPE.get(), STEAM_PIPE.get());
            event.registerBlock(Capabilities.FluidHandler.BLOCK, (level, pos, state, entity, side) ->
                    side == state.getValue(SteamMachineBlock.FACING).getOpposite() && level instanceof ServerLevel server
                            ? valvePort(server, pos, side) : null, RELIEF_VALVE.get());
        });
    }

    private static IFluidHandler valvePort(ServerLevel level, BlockPos pos, Direction side) {
        return new FluidRoutes.InputPort(STEAM.get(), FluidRoutes.RATE) {
            @Override public int fill(FluidStack fluid, FluidAction action) {
                var state = LoadedBlocks.loadedState(level, pos);
                if (fluid.isEmpty() || !isFluidValid(0, fluid) || state == null || !state.is(SteamWorks.RELIEF_VALVE.get())
                        || !state.getValue(SteamMachineBlock.OPEN) || side != state.getValue(SteamMachineBlock.FACING).getOpposite()
                        || LoadedBlocks.hasNeighborSignal(level, pos)) return 0;
                int amount = FluidRoutes.acceptOverflow(level, pos, fluid.getAmount(), FluidRoutes.RATE, action);
                if (action.execute() && amount > 0 && !state.getValue(SteamMachineBlock.LIT)) {
                    level.setBlock(pos, state.setValue(SteamMachineBlock.LIT, true), Block.UPDATE_CLIENTS);
                    level.scheduleTick(pos, state.getBlock(), 10);
                    level.sendParticles(ParticleTypes.CLOUD,
                            pos.getX() + .5, pos.getY() + .96, pos.getZ() + .5,
                            Math.min(4, 1 + amount / 25), .06, .08, .06, .028);
                    ElectricalSound.play(level, pos, ElectricalSound.VENT, .35f);
                }
                return amount;
            }
        };
    }
}
