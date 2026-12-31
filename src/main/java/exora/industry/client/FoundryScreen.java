package exora.industry.client;

import exora.core.MachineMenu;
import exora.industry.AssemblyMenu;
import exora.industry.AssemblyStroke;
import exora.core.MenuFields;
import exora.core.client.MachinePanel;
import exora.industry.FoundryEntity.Status;
import exora.industry.FoundryKind;
import exora.industry.FoundryMenu;
import exora.industry.FurnacePlan;
import exora.industry.Turning;
import exora.industry.FoundryRecipe;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** A numbered flow panel. The gauge is also the optional JEI hit area. */
public final class FoundryScreen extends AbstractContainerScreen<MachineMenu> {
    private static final int FRAME = 0xff363e45, STEEL = 0xff929da3, PAINT = 0xffe27532,
            SIGNAL = 0xffffab64, INK = 0xff111921, LIGHT = 0xffe1ebee, RECESS = 0xff202932;
    private final FoundryKind kind;
    private final FoundryRecipe.Selection recipes;
    private List<RecipeHolder<FoundryRecipe>> choices = List.of();
    private Button previous, next;
    private boolean planOpen;
    private AssemblyPicker picker;
    private Button orders;

    private void browse() {
        if (menu instanceof AssemblyMenu assembly && kind == FoundryKind.BENCH
                && !active() && assembly.selection() != null && menu.getCarried().isEmpty())
            picker = new AssemblyPicker(font, leftPos, topPos, assembly.selection(), choices);
    }

    private ItemStack product(boolean secondary) {
        if (active()) return menu instanceof FoundryMenu works ? works.paid(secondary) : ItemStack.EMPTY;
        var recipe = selected();
        return recipe == null ? ItemStack.EMPTY : secondary ? recipe.secondary() : recipe.result();
    }

    public FoundryScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        kind = FoundryKind.from(menu.layout());
        recipes = new FoundryRecipe.Selection(kind);
        imageWidth = 194;
        imageHeight = kind == FoundryKind.BENCH ? 229 : 204;
    }

    public FoundryKind kind() { return kind; }
    public boolean showingPlan() { return planOpen || picker != null; }

    private FoundryMenu.Returns snapshot() {
        return menu instanceof FoundryMenu works ? works.snapshot() : null;
    }

    FurnacePlan installation() {
        var site = snapshot();
        if (!furnace() || site == null) return null;
        var plan = new FurnacePlan(site.anchor(), site.front(), menu.value(4) == 1);
        var top = FurnacePlan.loaded(minecraft.level, plan.pos(FurnacePlan.SLAG));
        return top != null && top.is(FurnacePlan.Part.PORT.block())
                ? new FurnacePlan(site.anchor(), site.front(), true) : plan;
    }

    private boolean furnace() { return kind == FoundryKind.FURNACE; }
    private boolean active() { return menu.value(2) > 0; }

    @Override protected void init() {
        super.init();
        refreshChoices();
        previous = button(10, "<", "previous", 0);
        next = button(167, ">", "next", 1);
        picker = null;
        if (kind == FoundryKind.BENCH)
            orders = addRenderableWidget(Button.builder(text("orders"), b -> browse())
                    .bounds(leftPos+5, topPos+5, 49, 15).tooltip(Tooltip.create(text("shortcut"))).build());
    }

    @Override protected void containerTick() {
        super.containerTick();
        refreshChoices();
    }

    private void refreshChoices() {
        if (minecraft.level != null) choices = recipes.choicesFor(minecraft.level.getRecipeManager());
        if (picker != null && !picker.current((AssemblyMenu) menu, choices)) picker = null;
    }

    private Button button(int x, String arrow, String key, int action) {
        return addRenderableWidget(Button.builder(Component.literal(arrow), ignored -> {
            if (menu instanceof AssemblyMenu assembly) {
                var binding = assembly.selection();
                if (binding == null || choices.isEmpty()) return;
                int index = selectedIndex();
                int next = index < 0 ? 0 : Math.floorMod(index + (action == 0 ? -1 : 1), choices.size());
                PacketDistributor.sendToServer(binding.choose(choices.get(next).id()));
            } else if (minecraft.gameMode != null)
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, (menu.value(5) + 1) * 2 + action);
        }).bounds(leftPos + x, topPos + 24, 17, 16)
                .tooltip(Tooltip.create(Component.translatable("machine.exora." + key))).build());
    }

    private int selectedIndex() {
        if (!(menu instanceof AssemblyMenu assembly)) return menu.value(5);
        var state = assembly.selection();
        if (state == null || state.recipe().isEmpty()) return -1;
        for (int i = 0; i < choices.size(); i++)
            if (choices.get(i).id().equals(state.recipe().get())) return i;
        return -1;
    }

    private FoundryRecipe selected() {
        int i = selectedIndex();
        return i < 0 || i >= choices.size() ? null : choices.get(i).value();
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("foundry.exora." + key, args);
    }

    private void panel(GuiGraphics g, int x, int y, int w, int h, int base, int rim) {
        g.fill(x, y, x + w, y + h, INK);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, rim);
        g.fill(x + 2, y + 2, x + w - 1, y + h - 1, base);
    }

    private void center(GuiGraphics g, Component label, int x, int y, int width, int color) {
        var line = font.substrByWidth(label, width);
        g.drawString(font, line.getString(), x - font.width(line) / 2, y, color, false);
    }

    // Keep all four real lanes accessible for extended pack orders and recovery.
    private boolean showCut(FoundryRecipe order) {
        return kind == FoundryKind.LATHE && order != null && order.parts().size() <= 2
                && !menu.getSlot(2).hasItem() && !menu.getSlot(3).hasItem()
                && Turning.profile(product(false)) != Turning.OTHER;
    }

    private void drawCut(GuiGraphics g) {
        var profile = Turning.profile(product(false));
        var pose = profile.pose(active() ? (float) menu.value(1) / menu.value(2) : 0, false);
        panel(g, 9, 69, 66, 21, INK, FRAME);
        // Headstock on the left, tail support on the right, viewed from the aisle.
        g.fill(13, 73, 17, 83, STEEL);
        g.fill(67, 75, 71, 81, STEEL);
        g.fill(17, 76, 67, 80, LIGHT);
        g.fill(17, 79, 67, 80, STEEL);
        if (profile == Turning.AXLE) {
            g.fill(34, 74, 50, 82, STEEL);
            g.fill(37, 73, 47, 83, PAINT);
        } else {
            g.fill(41, 76, 44, 80, pose.progress() >= .74F ? INK : PAINT);
        }
        int x = 64 - Math.round(pose.feed() * 7.25F);
        int z = 85 - Math.round(pose.plunge() * 3);
        g.fill(x - 2, z, x + 2, 88, pose.contact() ? SIGNAL : STEEL);
        g.fill(x - 4, 86, x + 4, 88, PAINT);
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.pose().pushPose();
        g.pose().translate(leftPos, topPos, 0);
        panel(g, 0, 0, imageWidth, imageHeight, FRAME, STEEL);
        g.fill(4, 4, 190, 21, PAINT);
        for (int i = 0; i < 4; i++) {
            int x = 7 + i * 6;
            for (int j = 0; j < 10; j++) g.fill(x + 4 - j / 2, 7 + j, x + 7 - j / 2, 8 + j, INK);
        }
        g.fill(34, 4, 36, 21, INK);
        panel(g, 148, 6, 39, 13, RECESS, FRAME);
        panel(g, 8, 23, 178, 18, RECESS, INK);
        panel(g, 5, 43, 184, 50, RECESS, INK);
        panel(g, 6, 95, 182, 21, INK, STEEL);
        for (int i = menu.layout().slots(); i < menu.slots.size(); i++) {
            var slot = menu.getSlot(i);
            panel(g, slot.x - 1, slot.y - 1, 18, 18, 0xffa5b1b6, 0xffc5ced0);
        }
        for (int x : new int[]{5, 185}) {
            for (int y : new int[]{122, 188}) {
                panel(g, x, y, 5, 5, STEEL, LIGHT);
                g.fill(x + 1, y + 2, x + 4, y + 3, INK);
            }
        }
        var recipe = selected();
        boolean sketch = showCut(recipe);
        if (sketch) drawCut(g);
        for (int i = 0; i < menu.layout().slots(); i++) {
            if (sketch && (i == 2 || i == 3)) continue;
            var slot = menu.getSlot(i);
            int x = slot.x, y = slot.y;
            boolean feed = i < menu.layout().inputs();
            boolean fitted = !furnace() || i != 4 || menu.value(4) != 0;
            boolean used = !feed || recipe != null && i < recipe.parts().size();
            int rim = !used || !fitted ? FRAME : !feed ? SIGNAL : furnace() && i == 2 ? PAINT : STEEL;
            g.fill(x - 2, y - 2, x + 18, y + 18, rim);
            g.fill(x - 1, y - 1, x + 17, y + 17, INK);
            g.fill(x, y, x + 16, y + 16, used && fitted ? 0xff596872 : FRAME);
            if (slot.hasItem()) continue;
            if (!used || !fitted) {
                g.fill(x + 4, y + 7, x + 12, y + 9, RECESS);
                continue;
            }
            if (!feed) {
                var result = product(i != menu.layout().inputs());
                if (!result.isEmpty()) ghost(g, result, x, y);
            } else if (recipe != null) {
                var part = recipe.parts().get(i);
                var examples = part.ingredient().getItems();
                if (examples.length > 0) {
                    int cycle = (int) (minecraft.level.getGameTime() / 30);
                    ghost(g, examples[Math.floorMod(cycle, examples.length)].copyWithCount(part.count()), x, y);
                }
            }
        }
        panel(g, 82, 61, 52, 14, INK, STEEL);
        int filled = MenuFields.scale(48, menu.value(1), menu.value(2));
        if (furnace()) {
            int hot = menu.value(1) * 5L >= menu.value(2) && active() ? 10 : Math.min(9, filled);
            g.fill(84, 64, 132, 72, FRAME);
            g.fill(84, 64, 84 + hot, 72, SIGNAL);
            if (filled > 10) g.fill(94, 64, 84 + filled, 72, PAINT);
            g.fill(93, 62, 94, 74, LIGHT);
        } else for (int i = 0; i < 48; i += 4)
            g.fill(84 + i, 64, 87 + i, 72, i < filled ? PAINT : FRAME);
        g.pose().popPose();
    }

    private void ghost(GuiGraphics g, ItemStack sample, int x, int y) {
        g.renderFakeItem(sample, x, y);
        g.pose().pushPose();
        g.pose().translate(0, 0, 110);
        g.fill(x, y, x + 16, y + 16, 0x85212c35);
        g.renderItemDecorations(font, sample, x, y);
        g.pose().popPose();
    }

    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        if (orders != null) MachinePanel.reading(g, font, title, 101, 9, 88, INK);
        else center(g, title, 91, 9, 109, INK);
        MachinePanel.reading(g, font, furnace() ? text("plan") : Component.translatable("machine.exora.ports"),
                167, 9, 34, LIGHT);
        var recipe = selected();
        var result = product(false);
        var heading = active() ? result.isEmpty() ? text("saved") : text("paid", result.getHoverName())
                : recipe == null ? text(choices.isEmpty() ? "no_recipe" : "missing")
                : snapshot() != null && snapshot().key().isEmpty() ? text("default", result.getHoverName())
                : result.getHoverName();
        if (orders != null) MachinePanel.reading(g, font, heading, 97, 28, 134, SIGNAL);
        else center(g, heading, 97, 28, 134, SIGNAL);
        int cost = active() ? menu.value(2) : recipe == null ? 0 : recipe.energy();
        String paid = active() ? menu.value(1) + "/" : "";
        MachinePanel.reading(g, font, Component.literal(paid + cost + " FE"), 109, 49, 58, LIGHT);
        center(g, Component.literal((MenuFields.scale(100, menu.value(1), cost)) + "%"), 108, 79, 51, SIGNAL);
        boolean sketch = showCut(recipe);
        for (int i = 0; i < menu.layout().slots(); i++) {
            if (sketch && i < 4 && i >= recipe.parts().size()) continue;
            var slot = menu.getSlot(i);
            String label = i < menu.layout().inputs() ? "0" + (i + 1) : i == menu.layout().inputs() ? "A" : "B";
            int x = furnace() || i == 4 ? slot.x + 8 : slot.x + 24;
            int y = furnace() || i == 4 ? 48 : slot.y + 4;
            if (furnace() && i < 3) {
                var feed = text(i == 0 ? "iron" : i == 1 ? "carbon" : "heat");
                MachinePanel.reading(g, font, feed, x, y, 21, i == 2 ? SIGNAL : LIGHT);
            } else center(g, Component.literal(label), x, y, 16, i < menu.layout().inputs() ? LIGHT : SIGNAL);
        }
        if (furnace()) {
            g.fill(10, 80, 51, 81, STEEL);
            g.fill(56, 80, 74, 81, PAINT);
            center(g, text("charge"), 31, 82, 42, LIGHT);
            MachinePanel.reading(g, font, text("burn_label"), 65, 82, 20, SIGNAL);
            center(g, text(menu.value(4) != 0 ? "capture" : "bypass"), 165, 81, 43, STEEL);
        }
        var status = Status.values()[menu.value(0)];
        Turning profile = Turning.profile(result);
        int lamp = menu.value(7) > 0 ? 0xff95ecbe : status == Status.COMPLETE ? LIGHT : SIGNAL;
        g.fill(11, 102, 16, 108, lamp);
        Component label = text(status.name().toLowerCase(Locale.ROOT), (menu.value(3) - 1) % 12 + 1);
        if (furnace() && status == Status.WORKING) label = text("firing");
        if (kind == FoundryKind.LATHE && active() && (status == Status.WORKING || status == Status.LIMITED)) {
            String phase = profile.phase((float) menu.value(1) / cost).name().toLowerCase(Locale.ROOT);
            label = text(phase);
        }
        if (orders != null) {
            if (active() && (status == Status.WORKING || status == Status.LIMITED))
                label = text("jig_" + AssemblyStroke.phase((float) menu.value(1) / cost).name().toLowerCase(Locale.ROOT));
            else if (status == Status.INPUT && recipe != null) {
                for (int i = 0; i < recipe.parts().size(); i++) {
                    var part = recipe.parts().get(i);
                    var stack = menu.getSlot(i).getItem();
                    if (part.matches(stack)) continue;
                    label = !stack.isEmpty() && !part.ingredient().test(stack) ? text("empty_feed", i+1)
                            : text("add_feed", part.count() - stack.getCount(), i+1);
                    break;
                }
            } else if (status == Status.PAUSED) label = text("lift_hold");
            else if (status == Status.NO_RECIPE) label = text("open_orders");
            else if (status == Status.NO_POWER) label = text("supply_fe");
            panel(g, 6, 198, 182, 26, INK, STEEL);
            var upcoming = recipe == null ? text("missing")
                    : text("next_lot", recipe.result().getCount(), recipe.result().getHoverName(), recipe.energy());
            MachinePanel.reading(g, font, upcoming, 97, 201, 172, SIGNAL);
            var report = ((AssemblyMenu) menu).report();
            var receipt = report != null && report.pickup().isPresent()
                    ? text("pickup", report.pickup().get().toString().substring(0, 4),
                            report.hand(), report.port(), report.count())
                    : text(active() ? "bench_owns" : "take_behind");
            MachinePanel.reading(g, font, receipt, 97, 212, 172, LIGHT);
        }
        MachinePanel.reading(g, font, label, 67, 101, 96, LIGHT);
        g.fill(118, 99, 119, 112, FRAME);
        center(g, Component.literal(menu.value(7) + "/" + kind.rate() + " FE/t"), 153, 101, 64, SIGNAL);
    }

    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        if (minecraft.level == null) return;
        if (orders != null) {
            orders.visible = picker == null;
            orders.active = !active() && ((AssemblyMenu) menu).selection() != null && menu.getCarried().isEmpty();
        }
        previous.visible = next.visible = picker == null && !planOpen && (choices.size() > 1 || selectedIndex() < 0);
        previous.active = next.active = !active() && !choices.isEmpty();
        super.render(g, x, y, partial);
        if (picker != null) {
            picker.render(g, x, y, partial);
            return;
        }
        if (planOpen) {
            diagram(g);
            return;
        }
        renderTooltip(g, x, y);
        var recipe = selected();
        if (orders != null && isHovering(6, 198, 182, 26, x, y)) {
            MachinePanel.tooltip(g, font, text("lot_help"), x, y);
        } else if (isHovering(148, 6, 39, 13, x, y)) {
            if (furnace()) MachinePanel.tooltip(g, font, text("layout"), x, y);
            else MachinePanel.tooltip(g, font, text(kind == FoundryKind.LATHE ? "lathe_route" : "route"), x, y);
        } else if (kind == FoundryKind.LATHE && (isHovering(82, 61, 52, 14, x, y)
                || isHovering(9, 69, 66, 21, x, y) && showCut(recipe))
                && Turning.profile(product(false)) != Turning.OTHER) {
            MachinePanel.tooltip(g, font, text(Turning.profile(product(false)) == Turning.AXLE ? "axle_pass" : "rod_pass"), x, y);
        } else if (furnace() && isHovering(82, 61, 52, 14, x, y)) {
            MachinePanel.tooltip(g, font, text("soak"), x, y);
        } else if (furnace() && isHovering(55, 46, 21, 41, x, y)) {
            MachinePanel.tooltip(g, font, text("burn"), x, y);
        } else if (isHovering(118, 95, 70, 21, x, y)) {
            MachinePanel.tooltip(g, font, text("draw", menu.value(6), kind.rate()), x, y);
        } else if (isHovering(29, 23, 136, 18, x, y)) {
            if (!active() && snapshot() != null && snapshot().key().isPresent() && recipe == null)
                MachinePanel.tooltip(g, font, text("missing_key", snapshot().key().get()), x, y);
            else MachinePanel.tooltip(g, font, text(active() ? "reserved" : "select"), x, y);
        } else if (hoveredSlot != null && !hoveredSlot.hasItem() && hoveredSlot.index < menu.layout().slots()) {
            int i = hoveredSlot.index;
            if (furnace() && i == 4) {
                MachinePanel.tooltip(g, font, text("recovery"), x, y);
            } else if (i >= menu.layout().inputs() && !product(false).isEmpty()) {
                g.renderTooltip(font, product(false), x, y);
            } else if (recipe != null && i < recipe.parts().size()) {
                var part = recipe.parts().get(i);
                var hints = part.examples().stream().limit(8).<Component>map(stack ->
                        Component.translatable("machine.exora.part", part.count(), stack.getHoverName())).toList();
                if (!hints.isEmpty()) g.renderComponentTooltip(font, hints, x, y);
            }
        }
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (picker != null) {
            if (picker.click(x, y, button)) picker = null;
            return true;
        }
        if (planOpen || furnace() && button == 0 && isHovering(148, 6, 39, 13, x, y)) {
            planOpen = !planOpen;
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (picker == null) return super.mouseScrolled(x, y, dx, dy);
        picker.move(-(int) Math.signum(dy));
        return true;
    }

    @Override public boolean charTyped(char ch, int modifiers) {
        if (picker == null) return super.charTyped(ch, modifiers);
        picker.type(ch, modifiers);
        return true;
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (picker != null) {
            if (picker.key(key, scan, modifiers)) picker = null;
            return true;
        }
        if (orders != null && key == GLFW.GLFW_KEY_F && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            browse();
            return true;
        }
        if (furnace() && (key == GLFW.GLFW_KEY_P || planOpen && key == GLFW.GLFW_KEY_ESCAPE)) {
            planOpen = !planOpen;
            return true;
        }
        return planOpen || super.keyPressed(key, scan, modifiers);
    }

    private void diagram(GuiGraphics g) {
        g.pose().pushPose();
        g.pose().translate(leftPos + 4, topPos + 22, 410);
        panel(g, 0, 0, 186, 160, RECESS, STEEL);
        int fault = menu.value(3);
        int missing = fault == 0 || fault == 25 ? -1 : (fault - 1) % 12 + 1;
        if (menu.value(0) == Status.REFIT.ordinal()) missing = FurnacePlan.SLAG;
        var plan = installation();
        if (plan == null) plan = new FurnacePlan(BlockPos.ZERO, Direction.NORTH, menu.value(4) == 1);
        for (int plane = 0; plane < 2; plane++) {
            center(g, text(plane == 0 ? "front" : "rear"), 48 + 90 * plane, 6, 86, LIGHT);
            for (int i = 0; i < 6; i++) {
                int number = 1 + plane * 6 + i;
                int x = 8 + 90 * plane + i % 3 * 28, y = i < 3 ? 48 : 18;
                panel(g, x, y, 25, 28, number == missing ? PAINT : FRAME, number == missing ? LIGHT : STEEL);
                g.renderFakeItem(plan.part(number).item(), x + 5, y + 2);
                center(g, Component.literal(Integer.toString(number)), x + 13, y + 18, 20, number == missing ? INK : LIGHT);
            }
        }
        int y = 81;
        for (var line : font.split(text("formation"), 174)) {
            g.drawString(font, line, 6, y, LIGHT, false);
            y += 9;
        }
        var prompt = missing > 0 ? text("cell", missing, plan.part(missing).item().getHoverName())
                : fault == 25 ? text("conflict") : text("close_plan");
        MachinePanel.reading(g, font, prompt, 93, 144, 172, SIGNAL);
        g.pose().popPose();
    }
}
