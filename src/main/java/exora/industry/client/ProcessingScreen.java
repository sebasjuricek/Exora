package exora.industry.client;

import exora.industry.ProcessingCondition;
import exora.industry.ProcessingKind;
import exora.industry.ProcessingMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ProcessingScreen extends AbstractContainerScreen<ProcessingMenu> {
    private static final int INK = 0xff2f2a24;
    private static final int MUTED = 0xff5a5145;
    private static final int GREEN = 0xff3f6b3f;
    private static final int AMBER = 0xff8a6a2f;
    private static final int RED = 0xff8a3f34;

    public ProcessingScreen(ProcessingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 192;
        imageHeight = menu.kind().imageHeight();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        ProcessingKind kind = menu.kind();
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos, topPos, 0);
        graphics.fill(0, 0, imageWidth, imageHeight, 0xff342d27);
        graphics.fill(2, 2, imageWidth - 2, imageHeight - 2, 0xffe2d6bf);
        graphics.fill(12, 34, 180, kind.energyY() - (kind.selector() ? 0 : 7), 0xffc3b399);
        for (int input = 0; input < kind.inputCount(); input++) {
            int[] position = kind.inputPosition(input);
            receptacle(graphics, position[0], position[1]);
        }
        receptacle(graphics, kind.outputX(), kind.outputY());

        int barWidth = kind.progressWidth() - 2;
        int progress = menu.needed() == 0 ? 0 : barWidth * menu.spent() / menu.needed();
        graphics.fill(kind.progressX(), kind.progressY(), kind.progressX() + kind.progressWidth(),
                kind.progressY() + 11, 0xff3b3731);
        graphics.fill(kind.progressX() + 1, kind.progressY() + 1, kind.progressX() + 1 + progress,
                kind.progressY() + 10, menu.condition() == ProcessingCondition.WORKING ? GREEN : AMBER);

        graphics.fill(12, kind.energyY(), 180, kind.energyY() + 23, 0xff3b3731);
        graphics.fill(13, kind.energyY() + 1, 179, kind.energyY() + 22, 0xffc3b399);
        graphics.fill(13, kind.energyY() + 15, 179, kind.energyY() + 19, 0xff3b3731);
        int energyWidth = 164 * Math.min(menu.stored(), kind.capacity()) / kind.capacity();
        graphics.fill(14, kind.energyY() + 16, 14 + energyWidth, kind.energyY() + 18, 0xffb07d2b);

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++) receptacle(graphics, 16 + col * 18, kind.playerY() + row * 18);
        for (int col = 0; col < 9; col++) receptacle(graphics, 16 + col * 18, kind.playerY() + 58);
        if (kind.selector()) {
            receptacle(graphics, ProcessingMenu.PREVIEW_X, ProcessingMenu.PREVIEW_Y);
            button(graphics, 70, 76);
            button(graphics, 122, 76);
        }
        graphics.pose().popPose();
    }

    private void receptacle(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xff3b3731);
        graphics.fill(x, y, x + 16, y + 16, 0xff9e8f76);
    }

    private void button(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 12, y + 12, 0xff3b3731);
        graphics.fill(x + 1, y + 1, x + 11, y + 11, 0xffb8a98f);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        ProcessingKind kind = menu.kind();
        graphics.drawString(font, title, 12, 9, INK, false);
        graphics.drawString(font, Component.translatable(menu.condition().translationKey()), 12, 22,
                statusColor(menu.condition()), false);
        if (kind.selector()) {
            center(graphics, Component.translatable("press.exora.output"), 154, 41, INK);
            if (menu.needed() > 0) {
                graphics.drawString(font, Component.translatable("processing.exora.progress",
                        menu.spent(), menu.needed()), 12, 32, MUTED, false);
            } else {
                graphics.drawString(font, Component.translatable("processing.exora.cost", menu.cost()), 12, 32, MUTED, false);
            }
            center(graphics, Component.translatable("processing.exora.recipe", menu.matches() == 0 ? 0 : menu.selected() + 1, menu.matches()), 102, 78, INK);
            graphics.drawString(font, "<", 73, 78, INK, false);
            graphics.drawString(font, ">", 125, 78, INK, false);
        } else {
            graphics.drawString(font, Component.translatable("processing.exora.cost", menu.cost()), 12, 32, MUTED, false);
            center(graphics, Component.translatable("press.exora.input"), 32, 41, INK);
            center(graphics, Component.translatable("press.exora.output"), 154, 41, INK);
            if (menu.needed() > 0)
                center(graphics, Component.translatable("processing.exora.progress", menu.spent(), menu.needed()), 96, 41, INK);
        }
        graphics.drawString(font, Component.translatable("processing.exora.energy", menu.stored(), kind.capacity()),
                20, kind.energyY() + 4, INK, false);
        graphics.drawString(font, Component.translatable("container.inventory"), 12, kind.playerY() - 12, INK, false);
    }

    private int statusColor(ProcessingCondition condition) {
        return switch (condition) {
            case WORKING -> GREEN;
            case NO_POWER, INVALID, CIRCUIT_LIMIT -> RED;
            case LIMITED, PAUSED, BLOCKED -> AMBER;
            default -> MUTED;
        };
    }

    private void center(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x - font.width(text) / 2, y, color, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (menu.kind().selector() && menu.matches() > 1 && menu.needed() == 0 && button == 0 && minecraft != null && minecraft.gameMode != null) {
            if (inside(mouseX, mouseY, 70, 76, 12)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
                return true;
            }
            if (inside(mouseX, mouseY, 122, 76, 12)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 1);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    private boolean inside(double mouseX, double mouseY, int x, int y, int size) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + size
                && mouseY >= topPos + y && mouseY < topPos + y + size;
    }
}