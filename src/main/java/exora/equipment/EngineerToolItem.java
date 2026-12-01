package exora.equipment;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A conventional single-target tool with its own charge. While it is charged it works at the
 * netherite tier; when the charge runs out it falls back to iron and stays usable. Every successful
 * powered action spends charge and one unit of wear.
 */
public class EngineerToolItem extends DiggerItem implements Chargeable {
    public enum Kind {
        PICKAXE, AXE, SHOVEL, HOE, SWORD
    }

    private final Kind kind;
    private final int capacity;
    private final TagKey<Block> mineable;

    public EngineerToolItem(Kind kind, Tier tier, TagKey<Block> mineable, Properties properties, int capacity) {
        super(tier, mineable, properties);
        this.kind = kind;
        this.capacity = capacity;
        this.mineable = mineable;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public int capacity() {
        return capacity;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (!isCorrectToolForDrops(stack, state)) return 1.0F;
        return ItemCharge.isPowered(stack) ? Tiers.NETHERITE.getSpeed() : Tiers.IRON.getSpeed();
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        if (!state.is(mineable)) return false;
        if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) return ItemCharge.isPowered(stack);
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0.0F) spend(stack);
        return true;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide) spend(stack);
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (kind != Kind.HOE) return super.useOn(context);
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!level.getBlockState(pos.above()).isAir()) return InteractionResult.PASS;
        if (!state.is(BlockTags.DIRT) && !state.is(Blocks.GRASS_BLOCK)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        level.setBlock(pos, Blocks.FARMLAND.defaultBlockState(), Block.UPDATE_ALL);
        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.HOE_TILL,
                net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
        spend(context.getItemInHand());
        return InteractionResult.SUCCESS;
    }

    private void spend(ItemStack stack) {
        if (ItemCharge.spend(stack, ItemCharge.cost(stack))) ItemCharge.addWear(stack, 1);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return Tiers.NETHERITE.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int energy = ItemCharge.energy(stack);
        int capacity = ItemCharge.capacity(stack);
        tooltip.add(Component.translatable("tooltip.exora.charge", energy, capacity)
                .withStyle(energy >= ItemCharge.cost(stack) ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.exora.wear", ItemCharge.wear(stack))
                .withStyle(ItemCharge.needsService(stack) ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        if (energy < ItemCharge.cost(stack)) {
            tooltip.add(Component.translatable("tooltip.exora.depleted").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
