package exora.energy.client;

import exora.core.MachineMenu;
import exora.core.client.MachinePanel;
import exora.energy.BoilerEntity;
import exora.energy.SteamEngineEntity;
import exora.energy.SteamMachineEntity.Status;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class SteamScreen extends ElectricalPanel<MachineMenu> {
    private Button vent;
    private int confirm;

    public SteamScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 202);
    }

    @Override protected void init() {
        super.init();
        confirm = 0;
        if (menu.layout() == MachineMenu.Layout.BOILER) {
            vent = addRenderableWidget(Button.builder(label("vent"), button -> {
                if (minecraft.gameMode == null) return;
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, confirm > 0 ? 0 : 1);
                confirm = confirm > 0 ? 0 : 55;
            }).bounds(leftPos + 8, topPos + 78, 49, 19).tooltip(Tooltip.create(label("vent_hint"))).build());
        }
    }

    @Override protected void containerTick() {
        super.containerTick();
        if (confirm > 0) confirm--;
    }

    public boolean showingPorts() { return ports; }

    @Override protected Component status() {
        if (confirm > 0) return label("discard", menu.value(3));
        return label("status." + Status.values()[menu.value(0)].name().toLowerCase(Locale.ROOT));
    }

    @Override protected Component routing() {
        return label(switch (menu.layout()) {
            case BOILER -> "boiler_ports";
            case ENGINE -> "engine_ports_hint";
            case PUMP -> "pump_ports_hint";
            case WATER_TANK -> "water_tank_ports_hint";
            default -> throw new IllegalStateException("Unknown steam panel");
        });
    }

    @Override protected void instruments(GuiGraphics g) {
        for (int i = menu.layout().slots(); i < menu.slots.size(); i++) {
            var slot = menu.getSlot(i);
            g.fill(slot.x - 1, slot.y - 1, slot.x + 16, slot.y + 16, EDGE);
            g.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0xffa3b7ae);
        }
        if (vent != null) MachinePanel.slot(g, 27, 54, MachinePanel.Role.FUEL);
        g.fill(vent != null ? 59 : 8, 42, 184, 106, INK);
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        g.drawString(font, playerInventoryTitle, 16, 109, FAINT, false);
        if (vent != null) line(g, label("fuel"), 35, 42, 48, PAPER);
        if (ports) {
            int y = 47;
            for (String part : routing().getString().split("\n")) {
                line(g, Component.literal(part), vent != null ? 121 : 96, y, vent != null ? 121 : 166, PAPER);
                y += 12;
            }
            return;
        }
        switch (menu.layout()) {
            case BOILER -> {
                gauge(g, "water", 62, 45, 57, 1, 2, MachinePanel.WATER);
                gauge(g, "steam", 124, 45, 57, 3, 4, MachinePanel.STEAM);
                line(g, label("heat_ticks", menu.value(5), menu.value(6)), 121, 76, 117, GOLD);
                MachinePanel.gauge(g, 62, 86, 119, 6, menu.value(5), menu.value(6), MachinePanel.ENERGY);
                int made = menu.value(0) == Status.WORKING.ordinal() ? BoilerEntity.STEAM_RATE : 0;
                line(g, label("exchange", made, menu.value(7)), 121, 95, 118, PAPER);
            }
            case ENGINE -> {
                gauge(g, "steam", 14, 46, 78, 1, 2, MachinePanel.STEAM);
                line(g, label("shaft_output"), 138, 46, 80, PAPER);
                MachinePanel.gauge(g, 99, 56, 78, 7, menu.value(7), SteamEngineEntity.POWER, LIVE);
                line(g, MachinePanel.rate(menu.value(7), SteamEngineEntity.POWER), 138, 66, 78, LIVE);
                line(g, label("steam_drawn", menu.value(3)), 96, 82, 162, PAPER);
                line(g, label("credit", menu.value(4)), 96, 94, 162, FAINT);
            }
            case PUMP -> {
                gauge(g, "water", 14, 46, 78, 1, 2, MachinePanel.WATER);
                gauge(g, "power_buffer", 99, 46, 78, 3, 4, MachinePanel.ENERGY);
                line(g, label("pump_batch"), 96, 81, 160, GOLD);
                line(g, label("pump_intake", menu.value(5), menu.value(6)), 58, 94, 94, PAPER);
                line(g, label("pump_output", menu.value(7)), 141, 94, 74, LIVE);
            }
            case WATER_TANK -> {
                gauge(g, "water", 15, 46, 162, 1, 2, MachinePanel.WATER);
                for (int i = 1; i < 8; i++) g.fill(16+20*i,56,17+20*i,63,0xff253437);
                line(g, label("buckets", menu.value(1)/1000), 54, 81, 78, GOLD);
                line(g, label("water_sent", menu.value(7)), 136, 81, 80, PAPER);
                line(g, label("water_tank_ports"), 96, 94, 162, FAINT);
            }
            default -> throw new IllegalStateException("Unknown steam panel");
        }
    }

    private void gauge(GuiGraphics g, String key, int x, int y, int width, int index, int maximum, int color) {
        int amount = menu.value(index), capacity = menu.value(maximum);
        line(g, label(key), x + width / 2, y, width, PAPER);
        MachinePanel.gauge(g, x, y + 10, width, 7, amount, capacity, color);
        line(g, color == MachinePanel.ENERGY ? MachinePanel.energy(amount, capacity)
                : label("volume", amount, capacity), x + width / 2, y + 20, width, FAINT);
    }

    private static Component label(String key, Object... arguments) {
        return Component.translatable("steam.exora." + key, arguments);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        if (vent != null) {
            vent.active = menu.value(3) > 0 && !ports;
            if (!vent.active) confirm = 0;
            vent.setMessage(label(confirm > 0 ? "confirm" : "vent"));
        }
        super.render(g, mx, my, partial);
    }
}
