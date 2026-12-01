package exora.industry;

import exora.core.Exora;
import exora.core.machine.MachineKinds;
import exora.core.machine.SimpleMachineBlock;
import exora.industry.MachineRecipe.Station;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The powered manufacturing line of the Electrical age: pressing, firing, crushing, wire drawing
 * and electronics. Each machine reads data-driven recipes and shares the Workshop look.
 */
public final class ElectricMachines {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Exora.MOD_ID);

    public static final DeferredBlock<SimpleMachineBlock> PRESS = BLOCKS.register("electric_press",
            () -> new SimpleMachineBlock(MachineKinds.ELECTRIC_PRESS, ElectricPressEntity::new, machine(3.5F)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricPressEntity>> PRESS_ENTITY =
            ENTITIES.register("electric_press",
                    () -> BlockEntityType.Builder.of(ElectricPressEntity::new, PRESS.get()).build(null));

    public static final DeferredBlock<SimpleMachineBlock> FURNACE = BLOCKS.register("electric_furnace",
            () -> new SimpleMachineBlock(MachineKinds.ELECTRIC_FURNACE, ElectricFurnaceEntity::new, machine(3.5F)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricFurnaceEntity>> FURNACE_ENTITY =
            ENTITIES.register("electric_furnace",
                    () -> BlockEntityType.Builder.of(ElectricFurnaceEntity::new, FURNACE.get()).build(null));

    public static final DeferredBlock<SimpleMachineBlock> CRUSHER = BLOCKS.register("ore_crusher",
            () -> new SimpleMachineBlock(MachineKinds.ORE_CRUSHER, OreCrusherEntity::new, machine(4.0F)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OreCrusherEntity>> CRUSHER_ENTITY =
            ENTITIES.register("ore_crusher",
                    () -> BlockEntityType.Builder.of(OreCrusherEntity::new, CRUSHER.get()).build(null));

    public static final DeferredBlock<SimpleMachineBlock> WIRE_MILL = BLOCKS.register("wire_mill",
            () -> new SimpleMachineBlock(MachineKinds.WIRE_MILL, WireMillEntity::new, machine(3.0F)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WireMillEntity>> WIRE_MILL_ENTITY =
            ENTITIES.register("wire_mill",
                    () -> BlockEntityType.Builder.of(WireMillEntity::new, WIRE_MILL.get()).build(null));

    public static final DeferredBlock<SimpleMachineBlock> WORKBENCH = BLOCKS.register("electronics_workbench",
            () -> new SimpleMachineBlock(MachineKinds.ELECTRONICS_WORKBENCH, ElectronicsWorkbenchEntity::new,
                    machine(2.5F)));
    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<ElectronicsWorkbenchEntity>> WORKBENCH_ENTITY =
            ENTITIES.register("electronics_workbench",
                    () -> BlockEntityType.Builder.of(ElectronicsWorkbenchEntity::new, WORKBENCH.get()).build(null));

    public static final DeferredHolder<RecipeType<?>, RecipeType<MachineRecipe>> CRUSHING =
            TYPES.register("crushing", () -> RecipeType.simple(id("crushing")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<MachineRecipe>> WINDING =
            TYPES.register("winding", () -> RecipeType.simple(id("winding")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<MachineRecipe>> ASSEMBLING =
            TYPES.register("assembling", () -> RecipeType.simple(id("assembling")));

    public static final DeferredHolder<RecipeSerializer<?>, MachineRecipe.Serializer> CRUSHING_SERIALIZER =
            SERIALIZERS.register("crushing", () -> new MachineRecipe.Serializer(Station.CRUSHING));
    public static final DeferredHolder<RecipeSerializer<?>, MachineRecipe.Serializer> WINDING_SERIALIZER =
            SERIALIZERS.register("winding", () -> new MachineRecipe.Serializer(Station.WINDING));
    public static final DeferredHolder<RecipeSerializer<?>, MachineRecipe.Serializer> ASSEMBLING_SERIALIZER =
            SERIALIZERS.register("assembling", () -> new MachineRecipe.Serializer(Station.ASSEMBLING));

    private ElectricMachines() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, path);
    }

    private static BlockBehaviour.Properties machine(float strength) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(strength).sound(SoundType.METAL)
                .noOcclusion().requiresCorrectToolForDrops();
    }

    public static RecipeType<?> type(Station station) {
        return switch (station) {
            case CRUSHING -> CRUSHING.get();
            case WINDING -> WINDING.get();
            case ASSEMBLING -> ASSEMBLING.get();
        };
    }

    public static RecipeSerializer<?> serializer(Station station) {
        return switch (station) {
            case CRUSHING -> CRUSHING_SERIALIZER.get();
            case WINDING -> WINDING_SERIALIZER.get();
            case ASSEMBLING -> ASSEMBLING_SERIALIZER.get();
        };
    }

    public static void register(IEventBus modBus) {
        ITEMS.registerSimpleBlockItem(PRESS);
        ITEMS.registerSimpleBlockItem(FURNACE);
        ITEMS.registerSimpleBlockItem(CRUSHER);
        ITEMS.registerSimpleBlockItem(WIRE_MILL);
        ITEMS.registerSimpleBlockItem(WORKBENCH);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        TYPES.register(modBus);
        SERIALIZERS.register(modBus);
        modBus.addListener(ElectricMachines::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, PRESS_ENTITY.get(),
                (machine, side) -> machine.energy());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, FURNACE_ENTITY.get(),
                (machine, side) -> machine.energy());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CRUSHER_ENTITY.get(),
                (machine, side) -> machine.energy());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, WIRE_MILL_ENTITY.get(),
                (machine, side) -> machine.energy());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, WORKBENCH_ENTITY.get(),
                (machine, side) -> machine.energy());

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PRESS_ENTITY.get(),
                (machine, side) -> side == null ? null : new SidedInvWrapper(machine, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FURNACE_ENTITY.get(),
                (machine, side) -> side == null ? null : new SidedInvWrapper(machine, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRUSHER_ENTITY.get(),
                (machine, side) -> side == null ? null : new SidedInvWrapper(machine, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, WIRE_MILL_ENTITY.get(),
                (machine, side) -> side == null ? null : new SidedInvWrapper(machine, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, WORKBENCH_ENTITY.get(),
                (machine, side) -> side == null ? null : new SidedInvWrapper(machine, side));
    }
}
