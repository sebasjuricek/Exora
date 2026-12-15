package exora.energy.client;

import exora.core.Exora;
import exora.core.MachineMenu;
import exora.core.client.MachinePanel.Role;
import exora.core.client.MachinePanel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.capabilities.Capabilities;

public final class UtilityScreen extends AbstractContainerScreen<MachineMenu> {
    private static final ResourceLocation PANEL = ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "textures/gui/utility_panel.png");
    private static final int INK = 0xff32291f;
    private static final int CREAM = 0xfff6dfb9;
    private static final int WELL = 0xff212a2c;

    private final List<Control> controls = new ArrayList<>();
    private Button reset;
    private record Control(Button button, Supplier<Component> label) {}

    public UtilityScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 192;
        imageHeight = 202;
        inventoryLabelX = 16;
        inventoryLabelY = 109;
    }

    @Override protected void init() {
        super.init();
        controls.clear();
        switch (menu.layout()) {
            case BANK -> {
                button(12, 85, 80, 0, this::bankAxis, "bank.reverse");
                button(96, 85, 83, 1, () -> label("bank.reserve", MachinePanel.number(menu.value(1))), "bank.reserve_hint");
                button(80, 60, 99, 2, () -> label(menu.value(2) == 0 ? "bank.charge" : "bank.drain"), "bank.mode_hint");
            }
            case DOCK -> {
                button(57, 57, 122, 0, () -> label(menu.value(0) == 0 ? "dock.charge" : "dock.supply"), "dock.mode_hint");
                button(57, 79, 122, 1, () -> label(menu.value(1) == 0 ? "dock.full_only" : "dock.partial"), "dock.hopper_hint");
            }
            case FUSE -> {
                button(57, 51, 68, 0, () -> label("fuse.threshold", menu.value(0)), "fuse.threshold_hint");
                button(128, 51, 51, 1, () -> label("fuse.delay", menu.value(1)), "fuse.delay_hint");
                reset = button(128, 75, 51, 2, () -> label("fuse.reset"), "fuse.reset_hint");
                button(57, 75, 68, 3, () -> label(menu.value(5) == 0 ? "fuse.left_in" : "fuse.right_in"), "fuse.side_hint");
            }
            default -> throw new IllegalArgumentException("Wrong menu for a Phase C utility");
        }
    }

    private Button button(int x, int y, int width, int id, Supplier<Component> text, String hint) {
        var button = addRenderableWidget(Button.builder(text.get(), clicked -> {
            if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }).bounds(leftPos + x, topPos + y, width, 15).tooltip(Tooltip.create(label(hint))).build());
        controls.add(new Control(button, text));
        return button;
    }

    private boolean industrial() {
        return menu.layout() == MachineMenu.Layout.BANK && menu.value(7) == 256
                || menu.layout() == MachineMenu.Layout.DOCK && menu.value(5) >= 64;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(PANEL, leftPos, topPos, 0, 0, imageWidth, imageHeight, 192, 202);
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos, topPos, 0);
        if (industrial()) {
            MachinePanel.industrial(graphics);
            graphics.fill(11, 34, 181, 45, WELL);
        }
        for (int slot = 0; slot < menu.layout().slots(); slot++) {
            int x = menu.layout().x(slot), y = menu.layout().y(slot);
            MachinePanel.slot(graphics, x, y, menu.layout() == MachineMenu.Layout.FUSE ? Role.FITTING : Role.SERVICE);
        }
        switch (menu.layout()) {
            case BANK -> bankGauge(graphics);
            case DOCK -> {
                var storage = menu.getSlot(0).getItem().getCapability(Capabilities.EnergyStorage.ITEM);
                int stored = storage == null ? 0 : storage.getEnergyStored();
                int capacity = storage == null ? 0 : storage.getMaxEnergyStored();
                gauge(graphics, stored, capacity, 0, MachinePanel.ENERGY);
            }
            case FUSE -> gauge(graphics, menu.value(3), menu.value(1), 0, MachinePanel.FAULT);
            default -> {}
        }
        graphics.pose().popPose();
    }

    private void bankGauge(GuiGraphics graphics) {
        gauge(graphics, menu.value(0), menu.value(6), menu.value(1), MachinePanel.ENERGY);
    }

    private void gauge(GuiGraphics graphics, int value, int max, int threshold, int tint) {
        graphics.fill(12, 34, 180, 49, WELL);
        MachinePanel.gauge(graphics, 12, 44, 168, 5, value, max, tint);
        if (threshold > 0 && max > 0) MachinePanel.mark(graphics, 12, 44, 168, 5, threshold, max);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 15, 9, industrial() ? INK : CREAM, false);
        MachinePanel.ports(graphics, font);
        MachinePanel.status(graphics, font, status(), 23, statusColor());
        Component gauge;
        switch (menu.layout()) {
            case BANK -> {
                gauge = MachinePanel.energy(menu.value(0), menu.value(6));
                centered(graphics, label(industrial() ? "bank.trays_ii" : "bank.cell_trays"), 45, 49, INK);
                centered(graphics, MachinePanel.rate(menu.value(5), menu.value(7)), 128, 51, INK);
            }
            case DOCK -> {
                var storage = menu.getSlot(0).getItem().getCapability(Capabilities.EnergyStorage.ITEM);
                gauge = MachinePanel.energy(storage == null ? 0 : storage.getEnergyStored(),
                        storage == null ? 0 : storage.getMaxEnergyStored());
                centered(graphics, label("dock.cradle"), 34, 78, INK);
                int limit = menu.value(5);
                centered(graphics, menu.value(6) < limit ? label("dock.fitted", menu.value(3), menu.value(6), limit)
                        : MachinePanel.rate(menu.value(3), limit), 118, 97, INK);
            }
            case FUSE -> {
                gauge = label("fuse.timer", menu.value(3), menu.value(1));
                centered(graphics, label("fuse.cartridge"), 34, 79, INK);
                int demand = menu.value(2), threshold = menu.value(0);
                centered(graphics, demand > threshold ? label("fuse.over_demand", threshold) : label("fuse.demand", demand), 119, 94, INK);
            }
            default -> { return; }
        }
        MachinePanel.reading(graphics, font, gauge, 96, 36, 154, CREAM);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, INK, false);
    }

    private Component bankAxis() { return label(menu.value(3) == 0 ? "bank.left_in" : "bank.right_in"); }

    private Component status() {
        return switch (menu.layout()) {
            case BANK -> menu.value(4) != 0 ? label("common.paused") : menu.value(7) == 256 && menu.value(5) > 0
                    ? label("bank.flow", menu.value(8), menu.value(9), menu.value(7) - menu.value(5)) : menu.value(5) > 0
                    ? label("bank.exchange", menu.value(5)) : menu.value(0) == 0 ? label("bank.empty")
                    : menu.value(0) <= menu.value(1) ? label("bank.holding") : label("bank.idle");
            case DOCK -> {
                if (menu.value(2) != 0) yield label("common.paused");
                var storage = menu.getSlot(0).getItem().getCapability(Capabilities.EnergyStorage.ITEM);
                if (storage == null) yield label("dock.empty");
                if (menu.value(0) != 0) {
                    if (menu.value(4) == 0) yield label("dock.cannot_supply");
                    if (menu.value(3) > 0) yield label("dock.supplying", menu.value(3));
                    yield storage.getEnergyStored() == 0 ? label("dock.discharged") : label("dock.no_demand");
                }
                if (storage.getEnergyStored() == storage.getMaxEnergyStored()) yield label("dock.full");
                yield menu.value(3) > 0 ? label("dock.charging", menu.value(3)) : label("dock.ready");
            }
            case FUSE -> menu.value(4) == 2 ? label("fuse.tripped") : menu.value(4) == 0 ? label("fuse.missing")
                    : menu.value(3) != 0 ? label("fuse.overload") : label("fuse.armed");
            default -> Component.empty();
        };
    }

    private boolean dockFull() {
        var storage = menu.getSlot(0).getItem().getCapability(Capabilities.EnergyStorage.ITEM);
        return menu.value(0) == 0 && storage != null && storage.getEnergyStored() >= storage.getMaxEnergyStored();
    }

    private int statusColor() {
        return switch (menu.layout()) {
            case BANK -> menu.value(4) == 0 && menu.value(5) > 0 ? MachinePanel.LIVE : MachinePanel.CAUTION;
            case DOCK -> menu.value(2) == 0 && (menu.value(3) > 0 || dockFull()) ? MachinePanel.LIVE : MachinePanel.CAUTION;
            case FUSE -> menu.value(4) == 2 ? MachinePanel.FAULT
                    : menu.value(4) == 1 && menu.value(3) == 0 ? MachinePanel.LIVE : MachinePanel.CAUTION;
            default -> MachinePanel.CAUTION;
        };
    }

    private void centered(GuiGraphics graphics, Component text, int x, int y, int tint) {
        graphics.drawString(font, text, x - font.width(text) / 2, y, tint, false);
    }

    private static Component label(String key, Object... args) { return Component.translatable("utility.exora." + key, args); }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        for (Control control : controls) control.button().setMessage(control.label().get());
        if (reset != null) reset.active = menu.value(4) == 2 && menu.getSlot(0).hasItem();
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(151, 7, 30, 13, mouseX, mouseY)) {
            String key = switch (menu.layout()) {
                case BANK -> "bank.ports";
                case DOCK -> menu.value(0) == 0 ? "dock.ports_charge" : "dock.ports_supply";
                case FUSE -> "fuse.ports";
                default -> throw new IllegalStateException("Wrong menu for an electrical utility");
            };
            MachinePanel.tooltip(graphics, font, label(key), mouseX, mouseY);
        }
    }
}
