package exora.computing.client;

import exora.computing.FactoryMenu;
import exora.industry.FoundryEntity;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;

public final class FactoryScreen extends AbstractContainerScreen<FactoryMenu> {
    private static final int INK = 0xff16232c, FACE = 0xff304751, PAPER = 0xffdfebe5, AMBER = 0xffffbd68, TEAL = 0xff77e5d0;
    private final List<Integer> visible = new ArrayList<>();
    private final Set<Item> pins = new HashSet<>();
    private EditBox search;
    private Button keep;
    private int page;
    private boolean byCount;

    public FactoryScreen(FactoryMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 246;
        imageHeight = 222;
    }

    private static Component label(String key, Object... args) { return Component.translatable("desk.exora." + key, args); }

    @Override protected void init() {
        super.init();
        search = addRenderableWidget(new EditBox(font, leftPos + 8, topPos + 19, 100, 14, label("search")));
        search.setHint(label("search"));
        search.setResponder(s -> page = 0);
        addRenderableWidget(Button.builder(Component.literal("⇅"), b -> byCount = !byCount)
                .bounds(leftPos + 111, topPos + 18, 20, 16).tooltip(Tooltip.create(label("sort"))).build());
        addRenderableWidget(Button.builder(Component.literal("›"), b -> send(FactoryMenu.NEXT))
                .bounds(leftPos + 218, topPos + 100, 20, 17).tooltip(Tooltip.create(label("next"))).build());
        action("stage", FactoryMenu.STAGE, 142);
        action("collect", FactoryMenu.COLLECT, 161);
        keep = addRenderableWidget(Button.builder(label("keep"), b -> send(FactoryMenu.KEEP))
                .bounds(leftPos+174,topPos+180,65,18).build());
    }

    private void action(String key, int intent, int y) {
        addRenderableWidget(Button.builder(label(key), b -> send(intent)).bounds(leftPos + 174, topPos + y, 65, 19)
                .tooltip(Tooltip.create(label(key + "_help"))).build());
    }

    private void send(int intent) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, menu.button(intent)); }

    private void filter() {
        visible.clear();
        var q = search.getValue().toLowerCase(Locale.ROOT);
        for (int i = 0; i < menu.value(1); i++) {
            var stack = menu.sample(i);
            if (q.isBlank() || stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)
                    || BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().contains(q)
                    || q.startsWith("#") && stack.getTags().anyMatch(t -> t.location().toString().contains(q.substring(1))))
                visible.add(i);
        }
        Comparator<Integer> order = byCount ? Comparator.comparingInt(menu::quantity).reversed()
                : Comparator.comparing(i -> menu.sample(i).getHoverName().getString());
        visible.sort(Comparator.<Integer, Boolean>comparing(i -> !pins.contains(menu.sample(i).getItem())).thenComparing(order));
        page = Math.clamp(page, 0, Math.max(0, visible.size() - 1) / 21);
    }

    private int cell(double x, double y) {
        x -= leftPos + 7;
        y -= topPos + 38;
        return x < 0 || y < 0 || x >= 126 || y >= 54 ? -1 : 21 * page + (int)y / 18 * 7 + (int)x / 18;
    }

    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (cell(x,y) < 0) return super.mouseScrolled(x,y,dx,dy);
        page += dy < 0 ? 1 : -1;
        filter();
        return true;
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (search.isFocused() && key != 256) {
            if (key == 257) setFocused(null);
            else search.keyPressed(key, scan, mods);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        int index = cell(x,y);
        if (index >= 0 && index < visible.size()) {
            int i = visible.get(index);
            var item = menu.sample(i).getItem();
            if (button == 2) { if (!pins.add(item)) pins.remove(item); }
            else send(i + (button == 1 ? FactoryMenu.LIMIT : 0));
            return true;
        }
        return super.mouseClicked(x,y,button);
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        int x = leftPos, y = topPos;
        g.fill(x,y,x+246,y+222,0xff8ea6a5);
        g.fill(x+1,y+1,x+245,y+221,INK);
        g.fill(x+5,y+98,x+241,y+139,FACE);
        for (var s : menu.slots) if (s.isActive())
            g.fill(x+s.x-1,y+s.y-1,x+s.x+16,y+s.y+16,0xff617783);
    }

    private void line(GuiGraphics g, Component text, int x, int y, int width, int tint) {
        g.drawString(font, font.plainSubstrByWidth(text.getString(), width), x, y, tint, false);
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        filter();
        line(g, title, 8, 6, 94, TEAL);
        line(g, label("site", menu.value(3), menu.value(2)), 106, 6, 133, PAPER);
        line(g, label("grid"), 145, 22, 93, PAPER);
        for (int n = 0; n < 21; n++) {
            int x = 7 + n%7*18, y = 38 + n/7*18;
            if (21 * page + n >= visible.size()) { g.fill(x,y,x+17,y+17,FACE); continue; }
            int i = visible.get(21 * page + n);
            var item = menu.sample(i);
            g.fill(x,y,x+17,y+17,pins.contains(item.getItem()) ? 0xffa97532 : FACE);
            g.renderItem(item,x+1,y+1);
            int count = menu.quantity(i);
            g.renderItemDecorations(font, item, x+1,y+1,count > 999 ? "…" : Integer.toString(count));
        }
        int base = FactoryMenu.LIMIT;
        if (menu.value(4) == 0) line(g, label("connect"), 10, 105, 204, PAPER);
        else {
            g.renderItem(menu.sample(base), 9, 100);
            int state = menu.value(7);
            var status = state >= 100 ? Component.translatable("field.exora.status." + (state - 100))
                    : state < 0 ? Component.empty() : Component.translatable("foundry.exora." +
                    FoundryEntity.Status.values()[state].name().toLowerCase(Locale.ROOT));
            line(g, Component.literal(menu.value(8) + "/" + menu.value(4) + " ").append(menu.sample(base).getHoverName()), 29, 104, 102, PAPER);
            line(g, status, 132, 104, 84, AMBER);
            for (int i = 0; i < 4; i++) {
                int x = 10 + i*20;
                var part = menu.sample(base + 2 + i);
                if ((menu.value(6) & 1 << i) != 0) g.fill(x,135,x+16,137,0xffff744f);
                g.renderItem(part,x,119);
                g.renderItemDecorations(font,part,x,119);
            }
            if (!menu.sample(base + 1).isEmpty()) {
                var out = menu.sample(base + 1);
                line(g, Component.literal("→"),90,123,12,TEAL);
                g.renderItem(out,105,119);
                g.renderItemDecorations(font,out,105,119);
                line(g, Component.literal(((menu.value(10)<<16) | (menu.value(9)&65535)) + " FE"),130,123,105,TEAL);
            }
        }
        keep.setMessage(label(menu.value(13) == 0 ? "keep" : "stop"));
        keep.setTooltip(Tooltip.create(label("rule." + menu.value(13))));
        line(g, Component.literal((page+1) + " / " + Math.max(1,(visible.size()+20)/21)),177,199,61,TEAL);
        line(g, menu.value(5) == 1 ? label("limit") : label("moved", menu.value(11) & 65535 | menu.value(12)<<16),176,210,62,AMBER);
    }

    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        super.render(g, x, y, partial);
        renderTooltip(g,x,y);
        int i = cell(x,y);
        if (i >= 0 && i < visible.size()) {
            int slot = visible.get(i);
            g.renderComponentTooltip(font, List.of(menu.sample(slot).getHoverName(), label("take", menu.quantity(slot)), label("pin")), x, y);
        }
        int dx = x - leftPos, dy = y - topPos;
        if (dy >= 119 && dy < 136 && dx >= 10 && dx < 123) {
            var stack = menu.sample(FactoryMenu.LIMIT + (dx >= 105 ? 1 : dx >= 90 ? 0 : 2 + (dx-10)/20));
            if (!stack.isEmpty()) g.renderTooltip(font,stack,x,y);
        }
    }
}
