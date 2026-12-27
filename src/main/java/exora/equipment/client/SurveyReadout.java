package exora.equipment.client;

import exora.core.client.MachinePanel;
import exora.equipment.ScannerItem;
import exora.equipment.SurveyKit;
import exora.worlds.Reserves.Site;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Short-lived receipt for the last paid sweep. Never look up a site on the client. */
public final class SurveyReadout {
    private SurveyReadout() {}

    public static void render(GuiGraphics g, DeltaTracker time) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui || mc.screen != null
                || mc.getDebugOverlay().showDebugScreen()) return;
        if (!show(mc, g, mc.player.getMainHandItem())) show(mc, g, mc.player.getOffhandItem());
    }

    private static boolean show(Minecraft mc, GuiGraphics g, ItemStack stack) {
        if (!stack.is(SurveyKit.SCANNER.get())) return false;
        var data = ScannerItem.data(stack);
        long age = mc.level.getGameTime() - data.getLong("scanned");
        if (!data.contains("reading") || !data.contains("scanned") || age < 0 || age >= 70) return false;
        boolean pinned = data.getBoolean("sight") && data.contains("pin");
        var signal = Component.translatable("survey.exora.grade." + data.getInt("grade"));
        Component result;
        if (pinned) {
            var site = Site.read(data.getCompound("pin"));
            result = Component.translatable("survey.exora.lock", site.x(), site.z());
        } else {
            result = Component.translatable("survey.exora.track", data.getString("band"));
        }
        int color = pinned ? 0xff95f8ce : 0xffffc777;
        g.fill(6, 6, 168, 45, 0xe817252a);
        g.fill(6, 6, 9, 45, color);
        g.fill(9, 6, 168, 19, 0xff32564f);
        MachinePanel.reading(g, mc.font, signal, 88, 9, 149, MachinePanel.CREAM);
        MachinePanel.reading(g, mc.font, result, 88, 22, 149, color);
        int charge = ScannerItem.charge(stack);
        MachinePanel.gauge(g, 15, 34, 83, 6, charge, ScannerItem.CAPACITY, MachinePanel.ENERGY);
        MachinePanel.reading(g, mc.font, Component.literal(charge + " FE"), 132, 33, 56, MachinePanel.CREAM);
        return true;
    }
}
