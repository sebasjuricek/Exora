package exora.energy.client;

import exora.energy.PowerMeterEntity;
import exora.energy.PowerMeterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class PowerMeterScreen extends AbstractContainerScreen<PowerMeterMenu> {
    public PowerMeterScreen(PowerMeterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 196;
        imageHeight = 144;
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
        graphics.fill(21, 46, 21 + Math.min(width, 154), 48, 0xffd48d53);
        graphics.fill(12, 64, imageWidth - 12, 132, 0xffc3b399);
        graphics.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int ink = 0xff30271f;
        graphics.drawString(font, title, 12, 9, ink, false);
        graphics.drawString(font, Component.translatable("power_meter.exora.limit", menu.limit()), 20, 35, 0xfff1e4ce, false);
        graphics.drawString(font, Component.translatable("power_meter.exora.current", menu.currentTransfer()), 20, 69, ink, false);
        graphics.drawString(font, Component.translatable("power_meter.exora.average", menu.average()), 20, 81, ink, false);
        graphics.drawString(font, Component.translatable("power_meter.exora.direction",
                Component.translatable(directionKey(menu.direction()))), 20, 93, ink, false);
        graphics.drawString(font, Component.translatable("power_meter.exora.last", menu.lastTransfer()), 20, 105, ink, false);
        graphics.drawString(font, Component.translatable("power_meter.exora.peak", menu.peak()), 20, 117, ink, false);
    }

    private static String directionKey(int direction) {
        if (direction == PowerMeterEntity.IDLE) return "power_meter.exora.idle";
        if (direction == PowerMeterEntity.MIXED) return "power_meter.exora.mixed";
        return "power_meter.exora.face." + Direction.from3DDataValue(direction - 1).getName();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}