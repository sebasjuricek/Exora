package exora.equipment;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import exora.equipment.mixin.EquipmentUpdates;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;

public final class EngineerTool extends Item {
    private final Item manual;
    private final Item assisted;

    EngineerTool(Properties properties, Item manual, Item assisted) {
        super(properties);
        this.manual = manual;
        this.assisted = assisted;
    }

    float pitch() {
        if (manual == Items.IRON_AXE) return .78f;
        if (manual == Items.IRON_SHOVEL) return .9f;
        if (manual == Items.IRON_HOE) return 1.14f;
        return manual == Items.IRON_SWORD ? 1.32f : 1;
    }

    private Item profile(ItemStack stack) { return EngineerEquipment.powered(stack) ? assisted : manual; }

    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override public float getDestroySpeed(ItemStack stack, BlockState state) {
        return profile(stack).components().get(DataComponents.TOOL).getMiningSpeed(state);
    }
    @Override public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return profile(stack).components().get(DataComponents.TOOL).isCorrectForDrops(state);
    }
    @Override public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return profile(stack).components().get(DataComponents.ATTRIBUTE_MODIFIERS);
    }
    @Override public boolean canPerformAction(ItemStack stack, ItemAbility action) {
        return assisted.canPerformAction(stack, action);
    }
    @Override public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return assisted.canAttackBlock(state, level, pos, player);
    }
    @Override public InteractionResult useOn(UseOnContext context) {
        return manual.useOn(context);
    }
    @Override public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity user) {
        // Vanilla awards use statistics here, before the block can still veto removal.
        return true;
    }
    @Override public boolean onLeftClickEntity(ItemStack stack, Player player, Entity target) {
        if (!player.level().isClientSide) ((EquipmentUpdates) player).exora$refreshEquipment();
        return false;
    }
    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) { return true; }
    @Override public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        EngineerEquipment.spend(stack, attacker);
    }
    @Override public boolean isEnchantable(ItemStack stack) { return true; }
    @Override public int getEnchantmentValue() { return assisted.getEnchantmentValue(); }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        EngineerEquipment.tooltip(stack, lines);
    }
}
