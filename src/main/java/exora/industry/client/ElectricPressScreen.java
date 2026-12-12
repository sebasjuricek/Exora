package exora.industry.client;

import exora.core.client.MachinePanel.Role;
import exora.core.client.MachinePanel;
import exora.industry.ElectricPressEntity;
import exora.industry.ElectricPressMenu;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class ElectricPressScreen extends AbstractContainerScreen<ElectricPressMenu> {
    public ElectricPressScreen(ElectricPressMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 192;
        imageHeight = 204;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos, topPos, 0);
        graphics.fill(0, 0, imageWidth, imageHeight, 0xff342d27);
        graphics.fill(2, 2, imageWidth - 2, imageHeight - 2, 0xffe2d6bf);
        graphics.fill(12, 34, 180, 77, 0xffc3b399);
        MachinePanel.slot(graphics, 19, 55, Role.INPUT);
        MachinePanel.slot(graphics, 45, 55, Role.FITTING);
        MachinePanel.slot(graphics, 146, 55, Role.OUTPUT);
        MachinePanel.gauge(graphics, 67, 57, 58, 11, menu.spent(), menu.needed(),
                menu.runningRate() > 0 ? MachinePanel.LIVE : MachinePanel.ENERGY);
        graphics.fill(12, 80, 180, 103, 0xff3b3731);
        MachinePanel.gauge(graphics, 19, 94, 154, 6, menu.stored(), ElectricPressEntity.CAPACITY, MachinePanel.ENERGY);
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++) MachinePanel.slot(graphics, 16 + col * 18, 122 + row * 18, Role.INVENTORY);
        for (int col = 0; col < 9; col++) MachinePanel.slot(graphics, 16 + col * 18, 180, Role.INVENTORY);
        graphics.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int ink = 0xff30271f;
        graphics.drawString(font, title, 12, 9, ink, false);
        MachinePanel.ports(graphics, font);
        Component status = Component.translatable("electric_press.exora." + menu.condition().name().toLowerCase(Locale.ROOT));
        MachinePanel.status(graphics, font, status, 22, menu.runningRate() > 0 ? MachinePanel.LIVE : MachinePanel.CAUTION);
        center(graphics, Component.translatable("machine.exora.slot.input"), 27, 41, ink);
        center(graphics, Component.translatable("machine.exora.slot.fitting"), 53, 41, ink);
        center(graphics, Component.translatable("press.exora.output"), 154, 41, ink);
        if (menu.needed() > 0)
            MachinePanel.reading(graphics, font, MachinePanel.energy(menu.spent(), menu.needed()), 96, 70, 96, ink);
        graphics.drawString(font, MachinePanel.energy(menu.stored(), ElectricPressEntity.CAPACITY),
                19, 84, MachinePanel.CREAM, false);
        Component rate = MachinePanel.rate(menu.runningRate(), ElectricPressEntity.RATE);
        graphics.drawString(font, rate, 173 - font.width(rate), 84, MachinePanel.CREAM, false);
        graphics.drawString(font, playerInventoryTitle, 16, 110, ink, false);
    }

    private void center(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x - font.width(text) / 2, y, color, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(151, 7, 30, 13, mouseX, mouseY)) {
            MachinePanel.tooltip(graphics, font, Component.translatable("machine.exora.ports_consumer"), mouseX, mouseY);
        } else if (isHovering(19, 84, 154, 16, mouseX, mouseY)) {
            MachinePanel.tooltip(graphics, font, Component.translatable("machine.exora.consume_hint"), mouseX, mouseY);
        } else if (hoveredSlot == menu.slots.getLast() && !hoveredSlot.hasItem()) {
            graphics.renderTooltip(font, Component.translatable("electric_press.exora.fitting"), mouseX, mouseY);
        }
    }
}
