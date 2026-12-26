package exora.core;

import static exora.core.StationBlock.Kind.*;
import exora.computing.FactoryMenu;
import exora.computing.FactoryNode;
import exora.security.Outpost;
import exora.vehicles.VehicleWorks;
import java.util.EnumMap;
import java.util.Arrays;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.registries.*;

public final class Stations {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Exora.MOD_ID);
    private static final EnumMap<StationBlock.Kind, DeferredBlock<StationBlock>> UNITS = new EnumMap<>(StationBlock.Kind.class);
    public static final Supplier<MenuType<FactoryMenu>> DESK = MENUS.register("factory_desk",
            () -> new MenuType<>(FactoryMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<BlockEntityType<FactoryNode>> NETWORK = type("factory_node", FactoryNode::new,
            FACTORY_DESK, DATA_CABLE, FOLIO_RACK);
    public static final Supplier<BlockEntityType<VehicleWorks>> GARAGE = type("vehicle_works", VehicleWorks::new, VEHICLE_WORKS);
    public static final Supplier<BlockEntityType<Outpost>> SECURITY = type("outpost", Outpost::new,
            SECURITY_GATE, WATCH_POST, PULSE_SENTRY, COMMAND_POST, PATROL_DOCK);

    public static final Supplier<Item> PULSE = ITEMS.registerSimpleItem("pulse_tile");
    public static final Supplier<Item> WHEELS = ITEMS.registerSimpleItem("running_gear");
    public static final Supplier<Item> CHASSIS = ITEMS.registerSimpleItem("road_chassis");
    public static final Supplier<Item> PLATING = ITEMS.registerSimpleItem("guard_plate");

    private static <T extends Station> Supplier<BlockEntityType<T>> type(String id, BlockEntityType.BlockEntitySupplier<T> constructor,
                                                                       StationBlock.Kind... kinds) {
        return TYPES.register(id, () -> BlockEntityType.Builder.of(constructor,
                Arrays.stream(kinds).map(Stations::block).toArray(Block[]::new)).build(null));
    }

    public static StationBlock block(StationBlock.Kind kind) { return UNITS.get(kind).get(); }

    public static void register(IEventBus bus) {
        for (var kind : StationBlock.Kind.values()) {
            var block = BLOCKS.register(kind.getSerializedName(), () -> new StationBlock(kind,
                    Block.Properties.of().strength(4, 12).sound(SoundType.METAL).noOcclusion()
                            .lightLevel(s -> s.getValue(StationBlock.LIT) ? 5 : 0).pushReaction(PushReaction.BLOCK)));
            UNITS.put(kind, block);
            ITEMS.registerSimpleBlockItem(block);
        }
        BLOCKS.register(bus);
        TYPES.register(bus);
        ITEMS.register(bus);
        MENUS.register(bus);
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, NETWORK.get(),
                    (be, side) -> be.kind == FACTORY_DESK ? be.inlet : null);
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, GARAGE.get(), (be, side) -> be.inlet);
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, SECURITY.get(),
                    (be, side) -> be.kind == SECURITY_GATE ? null : be.inlet);
        });
    }
}
