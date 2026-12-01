package exora.industry;

import exora.core.Exora;
import net.minecraft.core.Direction;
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

public final class ElectricalMachines {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Exora.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Exora.MOD_ID);

    public static final DeferredBlock<ElectricPressBlock> ELECTRIC_PRESS = BLOCKS.register("electric_press",
            () -> new ElectricPressBlock(BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(state -> state.getValue(ElectricPressBlock.LIT) ? 4 : 0)
                    .requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricPressEntity>> PRESS_ENTITY =
            ENTITIES.register("electric_press", () -> BlockEntityType.Builder.of(ElectricPressEntity::new, ELECTRIC_PRESS.get()).build(null));
    public static final DeferredHolder<RecipeType<?>, RecipeType<ElectricPressRecipe>> PRESSING =
            TYPES.register("electric_pressing", () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "electric_pressing")));
    public static final DeferredHolder<RecipeSerializer<?>, ElectricPressRecipe.Serializer> PRESS_SERIALIZER =
            SERIALIZERS.register("electric_pressing", ElectricPressRecipe.Serializer::new);
    public static final DeferredHolder<MenuType<?>, MenuType<ElectricPressMenu>> PRESS_MENU = MENUS.register("electric_press",
            () -> new MenuType<>(ElectricPressMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ElectricalMachines() {}

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(ELECTRIC_PRESS);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TYPES.register(bus);
        SERIALIZERS.register(bus);
        MENUS.register(bus);
        bus.addListener(ElectricalMachines::registerPorts);
    }

    private static void registerPorts(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, PRESS_ENTITY.get(), ElectricPressEntity::energyPort);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PRESS_ENTITY.get(), (press, side) ->
                side == Direction.UP ? press.feedPort() : side == Direction.DOWN ? press.outputPort() : null);
    }
}
