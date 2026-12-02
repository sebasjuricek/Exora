package exora.industry.client;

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
        receptacle(graphics, 19, 55);
        receptacle(graphics, 45, 55);
        receptacle(graphics, 146, 55);
        int progress = menu.needed() == 0 ? 0 : 56 * menu.spent() / menu.needed();
        graphics.fill(67, 57, 125, 68, 0xff3b3731);
        graphics.fill(68, 58, 68 + progress, 67,
                menu.condition() == ElectricPressEntity.Condition.WORKING ? 0xff79a577 : 0xffd48d53);
        graphics.fill(12, 80, 180, 103, 0xff3b3731);
        graphics.fill(20, 94, 172, 98, 0xff211f1c);
        graphics.fill(21, 95, 21 + 150 * menu.stored() / ElectricPressEntity.CAPACITY, 97, 0xffd48d53);
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++) receptacle(graphics, 16 + col * 18, 122 + row * 18);
        for (int col = 0; col < 9; col++) receptacle(graphics, 16 + col * 18, 180);
        graphics.pose().popPose();
    }

    private static void receptacle(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xff857567);
        graphics.fill(x, y, x + 16, y + 16, 0xffb9a991);
        graphics.fill(x + 16, y, x + 17, y + 17, 0xffeadcc7);
        graphics.fill(x, y + 16, x + 17, y + 17, 0xffeadcc7);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int ink = 0xff30271f;
        graphics.drawString(font, title, 12, 9, ink, false);
        graphics.drawString(font, Component.translatable("electric_press.exora."
                + menu.condition().name().toLowerCase(Locale.ROOT)), 12, 22, ink, false);
        center(graphics, Component.translatable("press.exora.input"), 40, 41, ink);
        center(graphics, Component.translatable("press.exora.output"), 154, 41, ink);
        if (menu.needed() > 0)
            center(graphics, Component.translatable("electric_press.exora.progress", menu.spent(), menu.needed()), 96, 41, ink);
        graphics.drawString(font, Component.translatable("dynamo.exora.reserve", menu.stored(), ElectricPressEntity.CAPACITY),
                20, 84, 0xfff1e4ce, false);
        graphics.drawString(font, playerInventoryTitle, 16, 110, ink, false);
    }

    private void center(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x - font.width(text) / 2, y, color, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (hoveredSlot == menu.slots.getLast() && !hoveredSlot.hasItem())
            graphics.renderTooltip(font, Component.translatable("electric_press.exora.fitting"), mouseX, mouseY);
    }
}
