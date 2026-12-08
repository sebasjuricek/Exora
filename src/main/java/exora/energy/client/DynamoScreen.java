package exora.energy.client;

import exora.energy.DynamoEntity;
import exora.energy.DynamoMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DynamoScreen extends AbstractContainerScreen<DynamoMenu> {
    private static final String[] STATUS = {"empty", "sending", "disconnected", "oversized", "idle"};

    public DynamoScreen(DynamoMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 188;
        imageHeight = 104;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos, topPos, 0);
        graphics.fill(0, 0, imageWidth, imageHeight, 0xff342d27);
        graphics.fill(2, 2, imageWidth - 2, imageHeight - 2, 0xffe2d6bf);
        graphics.fill(12, 30, 176, 82, 0xff3b3731);
        graphics.fill(19, 52, 169, 63, 0xff262525);
        graphics.fill(20, 53, 20 + 148 * menu.stored() / DynamoEntity.CAPACITY, 62, 0xffd48d53);
        for (int i = 0; i <= 10; i++) {
            int x = 20 + i * 147 / 10;
            graphics.fill(x, 60, x + 1, 63, 0xff99866d);
        }
        graphics.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 13, 10, 0xff30271f, false);
        graphics.drawString(font, Component.translatable("dynamo.exora.status." + STATUS[menu.condition()]),
                13, 21, 0xff544439, false);
        graphics.drawString(font, Component.translatable("dynamo.exora.reserve", menu.stored(), DynamoEntity.CAPACITY),
                20, 38, 0xfff1e4ce, false);
        graphics.drawString(font, Component.translatable("dynamo.exora.output", menu.output(), menu.outputLimit()),
                20, 69, 0xfff1e4ce, false);
        graphics.drawString(font, Component.translatable("dynamo.exora.hint"), 13, 88, 0xff544439, false);
    }
}
