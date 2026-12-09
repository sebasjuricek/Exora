package exora.energy.client;

import exora.core.client.MachinePanel;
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
        MachinePanel.gauge(graphics, 19, 52, 150, 11, menu.stored(), DynamoEntity.CAPACITY, MachinePanel.ENERGY);
        graphics.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 13, 10, 0xff30271f, false);
        MachinePanel.ports(graphics, font);
        Component status = Component.translatable("dynamo.exora.status." + STATUS[menu.condition()]);
        MachinePanel.status(graphics, font, status, 21, menu.output() > 0 ? MachinePanel.LIVE : MachinePanel.CAUTION);
        graphics.drawString(font, MachinePanel.energy(menu.stored(), DynamoEntity.CAPACITY),
                20, 38, 0xfff1e4ce, false);
        graphics.drawString(font, Component.translatable("dynamo.exora.output",
                MachinePanel.number(menu.output()), MachinePanel.number(menu.outputLimit())),
                20, 69, 0xfff1e4ce, false);
        String drive = menu.outputLimit() > DynamoEntity.RATE ? "coupled" : "manual";
        graphics.drawString(font, Component.translatable("dynamo.exora.drive." + drive), 13, 88, 0xff544439, false);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (isHovering(151, 7, 30, 13, mouseX, mouseY))
            MachinePanel.tooltip(graphics, font, Component.translatable("machine.exora.ports_dynamo"), mouseX, mouseY);
    }
}
