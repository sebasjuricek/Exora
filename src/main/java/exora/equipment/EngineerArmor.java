package exora.equipment;

import java.util.List;
import exora.core.Exora;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class EngineerArmor extends ArmorItem {
    private static final ResourceLocation OUTER = layer(1);
    private static final ResourceLocation INNER = layer(2);
    private final ArmorItem manual;

    EngineerArmor(Properties properties, Type type, ArmorItem manual) {
        super(ArmorMaterials.NETHERITE, type, properties);
        this.manual = manual;
    }

    private static ResourceLocation layer(int layer) {
        return ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "textures/models/armor/engineer_layer_" + layer + ".png");
    }
    @Override public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean inner) {
        return inner ? INNER : OUTER;
    }
    @Override public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return EngineerEquipment.powered(stack) ? super.getDefaultAttributeModifiers() : manual.getDefaultAttributeModifiers();
    }
    @Override public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) { return false; }
    @Override public boolean isEnchantable(ItemStack stack) { return true; }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        EngineerEquipment.tooltip(stack, lines);
    }
}
