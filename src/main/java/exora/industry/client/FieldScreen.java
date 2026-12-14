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
    private void option(int id, Component label, String tip, int x, int y, int width) {
        var b = controls[id];
        b.visible = true;
        b.setPosition(leftPos + x, topPos + y);
        b.setWidth(width);
        if (!b.getMessage().equals(label)) {
            b.setMessage(label);
            b.setTooltip(Tooltip.create(text("tip." + tip)));
        }
    }
    private void gatheringControls() {
        for (int i = 1; i < 5; i++) controls[i].visible = false;
        if (kind != Kind.SWITCH) label(2, "service." + v(4));
        controls[2].visible = kind != Kind.SWITCH;
        if (kind != Kind.METER && kind != Kind.STOP && kind != Kind.CHECK)
            option(1, text(kind.id + "." + v(3)), kind.id, 49, 24, 63);
        if (kind == Kind.MILL) {
            option(3, text("order." + v(28)), "order", 57, 43, 72);
            controls[3].active = v(19) == 0;
            option(4, text("cancel"), "refund", 131, 43, 54);
            controls[4].active = v(5) == 1 && v(19) == 1;
        } else if (kind != Kind.SWITCH) {
            option(3, text("medium"), "grade", 6, 80, 47);
            controls[3].active = v(kind == Kind.CROSS && v(3) == 1 ? 8 : 7) == 0 && (kind != Kind.STATION || v(8) == 0);
            if (kind == Kind.PRIORITY) option(4, text("floor", v(28)), "floor", 109, 80, 76);
            if (kind == Kind.STATION && (v(3) == 1 && v(12) == 1000 || v(3) == 2 && v(12) == 4000))
                option(4, text("again"), "again", 36, 43, 46);
        }
    }
    private void update() {
        label(0, v(5) == 1 ? "resume" : "hold");
        if (kind.gathering()) {
            gatheringControls();
            return;
        }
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
                    i == 0                                ? ORANGE
                            : kind == Kind.MILL && i == 3 ? 0xff90462b
                                                          : EDGE);
        }
        g.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        line(g, title, 31, 9, 110, INK);
        if (kind.gathering()) {
            gatheringLabels(g);
            line(g, status(), 10, 103, 174, v(1) > 1 ? SIGNAL : EDGE);
            return;
        }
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
            default -> text("status." + v(1));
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

    private void gauge(GuiGraphics g, Component name, int y, int index, int color) {
        int cap = FieldUnit.capacity(kind, index);
        int count = v(7 + index);
        line(g, name, 56, y, 64, color);
        MachinePanel.gauge(g, 122, y - 1, 62, 10, count, cap, index == 0 ? GUN : 0xff90462b);
        line(g, Component.literal(count + "/" + cap), 122, y, 62, CERAMIC);
    }
    private static String mean(int total, int ticks) {
        int hundredths = total * 100 / ticks;
        return (hundredths / 100) + "." + (hundredths / 10 % 10) + (hundredths % 10);
    }
    private void gatheringLabels(GuiGraphics g) {
        if (kind == Kind.SWITCH) {
            line(g, text("threshold"), 10, 48, 174, EDGE);
            MachinePanel.gauge(g, 15, 61, 164, 13, v(28), 16000, ORANGE);
            for (int n : new int[] {4000, 12000}) MachinePanel.mark(g, 15, 61, 164, 13, n, 16000);
            line(g, Component.literal(v(28) + " / 16000 mB"), 10, 82, 174, CERAMIC);
            return;
        }
        line(g, text("tray"), 10, 45, 19, SIGNAL);
        if (kind == Kind.MILL) {
            line(g, text("feed"), 32, 45, 20, EDGE);
            gauge(g, oil(v(6)), 60, 0, EDGE);
            gauge(g, oil(Petroleum.BITUMEN.ordinal()), 70, 1, SIGNAL);
            if (v(13) > 0) MachinePanel.gauge(g, 58, 80, 124, 14, v(12), v(13), 0xff90462b);
            line(g, v(10) > 0 ? text("return", v(10)) : Component.literal(v(12) + " / " + v(13) + " FE"), 58, 83, 124,
                    CERAMIC);
        } else if (kind == Kind.STATION) {
            line(g, oil(v(6)), 85, 45, 98, SIGNAL);
            gauge(g, text("intake"), 57, 0, EDGE);
            gauge(g, text("delivery"), 69, 1, SIGNAL);
            line(g, text("paid", v(12), v(28)), 56, 83, 129, CERAMIC);
        } else {
            int channel = kind == Kind.CROSS ? v(3) : 0;
            gauge(g, oil(v(29)), 46, channel, EDGE);
            if (kind == Kind.METER) {
                line(g, text("mean", mean(v(32), 20), mean(v(33), 200)), 37, 58, 148, CERAMIC);
                line(g, text("nodes", v(34) & 255), 37, 70, 148, SIGNAL);
                line(g, boundary(), 55, 83, 130, EDGE);
            } else {
                line(g, text("path." + kind.id + "." + v(3)), 35, 59, 149, SIGNAL);
                line(g, text("flow", v(30)), 35, 71, 149, CERAMIC);
                if (kind != Kind.PRIORITY) line(g, text("rating"), 54, 83, 131, STEEL);
            }
        }
    }
    // Signed base-512 offsets keep all three axes atomic in the menu snapshot.
    private Component boundary() {
        int n = v(35), x = Math.floorMod(n + 256, 512) - 256;
        n = (n - x) / 512;
        int y = Math.floorMod(n + 256, 512) - 256;
        return (v(34) & 512) != 0 ? text("none")
                                  : text((v(34) & 255) > 128             ? "split"
                                                    : (v(34) & 256) != 0 ? "edge"
                                                                         : "end",
                                            x, y, (n - y) / 512);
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
        if (kind == Kind.MILL && (v(1) == 10 || v(1) == 12)) return text("millhelp." + v(1));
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
            if (kind == Kind.MILL) {
                var order = MillRecipe.Order.values()[v(28)];
                line(g, text("bill." + order.id), 10, 118, 174, SIGNAL);
                line(g, text("rate", v(13), v(23)), 10, 132, 174, CERAMIC);
            }
            if (kind == Kind.METER) line(g, boundary(), 10, 132, 174, SIGNAL);
            g.pose().popPose();
        } else if (kind.gathering()) {
            if (isHovering(6, 104, 183, 10, mx, my))
                MachinePanel.tooltip(g, font, remedy(), mx, my);
            else if (kind != Kind.SWITCH
                    && isHovering(56,
                            kind == Kind.MILL              ? 59
                                    : kind == Kind.STATION ? 56
                                                           : 45,
                            129, kind.powered() ? 21 : 10, mx, my)) {
                int i = kind == Kind.CROSS                                               ? v(3)
                        : kind.powered() && my - topPos >= (kind == Kind.MILL ? 69 : 67) ? 1
                                                                                         : 0;
                var grade = kind == Kind.MILL && i == 1 ? Petroleum.BITUMEN.ordinal() : v(29);
                var label = kind.inline() ? "path." + kind.id + "." + v(3) : i == 0 ? "intake" : "delivery";
                MachinePanel.tooltip(g, font,
                        text("socket", oil(grade), text(label), v(7 + i), FieldUnit.capacity(kind, i),
                                kind.inline() ? 128 : 64, v(i == 1 && kind.powered() ? 31 : 30)),
                        mx, my);
            } else if (kind == Kind.MILL && isHovering(7, 43, 46, 52, mx, my)
                    && (hoveredSlot == null || !hoveredSlot.hasItem()))
                MachinePanel.tooltip(g, font, text("slots"), mx, my);
            else if (kind == Kind.METER && isHovering(38, 43, 146, 52, mx, my))
                MachinePanel.tooltip(g, font, text("inspect"), mx, my);
            else if (kind == Kind.STATION && isHovering(56, 43, 128, 52, mx, my))
                MachinePanel.tooltip(g, font, text("stationflow", v(14), v(31)), mx, my);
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
