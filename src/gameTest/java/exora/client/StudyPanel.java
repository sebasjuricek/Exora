package exora.client;

import exora.core.Exora;
import exora.industry.AssemblyMenu;
import exora.industry.FoundryKind;
import exora.industry.FoundryRecipe;
import exora.industry.client.FoundryScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Side-by-side diagnostics use a miniature rear elevation. The bench uses the real container. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class StudyPanel extends Screen {
    static boolean tracing, expanded;
    private static final int INK = 0xff101c22, WALNUT = 0xff26363b, CASE = 0xff344950, TEAL = 0xff266662,
            EDGE = 0xff658183, PAPER = 0xfffff3d7, FAINT = 0xffc4d2d4, GOLD = 0xffffbd5f, MINT = 0xff8ce3bd;
    private int x, y, extra;

    StudyPanel() { super(msg("tower")); }

    private static Component msg(String key, Object... values) {
        return Component.translatable("study.exora." + key, values);
    }

    @SubscribeEvent
    public static void open(ScreenEvent.Opening event) {
        if (FoundationStudy.MODE != null && !"pair".equals(FoundationStudy.MODE)
                && event.getNewScreen() instanceof FoundryScreen original
                && original.getMenu() instanceof AssemblyMenu menu) {
            event.setNewScreen(new Bench(menu, net.minecraft.client.Minecraft.getInstance().player.getInventory(),
                    original.getTitle()));
        }
    }

    private static int tint(int c) {
        if (!StudyModels.gray) return c;
        int value = ((c >> 16 & 255)*54 + (c >> 8 & 255)*183 + (c & 255)*19) >> 8;
        return 0xff000000 | value*0x10101;
    }

    private static void rect(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x+w, y+h, tint(c));
    }

    private static void plate(GuiGraphics g, int w, int h) {
        rect(g, 0, 0, w, h, INK);
        rect(g, 1, 1, w-2, h-2, EDGE);
        rect(g, 2, 2, w-4, h-4, WALNUT);
        rect(g, 4, 4, w-8, 20, TEAL);
        for (int i=0; i<3; i++) rect(g, 10, 9+i*4, 10-i*2, 2, GOLD);
    }

    private static final class Key extends Button {
        Key(int x, int y, int w, String key, OnPress press) {
            super(x, y, w, 16, msg(key), press, DEFAULT_NARRATION);
        }

        @Override protected void renderWidget(GuiGraphics g, int mx, int my, float tick) {
            boolean focus = isHoveredOrFocused();
            rect(g, getX(), getY(), width, height, focus ? GOLD : EDGE);
            rect(g, getX()+1, getY()+1, width-2, height-2, focus ? TEAL : INK);
            var font = net.minecraft.client.Minecraft.getInstance().font;
            g.drawString(font, getMessage(), getX()+(width-font.width(getMessage()))/2, getY()+4,
                    tint(active ? PAPER : EDGE), false);
        }
    }

    @Override protected void init() {
        x = width - 205;
        extra = 10 * Math.max(0, font.split(msg(expanded ? "long" : "remedy"), 160).size() - 3);
        y = (height - 224 - extra)/2;
        addRenderableWidget(new Key(x+10, y+197+extra, 171, "trace", key -> toggle()));
    }

    private void toggle() {
        tracing = !tracing;
        minecraft.getNarrator().sayNow(msg(tracing ? "located" : "trace"));
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_D) { toggle(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float tick) {}

    private void line(GuiGraphics g, int px, int py, int color, String key, Object... args) {
        g.drawString(font, msg(key, args), px, py, tint(color), false);
    }

    private void outlet(GuiGraphics g, int row, String id, String key, int amount, int due, boolean full) {
        int color = full ? GOLD : MINT;
        rect(g, 9, row, 173, 26, INK);
        rect(g, 10, row+1, 21, 24, full ? GOLD : TEAL);
        g.drawString(font, id, 18, row+9, tint(full ? INK : PAPER), false);
        line(g, 37, row+4, PAPER, key);
        var amountText = msg("volume", amount);
        g.drawString(font, amountText, 177-font.width(amountText), row+4, tint(color), false);
        rect(g, 37, row+16, 80, 5, CASE);
        rect(g, 37, row+16, amount/50, 5, color);
        line(g, 126, row+15, FAINT, "pending", due);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float tick) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        plate(g, 191, 224+extra);
        line(g, 26, 10, PAPER, "tower");
        line(g, 149, 10, PAPER, "rear");
        line(g, 10, 31, GOLD, "blocked");
        line(g, 10, 45, FAINT, "capacity");
        outlet(g, 58, "A", "naphtha", 1250, 250, false);
        outlet(g, 86, "B", "oil", 2100, 350, false);
        outlet(g, 114, "D", "bottoms", 4000, 200, true);
        rect(g, 10, 148, 2, 39+extra, GOLD);
        int py = 148;
        for (var part : font.split(msg(expanded ? "long" : "remedy"), 160)) {
            g.drawString(font, part, 18, py, tint(PAPER), false);
            py += 10;
        }
        if (py > 180+extra || y + 213+extra > height) throw new IllegalStateException("Remedy overlaps control");
        if (tracing) line(g, 18, 180+extra, GOLD, "located");
        g.pose().popPose();
        super.render(g, mx, my, tick);
    }

    static final class Bench extends AbstractContainerScreen<AssemblyMenu> {
        private boolean ports;
        private Key next;

        Bench(AssemblyMenu menu, Inventory inventory, Component title) {
            super(menu, inventory, title);
            imageWidth = 194;
            imageHeight = 204;
        }

        @Override protected void init() {
            super.init();
            addRenderableWidget(new Key(leftPos+132, topPos+6, 55, "ports", key -> toggle()));
            next = addRenderableWidget(new Key(leftPos+146, topPos+27, 40, "next", key -> selectNext()));
        }

        void selectNext() {
            var binding = menu.selection();
            var recipes = FoundryRecipe.choices(minecraft.level.getRecipeManager(), FoundryKind.BENCH);
            if (binding == null || recipes.isEmpty() || menu.value(2) != 0) return;
            int selected = -1;
            for (int i=0; i<recipes.size(); i++)
                if (binding.recipe().filter(recipes.get(i).id()::equals).isPresent()) selected = i;
            PacketDistributor.sendToServer(binding.choose(recipes.get((selected+1) % recipes.size()).id()));
        }

        private void toggle() {
            ports = !ports;
            minecraft.getNarrator().sayNow(msg(ports ? "out" : "work"));
        }

        @Override public boolean keyPressed(int key, int scan, int mods) {
            if (key == GLFW.GLFW_KEY_P) { toggle(); return true; }
            return super.keyPressed(key, scan, mods);
        }

        @Override protected void renderBg(GuiGraphics g, float dt, int mx, int my) {
            g.pose().pushPose();
            g.pose().translate(leftPos, topPos, 0);
            plate(g, imageWidth, imageHeight);
            rect(g, 5, 116, 184, 84, CASE);
            rect(g, 5, 93, 184, 20, INK);
            for (var slot : menu.slots) {
                rect(g, slot.x-1, slot.y-1, 18, 18, slot.index == 4 ? GOLD : EDGE);
                rect(g, slot.x, slot.y, 16, 16, INK);
            }
            for (int i=0; i<2; i++) {
                rect(g, 28, 55+i*24, 17, 2, EDGE);
                rect(g, 63, 55+i*24, 5, 2, EDGE);
            }
            rect(g, 68, 55, 2, 26, EDGE);
            rect(g, 70, 67, 83, 2, EDGE);
            for (int i=0; i<4; i++) rect(g, 150+i, 64+i, 1, 8-i*2, GOLD);
            g.pose().popPose();
        }

        @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
            var view = menu.observation();
            g.drawString(font, title, 26, 10, tint(PAPER), false);
            next.active = view != null && view.cost() == 0;
            if (view == null) return;
            var recipe = view.recipe().flatMap(minecraft.level.getRecipeManager()::byKey).orElse(null);
            if (recipe != null && recipe.value() instanceof FoundryRecipe order) {
                var name = order.result().getHoverName();
                g.drawString(font, name, 10, 31, tint(PAPER), false);
                if (menu.getSlot(4).getItem().isEmpty()) {
                    g.renderFakeItem(order.result(), 158, 60);
                    g.fill(158, 60, 174, 76, 0x66000000);
                }
            }
            if (ports) {
                g.drawString(font, msg("in"), 77, 51, tint(MINT), false);
                g.drawString(font, msg("out"), 77, 76, tint(GOLD), false);
                g.drawString(font, msg("front", view.front().getSerializedName()), 12, 99, tint(PAPER), false);
            } else {
                g.drawString(font, msg("paid", view.spent(), view.cost()), 74, 50, tint(FAINT), false);
                rect(g, 75, 61, 69, 3, INK);
                if (view.cost() > 0) rect(g, 75, 61, Math.max(1, (int)(69L*view.spent()/view.cost())), 3, MINT);
                g.drawString(font, msg("draw", view.draw()), 76, 75, tint(FAINT), false);
                String key = view.remedy().name().toLowerCase(java.util.Locale.ROOT);
                g.drawString(font, msg(key), 11, 99, tint(GOLD), false);
            }
        }

        @Override public void render(GuiGraphics g, int mx, int my, float dt) {
            super.render(g, mx, my, dt);
            renderTooltip(g, mx, my);
        }
    }
}
