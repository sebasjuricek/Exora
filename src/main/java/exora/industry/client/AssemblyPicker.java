package exora.industry.client;

import exora.core.client.MachinePanel;
import exora.industry.AssemblyMenu;
import exora.industry.AssemblySearch;
import exora.industry.FoundryRecipe;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** A modal order sheet inside the container bounds. Rows keep the binding they were quoted against. */
final class AssemblyPicker {
    private static final int ROWS = 6, TOP = 47, STEP = 21;
    private static final int PAPER = 0xfff3e8cf, GOLD = 0xffffbc65, INK = 0xff111d28, FRAME = 0xff344c60;
    private final Font font;
    private final EditBox field;
    private final AssemblySearch search;
    private final int left, top;
    private final AssemblyMenu.Selection quote;
    private final List<RecipeHolder<FoundryRecipe>> source;
    private List<RecipeHolder<FoundryRecipe>> matches;
    private int cursor, scroll;

    AssemblyPicker(Font font, int left, int top, AssemblyMenu.Selection quote, List<RecipeHolder<FoundryRecipe>> source) {
        this.font = font;
        this.left = left;
        this.top = top;
        this.quote = quote;
        this.source = source;
        matches = source;
        search = new AssemblySearch(source);
        field = new EditBox(font, left+10, top+24, 174, 18, text("find"));
        field.setHint(text("find"));
        field.setMaxLength(64);
        field.setResponder(query -> {
            matches = search.find(query);
            cursor = scroll = 0;
        });
        field.setFocused(true);
        for (int i = 0; i < source.size(); i++)
            if (quote.recipe().filter(source.get(i).id()::equals).isPresent()) move(i);
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("foundry.exora." + key, args);
    }

    boolean current(AssemblyMenu menu, List<RecipeHolder<FoundryRecipe>> choices) {
        return source == choices && quote.equals(menu.selection());
    }

    void move(int delta) {
        if (matches.isEmpty()) return;
        cursor = Math.clamp(cursor + delta, 0, matches.size() - 1);
        scroll = Math.clamp(scroll, cursor - ROWS + 1, cursor);
    }

    private boolean choose(int index) {
        if (index < 0 || index >= matches.size()) return false;
        var key = matches.get(index).id();
        if (quote.recipe().filter(key::equals).isEmpty())
            PacketDistributor.sendToServer(quote.choose(key));
        return true;
    }

    boolean key(int key, int scan, int mods) {
        switch (key) {
            case GLFW.GLFW_KEY_ESCAPE -> { return true; }
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> { return choose(cursor); }
            case GLFW.GLFW_KEY_UP -> move(-1);
            case GLFW.GLFW_KEY_DOWN -> move(1);
            case GLFW.GLFW_KEY_PAGE_UP -> move(-ROWS);
            case GLFW.GLFW_KEY_PAGE_DOWN -> move(ROWS);
            default -> field.keyPressed(key, scan, mods);
        }
        return false;
    }

    void type(char ch, int mods) { field.charTyped(ch, mods); }

    private int row(double x, double y) {
        return x >= 9 && x < 185 && y >= TOP && y < TOP + STEP * ROWS ? scroll + (int) (y - TOP) / STEP : -1;
    }

    boolean click(double x, double y, int button) {
        if (button != 0) return false;
        if (x >= left+158 && y < top+22) return true;
        if (field.isMouseOver(x, y)) field.mouseClicked(x, y, button);
        return choose(row(x-left, y-top));
    }

    void render(GuiGraphics g, int x, int y, float partial) {
        g.pose().pushPose();
        g.pose().translate(left, top, 420);
        g.fill(3, 3, 191, 226, INK);
        g.fill(5, 5, 189, 20, FRAME);
        g.drawString(font, text("orders"), 10, 9, GOLD, false);
        MachinePanel.reading(g, font, Component.literal((matches.isEmpty() ? 0 : cursor+1) + " / " + matches.size()),
                100, 9, 54, PAPER);
        g.drawString(font, text("escape"), 162, 9, PAPER, false);
        int hover = row(x-left, y-top);
        if (matches.isEmpty()) MachinePanel.reading(g, font, text("no_match"), 97, 95, 170, PAPER);
        for (int i = 0; i < ROWS && i + scroll < matches.size(); i++) {
            int index = i + scroll, line = TOP + i * STEP;
            var order = matches.get(index).value();
            var out = order.result();
            boolean focus = cursor == index;
            g.fill(9, line, 185, line+20, focus ? 0xff365f65 : index == hover ? FRAME : 0xff213040);
            if (focus) g.fill(9, line, 11, line+20, GOLD);
            g.renderFakeItem(out, 13, line+2);
            g.renderItemDecorations(font, out, 13, line+2);
            MachinePanel.reading(g, font, out.getHoverName(), 82, line+6, 101, PAPER);
            MachinePanel.reading(g, font, Component.literal(order.energy()+" FE"), 159, line+6, 44, GOLD);
        }
        if (!matches.isEmpty()) {
            var parts = matches.get(cursor).value().parts();
            if (matches.size() == 1) {
                g.drawString(font, text("bill"), 13, 78, GOLD, false);
                for (int i = 0; i < parts.size(); i++) {
                    var part = parts.get(i);
                    var examples = part.ingredient().getItems();
                    int line = 91 + i * 21;
                    g.fill(9, line, 185, line + 20, 0xff213040);
                    g.drawString(font, "0"+(i+1), 14, line+6, GOLD, false);
                    if (examples.length == 0) continue;
                    var sample = examples[0];
                    g.renderFakeItem(sample, 31, line+2);
                    MachinePanel.reading(g, font, sample.getHoverName(), 104, line+6, 108, PAPER);
                    MachinePanel.reading(g, font, Component.literal("×"+part.count()), 172, line+6, 22, GOLD);
                }
            }
            g.fill(9, 177, 185, 202, FRAME);
            if (matches.size() == 1) {
                MachinePanel.reading(g, font, text("one_lot",
                        (matches.getFirst().value().energy()+47L)/48), 97, 185, 174, PAPER);
            } else for (int i = 0; i < parts.size(); i++) {
                var part = parts.get(i);
                var examples = part.ingredient().getItems();
                int at = 15 + 43*i;
                g.drawString(font, "0"+(i+1), at, 185, PAPER, false);
                if (examples.length == 0) continue;
                var stack = examples[0].copyWithCount(part.count());
                g.renderFakeItem(stack, at+15, 181);
                g.renderItemDecorations(font, stack, at+15, 181);
            }
        }
        MachinePanel.reading(g, font, text("navigate"), 97, 210, 174, GOLD);
        g.pose().translate(-left, -top, 0);
        field.render(g, x, y, partial);
        g.pose().popPose();
    }
}
