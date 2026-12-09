package exora.energy.client;

import exora.core.Exora;
import exora.core.MachineMenu;
import exora.core.client.MachinePanel;
import exora.core.client.MachinePanel.Role;
import exora.energy.BoilerEntity;
import exora.energy.SteamEngineEntity;
import exora.energy.SteamMachineEntity.Status;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class SteamScreen extends AbstractContainerScreen<MachineMenu> {
    private static final ResourceLocation FACEPLATE =
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "textures/gui/steam_panel.png");
    private static final int INK = 0xff2b2924;
    private static final int CREAM = 0xfff5e9d0;
    private Button vent;

    public SteamScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 192;
        imageHeight = 202;
        inventoryLabelX = 16;
        inventoryLabelY = 109;
    }

    @Override protected void init() {
        super.init();
        if (menu.layout() == MachineMenu.Layout.BOILER) {
            vent = addRenderableWidget(Button.builder(label("vent"), button -> {
                if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            }).bounds(leftPos + 13, topPos + 75, 45, 15).tooltip(Tooltip.create(label("vent_hint"))).build());
        }
    }

    @Override protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        graphics.blit(FACEPLATE, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 15, 9, CREAM, false);
        MachinePanel.ports(graphics, font);
        Status status = Status.values()[menu.value(0)];
        int lamp = switch (status) {
            case WORKING -> MachinePanel.LIVE;
            case OUTPUT_BLOCKED, STEAM_FULL, NO_COUPLING, NO_OUTLET -> MachinePanel.FAULT;
            default -> MachinePanel.CAUTION;
        };
        MachinePanel.status(graphics, font, label("status." + status.name().toLowerCase(Locale.ROOT)), 25, lamp);
        switch (menu.layout()) {
            case BOILER -> {
                graphics.drawString(font, label("fuel"), 23, 39, INK, false);
                MachinePanel.slot(graphics, 27, 54, Role.FUEL);
                gauge(graphics, "water", "volume", 62, 39, 56, 1, 2, MachinePanel.WATER);
                gauge(graphics, "steam", "volume", 126, 39, 56, 3, 4, MachinePanel.STEAM);
                gauge(graphics, "heat", "ticks", 62, 69, 120, 5, 6, MachinePanel.ENERGY);
                int generated = status == Status.WORKING ? BoilerEntity.STEAM_RATE : 0;
                text(graphics, label("steam_made", generated), 15, 98);
                text(graphics, label("steam_sent", menu.value(7)), 98, 98);
            }
            case ENGINE -> {
                gauge(graphics, "steam", "volume", 15, 40, 74, 1, 2, MachinePanel.STEAM);
                text(graphics, label("shaft_output"), 100, 40);
                text(graphics, MachinePanel.rate(menu.value(7), SteamEngineEntity.POWER), 100, 51);
                text(graphics, label("steam_drawn", menu.value(3)), 15, 75);
                text(graphics, label("engine_ports"), 15, 96);
            }
            case PUMP -> {
                gauge(graphics, "water", "volume", 15, 40, 74, 1, 2, MachinePanel.WATER);
                gauge(graphics, "power_buffer", "energy", 100, 40, 75, 3, 4, MachinePanel.ENERGY);
                text(graphics, label("pump_batch"), 15, 73);
                text(graphics, label("pump_intake", menu.value(5), menu.value(6)), 15, 85);
                text(graphics, label("pump_output", menu.value(7)), 112, 85);
                text(graphics, label("pump_ports"), 15, 98);
            }
            case WATER_TANK -> {
                gauge(graphics, "water", "volume", 15, 40, 162, 1, 2, MachinePanel.WATER);
                text(graphics, label("water_sent", menu.value(7)), 15, 75);
                text(graphics, label("water_tank_ports"), 15, 96);
            }
            default -> throw new IllegalStateException("Unknown steam panel");
        }
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, INK, false);
    }

    private void gauge(GuiGraphics graphics, String name, String unit, int x, int y, int width,
            int amountIndex, int capacityIndex, int color) {
        int amount = menu.value(amountIndex);
        int capacity = menu.value(capacityIndex);
        Component readout = unit.equals("energy") ? MachinePanel.energy(amount, capacity)
                : label(unit, MachinePanel.number(amount), MachinePanel.number(capacity));
        text(graphics, label(name), x, y);
        MachinePanel.gauge(graphics, x, y + 10, width, 7, amount, capacity, color);
        text(graphics, readout, x, y + 19);
    }

    private void text(GuiGraphics graphics, Component message, int x, int y) {
        graphics.drawString(font, message, x, y, INK, false);
    }

    private static Component label(String key, Object... arguments) {
        return Component.translatable("steam.exora." + key, arguments);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        if (vent != null) vent.active = menu.value(3) > 0;
        super.render(graphics, mouseX, mouseY, partial);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(151, 7, 30, 13, mouseX, mouseY)) {
            Component ports = label(switch (menu.layout()) {
                case BOILER -> "boiler_ports";
                case ENGINE -> "engine_ports_hint";
                case PUMP -> "pump_ports_hint";
                case WATER_TANK -> "water_tank_ports_hint";
                default -> throw new IllegalStateException("Unknown steam panel");
            });
            MachinePanel.tooltip(graphics, font, ports, mouseX, mouseY);
        }
    }
}
