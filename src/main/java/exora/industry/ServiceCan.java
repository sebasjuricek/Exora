package exora.industry;

import exora.materials.Petroleum;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;

public final class ServiceCan extends Item {
    public static final int CAPACITY = 1000;
    ServiceCan() { super(new Item.Properties().stacksTo(1)); }

    public record Stock(Petroleum grade, int amount) {}

    public static Stock read(ItemStack stack) {
        if (!stack.is(FieldWorks.CAN.get()) || stack.getCount() != 1) return null;
        if (!stack.has(DataComponents.CUSTOM_DATA)) return new Stock(null, 0);
        var tag = stack.get(DataComponents.CUSTOM_DATA).copyTag();
        int amount = tag.getInt("amount");
        if (tag.size() != 3 || tag.getInt("schema") != 1 || amount <= 0 || amount > CAPACITY) return null;
        for (var grade : Petroleum.values())
            if (tag.getString("medium").equals(grade.id)) return new Stock(grade, amount);
        return null;
    }

    public static void write(ItemStack stack, Petroleum grade, int amount) {
        if (amount < 0 || amount > CAPACITY) throw new IllegalArgumentException();
        if (amount == 0)
            stack.remove(DataComponents.CUSTOM_DATA);
        else {
            var n = new CompoundTag();
            n.putInt("schema", 1);
            n.putString("medium", grade.id);
            n.putInt("amount", amount);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(n));
        }
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> lines, TooltipFlag flag) {
        Stock stock = read(s);
        if (stock == null)
            lines.add(Component.translatable("field.exora.quarantine"));
        else if (stock.amount > 0)
            lines.add(Component.translatable("fluid_type.exora." + stock.grade.id)
                            .append(" · " + stock.amount + " / 1,000 mB"));
        else
            lines.add(Component.translatable("field.exora.can"));
    }
    @Override
    public boolean isBarVisible(ItemStack s) {
        return read(s) != null && read(s).amount > 0;
    }
    @Override
    public int getBarWidth(ItemStack s) {
        return read(s) == null ? 0 : Math.round(13f * read(s).amount / CAPACITY);
    }
    @Override
    public int getBarColor(ItemStack s) {
        return 0xe27532;
    }
}
