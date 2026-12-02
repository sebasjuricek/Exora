package exora.energy.client;

import exora.energy.PowerMeterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class PowerMeterScreen extends AbstractContainerScreen<PowerMeterMenu> {
    public PowerMeterScreen(PowerMeterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 196;
        imageHeight = 132;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos, topPos, 0);
        graphics.fill(0, 0, imageWidth, imageHeight, 0xff342d27);
        graphics.fill(2, 2, imageWidth - 2, imageHeight - 2, 0xffe2d6bf);
        graphics.fill(12, 32, imageWidth - 12, 56, 0xff3b3731);
        graphics.fill(20, 45, 176, 49, 0xff211f1c);
        int width = menu.limit() == 0 ? 0 : 156 * Math.clamp(menu.average(), 0, menu.limit()) / menu.limit();
        graphics.fill(21, 46, 21 + width, 48, 0xffd48d53);
        graphics.fill(12, 64, imageWidth - 12, 116, 0xffc3b399);
        graphics.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int ink = 0xff30271f;
        graphics.drawString(font, title, 12, 9, ink, false);
        graphics.drawString(font, Component.translatable("power_meter.exora.last", menu.lastTransfer()), 14, 66, ink, false);
        graphics.drawString(font, Component.translatable("power_meter.exora.average", menu.average()), 14, 81, ink, false);
        graphics.drawString(font, Component.translatable("power_meter.exora.direction",
                Component.translatable(directionKey(menu.direction()))), 14, 96, ink, false);
        graphics.drawString(font, Component.translatable("power_meter.exora.limit", menu.limit()), 14, 32, 0xfff1e4ce, false);
        graphics.drawString(font, Component.translatable("power_meter.exora.note"), 14, 111, 0xff5e5348, false);
    }

    private static String directionKey(int direction) {
        return direction > 0 ? "power_meter.exora.supply" : direction < 0 ? "power_meter.exora.draw" : "power_meter.exora.idle";
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}