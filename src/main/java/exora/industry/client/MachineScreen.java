package exora.industry.client;

import exora.equipment.EngineerEquipment;
import exora.core.MachineMenu;
import exora.core.client.MachinePanel.Role;
import exora.core.client.MachinePanel;
import exora.energy.CoalGeneratorEntity;
import exora.energy.client.ElectricalPanel;
import exora.industry.ElectricPressEntity;
import exora.industry.ProductionRecipe;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class MachineScreen extends ElectricalPanel<MachineMenu> {
    private Button back;
    private Button forward;
    private ProductionRecipe selected;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 202);
        inventoryLabelX = 16;
        inventoryLabelY = 109;
    }

    @Override protected void init() {
        super.init();
        if (menu.layout() != MachineMenu.Layout.BENCH) return;
        back = recipeButton(4, "<", "previous", 0);
        forward = recipeButton(165, ">", "next", 1);
    }

    private Button recipeButton(int x, String arrow, String name, int action) {
        return addRenderableWidget(Button.builder(Component.literal(arrow), button -> {
            if (minecraft.gameMode != null && menu.value(5) >= 0)
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, menu.value(5) * 2 + action);
        }).bounds(leftPos + x, topPos + 52, 15, 17)
                .tooltip(Tooltip.create(label("machine.exora." + name))).build());
    }

    @Override protected void instruments(GuiGraphics g) {
        if (industrial()) g.fill(4, 4, 128, 24, 0xff805027);
        for (int i = menu.layout().slots(); i < menu.slots.size(); i++) {
            var slot = menu.getSlot(i);
            g.fill(slot.x - 1, slot.y - 1, slot.x + 16, slot.y + 16, EDGE);
            g.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0xffa3b7ae);
        }
        if (menu.layout() == MachineMenu.Layout.METER) {
            if (!ports) renderMeter(g);
        } else {
            renderTray(g);
            if (!ports) renderReadout(g);
        }
    }

    private void renderTray(GuiGraphics graphics) {
        for (int i = 0; i < menu.layout().slots(); i++) {
            int x = menu.layout().x(i);
            int y = menu.layout().y(i);
            MachinePanel.slot(graphics, x, y, slotRole(i));
        }
        var recipe = selected;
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
                active() ? LIVE : GOLD);
        graphics.fill(end, 58, end + 2, 65, FAINT);
        graphics.fill(end + 2, 60, end + 4, 63, FAINT);
    }

    private void renderReadout(GuiGraphics graphics) {
        MachinePanel.gauge(graphics, 19, 94, 154, 6, menu.value(3), menu.value(4), MachinePanel.ENERGY);
    }

    private boolean industrial() {
        return menu.layout() == MachineMenu.Layout.METER && menu.value(8) == exora.energy.LocalPowerGrid.INDUSTRIAL_RATE;
    }

    private void renderMeter(GuiGraphics graphics) {
        graphics.fill(9, 42, 183, 106, INK);
        int x = 53, y = 78;
        for (int i = 0; i <= 16; i++) {
            double theta = Math.PI + i * Math.PI / 16.0;
            int tx = x + (int) Math.round(32 * Math.cos(theta));
            int ty = y + (int) Math.round(29 * Math.sin(theta));
            graphics.fill(tx, ty, tx + (i % 4 == 0 ? 2 : 1), ty + (i % 4 == 0 ? 3 : 2), i % 4 == 0 ? PAPER : 0xffaea287);
        }
        double angle = Math.PI + Math.PI * Math.min(1.0, (double) menu.value(0) / Math.max(1, menu.value(5)));
        for (int i = 0; i < 30; i++) {
            int tx = x + (int) Math.round(i * Math.cos(angle));
            int ty = y + (int) Math.round(i * 0.88 * Math.sin(angle));
            graphics.fill(tx, ty, tx + 2, ty + 2, menu.value(0) > 0 ? (industrial() ? 0xffffab64 : LIVE) : GOLD);
        }
        graphics.fill(x - 2, y - 2, x + 4, y + 4, 0xffad7958);
        line(graphics, label("meter.exora.line_rate", menu.value(0), menu.value(5)), x, 85, 84, PAPER);
        int load = menu.value(0) * 100 / Math.max(1, menu.value(5));
        line(graphics, label("meter.exora.load", load), x, 95, 80, GOLD);
        meterLine(graphics, "meter.exora.average", label("meter.exora.average_value", menu.value(1) / 10, menu.value(1) % 10), 44);
        meterLine(graphics, "meter.exora.last", label("meter.exora.last_value", menu.value(2), direction(menu.value(3))), 65);
        meterLine(graphics, industrial() ? "meter.exora.peak_20" : "meter.exora.peak", label("meter.exora.current", menu.value(4)), 86);
    }

    private void meterLine(GuiGraphics graphics, String name, Component value, int y) {
        line(graphics, label(name), 139, y, 80, FAINT);
        line(graphics, value, 139, y + 10, 80, PAPER);
    }

    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, FAINT, false);
        if (ports) {
            int y = 74;
            for (var part : routing().getString().split("\n")) {
                line(g, Component.literal(part), 96, y, 172, PAPER);
                y += 11;
            }
            return;
        }
        if (menu.layout() == MachineMenu.Layout.METER) return;
        if (menu.layout() == MachineMenu.Layout.BENCH) {
            var recipe = selected;
            Component result = recipe == null ? label(menu.value(5) < 0 ? "machine.exora.no_recipe" : "machine.exora.removed")
                    : recipe.service() ? label("equipment.exora.service") : label("machine.exora.part",
                            recipe.result().getCount(), recipe.result().getHoverName());
            if (recipe != null && recipe.service() && menu.value(6) == 0) {
                var piece = menu.getSlot(0).getItem();
                if (EngineerEquipment.serviceable(piece))
                    result = label("equipment.exora.preview", EngineerEquipment.wear(piece),
                            EngineerEquipment.charge(piece));
            }
            line(g, result, 96, 42, 164, PAPER);
            if (recipe != null && menu.value(6) == 0) {
                int ready = 0;
                for (int i = 0; i < recipe.parts().size(); i++)
                    if (recipe.parts().get(i).matches(menu.getSlot(i).getItem())) ready++;
                line(g, label("machine.exora.parts", ready, recipe.parts().size(), recipe.energy()), 96, 73, 172, FAINT);
            }
        } else {
            boolean fuel = menu.layout() == MachineMenu.Layout.GENERATOR;
            boolean crusher = menu.layout() == MachineMenu.Layout.CRUSHER;
            line(g, label(fuel ? "machine.exora.coal" : crusher ? "steam.exora.ore_input" : "machine.exora.feed"),
                    38, 42, 55, PAPER);
            line(g, label(fuel ? "machine.exora.ash" : crusher ? "steam.exora.ore_output" : "machine.exora.output"),
                    154, 42, 58, PAPER);
            if (crusher) line(g, label("steam.exora.stone_output"), 164, 73, 39, FAINT);
            if (fuel) line(g, label("machine.exora.burn", menu.value(1)), 96, 73, 134, GOLD);
        }
        boolean generator = menu.layout() == MachineMenu.Layout.GENERATOR;
        if (!generator && menu.value(2) > 0)
            line(g, MachinePanel.energy(menu.value(1), menu.value(2)), 89, 73, 106, GOLD);
        line(g, MachinePanel.energy(menu.value(3), menu.value(4)), 52, 84, 85, PAPER);
        Component rate = generator ? MachinePanel.rate(menu.value(5), CoalGeneratorEntity.RATE)
                : MachinePanel.rate(menu.value(7), menu.value(4));
        line(g, rate, 139, 84, 82, active() ? LIVE : FAINT);
    }

    private boolean active() {
        return switch (menu.layout()) {
            case GENERATOR -> menu.value(0) == CoalGeneratorEntity.Condition.BURNING.ordinal();
            case METER -> menu.value(0) > 0;
            default -> menu.value(7) > 0;
        };
    }

    @Override protected Component status() {
        if (menu.layout() == MachineMenu.Layout.CRUSHER && menu.value(5) != 0
                && menu.value(0) == ElectricPressEntity.Condition.BLOCKED.ordinal())
            return label("steam.exora.clear_" + menu.value(5));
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

    private static Component label(String key, Object... arguments) { return Component.translatable(key, arguments); }

    private Role slotRole(int index) {
        return switch (menu.layout()) {
            case GENERATOR -> index == 0 ? Role.FUEL : Role.BYPRODUCT;
            case CRUSHER -> index == 0 ? Role.INPUT : index == 1 ? Role.OUTPUT : Role.BYPRODUCT;
            default -> index < menu.layout().inputs() ? Role.INPUT : Role.OUTPUT;
        };
    }

    @Override protected Component routing() {
        return label(switch (menu.layout()) {
            case GENERATOR -> "machine.exora.ports_generator";
            case METER -> "machine.exora.ports_meter";
            case CRUSHER -> "steam.exora.crusher_ports";
            default -> "machine.exora.ports_consumer";
        });
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (back != null) {
            var choices = ProductionRecipe.workbenchRecipes(minecraft.level.getRecipeManager());
            int index = menu.value(5);
            selected = index >= 0 && index < choices.size() ? choices.get(index).value() : null;
            back.active = forward.active = menu.value(6) == 0 && !choices.isEmpty()
                    && (choices.size() > 1 || index == choices.size());
        }
        super.render(graphics, mouseX, mouseY, partialTick);
        if (!ports && menu.layout() != MachineMenu.Layout.METER && isHovering(19, 84, 154, 16, mouseX, mouseY)) {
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
        var recipe = selected;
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
        if (!ports && mouseX >= leftPos + 33 && mouseX < leftPos + 159 && mouseY >= topPos + 41 && mouseY < topPos + 51) {
            Component text = menu.value(6) == 0 ? label("machine.exora.total_cost", recipe.energy()) : label("machine.exora.job_locked");
            graphics.renderTooltip(font, text, mouseX, mouseY);
        }
    }
}
