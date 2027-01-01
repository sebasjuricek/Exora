package exora.logistics;

import exora.core.Exora;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTab;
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

public final class Handling {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);

    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Exora.MOD_ID);
    static final Supplier<SoundEvent> TURN = SOUNDS.register("line_switch", SoundEvent::createVariableRangeEvent);
    static final Supplier<SoundEvent> ARRIVE = SOUNDS.register("line_arrive", SoundEvent::createVariableRangeEvent);
    static final Supplier<SoundEvent> HOLD = SOUNDS.register("line_hold", SoundEvent::createVariableRangeEvent);

    public static final DeferredBlock<HandlingBlock> BELT_CONVEYOR = block(HandlingBlock.Kind.BELT);
    public static final DeferredBlock<HandlingBlock> FILTER_GATE = block(HandlingBlock.Kind.GATE);
    public static final DeferredBlock<HandlingBlock> BUFFER_CRATE = block(HandlingBlock.Kind.CRATE);
    public static final DeferredBlock<HandlingBlock> INDUSTRIAL_CONTROLLER = block(HandlingBlock.Kind.CONTROLLER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConveyorEntity>> CONVEYOR =
            ENTITIES.register("conveyor", () -> BlockEntityType.Builder.of(ConveyorEntity::new,
                    BELT_CONVEYOR.get(), FILTER_GATE.get()).build(null));
    static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BufferCrateEntity>> CRATE =
            ENTITIES.register("buffer_crate", () -> BlockEntityType.Builder.of(BufferCrateEntity::new,
                    BUFFER_CRATE.get()).build(null));

    private Handling() {}

    private static DeferredBlock<HandlingBlock> block(HandlingBlock.Kind kind) {
        return BLOCKS.register(kind.getSerializedName(), () -> HandlingBlock.create(kind,
                BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.METAL).noOcclusion()
                        .requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK)));
    }

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(BELT_CONVEYOR);
        ITEMS.registerSimpleBlockItem(FILTER_GATE);
        ITEMS.registerSimpleBlockItem(BUFFER_CRATE);
        ITEMS.registerSimpleBlockItem(INDUSTRIAL_CONTROLLER);
        SOUNDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CONVEYOR.get(), ConveyorEntity::port);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRATE.get(), (crate, side) -> crate.port);
        });
    }

    public static void display(CreativeModeTab.Output output) {
        output.accept(BELT_CONVEYOR.get());
        output.accept(FILTER_GATE.get());
        output.accept(BUFFER_CRATE.get());
        output.accept(INDUSTRIAL_CONTROLLER.get());
    }
}
