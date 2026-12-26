package exora.energy.client;

import exora.energy.StockMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class StockScreen extends ElectricalPanel<StockMenu> {
    private final Button[] buttons = new Button[3];

    public StockScreen(StockMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 201);
    }

    @Override protected void init() {
        super.init();
        for (int i = 0; i < buttons.length; i++) {
            int id = i;
            buttons[i] = addRenderableWidget(Button.builder(Component.empty(), button -> {
                if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, menu.action(id));
            }).bounds(leftPos + 9 + 59 * i, topPos + 179, 56, 16).build());
        }
    }

    @Override protected Component status() { return menu.state().message(); }
    @Override protected Component routing() { return text("help"); }

    @Override protected void instruments(GuiGraphics g) {
        for (int i = 0; i < menu.size(); i++) {
            var slot = menu.getSlot(i);
            g.fill(slot.x-1, slot.y-1, slot.x+17, slot.y+17, EDGE);
            g.fill(slot.x, slot.y, slot.x+16, slot.y+16, SLATE);
        }
        if (menu.paired()) g.fill(12, 45, 30, 63, INK);
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        if (menu.paired()) {
            line(g, menu.getSlot(54).getItem().getHoverName(), 106, 44, 143, PAPER);
            line(g, menu.source() ? text("paid", menu.count(), menu.energy()) : text("matches", menu.count()),
                    106, 55, 143, LIVE);
        } else {
            line(g, text("count", menu.count(), menu.size()), 96, 48, 167, LIVE);
        }
        if (menu.size() <= 27) {
            if (ports || !menu.paired()) {
                g.drawWordWrap(font, routing(), 16, 128, 160, PAPER);
            } else {
                g.fill(13, 129, 179, 171, INK);
                line(g, text("route"), 96, 134, 156, GOLD);
                line(g, text("rule"), 96, 146, 156, FAINT);
                line(g, text("fee"), 96, 158, 156, LIVE);
            }
        }
        if (ports && menu.size() > 27) line(g, text("short"), 96, 183, 172, PAPER);
        if (!ports && !menu.paired()) line(g, text("manual"), 96, 183, 172, FAINT);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partialTick) {
        buttons[0].visible = buttons[1].visible = !ports && menu.source();
        buttons[2].visible = !ports && menu.paired();
        buttons[0].setMessage(text("minimum", menu.setting(0)));
        buttons[1].setMessage(menu.setting(1) == 0 ? text("any") : text("limit", menu.setting(1)));
        buttons[2].setMessage(text("clear"));
        super.render(g, mx, my, partialTick);
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("stock.exora." + key, args);
    }
}
