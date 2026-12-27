package exora.equipment;

import exora.core.Exora;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.*;

public final class SurveyKit {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Exora.MOD_ID);
    public static final DeferredBlock<SurveyStake> STAKE = BLOCKS.register(
            "survey_stake", () -> new SurveyStake(BlockBehaviour.Properties.of().noOcclusion().strength(.5f)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SurveyStake.Marker>> MARKER =
            ENTITIES.register(
                    "survey_stake", () -> BlockEntityType.Builder.of(SurveyStake.Marker::new, STAKE.get()).build(null));
    public static final DeferredItem<ScannerItem> SCANNER = ITEMS.register("geological_scanner", ScannerItem::new);
    public static final DeferredItem<Item> CANISTER =
            ITEMS.registerSimpleItem("sample_canister", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> SAMPLE =
            ITEMS.register("bauxite_sample", () -> new Item(new Item.Properties().stacksTo(1)) {
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext ctx,
                        List<Component> lines, TooltipFlag flag) {
                    lines.add(Component.translatable("survey.exora.unpack"));
                }
                @Override
                public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
                    var stack = player.getItemInHand(hand);
                    if (!stack.is(this) || stack.getCount() != 1) return InteractionResultHolder.fail(stack);
                    if (!level.isClientSide && !player.isSpectator()) {
                        var batch = new ItemStack(BAUXITE.get(), 4);
                        int room = 0;
                        for (var held : player.getInventory().items) {
                            if (held.isEmpty())
                                room += batch.getMaxStackSize();
                            else if (ItemStack.isSameItemSameComponents(held, batch))
                                room += held.getMaxStackSize() - held.getCount();
                        }
                        if (room < batch.getCount()) {
                            player.displayClientMessage(Component.translatable("survey.exora.room"), true);
                            return InteractionResultHolder.fail(stack);
                        }
                        player.getInventory().add(batch);
                        player.setItemInHand(hand, new ItemStack(CANISTER.get()));
                    }
                    return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
                }
            });
    public static final DeferredItem<Item> BAUXITE = ITEMS.registerSimpleItem("bauxite");
    public static final DeferredItem<Item> ALUMINUM = ITEMS.registerSimpleItem("aluminum_stock");
    public static final DeferredBlock<Block> ORE = BLOCKS.registerSimpleBlock(
            "bauxite_ore", BlockBehaviour.Properties.of().strength(3, 3).requiresCorrectToolForDrops());

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(STAKE);
        ITEMS.registerSimpleBlockItem(ORE);
        ITEMS.register(bus);
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        bus.addListener((RegisterCapabilitiesEvent e)
                                -> e.registerItem(Capabilities.EnergyStorage.ITEM,
                                        (stack, ignored) -> new ItemCharge(stack, () -> ScannerItem.CAPACITY, 0), SCANNER.get()));
    }
}
