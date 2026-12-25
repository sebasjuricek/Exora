package exora.industry.client;

import exora.core.client.MachinePanel;
import exora.core.MenuFields;
import exora.energy.client.ElectricalPanel;
import exora.industry.ElectricPressEntity;
import exora.industry.ElectricPressMenu;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class ElectricPressScreen extends ElectricalPanel<ElectricPressMenu> {
    public ElectricPressScreen(ElectricPressMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 204);
    }

    private static Component label(String name, Object... args) {
        return Component.translatable("electric_press.exora." + name, args);
    }

    @Override protected Component status() { return label(menu.condition().name().toLowerCase(Locale.ROOT)); }
    @Override protected Component routing() { return label("ports"); }

    @Override protected void instruments(GuiGraphics g) {
        g.fill(8, 41, 184, 77, SLATE);
        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.getSlot(i);
            boolean tray = i == 1 || i == 0 || i == menu.slots.size()-1;
            int rim = tray ? 2 : 1;
            int color = tray ? (i == 1 ? LIVE : GOLD) : (i >= 29 ? SAGE : EDGE);
            g.fill(slot.x-rim, slot.y-rim, slot.x+16+rim, slot.y+16+rim, color);
            int inset = tray ? 1 : 0;
            g.fill(slot.x-inset, slot.y-inset, slot.x+16+inset, slot.y+16+inset, INK);
        }
        // The eight divisions also count full Dynamo strokes for a standard plate.
        int fill = MenuFields.scale(56, menu.spent(), menu.needed());
        for (int i = 0; i < 8; i++) {
            int x = 67 + i*7;
            g.fill(x, 57, x+6, 68, INK);
            g.fill(x, 58, x+Math.clamp(fill-i*7, 0, 6), 67, menu.runningRate() > 0 ? LIVE : GOLD);
        }
        for (int i = 0; i < 4; i++) g.fill(130+i, 59+i, 132+i, 66-i, PAPER);
        g.fill(8, 79, 184, 106, INK);
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        line(g, label(ports ? "above" : "feed"), 26, 43, 27, GOLD);
        line(g, label("fit"), 53, 43, 23, GOLD);
        line(g, label(ports ? "below" : "tray"), 155, 43, 42, LIVE);
        line(g, menu.needed() > 0 ? MachinePanel.energy(menu.spent(), menu.needed()) : label("work"),
                100, 43, 68, PAPER);
        if (ports) {
            line(g, routing(), 96, 83, 166, PAPER);
            line(g, label("hold"), 96, 95, 166, FAINT);
        } else {
            var product = menu.product();
            line(g, product.isEmpty() ? label("hint") : label("makes", product.getCount(), product.getHoverName()),
                    96, 83, 168, PAPER);
            line(g, label("buffer", menu.stored(), ElectricPressEntity.CAPACITY), 52, 95, 82, GOLD);
            line(g, MachinePanel.rate(menu.runningRate(), ElectricPressEntity.RATE), 140, 95, 82, LIVE);
        }
        line(g, playerInventoryTitle, 96, 110, 160, FAINT);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float tick) {
        super.render(g, mx, my, tick);
        if (hoveredSlot == menu.slots.getLast() && !hoveredSlot.hasItem())
            MachinePanel.tooltip(g, font, label("fitting"), mx, my);
    }
}
