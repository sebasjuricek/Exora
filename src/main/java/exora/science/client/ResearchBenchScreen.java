package exora.science.client;

import exora.core.WorkshopProgress.Stage;
import exora.science.ResearchBenchMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class ResearchBenchScreen extends AbstractContainerScreen<ResearchBenchMenu> {
    private Button research;
    private Button commission;
    private Button fundamentals;
    private Button grid;
    private Button page;
    private boolean electrical;

    public ResearchBenchScreen(ResearchBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 274;
        imageHeight = 208;
    }

    @Override
    protected void init() {
        super.init();
        research = action("research", ResearchBenchMenu.RESEARCH, 105);
        commission = action("commission", ResearchBenchMenu.COMMISSION, 180);
        fundamentals = action("fundamentals", ResearchBenchMenu.ELECTRICAL, 105);
        grid = action("grid", ResearchBenchMenu.COMMISSION_GRID, 180);
        page = addRenderableWidget(Button.builder(Component.empty(), button -> {
            electrical = !electrical;
            updateButtons();
        }).bounds(leftPos + imageWidth - 100, topPos + 6, 88, 18).build());
        updateButtons();
    }

    private Button action(String key, int id, int y) {
        return addRenderableWidget(Button.builder(Component.translatable("bench.exora." + key),
                button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id))
                .bounds(leftPos + 12, topPos + y, imageWidth - 24, 20).build());
    }

    private void updateButtons() {
        research.active = menu.canResearch();
        commission.active = menu.canCommission();
        research.visible = commission.visible = !electrical;
        fundamentals.visible = grid.visible = electrical;
        fundamentals.active = menu.canLearnElectrical();
        grid.active = menu.canCommissionGrid();
        page.setMessage(Component.translatable(electrical ? "bench.exora.tab_workshop" : "bench.exora.tab_electrical"));
    }

    @Override
    protected void containerTick() { updateButtons(); }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xff362f28);
        graphics.fill(leftPos + 2, topPos + 2, leftPos + imageWidth - 2, topPos + imageHeight - 2, 0xffe7dfcf);
        graphics.fill(leftPos + 8, topPos + 132, leftPos + imageWidth - 8, topPos + 133, 0xff987b5e);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 12, 9, 0x342a20, false);
        boolean learned = menu.stage().includes(Stage.MECHANICAL_WORKING);
        boolean pressed = menu.stage().includes(Stage.POWERED_PRESSING);
        boolean complete = menu.stage().includes(Stage.COMMISSIONED);
        if (electrical) {
            boolean fundamentalsLearned = menu.stage().includes(Stage.ELECTRICAL_FUNDAMENTALS);
            boolean commissioned = menu.stage().includes(Stage.GRID_COMMISSIONED);
            line(graphics, commissioned ? "grid_complete" : "tab_electrical", 25);
            condition(graphics, "workshop_required", complete, 45);
            condition(graphics, "plate", fundamentalsLearned || menu.hasPlate(), 60);
            condition(graphics, "redstone", fundamentalsLearned || menu.hasRedstone(), 75);
            line(graphics, fundamentalsLearned ? "fundamentals_learned" : "electrical_cost", 92);
            condition(graphics, "metered_job", menu.stage().includes(Stage.METERED_CIRCUIT), 145);
            condition(graphics, "circuit", commissioned || menu.hasCircuit(), 163);
            return;
        }
        line(graphics, complete ? "electrical" : "workshop", 23);
        line(graphics, "grants", 40);
        condition(graphics, "blank", learned || menu.shapedBlank(), 55);
        condition(graphics, "copper", learned || menu.hasCopper(), 68);
        condition(graphics, "iron", learned || menu.hasIron(), 81);
        line(graphics, learned ? "learned" : "sample_cost", 94);
        condition(graphics, "knowledge", learned, 140);
        condition(graphics, "job", pressed, 153);
        condition(graphics, "assembly", complete || menu.hasAssembly(), 166);
    }

    private void line(GuiGraphics graphics, String key, int y) {
        graphics.drawString(font, Component.translatable("bench.exora." + key), 12, y, 0x342a20, false);
    }

    private void condition(GuiGraphics graphics, String key, boolean met, int y) {
        graphics.drawString(font, met ? "✔" : "○", 12, y, met ? 0x266235 : 0x84542d, false);
        graphics.drawString(font, Component.translatable("bench.exora." + key), 24, y, 0x342a20, false);
    }
}
