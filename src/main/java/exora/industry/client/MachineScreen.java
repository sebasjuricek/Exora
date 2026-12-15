package exora.industry.client;

import exora.core.Exora;
import exora.core.MachineMenu;
import exora.core.client.MachinePanel.Role;
import exora.core.client.MachinePanel;
import exora.energy.CoalGeneratorEntity;
import exora.industry.ElectricPressEntity;
import exora.industry.ProductionRecipe;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final ResourceLocation FACEPLATE = ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "textures/gui/production_panel.png");
    private static final int INK = 0xff28241f;
    private static final int LINEN = 0xfff4e4c6;
    private static final int WELL = 0xff282929;
    private static final int COPPER = 0xffd88f53;
    private static final int GREEN = 0xff9bd797;

    private Button back;
    private Button forward;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 192;
        imageHeight = 202;
        inventoryLabelX = 16;
        inventoryLabelY = 109;
    }

    @Override protected void init() {
        super.init();
        if (menu.layout() != MachineMenu.Layout.BENCH) return;
        back = recipeButton(14, "‹", "previous", 0);
        forward = recipeButton(161, "›", "next", 1);
    }

    private Button recipeButton(int x, String arrow, String name, int action) {
        return addRenderableWidget(Button.builder(Component.literal(arrow), button -> {
            if (minecraft.gameMode != null && menu.value(5) >= 0)
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, menu.value(5) * 2 + action);
        }).bounds(leftPos + x, topPos + 33, 17, 15)
                .tooltip(Tooltip.create(label("machine.exora." + name))).build());
    }

    private ProductionRecipe selected() {
        if (minecraft.level == null || menu.layout() != MachineMenu.Layout.BENCH) return null;
        int index = menu.value(5);
        if (index < 0) return null;
        var choices = ProductionRecipe.workbenchRecipes(minecraft.level.getRecipeManager());
        return index < choices.size() ? choices.get(index).value() : null;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(FACEPLATE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 192, 202);
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos, topPos, 0);
        if (menu.layout() == MachineMenu.Layout.METER) {
            renderMeter(graphics);
        } else {
            renderTray(graphics);
            renderReadout(graphics);
        }
        graphics.pose().popPose();
    }

    private void renderTray(GuiGraphics graphics) {
        for (int i = 0; i < menu.layout().slots(); i++) {
            int x = menu.layout().x(i);
            int y = menu.layout().y(i);
            MachinePanel.slot(graphics, x, y, slotRole(i));
        }
        var recipe = selected();
        if (recipe != null) {
            for (int i = 0; i < recipe.parts().size(); i++) {
                if (menu.getSlot(i).hasItem()) continue;
                var examples = recipe.parts().get(i).examples();
                if (examples.isEmpty()) continue;
                int cycle = minecraft.level == null ? 0 : (int) (minecraft.level.getGameTime() / 30);
                var sample = examples.get(Math.floorMod(cycle, examples.size()));
                int x = menu.layout().x(i);
                int y = menu.layout().y(i);
                graphics.renderFakeItem(sample, x, y);
                graphics.pose().pushPose();
                graphics.pose().translate(0, 0, 110);
                graphics.fill(x, y, x + 16, y + 16, 0x62ddceb4);
                graphics.renderItemDecorations(font, sample, x, y);
                graphics.pose().popPose();
            }
        }
        boolean assembly = menu.layout() == MachineMenu.Layout.BENCH;
        int start = assembly ? 109 : 61;
        int end = menu.layout() == MachineMenu.Layout.CRUSHER ? 121 : 133;
        MachinePanel.gauge(graphics, start, 56, end - start, 11, menu.value(1), menu.value(2),
                active() ? MachinePanel.LIVE : COPPER);
        graphics.fill(end, 58, end + 2, 65, WELL);
        graphics.fill(end + 2, 60, end + 4, 63, WELL);
    }

    private void renderReadout(GuiGraphics graphics) {
        MachinePanel.gauge(graphics, 19, 94, 154, 6, menu.value(3), menu.value(4), MachinePanel.ENERGY);
    }

    private boolean industrial() {
        return menu.layout() == MachineMenu.Layout.METER && menu.value(8) == exora.energy.LocalPowerGrid.INDUSTRIAL_RATE;
    }

    private void renderMeter(GuiGraphics graphics) {
        if (industrial()) MachinePanel.industrial(graphics);
        graphics.fill(11, 34, 181, 102, industrial() ? 0xffccdbdf : 0xffc7b795);
        for (int line = 1; line < 4; line++) graphics.hLine(109, 177, 33 + 17 * line, industrial() ? 0xff929da3 : 0xffae9c7d);
        int left = 15, top = 35, right = 103, bottom = 102;
        graphics.fill(left, top, right, bottom, industrial() ? 0xff596773 : 0xff533d2f);
        graphics.fill(left + 2, top + 2, right - 2, bottom - 2, WELL);
        int x = 59, y = 75;
        for (int i = 0; i <= 16; i++) {
            double theta = Math.PI + i * Math.PI / 16.0;
            int tx = x + (int) Math.round(33 * Math.cos(theta));
            int ty = y + (int) Math.round(30 * Math.sin(theta));
            graphics.fill(tx, ty, tx + (i % 4 == 0 ? 2 : 1), ty + (i % 4 == 0 ? 3 : 2), i % 4 == 0 ? LINEN : 0xffaea287);
        }
        double angle = Math.PI + Math.PI * Math.min(1.0, (double) menu.value(0) / Math.max(1, menu.value(5)));
        for (int i = 0; i < 30; i++) {
            int tx = x + (int) Math.round(i * Math.cos(angle));
            int ty = y + (int) Math.round(i * 0.88 * Math.sin(angle));
            graphics.fill(tx, ty, tx + 2, ty + 2, menu.value(0) > 0 ? (industrial() ? 0xffffab64 : GREEN) : COPPER);
        }
        graphics.fill(x - 2, y - 2, x + 4, y + 4, 0xffad7958);
        centered(graphics, label("meter.exora.current", menu.value(0)), x, 86, LINEN);
        meterLine(graphics, "meter.exora.average", label("meter.exora.average_value", menu.value(1) / 10, menu.value(1) % 10), 36);
        meterLine(graphics, "meter.exora.last", label("meter.exora.last_value", menu.value(2), direction(menu.value(3))), 53);
        meterLine(graphics, industrial() ? "meter.exora.peak_20" : "meter.exora.peak", label("meter.exora.current", menu.value(4)), 70);
        meterLine(graphics, "meter.exora.line_limit", label("meter.exora.current", menu.value(5)), 87);
    }

    private void meterLine(GuiGraphics graphics, String name, Component value, int y) {
        graphics.drawString(font, label(name), 111, y, 0xff574332, false);
        graphics.drawString(font, value, 111, y + 8, INK, false);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 15, 9, industrial() ? INK : LINEN, false);
        MachinePanel.ports(graphics, font);
        MachinePanel.status(graphics, font, status(), 22, active() ? MachinePanel.LIVE : MachinePanel.CAUTION);
        if (menu.layout() != MachineMenu.Layout.METER) {
            if (menu.layout() == MachineMenu.Layout.BENCH) {
                var recipe = selected();
                Component result = recipe == null ? label("machine.exora.no_recipe")
                        : recipe.service() ? label("equipment.exora.service") : recipe.result().getHoverName();
                centered(graphics, result, 96, 37, INK);
            } else {
                centered(graphics, label(switch (menu.layout()) {
                    case GENERATOR -> "machine.exora.coal";
                    case CRUSHER -> "steam.exora.ore_input";
                    default -> "machine.exora.feed";
                }), 38, 39, INK);
            }
            if (menu.layout() == MachineMenu.Layout.CRUSHER) {
                centered(graphics, label("steam.exora.ore_output"), 140, 39, INK);
                centered(graphics, label("steam.exora.stone_output"), 165, 73, INK);
            } else {
                centered(graphics, label(menu.layout() == MachineMenu.Layout.GENERATOR ? "machine.exora.ash" : "machine.exora.output"), 154, 73, INK);
            }
            if (menu.layout() == MachineMenu.Layout.GENERATOR)
                centered(graphics, label("machine.exora.burn", MachinePanel.number(menu.value(1))), 96, 41, INK);
            else if (menu.value(2) > 0) {
                int x = menu.layout() == MachineMenu.Layout.BENCH ? 64 : 96;
                int y = menu.layout() == MachineMenu.Layout.BENCH || menu.layout() == MachineMenu.Layout.CRUSHER ? 73 : 39;
                MachinePanel.reading(graphics, font, MachinePanel.energy(menu.value(1), menu.value(2)), x, y, 96, INK);
            }
            graphics.drawString(font, MachinePanel.energy(menu.value(3), menu.value(4)), 19, 84, LINEN, false);
            Component rate = menu.layout() == MachineMenu.Layout.GENERATOR
                    ? MachinePanel.rate(menu.value(5), CoalGeneratorEntity.RATE)
                    : MachinePanel.rate(menu.value(7), menu.value(4));
            graphics.drawString(font, rate, 173 - font.width(rate), 84, LINEN, false);
        }
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, INK, false);
    }

    private boolean active() {
        return switch (menu.layout()) {
            case GENERATOR -> menu.value(0) == CoalGeneratorEntity.Condition.BURNING.ordinal();
            case METER -> menu.value(0) > 0;
            default -> menu.value(7) > 0;
        };
    }

    private Component status() {
        return switch (menu.layout()) {
            case METER -> menu.value(6) != 0 ? label("meter.exora.limit_fault") : active()
                    ? label("meter.exora.live", direction(menu.value(7))) : label("meter.exora.idle");
            case GENERATOR -> label("generator.exora." + CoalGeneratorEntity.Condition.values()[menu.value(0)].name().toLowerCase(Locale.ROOT));
            default -> label("production.exora." + ElectricPressEntity.Condition.values()[menu.value(0)].name().toLowerCase(Locale.ROOT));
        };
    }

    private static Component direction(int direction) {
        return label(direction < 0 ? "meter.exora.left" : direction > 0 ? "meter.exora.right" : "meter.exora.both");
    }

    private void centered(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x - font.width(text) / 2, y, color, false);
    }

    private static Component label(String key, Object... arguments) { return Component.translatable(key, arguments); }

    private Role slotRole(int index) {
        return switch (menu.layout()) {
            case GENERATOR -> index == 0 ? Role.FUEL : Role.BYPRODUCT;
            case CRUSHER -> index == 0 ? Role.INPUT : index == 1 ? Role.OUTPUT : Role.BYPRODUCT;
            default -> index < menu.layout().inputs() ? Role.INPUT : Role.OUTPUT;
        };
    }

    private Component ports() {
        return label(switch (menu.layout()) {
            case GENERATOR -> "machine.exora.ports_generator";
            case METER -> "machine.exora.ports_meter";
            default -> "machine.exora.ports_consumer";
        });
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (back != null) back.active = forward.active = menu.value(6) == 0 && selected() != null;
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(151, 7, 30, 13, mouseX, mouseY)) {
            MachinePanel.tooltip(graphics, font, ports(), mouseX, mouseY);
        } else if (menu.layout() != MachineMenu.Layout.METER && isHovering(19, 84, 154, 16, mouseX, mouseY)) {
            Component hint = label(menu.layout() == MachineMenu.Layout.GENERATOR
                    ? "machine.exora.export_hint" : "machine.exora.consume_hint");
            MachinePanel.tooltip(graphics, font, hint, mouseX, mouseY);
        } else if (menu.layout() == MachineMenu.Layout.BENCH) {
            renderBenchTooltip(graphics, mouseX, mouseY);
        } else if (hoveredSlot != null && !hoveredSlot.hasItem() && hoveredSlot.index < menu.layout().slots()) {
            String key = slotRole(hoveredSlot.index).name().toLowerCase(Locale.ROOT);
            graphics.renderTooltip(font, label("machine.exora.slot." + key), mouseX, mouseY);
        }
    }

    private void renderBenchTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        var recipe = selected();
        if (recipe == null) return;
        if (hoveredSlot != null && !hoveredSlot.hasItem() && hoveredSlot.index < 4) {
            int index = hoveredSlot.index;
            if (index >= recipe.parts().size()) {
                graphics.renderTooltip(font, label("machine.exora.unused"), mouseX, mouseY);
            } else if (recipe.service() && index == 0) {
                graphics.renderTooltip(font, label("equipment.exora.worn_input"), mouseX, mouseY);
            } else {
                var part = recipe.parts().get(index);
                List<Component> possible = part.examples().stream()
                        .map(stack -> label("machine.exora.part", part.count(), stack.getHoverName())).limit(8).toList();
                if (!possible.isEmpty()) graphics.renderComponentTooltip(font, possible, mouseX, mouseY);
            }
        }
        if (mouseX >= leftPos + 33 && mouseX < leftPos + 159 && mouseY >= topPos + 33 && mouseY < topPos + 49) {
            Component text = menu.value(6) == 0 ? label("machine.exora.total_cost", recipe.energy()) : label("machine.exora.job_locked");
            graphics.renderTooltip(font, text, mouseX, mouseY);
        }
    }
}
