package exora.equipment;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A Level I load. The pin is a local drawing, never a persistent job on the stack. */
public final class ConstructionSetter extends Item {
    public static final int CAPACITY = 4000, PLACE = 40, ALIGN = 10, INTERVAL = 4;

    ConstructionSetter(Properties properties) { super(properties); }

    public static int charge(ItemStack stack) {
        return Math.clamp(stack.getOrDefault(ElectricalEquipment.CHARGE.get(), 0), 0, CAPACITY);
    }

    @Override public boolean isBarVisible(ItemStack stack) { return true; }
    @Override public int getBarWidth(ItemStack stack) { return Math.round(charge(stack) * 13f / CAPACITY); }
    @Override public int getBarColor(ItemStack stack) { return charge(stack) < PLACE ? 0xffaf61 : 0x6ce3c7; }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        int fe = charge(stack);
        lines.add(Component.translatable("plan.exora.charge", fe, CAPACITY, fe / PLACE)
                .withStyle(fe >= PLACE ? ChatFormatting.AQUA : ChatFormatting.GOLD));
        lines.add(Component.translatable("plan.exora.tool", PLACE, ALIGN).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("plan.exora.dock").withStyle(ChatFormatting.GRAY));
    }
}
