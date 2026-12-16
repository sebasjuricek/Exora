package exora.industry;

import exora.core.*;
import exora.energy.*;
import exora.materials.Petroleum;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.registries.*;

public final class FieldWorks {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Exora.MOD_ID);
    public static final DeferredHolder<SoundEvent, SoundEvent> GATE = SOUNDS.register("converter_gate", SoundEvent::createVariableRangeEvent);
    public static final DeferredHolder<SoundEvent, SoundEvent> TURBINE = SOUNDS.register("turbine_run", SoundEvent::createVariableRangeEvent);
    public static final DeferredHolder<SoundEvent, SoundEvent> KNOCK = SOUNDS.register("diesel_knock", SoundEvent::createVariableRangeEvent);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Exora.MOD_ID);
    private static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Exora.MOD_ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<StillRecipe>> RAW =
            TYPES.register("field_distillation", () -> new RecipeType<StillRecipe>() {
                @Override
                public String toString() {
                    return "exora:field_distillation";
                }
            });
    public static final DeferredHolder<RecipeSerializer<?>, StillRecipe.Serializer> SERIALIZER =
            SERIALIZERS.register("field_distillation", StillRecipe.Serializer::new);
    public static final DeferredHolder<RecipeType<?>, RecipeType<MillRecipe>> MILLING =
            TYPES.register("grease_milling", () -> new RecipeType<MillRecipe>() {
                public String toString() {
                    return "exora:grease_milling";
                }
            });
    public static final DeferredHolder<RecipeSerializer<?>, MillRecipe.Serializer> MILL_SERIALIZER =
            SERIALIZERS.register("grease_milling", MillRecipe.Serializer::new);
    public static final DeferredHolder<RecipeType<?>, RecipeType<GasRecipe>> GAS_PROCESS =
            TYPES.register("gas_processing", () -> new RecipeType<GasRecipe>() {
                public String toString() {
                    return "exora:gas_processing";
                }
            });
    public static final DeferredHolder<RecipeSerializer<?>, GasRecipe.Serializer> GAS_SERIALIZER =
            SERIALIZERS.register("gas_processing", GasRecipe.Serializer::new);
    public static final DeferredItem<Item> POLYMER = ITEMS.registerSimpleItem("polymer");
    public static final DeferredItem<Item> RUBBER = ITEMS.registerSimpleItem("synthetic_rubber");
    public static final DeferredItem<Item> SEAL = ITEMS.registerSimpleItem("seal_ring");
    public static final DeferredItem<Item> LINED = ITEMS.registerSimpleItem("lined_case");
    public static final DeferredItem<Item> HEADER = ITEMS.registerSimpleItem("header_pipe");
    public static final DeferredBlock<Block> PAD =
            BLOCKS.registerSimpleBlock("isolation_pad", properties().sound(SoundType.WOOL));
    public static final Map<Petroleum, DeferredBlock<FluidPipeBlock>> HEADERS = new EnumMap<>(Petroleum.class);
    public static final DeferredItem<Item> GREASE = ITEMS.registerSimpleItem("bearing_grease");
    public static final DeferredItem<Item> BEARING = ITEMS.registerSimpleItem("journal_bearing");
    public static final DeferredItem<Item> BALE =
            ITEMS.registerSimpleItem("bitumen_bale", new Item.Properties().stacksTo(16));
    public static final DeferredBlock<Block> ASPHALT = BLOCKS.registerSimpleBlock(
            "asphalt", BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.GRAY_CONCRETE));
    public static final DeferredItem<ServiceCan> CAN = ITEMS.register("service_can", ServiceCan::new);
    public static final DeferredItem<Item> BLANK = ITEMS.registerSimpleItem("line_pipe");
    public static final DeferredBlock<WorksSection> ROTOR =
            BLOCKS.register("turbine_rotor", () -> new WorksSection(properties()));
    public static final DeferredBlock<WorksSection> TRAY =
            BLOCKS.register("tray_bundle", () -> new WorksSection(properties()));
    public static final DeferredItem<Item> HEAD = ITEMS.registerSimpleItem("bulk_head", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> COMPRESSION = ITEMS.registerSimpleItem("compression_block");
    public static final DeferredItem<Item> CARBON = ITEMS.registerSimpleItem("carbon_insert");
    public static final DeferredItem<Item> LINER = ITEMS.registerSimpleItem("conversion_liner");
    public static final DeferredBlock<WorksSection> SECTION =
            BLOCKS.register("works_section", () -> new WorksSection(properties()));
    public static final DeferredBlock<WorksSection> HEATER =
            BLOCKS.register("heater_box", () -> new WorksSection(properties()));
    public static final Map<FieldBlock.Kind, DeferredBlock<FieldBlock>> UNITS = new EnumMap<>(FieldBlock.Kind.class);
    public static final Map<Petroleum, DeferredBlock<FluidPipeBlock>> PIPES = new EnumMap<>(Petroleum.class);
    public static final Map<FieldBlock.Kind, DeferredHolder<MenuType<?>, MenuType<MachineMenu>>> PANELS =
            new EnumMap<>(FieldBlock.Kind.class);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FieldUnit>> ENTITY = ENTITIES.register(
            "field_unit",
            ()
                    -> BlockEntityType.Builder
                            .of(FieldUnit::new, UNITS.values().stream().map(DeferredBlock::get).toArray(Block[] ::new))
                            .build(null));

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of()
                .strength(3.5f)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops()
                .noOcclusion()
                .pushReaction(PushReaction.BLOCK);
    }

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(ASPHALT);
        ITEMS.registerSimpleBlockItem(PAD);
        ITEMS.registerSimpleBlockItem(SECTION);
        ITEMS.registerSimpleBlockItem(HEATER);
        ITEMS.registerSimpleBlockItem(TRAY);
        ITEMS.registerSimpleBlockItem(ROTOR);
        for (var k : FieldBlock.Kind.values()) {
            var unit = BLOCKS.register(k.id, () -> FieldBlock.make(k, properties()));
            UNITS.put(k, unit);
            ITEMS.register(k.id, () -> new BlockItem(unit.get(), new Item.Properties()) {
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext ctx,
                        List<net.minecraft.network.chat.Component> lines, TooltipFlag flag) {
                    if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA))
                        lines.add(net.minecraft.network.chat.Component.translatable("field.exora.sealed"));
                }
            });
            PANELS.put(k,
                    MENUS.register(k.id,
                            ()
                                    -> new MenuType<>(
                                            (id, inv)
                                                    -> new MachineMenu(PANELS.get(k).get(), id, inv, k.layout()),
                                            FeatureFlags.DEFAULT_FLAGS)));
        }
        for (var oil : Petroleum.values()) {
            var pipe = BLOCKS.register(oil.id + "_line", () -> new FluidPipeBlock(oil::fluid, 32, properties()));
            PIPES.put(oil, pipe);
            ITEMS.registerSimpleBlockItem(pipe);
            var header = BLOCKS.register(oil.id + "_header", () -> new FluidPipeBlock(oil::fluid, 64, properties()));
            HEADERS.put(oil, header);
            ITEMS.registerSimpleBlockItem(header);
        }
        SOUNDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        TYPES.register(bus);
        SERIALIZERS.register(bus);
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ENTITY.get(), FieldUnit::energy);
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ENTITY.get(), FieldUnit::port);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ENTITY.get(),
                    (u, face)
                            -> u.process != null ? u.process.items(face)
                            : u.line == null     ? null
                                                 : u.line.items(face));
            event.registerBlock(Capabilities.FluidHandler.BLOCK,
                    (l, p, s, e, face)
                            -> l instanceof ServerLevel server && face != null
                            ? FluidRoutes.pipePort(server, p, face, (FluidPipeBlock) s.getBlock())
                            : null,
                    java.util.stream.Stream.concat(PIPES.values().stream(), HEADERS.values().stream())
                            .map(DeferredBlock::get)
                            .toArray(Block[] ::new));
            event.registerBlock(Capabilities.FluidHandler.BLOCK, (l, p, s, e, face) -> {
                var unit = WorksSection.owner(l, p, s);
                return unit == null ? null : unit.sectionPort(s.getValue(WorksSection.ROLE), face);
            }, SECTION.get(), HEATER.get());
            event.registerBlock(Capabilities.EnergyStorage.BLOCK, (l, p, s, e, face) -> {
                if (!s.getValue(WorksSection.ROLE).terminal() || face != s.getValue(FieldBlock.FACING)) return null;
                var unit = WorksSection.owner(l, p, s);
                return unit == null ? null : unit.terminal(s.getValue(WorksSection.ROLE));
            }, SECTION.get());
            event.registerBlock(Capabilities.ItemHandler.BLOCK, (l, p, s, e, face) -> {
                var unit = WorksSection.owner(l, p, s);
                return unit == null ? null : unit.heatPort(face);
            }, HEATER.get());
            event.registerBlock(Capabilities.ItemHandler.BLOCK, (l, p, s, e, face) -> {
                if (s.getValue(WorksSection.ROLE) != WorksSection.Role.CONVERTER_A || face != net.minecraft.core.Direction.DOWN)
                    return null;
                var unit = WorksSection.owner(l, p, s);
                return unit == null ? null : unit.process.carbonPort();
            }, SECTION.get());
        });
    }
}
