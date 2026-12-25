package exora.industry.client;

import static exora.materials.WorkshopMaterials.*;

import exora.core.Exora;
import exora.equipment.WorkshopEquipment;
import exora.industry.WorkshopMachines;
import exora.materials.ElectricalMaterials;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Keep the next operation discoverable with just the vanilla recipe book. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class WorkshopHints {
    @SubscribeEvent
    public static void explain(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        String hint;
        if (stack.is(WorkshopEquipment.WORKSHOP_HAMMER)) hint = "hammer";
        else if (stack.is(WorkshopMachines.HAND_CRANK.asItem())) hint = "handle";
        else if (stack.is(WorkshopMachines.MECHANICAL_PRESS.asItem())) hint = "frame";
        else if (stack.is(IRON_METAL_BLANK) || stack.is(COPPER_METAL_BLANK)) hint = "blank";
        else if (stack.is(IRON_PRESSED_PLATE)) hint = "iron";
        else if (stack.is(COPPER_PRESSED_PLATE)) hint = "copper";
        else if (stack.is(WORKSHOP_SHAFT_ASSEMBLY)) hint = "shaft";
        else if (stack.is(ElectricalMaterials.COPPER_WIRE) || stack.is(ElectricalMaterials.CERAMIC_INSULATOR)) hint = "pair";
        else return;
        for (String line : new String[]{"action", "detail"}) {
            event.getToolTip().add(Component.translatable("press.exora.hint." + hint + "." + line)
                    .withStyle(line.equals("action") ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        }
    }

    private WorkshopHints() {}
}
