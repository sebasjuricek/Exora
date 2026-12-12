package exora.industry.client;

import exora.core.client.MachinePanel.Role;
import exora.core.client.MachinePanel;
import exora.industry.MechanicalPressMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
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
                    button -> {
                        if (minecraft.gameMode != null)
                            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MechanicalPressMenu.CANCEL_JOB);
                    })
                .bounds(leftPos + 26, topPos + 83, 140, 15)
                .tooltip(Tooltip.create(Component.translatable("machine.exora.cancel_hint"))).build());
        cancel.active = menu.canCancel();
    }

    @Override
    protected void containerTick() { cancel.active = menu.canCancel(); }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos, topPos, 0);
        graphics.fill(0, 0, imageWidth, imageHeight, 0xff352b25);
        graphics.fill(2, 2, imageWidth - 2, imageHeight - 2, 0xffe3d6bd);
        graphics.fill(12, 35, 180, 79, 0xffcbbb9f);
        MachinePanel.slot(graphics, 29, 54, Role.INPUT);
        MachinePanel.slot(graphics, 147, 54, Role.OUTPUT);
        MachinePanel.gauge(graphics, 66, 57, 60, 11, menu.progress(), menu.required(), MachinePanel.ENERGY);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++)
                MachinePanel.slot(graphics, 16 + column * 18, 120 + row * 18, Role.INVENTORY);
        }
        for (int column = 0; column < 9; column++) MachinePanel.slot(graphics, 16 + column * 18, 178, Role.INVENTORY);
        graphics.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int ink = 0xff30271f;
        graphics.drawString(font, title, 12, 9, ink, false);
        MachinePanel.ports(graphics, font);
        int lamp = switch (menu.condition()) {
            case LOADED, WORKING, OUTPUT -> MachinePanel.LIVE;
            case BLOCKED, INVALID -> MachinePanel.FAULT;
            default -> MachinePanel.CAUTION;
        };
        MachinePanel.status(graphics, font, menu.status(), 22, lamp);
        center(graphics, Component.translatable("press.exora.input"), 37, 42, ink);
        center(graphics, Component.translatable("press.exora.output"), 155, 42, ink);
        if (menu.required() > 0) {
            MachinePanel.reading(graphics, font, Component.translatable("press.exora.turn_count",
                    MachinePanel.number(menu.progress()), MachinePanel.number(menu.required())), 96, 43, 74, ink);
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
        if (isHovering(151, 7, 30, 13, mouseX, mouseY))
            MachinePanel.tooltip(graphics, font, Component.translatable("machine.exora.ports_workshop"), mouseX, mouseY);
    }
}
