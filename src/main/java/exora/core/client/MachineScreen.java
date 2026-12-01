package exora.core.client;

import exora.core.machine.MachineKind;
import exora.core.machine.MachineMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * The single panel used by every Exora machine. It keeps the Workshop look: a warm paper field, a
 * recessed working area drawn with plain fills, labelled gauges and a readable status line.
 */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    protected static final int INK = 0xff30271f;
    protected static final int PANEL = 0xffe3d6bd;
    protected static final int FRAME = 0xff352b25;
    protected static final int WELL = 0xffcbbb9f;
    protected static final int SLOT_FRAME = 0xff807465;
    protected static final int SLOT_FILL = 0xffbcaf9c;
    protected static final int BAR_TRACK = 0xff594c40;
    protected static final int BAR_WORK = 0xffbc7147;
    protected static final int BAR_POWER = 0xffd8a84a;
    protected static final int BAR_TEXT = 0xff2f6b46;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = menu.kind().width();
        imageHeight = menu.kind().height();
        inventoryLabelX = 16;
        inventoryLabelY = menu.kind().inventoryY() - 12;
    }

    protected MachineKind kind() {
        return menu.kind();
    }

    private Button cancel;

    @Override
    protected void init() {
        super.init();
        cancel = addPanelButton(8, kind().inventoryY() - 30, 70, 18,
                Component.translatable("machine.exora.cancel"), MachineMenu.CANCEL_JOB);
        addPanelButtons();
        refreshButtons();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refreshButtons();
    }

    private void refreshButtons() {
        if (cancel != null) cancel.active = menu.canCancel();
    }

    /** Hook for panels that need their own buttons, such as the Battery Bank mode switch. */
    protected void addPanelButtons() {}

    protected final Button addPanelButton(int x, int y, int width, int height, Component label, int action) {
        return addRenderableWidget(Button.builder(label,
                        button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action))
                .bounds(leftPos + x, topPos + y, width, height).build());
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, FRAME);
        fill(graphics, 2, 2, imageWidth - 2, imageHeight - 2, PANEL);
        fill(graphics, 6, 18, imageWidth - 6, kind().inventoryY() - 8, WELL);
        for (Slot slot : menu.slots) slot(graphics, slot.x, slot.y);
        renderMachineBackdrop(graphics);
        renderGauges(graphics);
    }

    /** Hook for machine-specific decoration inside the working area. */
    protected void renderMachineBackdrop(GuiGraphics graphics) {}

    private void renderGauges(GuiGraphics graphics) {
        MachineKind kind = kind();
        if (kind.hasProgressBar() && menu.required() > 0) {
            int x = kind.progressX();
            int y = kind.progressY();
            int width = kind.progressWidth();
            fill(graphics, x, y, x + width, y + 7, BAR_TRACK);
            int length = width * Math.min(menu.progress(), menu.required()) / menu.required();
            fill(graphics, x + 1, y + 1, x + 1 + length, y + 6, BAR_WORK);
        }
        if (kind.hasEnergyGauge()) {
            int x = kind.energyX();
            int y = kind.energyY();
            int height = kind.energyHeight();
            fill(graphics, x, y, x + 14, y + height, BAR_TRACK);
            int capacity = menu.capacity();
            if (capacity > 0) {
                int stored = Math.min(menu.energy(), capacity);
                int filled = height * stored / capacity;
                fill(graphics, x + 1, y + height - 1 - filled, x + 13, y + height - 1, BAR_POWER);
                if (filled > 2 && stored >= capacity / 2) {
                    fill(graphics, x + 1, y + height - 1 - filled, x + 13, y + height - 2 - filled, BAR_TEXT);
                }
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 7, INK, false);
        Component status = statusText();
        graphics.drawString(font, status, 10, 19 - 1, INK, false);
        if (kind().hasEnergyGauge() && menu.capacity() > 0) {
            Component stored = Component.translatable("machine.exora.energy", menu.energy(), menu.capacity());
            graphics.drawString(font, stored, kind().energyX() + 18, kind().energyY() + kind().energyHeight() - 9,
                    INK, false);
        }
    }

    protected Component statusText() {
        return Component.translatable(menu.status().translationKey()).withStyle(ChatFormatting.DARK_GRAY);
    }

    protected void slot(GuiGraphics graphics, int x, int y) {
        fill(graphics, x - 1, y - 1, x + 17, y + 17, SLOT_FRAME);
        fill(graphics, x, y, x + 16, y + 16, SLOT_FILL);
    }

    protected void fill(GuiGraphics graphics, int left, int top, int right, int bottom, int color) {
        graphics.fill(leftPos + left, topPos + top, leftPos + right, topPos + bottom, color);
    }

    protected void label(GuiGraphics graphics, Component text, int x, int y) {
        graphics.drawString(font, text, x, y, INK, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
