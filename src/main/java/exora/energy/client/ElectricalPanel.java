package exora.energy.client;

import exora.core.client.MachinePanel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.lwjgl.glfw.GLFW;

/** Shared enamel fascia. Ports changes only the inscriptions, never live slot positions. */
public abstract class ElectricalPanel<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {
    protected static final int INK = 0xff101e24, SLATE = 0xff334849, EDGE = 0xff79948c, SAGE = 0xff37675e,
            PAPER = 0xfffff1cf, GOLD = 0xffffbf70, LIVE = 0xff9efacb, FAINT = 0xffc5dad7;
    protected boolean ports;
    private Button switchView;

    protected ElectricalPanel(M menu, Inventory inventory, Component title, int height) {
        super(menu, inventory, title);
        imageWidth = 192;
        imageHeight = height;
    }

    protected abstract Component status();
    protected abstract Component routing();

    @Override protected void init() {
        super.init();
        switchView = addRenderableWidget(Button.builder(caption(), button -> toggle())
                .bounds(leftPos + 130, topPos + 5, 55, 18).build());
    }

    private Component caption() { return Component.translatable(ports ? "press.exora.back" : "press.exora.ports"); }

    private void toggle() {
        ports = !ports;
        switchView.setMessage(caption());
        minecraft.getNarrator().sayNow(ports ? routing() : status());
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_P && mods == 0) {
            toggle();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    protected void line(GuiGraphics g, Component text, int x, int y, int width, int color) {
        MachinePanel.reading(g, font, text, x, y, width, color);
    }

    @Override protected void renderBg(GuiGraphics g, float tick, int mx, int my) {
        g.pose().pushPose();
        g.pose().translate(leftPos, topPos, 0);
        g.fill(0, 0, 192, imageHeight, INK);
        g.fill(1, 1, 191, imageHeight-1, EDGE);
        g.fill(2, 2, 190, imageHeight-2, 0xff203438);
        g.fill(4, 4, 188, 24, SAGE);
        for (int i = 0; i < 3; i++) g.fill(10, 9+i*4, 21-i*2, 11+i*4, GOLD);
        g.fill(8, 27, 184, 40, INK);
        instruments(g);
        g.pose().popPose();
    }

    protected abstract void instruments(GuiGraphics g);

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        line(g, title, 75, 10, 102, PAPER);
        line(g, status(), 96, 30, 170, GOLD);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float tick) {
        super.render(g, mx, my, tick);
        renderTooltip(g, mx, my);
    }
}
