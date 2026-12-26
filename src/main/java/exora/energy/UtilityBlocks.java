package exora.energy;

import exora.core.Exora;
import exora.core.MachineMenu;
import net.minecraft.core.Direction;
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

public final class UtilityBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Exora.MOD_ID);

    public static final DeferredBlock<LocalStockBlock> READER = BLOCKS.register("local_stock_reader",
            () -> new LocalStockBlock(fitting()));
    public static final DeferredBlock<LocalStockBlock> CLIP = BLOCKS.register("filtered_transfer_clip",
            () -> new LocalStockBlock(fitting()));
    public static final DeferredBlock<ItemLinkBlock> LINK = BLOCKS.register("insulated_item_link",
            () -> new ItemLinkBlock(fitting()));

    private static BlockBehaviour.Properties fitting() {
        return BlockBehaviour.Properties.of().strength(1.5f).noOcclusion().sound(SoundType.COPPER)
                .requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK);
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LocalStockEntity>> STOCK_ENTITY =
            ENTITIES.register("local_stock", () -> BlockEntityType.Builder.of(LocalStockEntity::new, READER.get(), CLIP.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<StockMenu>> STOCK_MENU = MENUS.register("local_stock",
            () -> new MenuType<>(StockMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredBlock<UtilityBlock> BANK_II = block("level_ii_battery_bank", UtilityBlock.Kind.BANK);
    public static final DeferredBlock<UtilityBlock> DOCK_II = block("level_ii_charging_dock", UtilityBlock.Kind.DOCK);
    public static final DeferredBlock<UtilityBlock> BREAKER = block("feeder_breaker", UtilityBlock.Kind.SWITCH);
    public static final DeferredBlock<UtilityBlock> BANK = block(UtilityBlock.Kind.BANK);
    public static final DeferredBlock<UtilityBlock> DOCK = block(UtilityBlock.Kind.DOCK);
    public static final DeferredBlock<UtilityBlock> SWITCH = block(UtilityBlock.Kind.SWITCH);
    public static final DeferredBlock<UtilityBlock> FUSE_BOX = block(UtilityBlock.Kind.FUSE_BOX);
    public static final DeferredBlock<WorkLightMarker> WORK_LIGHT_MARKER = BLOCKS.register("work_light_marker",
            () -> new WorkLightMarker(BlockBehaviour.Properties.of().noCollission().replaceable().instabreak()
                    .lightLevel(state -> 12).sound(SoundType.LANTERN).pushReaction(PushReaction.DESTROY)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BatteryBankEntity>> BANK_ENTITY =
            ENTITIES.register("battery_bank", () -> BlockEntityType.Builder.of(BatteryBankEntity::new, BANK.get(), BANK_II.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChargingDockEntity>> DOCK_ENTITY =
            ENTITIES.register("charging_dock", () -> BlockEntityType.Builder.of(ChargingDockEntity::new, DOCK.get(), DOCK_II.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuseBoxEntity>> FUSE_ENTITY =
            ENTITIES.register("fuse_box", () -> BlockEntityType.Builder.of(FuseBoxEntity::new, FUSE_BOX.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorkLightMarker.Expiry>> WORK_LIGHT_ENTITY =
            ENTITIES.register("work_light_marker", () -> BlockEntityType.Builder.of(WorkLightMarker.Expiry::new, WORK_LIGHT_MARKER.get()).build(null));

    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> BANK_MENU = menu(UtilityBlock.Kind.BANK);
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> DOCK_MENU = menu(UtilityBlock.Kind.DOCK);
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> FUSE_MENU = menu(UtilityBlock.Kind.FUSE_BOX);

    private UtilityBlocks() {}

    private static DeferredBlock<UtilityBlock> block(UtilityBlock.Kind kind) {
        return block(kind.getSerializedName(), kind);
    }

    private static DeferredBlock<UtilityBlock> block(String name, UtilityBlock.Kind kind) {
        return BLOCKS.register(name, () -> new UtilityBlock(kind, BlockBehaviour.Properties.of()
                .strength(3.0F).noOcclusion().sound(SoundType.COPPER).requiresCorrectToolForDrops()
                .pushReaction(PushReaction.BLOCK).lightLevel(state -> state.getValue(UtilityBlock.LIT) ? 3 : 0)));
    }

    private static DeferredHolder<MenuType<?>, MenuType<MachineMenu>> menu(UtilityBlock.Kind kind) {
        return MENUS.register(kind.getSerializedName(), () -> new MenuType<>(
                (id, inventory) -> new MachineMenu(menuType(kind), id, inventory, kind.layout()), FeatureFlags.DEFAULT_FLAGS));
    }

    static MenuType<MachineMenu> menuType(UtilityBlock.Kind kind) {
        return switch (kind) {
            case BANK -> BANK_MENU.get();
            case DOCK -> DOCK_MENU.get();
            case FUSE_BOX -> FUSE_MENU.get();
            case SWITCH -> throw new IllegalArgumentException("The disconnect uses direct interaction");
        };
    }

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(READER);
        ITEMS.registerSimpleBlockItem(CLIP);
        ITEMS.registerSimpleBlockItem(LINK);
        ITEMS.registerSimpleBlockItem(BANK);
        ITEMS.registerSimpleBlockItem(BANK_II);
        ITEMS.registerSimpleBlockItem(DOCK_II);
        ITEMS.registerSimpleBlockItem(BREAKER);
        ITEMS.registerSimpleBlockItem(DOCK);
        ITEMS.registerSimpleBlockItem(SWITCH);
        ITEMS.registerSimpleBlockItem(FUSE_BOX);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, STOCK_ENTITY.get(), LocalStockEntity::port);
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, BANK_ENTITY.get(), BatteryBankEntity::external);
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, DOCK_ENTITY.get(), ChargingDockEntity::external);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DOCK_ENTITY.get(), ChargingDockEntity::itemPort);
            event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, entity, side) ->
                    level instanceof ServerLevel server && UtilityBlock.onAxis(state, side)
                            && !state.getValue(UtilityBlock.OPEN) ? LocalPowerGrid.port(server, pos, side) : null,
                    SWITCH.get(), BREAKER.get(), FUSE_BOX.get());
        });
    }
}
