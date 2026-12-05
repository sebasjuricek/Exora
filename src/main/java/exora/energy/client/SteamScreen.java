package exora.energy.client;

import exora.core.Exora;
import exora.core.MachineMenu;
import exora.energy.SteamMachineEntity.Status;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class SteamScreen extends AbstractContainerScreen<MachineMenu> {
    private static final ResourceLocation FACEPLATE =
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "textures/gui/steam_panel.png");
    private static final int INK = 0xff2b2924;
    private static final int CREAM = 0xfff5e9d0;
    private static final int WATER = 0xff65b9c6;
    private static final int STEAM = 0xffe4dcc1;
    private static final int COPPER = 0xffd7834d;
    private Button vent;

    public SteamScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 192;
        imageHeight = 202;
        inventoryLabelX = 16;
        inventoryLabelY = 109;
    }

    @Override protected void init() {
        super.init();
        if (menu.layout() == MachineMenu.Layout.BOILER) {
            vent = addRenderableWidget(Button.builder(label("vent"), button -> {
                if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            }).bounds(leftPos + 13, topPos + 75, 45, 15).tooltip(Tooltip.create(label("vent_hint"))).build());
        }
    }

    @Override protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        graphics.blit(FACEPLATE, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 15, 9, CREAM, false);
        Status status = Status.values()[menu.value(0)];
        graphics.fill(15, 26, 20, 31, status == Status.WORKING ? 0xff70a870 : 0xffb87849);
        graphics.drawString(font, label("status." + status.name().toLowerCase(Locale.ROOT)), 25, 25, INK, false);
        switch (menu.layout()) {
            case BOILER -> {
                graphics.drawString(font, label("fuel"), 23, 39, INK, false);
                graphics.fill(25, 52, 45, 72, 0xff49372e);
                graphics.fill(27, 54, 43, 70, 0xffc2b297);
                gauge(graphics, "water", "volume", 62, 39, menu.value(1), menu.value(2), WATER);
                gauge(graphics, "steam", "volume", 126, 39, menu.value(3), menu.value(4), STEAM);
                gauge(graphics, "heat", "ticks", 62, 69, menu.value(5), menu.value(6), COPPER);
                graphics.drawString(font, label("boiler_ports"), 15, 96, INK, false);
            }
            case ENGINE -> {
                gauge(graphics, "steam", "volume", 15, 42, menu.value(1), menu.value(2), STEAM);
                center(graphics, "drive_rate", menu.value(7), 128, 50);
                graphics.drawString(font, label("engine_ports"), 15, 96, INK, false);
            }
            case PUMP -> {
                gauge(graphics, "water", "volume", 15, 40, menu.value(1), menu.value(2), WATER);
                gauge(graphics, "power_buffer", "machine.exora.energy", 100, 40, menu.value(3), menu.value(4), COPPER);
                center(graphics, "feed_rate", menu.value(7), 96, 74);
                graphics.drawString(font, label("pump_ports"), 15, 96, INK, false);
            }
            default -> throw new IllegalStateException("Unknown steam panel");
        }
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, INK, false);
    }

    private void gauge(GuiGraphics graphics, String name, String format, int x, int y, int amount, int capacity, int color) {
        Component caption = label(name);
        Component readout = format.startsWith("machine.") ? Component.translatable(format, amount, capacity)
                : label(format, amount, capacity);
        int width = Math.max(52, Math.max(font.width(readout), font.width(caption)) + 4);
        graphics.drawString(font, caption, x, y, INK, false);
        graphics.fill(x, y + 10, x + width, y + 17, 0xff79644e);
        graphics.fill(x + 1, y + 11, x + width - 1, y + 16, 0xff292d2b);
        int filled = capacity == 0 ? 0 : (width - 2) * amount / capacity;
        graphics.fill(x + 1, y + 11, x + 1 + filled, y + 16, color);
        for (int part = 1; part < 5; part++) {
            int notch = x + part * width / 5;
            graphics.fill(notch, y + 14, notch + 1, y + 16, 0xff79644e);
        }
        graphics.drawString(font, readout, x, y + 19, INK, false);
    }

    private void center(GuiGraphics graphics, String key, int value, int x, int y) {
        Component message = label(key, value);
        graphics.drawString(font, message, x - font.width(message) / 2, y, INK, false);
    }

    private static Component label(String key, Object... arguments) {
        return Component.translatable("steam.exora." + key, arguments);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        if (vent != null) vent.active = menu.value(3) > 0;
        super.render(graphics, mouseX, mouseY, partial);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
