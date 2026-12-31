package exora.industry;

import exora.core.Exora;
import exora.core.MachineMenu;
import java.util.EnumMap;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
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

public final class FoundryMachines {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Exora.MOD_ID);
    static final Supplier<SoundEvent> IGNITE = SOUNDS.register("foundry_ignite", SoundEvent::createVariableRangeEvent);
    static final Supplier<SoundEvent> DRAFT = SOUNDS.register("foundry_draft", SoundEvent::createVariableRangeEvent);
    static final Supplier<SoundEvent> TAP = SOUNDS.register("foundry_tap", SoundEvent::createVariableRangeEvent);
    static final Supplier<SoundEvent> LOCK = SOUNDS.register("jig_lock", SoundEvent::createVariableRangeEvent);
    static final Supplier<SoundEvent> DRIVE = SOUNDS.register("jig_drive", SoundEvent::createVariableRangeEvent);
    static final Supplier<SoundEvent> RETURN = SOUNDS.register("jig_return", SoundEvent::createVariableRangeEvent);
    static final Supplier<SoundEvent> CLAMP = SOUNDS.register("lathe_clamp", SoundEvent::createVariableRangeEvent);
    static final Supplier<SoundEvent> CUT = SOUNDS.register("lathe_cut", SoundEvent::createVariableRangeEvent);
    static final Supplier<SoundEvent> RELEASE = SOUNDS.register("lathe_release", SoundEvent::createVariableRangeEvent);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<RecipeType<?>> RECIPES = DeferredRegister.create(Registries.RECIPE_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> CODECS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Exora.MOD_ID);
    private static final DeferredRegister<MenuType<?>> SCREENS = DeferredRegister.create(Registries.MENU, Exora.MOD_ID);

    public static final DeferredBlock<FoundryBlock> FURNACE_CONTROLLER = machine(FoundryKind.FURNACE);
    public static final DeferredBlock<RefractoryBlock> REFRACTORY_CASING =
            BLOCKS.register("refractory_casing", () -> new RefractoryBlock(properties().sound(SoundType.DEEPSLATE_BRICKS)));
    public static final DeferredBlock<FurnacePort> FUEL_HATCH =
            BLOCKS.register("fuel_hatch", () -> new FurnacePort(properties().noOcclusion()));
    public static final DeferredBlock<FurnacePort> ITEM_PORT =
            BLOCKS.register("item_port", () -> new FurnacePort(properties().noOcclusion()));
    public static final DeferredBlock<FoundryBlock> POWER_LATHE = machine(FoundryKind.LATHE);
    public static final DeferredBlock<FoundryBlock> ASSEMBLY_BENCH = machine(FoundryKind.BENCH);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoundryEntity>> ENTITY =
            ENTITIES.register("foundry_machine", () -> BlockEntityType.Builder.of(FoundryEntity::new,
                    FURNACE_CONTROLLER.get(), POWER_LATHE.get(), ASSEMBLY_BENCH.get()).build(null));

    static final EnumMap<FoundryKind, Supplier<RecipeType<FoundryRecipe>>> TYPES = new EnumMap<>(FoundryKind.class);
    static final EnumMap<FoundryKind, Supplier<FoundryRecipe.Serializer>> SERIALIZERS = new EnumMap<>(FoundryKind.class);
    public static final EnumMap<FoundryKind, Supplier<MenuType<MachineMenu>>> MENUS = new EnumMap<>(FoundryKind.class);

    private FoundryMachines() {}

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().strength(4, 8).requiresCorrectToolForDrops()
                .sound(SoundType.METAL).pushReaction(PushReaction.BLOCK);
    }

    private static DeferredBlock<FoundryBlock> machine(FoundryKind kind) {
        return BLOCKS.register(kind.getSerializedName(), () -> FoundryBlock.create(kind, properties().noOcclusion()
                .lightLevel(state -> state.getValue(FoundryBlock.LIT) ? kind == FoundryKind.FURNACE ? 12 : 4 : 0)));
    }

    public static void display(CreativeModeTab.Output output) {
        ITEMS.getEntries().forEach(entry -> output.accept(entry.get()));
    }

    public static void register(IEventBus bus) {
        BLOCKS.getEntries().forEach(ITEMS::registerSimpleBlockItem);
        for (var kind : FoundryKind.values()) {
            TYPES.put(kind, RECIPES.register(kind.process, () ->
                    RecipeType.simple(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, kind.process))));
            SERIALIZERS.put(kind, CODECS.register(kind.process, () -> new FoundryRecipe.Serializer(kind)));
            MENUS.put(kind, SCREENS.register(kind.getSerializedName(), () -> new MenuType<>((id, inventory) ->
                    kind != FoundryKind.FURNACE ? new AssemblyMenu(id, inventory, kind) :
                    new FoundryMenu(id, inventory, kind), FeatureFlags.DEFAULT_FLAGS)));
        }
        SOUNDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        RECIPES.register(bus);
        CODECS.register(bus);
        SCREENS.register(bus);
        bus.addListener(AssemblyMenu::register);
        bus.addListener(FoundryMenu::registerReturns);
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ENTITY.get(), FoundryEntity::energyPort);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ENTITY.get(), FoundryEntity::itemPort);
            event.registerBlock(Capabilities.ItemHandler.BLOCK, FurnacePort::view, FUEL_HATCH.get(), ITEM_PORT.get());
        });
    }
}
