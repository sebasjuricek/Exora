package exora.industry;

import exora.core.Exora;
import exora.energy.HandCrankBlock;
import exora.energy.HandCrankBlockEntity;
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
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WorkshopMachines {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Exora.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Exora.MOD_ID);

    public static final DeferredBlock<HandCrankBlock> HAND_CRANK = BLOCKS.register("hand_crank",
            () -> new HandCrankBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY).noOcclusion()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HandCrankBlockEntity>> HAND_CRANK_ENTITY =
            ENTITIES.register("hand_crank", () -> BlockEntityType.Builder.of(HandCrankBlockEntity::new, HAND_CRANK.get()).build(null));
    public static final DeferredBlock<MechanicalPressBlock> MECHANICAL_PRESS = BLOCKS.register("mechanical_press",
            () -> new MechanicalPressBlock(BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.METAL)
                    .noOcclusion().requiresCorrectToolForDrops()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MechanicalPressEntity>> PRESS_ENTITY =
            ENTITIES.register("mechanical_press", () -> BlockEntityType.Builder.of(MechanicalPressEntity::new, MECHANICAL_PRESS.get()).build(null));
    public static final DeferredHolder<RecipeType<?>, RecipeType<PressingRecipe>> PRESSING =
            TYPES.register("pressing", () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "pressing")));
    public static final DeferredHolder<RecipeSerializer<?>, PressingRecipe.Serializer> PRESSING_SERIALIZER =
            SERIALIZERS.register("pressing", PressingRecipe.Serializer::new);
    public static final DeferredHolder<MenuType<?>, MenuType<MechanicalPressMenu>> PRESS_MENU = MENUS.register("mechanical_press",
            () -> new MenuType<>(MechanicalPressMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private WorkshopMachines() {}

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(HAND_CRANK);
        ITEMS.registerSimpleBlockItem(MECHANICAL_PRESS);
        WorkshopSound.EVENTS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TYPES.register(bus);
        SERIALIZERS.register(bus);
        MENUS.register(bus);
        bus.addListener(WorkshopMachines::registerPorts);
        bus.addListener(PressActions::register);
    }

    private static void registerPorts(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PRESS_ENTITY.get(), (press, side) ->
                side == Direction.UP || side == Direction.DOWN ? new SidedInvWrapper(press, side) : null);
    }
}
