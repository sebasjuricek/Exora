package exora.industry.client;

import exora.core.client.MachinePanel;
import exora.industry.MechanicalPressMenu;
import exora.industry.PressActions;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class MechanicalPressScreen extends AbstractContainerScreen<MechanicalPressMenu> {
    private static final int INK = 0xff101c22, CASE = 0xff26363b, SLATE = 0xff344950, TEAL = 0xff266662,
            EDGE = 0xff658183, PAPER = 0xfffff3d7, FAINT = 0xffc4d2d4, GOLD = 0xffffbd5f, MINT = 0xff8ce3bd;
    private Button cancel, ports;
    private PressActions.Recover pending;
    private int timeout;
    private boolean routing;

    public MechanicalPressScreen(MechanicalPressMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 192;
        imageHeight = 202;
    }

    private static Component label(String key, Object... args) {
        return Component.translatable("press.exora." + key, args);
    }

    private static void rect(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x+w, y+h, color);
    }

    private Button key(int x, int y, int w, String name, Button.OnPress action) {
        return addRenderableWidget(new Button(leftPos+x, topPos+y, w, 16, label(name), action, text -> text.get()) {
            @Override protected void renderWidget(GuiGraphics g, int mx, int my, float tick) {
                boolean hot = isHoveredOrFocused();
                rect(g, getX(), getY(), width, height, hot ? PAPER : EDGE);
                rect(g, getX()+1, getY()+1, width-2, height-2, hot ? TEAL : INK);
                center(g, getMessage(), getX()+width/2, getY()+4, width-4,
                        this == cancel && pending != null ? GOLD : PAPER);
            }
        });
    }

    @Override protected void init() {
        super.init();
        ports = key(132, 6, 53, "ports", b -> toggle());
        cancel = key(82, 81, 97, "cancel", b -> {
            if (!menu.canCancel()) return;
            if (menu.recovery().equals(pending)) {
                PacketDistributor.sendToServer(pending);
                pending = null;
            } else {
                pending = menu.recovery();
                timeout = 80;
            }
            refresh();
        });
        cancel.setTooltip(Tooltip.create(label("recover_hint")));
        refresh();
    }

    private void toggle() {
        routing = !routing;
        pending = null;
        refresh();
        minecraft.getNarrator().sayNow(routing ? label("route") : menu.status());
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_P) { toggle(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override protected void containerTick() {
        if (pending != null && (--timeout <= 0 || !pending.equals(menu.recovery()))) pending = null;
        refresh();
    }

    private void refresh() {
        ports.setMessage(label(routing ? "back" : "ports"));
        cancel.active = cancel.visible = !routing && menu.canCancel();
        cancel.setMessage(label(pending == null ? "cancel" : "confirm"));
    }

    private static void well(GuiGraphics g, int x, int y, int accent) {
        rect(g, x-2, y-2, 20, 20, accent);
        rect(g, x-1, y-1, 18, 18, INK);
    }

    @Override protected void renderBg(GuiGraphics g, float tick, int mx, int my) {
        g.pose().pushPose();
        g.pose().translate(leftPos, topPos, 0);
        rect(g, 0, 0, 192, 202, INK);
        rect(g, 1, 1, 190, 200, EDGE);
        rect(g, 2, 2, 188, 198, CASE);
        rect(g, 4, 4, 184, 20, TEAL);
        for (int i=0; i<3; i++) rect(g, 10, 9+i*4, 10-i*2, 2, GOLD);
        rect(g, 8, 27, 176, 50, INK);
        rect(g, 9, 41, 174, 35, SLATE);
        well(g, 29, 54, GOLD);
        well(g, 147, 54, MINT);
        int total = menu.required();
        for (int i=0; i<4; i++) {
            int x = 64+i*17;
            rect(g, x, 58, 14, 9, INK);
            long fill = total > 0 ? (long)menu.progress()*48/total - i*12 : 0;
            rect(g, x+1, 59, 12, 7, EDGE);
            if (fill > 0) rect(g, x+1, 59, (int)Math.min(12, fill), 7, MINT);
        }
        for (int x : new int[]{53, 133}) for (int i=0; i<4; i++)
            rect(g, x+i, 59+i, 2, 7-i*2, FAINT);
        rect(g, 8, 79, 176, 21, SLATE);
        for (int slot=2; slot<menu.slots.size(); slot++) {
            var s = menu.getSlot(slot);
            rect(g, s.x-1, s.y-1, 18, 18, slot >= 29 ? TEAL : EDGE);
            rect(g, s.x-1, s.y-1, 17, 17, INK);
        }
        g.pose().popPose();
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        center(g, title, 75, 10, 105, PAPER);
        int accent = switch (menu.condition()) {
            case LOADED, WORKING, OUTPUT -> MINT;
            case INVALID, BLOCKED -> 0xffffa289;
            default -> GOLD;
        };
        center(g, menu.status(), 96, 30, 170, accent);
        center(g, label(routing ? "top" : "input"), 37, 43, 50, GOLD);
        center(g, label(routing ? "bottom" : "output"), 155, 43, 50, MINT);
        center(g, menu.required() == 0 ? label("die") : label("turn_count", menu.progress(), menu.required()),
                96, 46, 76, PAPER);
        var product = menu.expectedProduct();
        if (!routing && !product.isEmpty()) g.renderFakeItem(product, 14, 82);
        if (routing) center(g, label("route"), 96, 86, 168, PAPER);
        else if (cancel.visible) center(g, label("in_die"), 55, 86, 48, PAPER);
        else if (!product.isEmpty()) center(g, label("makes", product.getCount(), product.getHoverName()), 104, 86, 144, PAPER);
        else center(g, label(menu.getSlot(1).hasItem() ? "next" : "form_short"), 96, 86, 170, PAPER);
        g.drawString(font, playerInventoryTitle, 15, 106, FAINT, false);
        if (!product.isEmpty() && cancel.visible) {
            var name = product.getHoverName();
            center(g, name, 134, 106, 92, MINT);
        }
    }

    private void center(GuiGraphics g, Component text, int x, int y, int available, int color) {
        float scale = Math.min(1f, (float)available / Math.max(1, font.width(text)));
        g.pose().pushPose();
        g.pose().translate(x, y+4, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, text, -font.width(text)/2, -4, color, false);
        g.pose().popPose();
    }

    @Override public void render(GuiGraphics g, int mx, int my, float tick) {
        super.render(g, mx, my, tick);
        renderTooltip(g, mx, my);
        if (isHovering(65, 44, 62, 27, mx, my)) MachinePanel.tooltip(g, font, label("operate"), mx, my);
        if (isHovering(9, 79, cancel.visible ? 68 : 173, 20, mx, my))
            MachinePanel.tooltip(g, font, label(routing ? "route_hint" : "form_hint"), mx, my);
    }
}
