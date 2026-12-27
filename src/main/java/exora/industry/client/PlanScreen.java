package exora.industry.client;

import static exora.industry.FurnacePlan.*;
import static exora.industry.client.ConstructionPlans.*;

import exora.core.client.MachinePanel;
import exora.industry.FurnacePlan;
import exora.industry.SetterActions;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Both floor plans are readable with world rendering or particles disabled. */
final class PlanScreen extends Screen {
    private static final int PAPER = 0xffeee6ce, DIM = 0xffabc6c1, COPPER = 0xffffbe78, PANEL = 0xff253337;
    private Drawing drawing;
    private int x, y, selected;
    private boolean help;

    PlanScreen(Drawing source) {
        super(label("title"));
        drawing = new Drawing(source.plan, source.view);
        selected = drawing.next == 0 ? CONTROL : drawing.next;
    }

    private void redraw(FurnacePlan plan, int view) {
        drawing = new Drawing(plan, view);
        selected = drawing.next == 0 ? CONTROL : drawing.next;
        rebuildWidgets();
    }

    @Override protected void init() {
        x = (width-312)/2;
        y = (height-224)/2;
        var plan = drawing.plan;
        button(263,4,41,help ? "back" : "help","instructions", () -> {
            help = !help;
            rebuildWidgets();
        });
        if (help) return;
        button(7,23,80,plan.slag() ? "slag" : "basic","variant", () ->
                redraw(new FurnacePlan(plan.anchor(),plan.front(),!plan.slag()),drawing.view));
        button(89,23,56,"rotate","rotation", () ->
                redraw(new FurnacePlan(plan.anchor(),plan.front().getClockWise(),plan.slag()),drawing.view));
        button(147,23,82,"view"+drawing.view,"views", () -> redraw(plan,(drawing.view+1)%5));
        button(231,23,74,"target","aim", () -> redraw(target(),drawing.view));
        button(7,199,27,"previous","steps", () -> step(-1));
        button(36,199,27,"nextCell","steps", () -> step(1));
        button(65,199,62,"first","steps", () -> selected = drawing.next == 0 ? CONTROL : drawing.next);
        button(136,199,70,"clear","clearHelp", () -> { pinned = null; onClose(); }).active = pinned != null;
        button(208,199,97,"pin","pinHelp", () -> { pinned = drawing; onClose(); });
    }

    private Button button(int u, int v, int w, String text, String hint, Runnable action) {
        return addRenderableWidget(Button.builder(label(text), b -> action.run()).bounds(x+u,y+v,w,18)
                .tooltip(Tooltip.create(label(hint))).build());
    }

    private void step(int delta) {
        do selected = 1+Math.floorMod(selected-1+delta,SIZE);
        while (!includes(drawing.layerFilter(),selected));
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (!help && (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT)) {
            step(key == GLFW.GLFW_KEY_LEFT ? -1 : 1);
            return true;
        }
        return super.keyPressed(key,scan,mods);
    }

    @Override public void tick() { drawing.refresh(); }
    @Override public boolean isPauseScreen() { return false; }

    private int col(int i) { return x+24+((i-1)%3)*32; }
    private int row(int i) { return y+46+(2-layer(i))*61+(i<=6 ? 24 : 0); }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (!help) for (int i : ORDER) {
            if (mx >= col(i) && mx < col(i)+31 && my >= row(i) && my < row(i)+23) {
                selected = i;
                return true;
            }
        }
        return super.mouseClicked(mx,my,button);
    }

    static int color(Fault fault) {
        return switch (fault) {
            case MISSING -> 0xff88dcff;
            case TURN -> COPPER;
            case UNKNOWN -> 0xffc8cad2;
            case READY, COMPLETE -> 0xffa8e6a2;
            case CONFLICT -> 0xffed95ee;
            default -> 0xffff9180;
        };
    }

    private static String mark(Fault fault) {
        return switch (fault) {
            case MISSING -> "+";
            case READY -> "✓";
            case TURN -> ">";
            case UNKNOWN -> "?";
            case CONFLICT -> "#";
            case WRONG -> "x";
            default -> "!";
        };
    }

    private void text(GuiGraphics g, Component message, int u, int v, int w, int color) {
        MachinePanel.reading(g,font,message,x+u,y+v,w,color);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        super.renderBackground(g,mx,my,partial);
        g.fill(x,y,x+312,y+224,0xff10191c);
        g.fill(x+2,y+2,x+310,y+222,PANEL);
        g.fill(x+3,y+3,x+309,y+20,0xff365a54);
        g.fill(x+3,y+3,x+6,y+20,COPPER);
        var plan = drawing.plan;
        text(g,title,73,8,124,PAPER);
        if (help) {
            for (int i=0; i<4; i++) {
                int v = 28+i*48;
                g.fill(x+8,y+v,x+304,y+v+44,0xff132024);
                text(g,label("lesson"+i),156,v+3,284,COPPER);
                g.drawWordWrap(font,label("hint"+i),x+14,y+v+15,282,PAPER);
            }
            super.render(g,mx,my,partial);
            return;
        }
        text(g,label("address",plan.anchor().toShortString(),label(plan.front().getName())),201,8,105,COPPER);
        for (int i : ORDER) {
            int u = col(i), v = row(i);
            var fault = drawing.faults[i];
            int color = color(fault);
            g.fill(u,v,u+31,v+23,i == selected ? COPPER : 0xff425559);
            g.fill(u+1,v+1,u+30,v+22,drawing.visible(i) ? 0xff132024 : PANEL);
            g.fill(u+1,v+20,u+30,v+22,color);
            g.renderItem(plan.part(i).item(),u+13,v+3);
            g.drawString(font,Integer.toString(i),u+2,v+2,PAPER,false);
            g.drawString(font,mark(fault),u+4,v+11,color,false);
        }
        text(g,label("upper"),15,63,15,DIM);
        text(g,label("lower"),15,124,15,DIM);
        text(g,label("aisle"),72,95,104,COPPER);
        text(g,label("aisle"),72,156,104,COPPER);
        g.fill(x+127,y+46,x+305,y+59,0xff38524f);
        text(g,label("bill"),162,49,67,PAPER);
        for (int k=0;k<5;k++) {
            if (k%2 == 0) g.fill(x+197+21*k,y+46,x+217+21*k,y+59,0xff2c4243);
            text(g,label("column"+k),207+21*k,49,17,PAPER);
        }
        for (var part : Part.values()) {
            int total = 0, ready = 0;
            for (int i : ORDER) if (plan.part(i) == part) {
                total++;
                if (drawing.faults[i] == Fault.READY || drawing.faults[i] == Fault.TURN) ready++;
            }
            int have = part.inventory(minecraft.player);
            int[] values = {total,ready,total-ready,have,Math.max(0,total-ready-have)};
            int v = 60+part.ordinal()*17;
            g.fill(x+127,y+v,x+305,y+v+16,0xff172429);
            g.renderItem(part.item(),x+129,y+v);
            text(g,label("part"+part.ordinal()),171,v+4,50,DIM);
            for (int k=0;k<5;k++) {
                if (k%2 == 0) g.fill(x+197+21*k,y+v,x+217+21*k,y+v+16,0xff203037);
                String number = drawing.unknown && k != 0 && k != 3 ? "?" : String.valueOf(values[k]);
                text(g,Component.literal(number),207+21*k,v+4,19,k == 4 && values[k]>0 ? COPPER : PAPER);
            }
        }
        text(g,label("supply"),216,131,177,DIM);
        text(g,label("feed"),216,144,177,PAPER);
        text(g,label("steel"),216,156,177,PAPER);
        g.fill(x+7,y+169,x+305,y+196,0xff132024);
        var fault = drawing.faults[selected];
        text(g,label("cell",selected,layer(selected),drawing.plan.part(selected).item().getHoverName(),
                plan.pos(selected).toShortString()),156,172,292,PAPER);
        text(g,SetterActions.explain(fault),156,184,292,color(fault));
        super.render(g,mx,my,partial);
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {}
}
