package exora.industry;

import exora.core.Exora;
import exora.core.MachineMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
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

import static exora.industry.ProductionBlock.Kind.*;

public final class ProductionMachines {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Exora.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Exora.MOD_ID);

    public static final DeferredBlock<ProductionBlock> ELECTRIC_FURNACE = block(FURNACE);
    public static final DeferredBlock<ProductionBlock> WIRE_MILL = block(MILL);
    public static final DeferredBlock<ProductionBlock> ELECTRONICS_WORKBENCH = block(BENCH);

    public static final DeferredBlock<ProductionBlock> ORE_CRUSHER = block(CRUSHER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ProductionEntity>> ENTITY =
            ENTITIES.register("production_machine", () -> BlockEntityType.Builder.of(ProductionEntity::new,
                    ELECTRIC_FURNACE.get(), WIRE_MILL.get(), ELECTRONICS_WORKBENCH.get(), ORE_CRUSHER.get()).build(null));
    public static final DeferredHolder<RecipeType<?>, RecipeType<ProductionRecipe>> DRAWING = type("wire_drawing");
    public static final DeferredHolder<RecipeType<?>, RecipeType<ProductionRecipe>> ASSEMBLY = type("electronics_assembly");
    public static final DeferredHolder<RecipeSerializer<?>, ProductionRecipe.Serializer> DRAWING_SERIALIZER =
            SERIALIZERS.register("wire_drawing", () -> new ProductionRecipe.Serializer(MILL));
    public static final DeferredHolder<RecipeSerializer<?>, ProductionRecipe.Serializer> ASSEMBLY_SERIALIZER =
            SERIALIZERS.register("electronics_assembly", () -> new ProductionRecipe.Serializer(BENCH));

    public static final DeferredHolder<RecipeType<?>, RecipeType<ProductionRecipe>> CRUSHING = type("ore_crushing");
    public static final DeferredHolder<RecipeSerializer<?>, ProductionRecipe.Serializer> CRUSHING_SERIALIZER =
            SERIALIZERS.register("ore_crushing", () -> new ProductionRecipe.Serializer(CRUSHER));
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> CRUSHER_MENU = menu(CRUSHER);

    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> FURNACE_MENU = menu(FURNACE);
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> MILL_MENU = menu(MILL);
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> BENCH_MENU = menu(BENCH);

    private ProductionMachines() {}

    private static DeferredBlock<ProductionBlock> block(ProductionBlock.Kind kind) {
        return BLOCKS.register(kind.getSerializedName(), () -> new ProductionBlock(kind,
                BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.METAL).noOcclusion()
                        .requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK)
                        .lightLevel(state -> state.getValue(ProductionBlock.LIT) ? kind == FURNACE ? 9 : 3 : 0)));
    }

    private static DeferredHolder<RecipeType<?>, RecipeType<ProductionRecipe>> type(String id) {
        return TYPES.register(id, () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, id)));
    }

    private static DeferredHolder<MenuType<?>, MenuType<MachineMenu>> menu(ProductionBlock.Kind kind) {
        return MENUS.register(kind.getSerializedName(), () -> new MenuType<>(
                (id, inventory) -> new MachineMenu(menuType(kind), id, inventory, kind.layout()), FeatureFlags.DEFAULT_FLAGS));
    }

    static MenuType<MachineMenu> menuType(ProductionBlock.Kind kind) {
        return switch (kind) {
            case FURNACE -> FURNACE_MENU.get();
            case MILL -> MILL_MENU.get();
            case BENCH -> BENCH_MENU.get();
            case CRUSHER -> CRUSHER_MENU.get();
        };
    }

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(ELECTRIC_FURNACE);
        ITEMS.registerSimpleBlockItem(WIRE_MILL);
        ITEMS.registerSimpleBlockItem(ELECTRONICS_WORKBENCH);
        ITEMS.registerSimpleBlockItem(ORE_CRUSHER);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TYPES.register(bus);
        SERIALIZERS.register(bus);
        MENUS.register(bus);
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ENTITY.get(), ProductionEntity::energyPort);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ENTITY.get(), ProductionEntity::itemPort);
        });
    }
}
