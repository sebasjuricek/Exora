package exora.industry.client;

import exora.core.MachineMenu;
import exora.industry.AssemblyMenu;
import exora.core.MenuFields;
import exora.core.client.MachinePanel;
import exora.industry.FoundryEntity.Status;
import exora.industry.FoundryKind;
import exora.industry.FoundryMachines;
import exora.industry.FoundryRecipe;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;

/** A numbered flow panel. The gauge is also the optional JEI hit area. */
public final class FoundryScreen extends AbstractContainerScreen<MachineMenu> {
    private static final int FRAME = 0xff363e45, STEEL = 0xff929da3, PAINT = 0xffe27532,
            SIGNAL = 0xffffab64, INK = 0xff111921, LIGHT = 0xffe1ebee, RECESS = 0xff202932;
    private final FoundryKind kind;
    private final FoundryRecipe.Selection recipes;
    private List<RecipeHolder<FoundryRecipe>> choices = List.of();
    private Button previous, next;

    public FoundryScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        kind = FoundryKind.from(menu.layout());
        recipes = new FoundryRecipe.Selection(kind);
        imageWidth = 194;
        imageHeight = 204;
    }

    public FoundryKind kind() { return kind; }
    private boolean furnace() { return kind == FoundryKind.FURNACE; }
    private boolean active() { return menu.value(2) > 0; }

    @Override protected void init() {
        super.init();
        refreshChoices();
        previous = button(10, "<", "previous", 0);
        next = button(167, ">", "next", 1);
    }

    @Override protected void containerTick() {
        super.containerTick();
        refreshChoices();
    }

    private void refreshChoices() {
        if (minecraft.level != null) choices = recipes.choicesFor(minecraft.level.getRecipeManager());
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
        for (int i = 0; i < menu.layout().slots(); i++) {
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
            if (recipe == null) continue;
            if (feed) {
                var part = recipe.parts().get(i);
                var examples = part.ingredient().getItems();
                if (examples.length > 0) {
                    int cycle = (int) (minecraft.level.getGameTime() / 30);
                    ghost(g, examples[Math.floorMod(cycle, examples.length)].copyWithCount(part.count()), x, y);
                }
            } else ghost(g, i == menu.layout().inputs() ? recipe.result() : recipe.secondary(), x, y);
        }
        panel(g, 82, 61, 52, 14, INK, STEEL);
        int filled = MenuFields.scale(48, menu.value(1), menu.value(2));
        for (int i = 0; i < 48; i += 4)
            g.fill(84 + i, 64, 87 + i, 72, i < filled ? (i < 8 && furnace() ? SIGNAL : PAINT) : FRAME);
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
        center(g, title, 91, 9, 109, INK);
        center(g, Component.translatable("machine.exora.ports"), 167, 9, 35, LIGHT);
        var recipe = selected();
        center(g, recipe == null ? text(active() ? "saved" : "no_recipe") : recipe.result().getHoverName(),
                97, 28, 134, SIGNAL);
        int cost = active() ? menu.value(2) : recipe == null ? 0 : recipe.energy();
        MachinePanel.reading(g, font, Component.literal(MachinePanel.number(cost) + " FE"), 108, 49, 60, LIGHT);
        center(g, Component.literal((MenuFields.scale(100, menu.value(1), cost)) + "%"), 108, 79, 51, SIGNAL);
        for (int i = 0; i < menu.layout().slots(); i++) {
            var slot = menu.getSlot(i);
            String label = i < menu.layout().inputs() ? "0" + (i + 1) : i == menu.layout().inputs() ? "A" : "B";
            int x = furnace() || i == 4 ? slot.x + 8 : slot.x + 26;
            int y = furnace() || i == 4 ? 48 : slot.y + 4;
            center(g, Component.literal(label), x, y, 16, i < menu.layout().inputs() ? LIGHT : SIGNAL);
        }
        if (furnace()) {
            center(g, text("heat"), 65, 81, 31, SIGNAL);
            center(g, text(menu.value(4) != 0 ? "capture" : "bypass"), 165, 81, 43, STEEL);
        }
        var status = Status.values()[menu.value(0)];
        int lamp = menu.value(7) > 0 ? 0xff95ecbe : status == Status.COMPLETE ? LIGHT : SIGNAL;
        g.fill(11, 102, 16, 108, lamp);
        Component label = text(status.name().toLowerCase(Locale.ROOT), (menu.value(3) - 1) % 12 + 1);
        g.drawString(font, font.substrByWidth(label, 96).getString(), 20, 101, LIGHT, false);
        g.fill(118, 99, 119, 112, FRAME);
        center(g, Component.literal(menu.value(7) + "/" + kind.rate() + " FE/t"), 153, 101, 64, SIGNAL);
    }

    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        if (minecraft.level == null) return;
        previous.visible = next.visible = choices.size() > 1 || selectedIndex() < 0;
        previous.active = next.active = !active() && !choices.isEmpty();
        super.render(g, x, y, partial);
        renderTooltip(g, x, y);
        var recipe = selected();
        if (isHovering(148, 6, 39, 13, x, y)) {
            if (furnace()) diagram(g);
            else MachinePanel.tooltip(g, font, text("route"), x, y);
        } else if (isHovering(118, 95, 70, 21, x, y)) {
            MachinePanel.tooltip(g, font, text("draw", menu.value(6), kind.rate()), x, y);
        } else if (isHovering(29, 23, 136, 18, x, y)) {
            MachinePanel.tooltip(g, font, text(active() ? "reserved" : "select"), x, y);
        } else if (hoveredSlot != null && !hoveredSlot.hasItem() && hoveredSlot.index < menu.layout().slots()) {
            int i = hoveredSlot.index;
            if (furnace() && i == 4) {
                MachinePanel.tooltip(g, font, text("recovery"), x, y);
            } else if (i >= menu.layout().inputs() && recipe != null) {
                g.renderTooltip(font, recipe.result(), x, y);
            } else if (recipe != null && i < recipe.parts().size()) {
                var part = recipe.parts().get(i);
                var hints = part.examples().stream().limit(8).<Component>map(stack ->
                        Component.translatable("machine.exora.part", part.count(), stack.getHoverName())).toList();
                if (!hints.isEmpty()) g.renderComponentTooltip(font, hints, x, y);
            }
        }
    }

    private void diagram(GuiGraphics g) {
        g.pose().pushPose();
        g.pose().translate(leftPos + 4, topPos + 22, 410);
        panel(g, 0, 0, 186, 129, RECESS, STEEL);
        int fault = menu.value(3);
        int missing = fault == 0 || fault == 25 ? -1 : (fault - 1) % 12 + 1;
        for (int plane = 0; plane < 2; plane++) {
            center(g, text(plane == 0 ? "front" : "rear"), 48 + 90 * plane, 6, 86, LIGHT);
            for (int i = 0; i < 6; i++) {
                int number = 1 + plane * 6 + i;
                int x = 8 + 90 * plane + i % 3 * 28, y = i < 3 ? 48 : 18;
                var block = switch (number) {
                    case 1 -> FoundryMachines.FUEL_HATCH.get();
                    case 2 -> FoundryMachines.FURNACE_CONTROLLER.get();
                    case 3 -> FoundryMachines.ITEM_PORT.get();
                    case 6 -> menu.value(4) == 1 ? FoundryMachines.ITEM_PORT.get() : FoundryMachines.REFRACTORY_CASING.get();
                    default -> FoundryMachines.REFRACTORY_CASING.get();
                };
                panel(g, x, y, 25, 28, number == missing ? PAINT : FRAME, number == missing ? LIGHT : STEEL);
                g.renderFakeItem(new ItemStack(block), x + 5, y + 2);
                center(g, Component.literal(Integer.toString(number)), x + 13, y + 18, 20, number == missing ? INK : LIGHT);
            }
        }
        int y = 81;
        for (var line : font.split(text("formation"), 174)) {
            g.drawString(font, line, 6, y, LIGHT, false);
            y += 9;
        }
        g.pose().popPose();
    }
}
