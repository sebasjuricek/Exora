package exora.energy;

import exora.core.Exora;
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

public final class ElectricalBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Exora.MOD_ID);

    public static final DeferredBlock<LocalCableBlock> LOCAL_CABLE =
            BLOCKS.register("local_cable", () -> new LocalCableBlock(BlockBehaviour.Properties.of()
                    .strength(0.8F).sound(SoundType.COPPER).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<DynamoBlock> DYNAMO =
            BLOCKS.register("dynamo", () -> new DynamoBlock(BlockBehaviour.Properties.of()
                    .strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DynamoEntity>> DYNAMO_ENTITY =
            ENTITIES.register("dynamo", () -> BlockEntityType.Builder.of(DynamoEntity::new, DYNAMO.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<DynamoMenu>> DYNAMO_MENU =
            MENUS.register("dynamo", () -> new MenuType<>(DynamoMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ElectricalBlocks() {}

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(LOCAL_CABLE);
        ITEMS.registerSimpleBlockItem(DYNAMO);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, DYNAMO_ENTITY.get(), DynamoEntity::port);
            event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, entity, side) ->
                    side != null && level instanceof ServerLevel server ? LocalPowerGrid.port(server, pos, side) : null,
                    LOCAL_CABLE.get());
        });
    }
}
