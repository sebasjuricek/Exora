package exora.industry.client;

import exora.industry.MechanicalPressMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class MechanicalPressScreen extends AbstractContainerScreen<MechanicalPressMenu> {
    private Button cancel;

    public MechanicalPressScreen(MechanicalPressMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 192;
        imageHeight = 202;
        inventoryLabelX = 16;
        inventoryLabelY = 106;
    }

    @Override
    protected void init() {
        super.init();
        cancel = addRenderableWidget(Button.builder(Component.translatable("press.exora.cancel"),
                    button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MechanicalPressMenu.CANCEL_JOB))
                .bounds(leftPos + 26, topPos + 82, 140, 18).build());
        cancel.active = menu.canCancel();
    }

    @Override
    protected void containerTick() { cancel.active = menu.canCancel(); }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xff352b25);
        fill(graphics, 2, 2, imageWidth - 2, imageHeight - 2, 0xffe3d6bd);
        fill(graphics, 12, 35, 180, 79, 0xffcbbb9f);
        slot(graphics, 29, 54);
        slot(graphics, 147, 54);
        fill(graphics, 66, 58, 126, 65, 0xff594c40);
        if (menu.required() > 0) {
            int length = 58 * menu.progress() / menu.required();
            fill(graphics, 67, 59, 67 + length, 64, 0xffbc7147);
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) slot(graphics, 16 + column * 18, 120 + row * 18);
        }
        for (int column = 0; column < 9; column++) slot(graphics, 16 + column * 18, 178);
    }

    private void slot(GuiGraphics graphics, int x, int y) {
        fill(graphics, x - 1, y - 1, x + 17, y + 17, 0xff807465);
        fill(graphics, x, y, x + 16, y + 16, 0xffbcaf9c);
    }

    private void fill(GuiGraphics graphics, int left, int top, int right, int bottom, int color) {
        graphics.fill(leftPos + left, topPos + top, leftPos + right, topPos + bottom, color);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int ink = 0xff30271f;
        graphics.drawString(font, title, 12, 9, ink, false);
        graphics.drawString(font, menu.status(), 12, 22, ink, false);
        center(graphics, Component.translatable("press.exora.input"), 37, 42, ink);
        center(graphics, Component.translatable("press.exora.output"), 155, 42, ink);
        if (menu.required() > 0) {
            center(graphics, Component.translatable("press.exora.turn_count", menu.progress(), menu.required()),
                    96, 43, ink);
        }
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, ink, false);
    }

    private void center(GuiGraphics graphics, Component label, int x, int y, int color) {
        graphics.drawString(font, label, x - font.width(label) / 2, y, color, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
