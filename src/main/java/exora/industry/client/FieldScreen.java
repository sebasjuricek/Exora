package exora.industry.client;

import exora.core.MachineMenu;
import exora.core.client.MachinePanel;
import exora.industry.*;
import exora.industry.FieldBlock.Kind;
import exora.industry.WorksSection.Role;
import exora.materials.Petroleum;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class FieldScreen extends AbstractContainerScreen<MachineMenu> {
    private static final int GUN = 0xff363e45, RIM = 0xff242b32, INK = 0xff141b22, STEEL = 0xff929da3,
                             EDGE = 0xffccdbdf, ORANGE = 0xffe27532, SIGNAL = 0xffffab64, CERAMIC = 0xfff7e3c6;
    private final Kind kind;
    private final Button[] controls = new Button[5];
    private boolean diagram;

    public FieldScreen(MachineMenu menu, Inventory inv, Component title, Kind kind) {
        super(menu, inv, title);
        this.kind = kind;
        imageWidth = 194;
        imageHeight = 204;
    }
    public boolean showingPlan() { return diagram; }
    public Kind kind() { return kind; }
    private int v(int i) { return menu.value(i); }
    private static Component text(String key, Object... args) {
        return Component.translatable("field.exora." + key, args);
    }
    private Component oil(int i) { return Component.translatable("fluid_type.exora." + Petroleum.values()[i].id); }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.translatable("machine.exora.ports"), b -> diagram = !diagram)
                        .bounds(leftPos + 145, topPos + 5, 44, 16)
                        .build());
        control(0, 6, 42);
        control(1, 49, 63);
        control(2, 113, 75);
        control(3, 6, 47);
        control(4, 6, 47);
        update();
    }
    private void control(int id, int x, int width) {
        controls[id] = addRenderableWidget(
                Button.builder(Component.empty(), b -> {
                          if (minecraft.gameMode != null)
                              minecraft.gameMode.handleInventoryButtonClick(menu.containerId, v(2) * 8 + id);
                      }).bounds(leftPos + x, topPos + (id < 3 ? 24 : 80), width, 15).build());
    }
    private void label(int i, String key) {
        var c = controls[i];
        var name = text(key);
        if (!name.equals(c.getMessage())) {
            c.setMessage(name);
            c.setTooltip(Tooltip.create(text("tip." + i)));
        }
    }
    private void update() {
        label(0, v(5) == 1 ? "resume" : "hold");
        label(1, kind.id + "." + v(3));
        label(2, "service." + v(4));
        label(3, kind == Kind.TANK ? "medium" : "start");
        label(4, "cancel");
        controls[3].visible = kind == Kind.TANK || kind == Kind.STILL && v(3) == 2 && v(19) == 0
                || kind == Kind.PUMP && v(3) == 0 && v(12) == 1000;
        controls[4].visible = kind == Kind.STILL && v(19) == 1;
        controls[4].active = v(5) == 1;
        controls[3].active = kind != Kind.TANK || v(7) == 0;
    }

    private void frame(GuiGraphics g, int x, int y, int w, int h, int c, int bevel) {
        g.fill(x, y, x + w, y + h, INK);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, bevel);
        g.fill(x + 2, y + 2, x + w - 1, y + h - 1, c);
    }
    private void line(GuiGraphics g, Component c, int x, int y, int w, int tint) {
        MachinePanel.reading(g, font, c, x + w / 2, y, w, tint);
    }
    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        g.pose().pushPose();
        g.pose().translate(leftPos, topPos, 0);
        frame(g, 0, 0, 194, 204, GUN, STEEL);
        g.fill(4, 4, 190, 22, ORANGE);
        for (int x = 7; x < 26; x += 6) g.fill(x, 7, x + 3, 19, INK);
        frame(g, 5, 41, 184, 56, RIM, INK);
        frame(g, 5, 98, 184, 18, INK, STEEL);
        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.getSlot(i);
            frame(g, slot.x - 2, slot.y - 2, 20, 20, i < menu.layout().slots() ? GUN : 0xffa5b1b6,
                    i == 0 ? ORANGE : EDGE);
        }
        g.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        line(g, title, 31, 9, 110, INK);
        line(g, text("tray"), 9, 46, 23, SIGNAL);
        if (kind == Kind.STILL) line(g, text("heat"), 33, 46, 23, v(19) == 1 ? SIGNAL : CERAMIC);
        int rows = kind == Kind.STILL ? 3 : 1;
        for (int i = 0; i < rows; i++) {
            int y = 46 + i * 11;
            int cap = FieldUnit.capacity(kind, i);
            var label = rows == 1 ? oil(v(6)) : Component.literal(new String[] {"01", "A", "B"}[i]);
            line(g, label, 59, y, rows == 1 ? 68 : 15, i == 0 ? EDGE : SIGNAL);
            int x = rows == 1 ? 127 : 76;
            MachinePanel.gauge(g, x, y, 181 - x, 8, v(7 + i), cap, i == 0 ? STEEL : ORANGE);
            if (rows > 1) MachinePanel.mark(g, x, y, 181 - x, 8, i == 0 ? v(20) : v(7 + i) + v(20 + i), cap);
        }
        if (rows == 1)
            line(g, Component.literal(v(7) + " / " + FieldUnit.capacity(kind, 0) + " mB"), 59, 58, 124, CERAMIC);
        Component summary = switch (kind) {
            case PUMP -> text("lift", v(12), v(14));
            case STILL -> v(10) > 0 ? text("return", v(10)) : Component.literal(v(12) + " / " + v(13) + " FE");
            case ENGINE -> text("output", v(14), v(18));
            case TANK -> text("tank");
        };
        if (kind == Kind.PUMP || kind == Kind.ENGINE)
            line(g,
                    kind == Kind.ENGINE  ? text("value", v(23))
                            : v(15) == 0 ? text("unbound")
                                         : Component.translatable("survey.exora.grade." + v(15)),
                    59, 69, 124, EDGE);
        if (kind == Kind.STILL) MachinePanel.gauge(g, 58, 79, 124, 15, v(12), v(13), 0xff90462b);
        line(g, summary, 60, 83, 122, CERAMIC);
        line(g, status(), 10, 103, 174, v(1) > 1 ? SIGNAL : EDGE);
    }

    private int shortfall(int i) {
        return i == 0 ? (v(19) == 1 ? 0 : v(20) - v(7)) : v(7 + i) + v(20 + i) - FieldUnit.capacity(kind, i);
    }

    private Component status() {
        var state = FieldUnit.State.values()[v(1)];
        return switch (state) {
            case FULL_A -> text("short", "A", Math.max(0, shortfall(1)));
            case FULL_B -> text("short", "B", Math.max(0, shortfall(2)));
            case NO_CRUDE -> text("need", Math.max(0, shortfall(0)));
            default -> text("status." + v(1));
        };
    }

    private Component remedy() {
        var details = text("help." + v(1)).copy();
        if (kind == Kind.STILL && v(13) > 0) {
            for (int i = 0; i < 3; i++)
                if (shortfall(i) > 0)
                    details.append("\n").append(
                            i == 0 ? text("need", shortfall(0)) : text("short", i == 1 ? "A" : "B", shortfall(i)));
            if (v(19) == 0 && !menu.getSlot(1).hasItem()) details.append("\n").append(text("status.7"));
        }
        return details;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (diagram && !isHovering(145, 4, 44, 17, mx, my)) {
            diagram = false;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        update();
        super.render(g, mx, my, partial);
        if (!diagram) renderTooltip(g, mx, my);
        if (diagram || isHovering(145, 4, 44, 17, mx, my)) {
            g.pose().pushPose();
            g.pose().translate(leftPos, topPos, 410);
            frame(g, 4, 22, 186, 126, RIM, STEEL);
            var facing =
                    net.minecraft.core.Direction.from2DDataValue(v(24)).getName().toUpperCase(java.util.Locale.ROOT);
            line(g, text("ports." + kind.id, v(16)).copy().append(" · " + facing), 11, 29, 172, SIGNAL);
            int y = 42;
            if (kind == Kind.PUMP || kind == Kind.STILL) {
                var missing = Role.values()[v(17)];
                for (Role r : Role.values()) {
                    if (r == Role.FREE || r.pump() != (kind == Kind.PUMP)) continue;
                    int x = kind == Kind.PUMP ? 55 + 17 * r.x : 49 + 17 * r.x + 90 * r.z;
                    int top = kind == Kind.PUMP ? 76 - r.y * 16 : 60 - r.y * 16;
                    frame(g, x, top, 16, 15, r == missing ? ORANGE : GUN, STEEL);
                    String mark = switch (r) {
                        case OUT, A -> "A";
                        case B -> "B";
                        case HEAT -> "H";
                        case IN -> "1";
                        case HEAD -> "+";
                        default -> "·";
                    };
                    g.drawString(font, mark, x + 5, top + 4, CERAMIC, false);
                }
                g.drawString(font, "C", kind == Kind.PUMP ? 60 : 54, kind == Kind.PUMP ? 80 : 64, SIGNAL, false);
                y = kind == Kind.PUMP ? 95 : 79;
            }
            for (var part : font.split(text("plan." + kind.id, v(20), v(23), v(21), v(22)), 170)) {
                g.drawString(font, part, 11, y, EDGE, false);
                y += 10;
            }
            if (kind == Kind.PUMP && v(15) > 0)
                line(g, Component.literal("CO/" + v(25) + "/" + v(26) + "/" + v(27)), 11, 135, 172, SIGNAL);
            g.pose().popPose();
        } else {
            for (int i = 0; i < (kind == Kind.STILL ? 3 : 1); i++)
                if (isHovering(57, 44 + 11 * i, 127, 10, mx, my))
                    g.renderTooltip(font,
                            oil(kind == Kind.STILL ? i : v(6))
                                    .copy()
                                    .append(" · " + v(7 + i) + " / " + FieldUnit.capacity(kind, i) + " mB"),
                            mx, my);
            if (v(1) > 1 && isHovering(6, 98, 183, 18, mx, my)) MachinePanel.tooltip(g, font, remedy(), mx, my);
        }
    }
}
