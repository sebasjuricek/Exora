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
    private final Button[] controls = new Button[7];
    private boolean diagram;
    private int towerPort, priorStatus = -1;
    private static final String[] LETTERS = {"01", "A", "B", "D", "H"};
    private static final int[] HEIGHTS = {0, 6, 3, 0, 0};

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
        control(5, 55, 61);
        control(6, 116, 70);
        controls[5].visible = controls[6].visible = false;
        update();
    }
    private void control(int id, int x, int width) {
        controls[id] = addRenderableWidget(
                Button.builder(Component.empty(), b -> {
                          if (kind == Kind.TOWER && id == 5) {
                              towerPort = (towerPort + 1) % 5;
                              return;
                          }
                          if (minecraft.gameMode != null)
                              minecraft.gameMode.handleInventoryButtonClick(menu.containerId, v(2) * 8 + id);
                      }).bounds(leftPos + x, topPos + (id < 3 ? 24 : 80), width, 15).build());
    }
    private void label(int i, String key) {
        var c = controls[i];
        var name = text(key);
        if (!name.equals(c.getMessage())) {
            c.setMessage(name);
            c.setTooltip(Tooltip.create(text(i == 1 && kind.generator() ? "tip.generator" : "tip." + i)));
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
        if (!kind.sensor()) label(2, "service." + v(4));
        controls[2].visible = !kind.sensor();
        if (kind != Kind.RELAY && kind != Kind.METER && kind != Kind.STOP && kind != Kind.CHECK)
            option(1, text(kind.id + "." + v(3)), kind.id, 49, 24, 63);
        if (kind == Kind.MILL) {
            option(3, text("order." + v(28)), "order", 57, 43, 72);
            controls[3].active = v(19) == 0;
            option(4, text("cancel"), "refund", 131, 43, 54);
            controls[4].active = v(5) == 1 && v(19) == 1;
        } else if (!kind.sensor()) {
            option(3, text("medium"), "grade", 6, 80, 47);
            controls[3].active = v(kind == Kind.CROSS && v(3) == 1 ? 8 : 7) == 0 && (kind != Kind.STATION || v(8) == 0);
            if (kind == Kind.PRIORITY) option(4, text("floor", v(28)), "floor", 109, 80, 76);
            if (kind == Kind.STATION && (v(3) == 1 && v(12) == 1000 || v(3) == 2 && v(12) == 4000))
                option(4, text("again"), "again", 36, 43, 46);
        }
    }
    private boolean gasPanel() {
        return kind.process() || kind == Kind.STILL || kind == Kind.SILO || kind == Kind.GAS_ENGINE
                || kind == Kind.MOTOR || kind == Kind.DEPOT || kind == Kind.GOVERNOR || kind == Kind.DIESEL || kind == Kind.TURBINE;
    }
    private void gasControls() {
        for (int i = 3; i < controls.length; i++) controls[i].visible = false;
        if (kind == Kind.GOVERNOR) {
            option(1, text("dispatch." + v(3)), "dispatch", 49, 24, 81);
            controls[2].visible = false;
            option(5, Component.literal(v(31) == 0 ? "25:24" : "5:4"), "weights", 131, 24, 57);
            controls[5].active = v(5) == 1;
            return;
        }
        if (kind == Kind.DEPOT) {
            option(1, text("request." + v(3)), "amount", 49, 24, 63);
            option(2, text("serve"), "serve", 113, 24, 75);
            boolean active = v(28) > v(29);
            controls[1].active = !active;
            controls[2].active = !active && v(30) >= 0 && v(30) < 1000;
            if (active) option(3, text("abort"), "abort", 6, 80, 47);
            return;
        }
        label(1,
                (kind == Kind.SILO                   ? "storage_tank"
                                : kind.generator()   ? "field_engine"
                                : kind == Kind.STILL ? "field_still"
                                                     : "batch")
                        + "." + v(3));
        label(2, "service." + v(4));
        if (kind == Kind.TURBINE) {
            for (int n = 0; n < 2; n++) {
                boolean open = (v(28) & (1 << n)) != 0;
                option(5 + n, text(open ? "open_line" : "live_line", n == 0 ? "E" : "F"),
                        "feeder", 35, 56 + 15 * n, 48);
            }
        } else if (kind == Kind.SILO) {
            option(3, text("medium"), "grade", 6, 80, 47);
            controls[3].active = v(7) == 0;
            option(5, text("floor", 32000 * v(28)), "reserve", 56, 80, 129);
        } else if (kind == Kind.MOTOR) {
            option(5, text("floor", v(28)), "motor", 6, 80, 77);
        } else if (!kind.generator()) {
            if (v(19) == 1) {
                option(4, text(kind == Kind.CONVERTER ? "refund" : "cancel"), "refund", 6, 80, 47);
                controls[4].active = v(5) == 1;
            } else if (v(3) == 2)
                option(3, text("start"), "again", 6, 80, 47);
            if (kind == Kind.TOWER) {
                if (priorStatus != v(1)) {
                    priorStatus = v(1);
                    towerPort = switch (FieldUnit.State.values()[v(1)]) {
                        case FULL_A -> 1;
                        case FULL_B -> 2;
                        case FULL_D -> 3;
                        case NEED_GAS, NO_HEAT -> 4;
                        default -> towerPort;
                    };
                }
                option(5, text("page", LETTERS[towerPort], HEIGHTS[towerPort]), "page", 55, 43, 60);
                option(6, text("burn." + v(28)), "burn", 116, 43, 69);
                controls[6].active = v(19) == 0;
            } else if (twoFeeds()) {
                option(5, text("job." + order().getSerializedName()), kind == Kind.CONVERTER ? "convert" : "blend", 6, 41, 47);
                controls[5].active = v(19) == 0 && v(10) + v(29) == 0;
            } else if (kind == Kind.STILL) {
                option(5, text(v(6) == 0 ? "raw" : "settled"), "still_grade", 55, 43, 60);
                controls[5].active = v(19) == 0 && v(7) == 0 && v(10) == 0;
                option(6, text("burn." + v(28)), "burn", 116, 43, 69);
                controls[6].active = v(19) == 0;
            } else if (kind == Kind.PROCESSOR) {
                if (controls[4].visible) option(4, text("cancel"), "refund", 55, 44, 46);
                if (controls[3].visible) option(3, text("start"), "again", 55, 44, 46);
                option(5, text("job." + order().getSerializedName()), "die", 102, 44, 83);
                controls[5].active = v(19) == 0;
            }
        }
    }
    private boolean twoFeeds() { return kind == Kind.DRUM || kind == Kind.CONVERTER; }
    private GasRecipe.Order order() {
        var base = GasRecipe.Order.first(kind);
        if (kind == Kind.TOWER) return base;
        var selected = GasRecipe.Order.values()[v(28)];
        return selected.kind == kind ? selected : base;
    }
    private Petroleum grade(int i) {
        if (kind.process()) return kind == Kind.TOWER && i == 4 ? Petroleum.GAS : order().grades.get(i);
        return switch (i) {
            case 1 -> Petroleum.FIELD;
            case 2 -> Petroleum.BOTTOMS;
            case 3 -> Petroleum.GAS;
            default -> Petroleum.values()[v(6)];
        };
    }
    private void gasLabels(GuiGraphics g) {
        if (kind == Kind.TURBINE) {
            line(g, text("tray"), 9, 46, 19, SIGNAL);
            MachinePanel.gauge(g, 36, 43, 148, 12, v(7), 4000, 0xff546977);
            line(g, text("turbine_fuel", v(7)), 37, 45, 146, CERAMIC);
            for (int n = 0; n < 2; n++) {
                int y = 58 + n * 15;
                boolean open = (v(28) & (1 << n)) != 0;
                MachinePanel.gauge(g, 86, y, 98, 12, open ? 0 : v(29 + n), 192, 0xff90462b);
                line(g, open ? text("isolated") : Component.literal(v(29 + n) + " / 192 FE/t"),
                        87, y + 2, 96, open ? STEEL : CERAMIC);
            }
            line(g, text("headroom", v(35), v(18)), 9, 87, 176, SIGNAL);
            return;
        }
        if (kind == Kind.GOVERNOR) {
            for (int i=0;i<2;i++) {
                int x = 10 + 91*i;
                line(g, text(i==0 ? "gas_side" : "diesel_side"), x, 45, 83, v(3)==2-i ? STEEL : EDGE);
                MachinePanel.gauge(g,x,56,83,14,v(28+i),4096,i==0 ? 0xff546977 : 0xff90462b);
                line(g, Component.literal(v(28+i)+" / 4096"), x+3,59,78,CERAMIC);
            }
            line(g,text("balance",v(30),v(31)==0 ? 49 : 9),10,78,87,EDGE);
            line(g,Component.literal(v(14)+" / 256 FE/t"),101,78,84,SIGNAL);
            MachinePanel.gauge(g,10,90,174,4,v(14),256,ORANGE);
            return;
        }
        if (kind != Kind.PROCESSOR && !twoFeeds()) line(g, text("tray"), 9, 46, 19, SIGNAL);
        if (kind == Kind.PROCESSOR) {
            line(g, text("tray"), 8, 67, 20, EDGE);
            line(g, text("out"), 30, 67, 20, SIGNAL);
        }
        if (kind == Kind.STILL || kind == Kind.TOWER)
            line(g, v(30) == 0 ? text("heat") : text("token." + v(30)), 30, 46, 22, EDGE);
        if (kind.generator() || kind == Kind.DEPOT || kind == Kind.SILO) {
            line(g, oil(v(6)), 55, 45, 130, EDGE);
            int cap = FieldUnit.capacity(kind, 0);
            MachinePanel.gauge(g, 56, 56, 128, 11, v(7), cap, 0xff90462b);
            if (kind == Kind.SILO) MachinePanel.mark(g, 56, 63, 128, 4, v(28) * 32000, cap);
            line(g, Component.literal(v(7) + " / " + cap + " mB"), 56, 58, 128, CERAMIC);
            if (kind == Kind.DEPOT) {
                line(g, v(30) < 0 ? text("insert") : text("can_stock", v(30)), 55, 70, 130, EDGE);
                MachinePanel.gauge(g, 56, 80, 128, 14, v(29), Math.max(1, v(28)), 0xff90462b);
                line(g, text("served", v(29), v(28)), 55, 83, 130, CERAMIC);
            } else if (kind == Kind.MOTOR) {
                line(g, text("motor_credit", v(18)), 55, 70, 130, EDGE);
                line(g, Component.literal(v(14) + " / 192 FE/t"), 84, 83, 100, SIGNAL);
            } else if (kind == Kind.GAS_ENGINE || kind == Kind.DIESEL) {
                line(g, text("value", v(23)), 55, 70, 130, EDGE);
                line(g, text(kind == Kind.DIESEL ? "diesel_output" : "gas_output", v(14), v(18)), 55, 83, 130, SIGNAL);
            }
            return;
        }
        if (kind == Kind.TOWER) {
            int i = towerPort, n = quantity(i), cap = FieldUnit.capacity(kind, i);
            for (int y = 0; y < 9; y++) {
                int w = y < 2 ? 18 : y == 8 ? 5 : 10;
                g.fill(66 - w / 2, 75 - 2 * y, 66 + (w + 1) / 2, 77 - 2 * y, y == HEIGHTS[i] ? SIGNAL : STEEL);
            }
            line(g, oil(grade(i).ordinal()), 77, 60, 106, EDGE);
            MachinePanel.gauge(g, 77, 69, 106, 10, n, cap, 0xff90462b);
            MachinePanel.mark(g, 77, 75, 106, 4, due(i) + (i == 0 || i == 4 ? 0 : n), cap);
            line(g, Component.literal(n + " / " + cap + " mB"), 77, 70, 106, CERAMIC);
        } else if (kind == Kind.STILL) {
            for (int i = 0; i < 4; i++) {
                int x = i % 2 == 0 ? 55 : 121, y = 60 + i / 2 * 10;
                int count = i == 3 ? v(29) : v(7 + i), cap = FieldUnit.capacity(kind, i);
                MachinePanel.gauge(g, x, y - 1, 64, 10, count, cap, i == 0 ? GUN : 0xff90462b);
                MachinePanel.mark(g, x, y + 6, 64, 3, i == 3 ? 25 : i == 0 ? v(20) : count + v(20 + i), cap);
                line(g, Component.literal(new String[] {"01", "A", "B", "H"}[i] + " " + count), x, y, 64, CERAMIC);
            }
        } else {
            int count = GasRecipe.Order.first(kind).grades.size();
            for (int i = 0; i < count; i++) {
                boolean input = i < GasRecipe.Order.first(kind).inputs;
                int y = count == 1 ? 64 : 46 + 11 * i;
                gauge(g, grade(i) == Petroleum.FEED ? text("feedstock") : oil(grade(i).ordinal()), y, i,
                        input ? EDGE : SIGNAL);
                MachinePanel.mark(
                        g, 122, y + 6, 62, 3, v(20 + i) + (input ? 0 : v(7 + i)), FieldUnit.capacity(kind, i));
            }
        }
        if (v(13) > 0) MachinePanel.gauge(g, 56, 80, 128, 14, v(12), v(13), 0xff90462b);
        int refund = v(10) + (twoFeeds() ? v(29) : 0);
        line(g, refund > 0 ? text("return", refund) : Component.literal(v(12) + " / " + v(13) + " FE"), 56, 83, 128,
                CERAMIC);
    }
    private int quantity(int i) { return i == 4 ? v(29) : i == 3 ? v(35) : v(7 + i); }
    private int due(int i) { return i == 4 ? 25 : i == 3 ? v(36) : v(20 + i); }
    private void towerPlan(GuiGraphics g) {
        var missing = Role.values()[v(17)];
        int layer = missing == Role.FREE ? HEIGHTS[towerPort] : missing.y;
        for (int y = 0; y < 9; y++) {
            int w = y < 2 ? 32 : y == 8 ? 7 : 18;
            g.fill(29 - w / 2, 112 - y * 8, 29 + w / 2, 118 - y * 8, y == layer ? SIGNAL : STEEL);
        }
        line(g, text("deck", layer), 49, 43, 62, SIGNAL);
        for (Role r : Role.values())
            if (r.belongs(kind) && r.y == layer) {
                int x = 51 + 12 * (r.x + 2), y = 57 + r.z * 12;
                frame(g, x, y, 12, 12, r == missing ? ORANGE : r.tank() == towerPort ? 0xff90462b : GUN, STEEL);
                g.drawString(font,
                        r.tray()               ? "T"
                                : r.tank() < 0 ? "·"
                                               : LETTERS[r.tank()],
                        x + (r.tank() == 0 ? 0 : 3), y + 2, CERAMIC, false);
            }
        if (layer == 0) g.drawString(font, "C", 78, 59, SIGNAL, false);
        for (int i = 0; i < 5; i++)
            line(g, Component.literal(LETTERS[i] + "  " + quantity(i) + " mB"), 113, 44 + i * 11, 70,
                    i == towerPort ? SIGNAL : EDGE);
        line(g, text("parts"), 48, 104, 135, CERAMIC);
        line(g, missing == Role.FREE ? text("tower_faces") : text("wrong", missing.x + 3, missing.y, missing.z + 1), 9,
                124, 176, SIGNAL);
        line(g, text("rate", v(13), v(23)), 9, 135, 176, EDGE);
    }
    private void gasPlan(GuiGraphics g) {
        if (kind == Kind.TURBINE) {
            int left = 22, pitch = 10;
            for (int y = 0; y < 4; y++) {
                int start = left + 89 * (y % 2), top = 43 + 39 * (y / 2);
                g.drawString(font, "+" + y, start - 13, top + 11, STEEL, false);
                for (Role r : Role.values()) {
                    if (!r.belongs(kind) || r.y != y) continue;
                    int x = start + pitch * (r.x + 3), z = top + 11 * r.z;
                    frame(g, x, z, pitch, 11, r.ordinal() == v(17) ? ORANGE : GUN, STEEL);
                    String mark = switch (r) {
                        case TURBINE_E -> "E";
                        case TURBINE_F -> "F";
                        case TURBINE_ROTOR -> "R";
                        case TURBINE_IN -> "1";
                        default -> "·";
                    };
                    g.drawString(font, mark, x + 3, z + 2, CERAMIC, false);
                }
            }
            g.drawString(font, "C", left + 33, 45, SIGNAL, false);
            line(g, text("shaft_plan"), 10, 120, 174, EDGE);
            line(g, text("socket_plan"), 10, 133, 174, CERAMIC);
            return;
        }
        if (kind == Kind.TOWER) {
            towerPlan(g);
            return;
        }
        int bottom = 43;
        if (kind == Kind.CONVERTER || kind == Kind.DIESEL) {
            int width = kind == Kind.DIESEL ? 5 : 4, c = width - 3;
            for (int layer=0;layer<3;layer++) {
                int start = 10 + layer*60;
                line(g,Component.literal("+" + layer),start,41,52,STEEL);
                for (Role r : Role.values()) {
                    if (!r.belongs(kind) || r.y != layer) continue;
                    int x=start+11*(r.x+c), y=52+12*r.z;
                    frame(g,x,y,11,12,r.ordinal()==v(17) ? ORANGE : GUN,STEEL);
                    String mark=r.terminal() ? "E" : r==Role.CONVERTER_SECOND ? "2" : r.inlet() ? "1" : r==Role.CONVERTER_A ? "A" : "·";
                    g.drawString(font,mark,x+3,y+2,CERAMIC,false);
                }
            }
            g.drawString(font,"C",13+11*c,54,SIGNAL,false);
            bottom=80;
        } else if (kind != Kind.DRUM && kind != Kind.PROCESSOR && kind != Kind.DEPOT && kind != Kind.GOVERNOR) {
            int layers = kind == Kind.SILO ? 4 : kind == Kind.DRESSER ? 3 : 2;
            int left = 97 - (layers * 44) / 2;
            for (int i = 0; i < layers; i++) line(g, Component.literal("+" + i), left + i * 44, 40, 36, STEEL);
            for (Role r : Role.values()) {
                if (!r.belongs(kind)) continue;
                int x = left + r.y * 44 + 12 * (r.x + 1), y = 50 + r.z * 12;
                frame(g, x, y, 12, 12, r.ordinal() == v(17) ? ORANGE : GUN, STEEL);
                String mark = r == Role.HEAT ? "H"
                        : r.terminal()       ? "E"
                        : r.inlet()          ? "1"
                        : r.tank() < 0       ? "·"
                        : r.tank() == 2      ? "B"
                                             : "A";
                g.drawString(font, mark, x + 4, y + 2, CERAMIC, false);
                bottom = Math.max(bottom, y + 15);
            }
            g.drawString(font, "C", left + 16, 52, SIGNAL, false);
        }
        for (var part : font.split(text("plan." + kind.id, v(20), v(23), v(21), v(22)), 170)) {
            g.drawString(font, part, 11, bottom, EDGE, false);
            bottom += 10;
        }
    }
    private void gasTooltip(GuiGraphics g, int mx, int my) {
        int x = mx - leftPos, y = my - topPos;
        if (v(1) > 1 && isHovering(6, 98, 182, 18, mx, my)) {
            MachinePanel.tooltip(g, font, remedy(), mx, my);
            return;
        }
        if (kind == Kind.TURBINE) {
            if (y >= 43 && y < 56 && x >= 35)
                MachinePanel.tooltip(g, font, text("socket", oil(v(6)), "01", v(7), 4000, 32, v(31)), mx, my);
            else if (y >= 56 && y < 97 && x >= 85)
                MachinePanel.tooltip(g, font, text("turbine_total", v(14)), mx, my);
            return;
        }
        if (kind == Kind.GOVERNOR) {
            if (y >= 42 && y < 96) MachinePanel.tooltip(g,font,text("dispatch_help"),mx,my);
            return;
        }
        if (twoFeeds() && x >= 30 && x < 50 && y >= 56 && y < 76 && !menu.getSlot(1).hasItem()) {
            MachinePanel.tooltip(g,font,text(kind==Kind.CONVERTER ? "carbon_slot" : "head_slot"),mx,my);
            return;
        }
        if (kind == Kind.PROCESSOR && x < 55 && y >= 42 && y < 96 && (hoveredSlot == null || !hoveredSlot.hasItem())) {
            MachinePanel.tooltip(g, font, text("liner_slots"), mx, my);
            return;
        }
        if (x < 55 || x > 185) return;
        if (kind == Kind.TOWER && y < 80) {
            if (y >= 59) {
                int i = towerPort;
                MachinePanel.tooltip(g, font,
                        text("socket", oil(grade(i).ordinal()), LETTERS[i], quantity(i), FieldUnit.capacity(kind, i),
                                i == 4 ? 32 : 64, i == 4 ? v(37) : v(31 + i))
                                .copy()
                                .append("\n")
                                .append(text("batch_due", due(i))),
                        mx, my);
            }
            return;
        }
        if (y >= 80 && y < 95 && (kind.process() || kind == Kind.STILL)) {
            var tip = text("rate", v(13), v(23)).copy();
            if (kind == Kind.STILL || kind == Kind.TOWER) tip.append("\n").append(text("spent." + v(30)));
            if (twoFeeds()) tip.append("\n").append(text("recovered", v(10), v(29)));
            MachinePanel.tooltip(g, font, tip, mx, my);
            return;
        }
        int i = 0;
        if (kind == Kind.STILL) {
            if (y < 59 || y >= 79) return;
            i = (y >= 69 ? 2 : 0) + (x >= 121 ? 1 : 0);
        } else if (kind == Kind.PROCESSOR) {
            if (y < 61 || y >= 76) return;
        } else if (kind.process()) {
            if (y < 45 || y >= 78) return;
            i = (y - 45) / 11;
        } else if (y < 44 || y >= 68)
            return;
        String port = twoFeeds() ? new String[] {"01", "02", "A"}[i] : new String[] {"01", "A", "B", "H"}[i];
        var tip = text("socket", oil(grade(i).ordinal()), port, i == 3 ? v(29) : v(7 + i), FieldUnit.capacity(kind, i),
                i == 3 || kind.generator() || kind == Kind.DEPOT ? 32
                        : kind == Kind.SILO                      ? 128
                                                                 : 64,
                v(31 + i))
                          .copy();
        if (kind.process() || kind == Kind.STILL) tip.append("\n").append(text("batch_due", i == 3 ? 25 : v(20 + i)));
        MachinePanel.tooltip(g, font, tip, mx, my);
    }

    private void update() {
        label(0, v(5) == 1 ? "resume" : "hold");
        if (gasPanel()) {
            gasControls();
            return;
        }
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
                    i == 0 && menu.layout().slots() > 0 ? ORANGE
                            : kind == Kind.MILL && i == 3 ? 0xff90462b
                                                          : EDGE);
        }
        g.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        line(g, title, 31, 9, 110, INK);
        if (kind.gathering() || gasPanel()) {
            if (gasPanel())
                gasLabels(g);
            else
                gatheringLabels(g);
            line(g, status(), 10, 103, 174, v(1) > 1 ? SIGNAL : EDGE);
            return;
        }
        line(g, text("tray"), 9, 46, 23, SIGNAL);

        int cap = FieldUnit.capacity(kind, 0);
        line(g, oil(v(6)), 59, 46, 68, EDGE);
        MachinePanel.gauge(g, 127, 46, 54, 8, v(7), cap, STEEL);
        line(g, Component.literal(v(7) + " / " + cap + " mB"), 59, 58, 124, CERAMIC);
        Component summary = switch (kind) {
            case PUMP -> text("lift", v(12), v(14));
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
        if (kind == Kind.RELAY) {
            line(g, text("threshold_fe"), 10, 46, 174, EDGE);
            int cap = Math.max(1, v(31));
            MachinePanel.gauge(g, 15, 60, 164, 12, v(28), cap, 0xff546977);
            for (int n : new int[] {cap / 4, 3 * cap / 4}) MachinePanel.mark(g, 15, 60, 164, 12, n, cap);
            line(g, v(31) == 0 ? text("no_bank") : text("usable", v(28), cap), 9, 81, 176, CERAMIC);
            return;
        }
        if (kind == Kind.SWITCH) {
            int cap = Math.max(16000, v(31));
            line(g, text("threshold", cap), 10, 48, 174, EDGE);
            MachinePanel.gauge(g, 15, 61, 164, 13, v(28), cap, ORANGE);
            for (int n : new int[] {cap / 4, 3 * cap / 4}) MachinePanel.mark(g, 15, 61, 164, 13, n, cap);
            line(g, Component.literal(v(28) + " / " + cap + " mB"), 10, 82, 174, CERAMIC);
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
        if (kind == Kind.TOWER
                && (state == FieldUnit.State.FULL_A || state == FieldUnit.State.FULL_B
                        || state == FieldUnit.State.FULL_D)) {
            int i = state == FieldUnit.State.FULL_A ? 1 : state == FieldUnit.State.FULL_B ? 2 : 3;
            return text("blocked", LETTERS[i], oil(grade(i).ordinal()), Math.max(0, quantity(i) + due(i) - 4000));
        }
        if (kind == Kind.RELAY && state == FieldUnit.State.DISCONNECTED) return text("manual");
        if (kind == Kind.DEPOT && state == FieldUnit.State.NEED_FEED
                || kind == Kind.MOTOR && state == FieldUnit.State.NO_FUEL)
            return text("no_motor");
        if (kind == Kind.GOVERNOR && state == FieldUnit.State.NO_FE) return text("paired_wait");
        if (kind == Kind.CONVERTER && state == FieldUnit.State.CHUTE_FULL) return text("carbon_full");
        if (kind == Kind.PROCESSOR && state == FieldUnit.State.NEED_ITEM) return text("need_polymer");
        if (gasPanel()) {
            if (state == FieldUnit.State.NEED_FEED || state == FieldUnit.State.NO_CRUDE
                    || state == FieldUnit.State.NEED_SECOND) {
                int i = state == FieldUnit.State.NEED_SECOND ? 1 : 0;
                return text("missing", oil(grade(i).ordinal()), Math.max(0, v(20 + i) - v(7 + i)));
            }
            if (state == FieldUnit.State.NO_FUEL) return text("dry");
        }
        return switch (state) {
            case FULL_A -> text("short", "A", Math.max(0, shortfall(twoFeeds() ? 2 : 1)));
            case FULL_B -> text("short", "B", Math.max(0, shortfall(2)));
            case NO_CRUDE -> text("need", Math.max(0, shortfall(0)));
            default -> text("status." + v(1));
        };
    }

    private Component remedy() {
        if (kind == Kind.MILL && (v(1) == 10 || v(1) == 12)) return text("millhelp." + v(1));
        if (kind == Kind.TOWER) {
            var detail = status().copy();
            if (v(19) == 0) {
                if (v(7) < v(20)) detail.append("\n").append(text("missing", oil(v(6)), v(20) - v(7)));
                if ((v(28) == 0 || v(29) < 25) && (v(28) == 1 || !menu.getSlot(1).hasItem()))
                    detail.append("\n").append(text("heat_due"));
            }
            for (int i = 1; i <= 3; i++)
                if (quantity(i) + due(i) > 4000)
                    detail.append("\n").append(
                            text("blocked", LETTERS[i], oil(grade(i).ordinal()), quantity(i) + due(i) - 4000));
            return detail.append("\n").append(text("tower_help"));
        }
        if (gasPanel()) return status().copy().append("\n").append(text("plan." + kind.id, v(20), v(23), v(21), v(22)));
        if (kind == Kind.RELAY) return text("plan.reserve_relay");
        var details = text("help." + v(1));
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
            if (gasPanel()) {
                gasPlan(g);
                g.pose().popPose();
                return;
            }
            if (kind == Kind.PUMP) {
                var missing = Role.values()[v(17)];
                for (Role r : Role.values()) {
                    if (!r.belongs(kind)) continue;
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
        } else if (gasPanel()) {
            gasTooltip(g, mx, my);
        } else if (kind.gathering()) {
            if (isHovering(6, 104, 183, 10, mx, my))
                MachinePanel.tooltip(g, font, remedy(), mx, my);
            else if (!kind.sensor()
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
