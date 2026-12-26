package exora.energy.client;

import exora.core.MachineMenu;
import exora.energy.BatteryBankEntity;
import exora.energy.FuseBoxEntity;
import exora.core.client.MachinePanel.Role;
import exora.core.client.MachinePanel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.capabilities.Capabilities;

public final class UtilityScreen extends ElectricalPanel<MachineMenu> {
    private final List<Control> controls = new ArrayList<>();
    private Button reset;
    private record Control(Button button, Supplier<Component> label) {}

    public UtilityScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 202);
        inventoryLabelX = 16;
        inventoryLabelY = 109;
    }

    @Override protected void init() {
        super.init();
        controls.clear();
        switch (menu.layout()) {
            case BANK -> {
                button(10, 90, 80, 0, this::bankAxis, "bank.reverse");
                button(94, 90, 88, 1, () -> label("bank.reserve", MachinePanel.number(menu.value(1))), "bank.reserve_hint");
                button(76, 71, 106, 2, () -> label(menu.value(2) == 0 ? "bank.charge" : "bank.drain"), "bank.mode_hint");
            }
            case DOCK -> {
                button(58, 70, 124, 0, () -> label(menu.value(0) == 0 ? "dock.charge" : "dock.supply"), "dock.mode_hint");
                button(58, 90, 124, 1, () -> label(menu.value(1) == 0 ? "dock.full_only" : "dock.partial"), "dock.hopper_hint");
            }
            case FUSE -> {
                button(57, 71, 70, 0, () -> label("fuse.threshold", menu.value(0)), "fuse.threshold_hint");
                button(130, 71, 52, 1, () -> label("fuse.delay", menu.value(1)), "fuse.delay_hint");
                reset = button(130, 90, 52, 2, () -> label("fuse.reset"), "fuse.reset_hint");
                button(57, 90, 70, 3, () -> label(menu.value(5) == 0 ? "fuse.left_in" : "fuse.right_in"), "fuse.side_hint");
            }
            default -> throw new IllegalArgumentException("Wrong menu for a Phase C utility");
        }
    }

    private Button button(int x, int y, int width, int id, Supplier<Component> text, String hint) {
        var button = addRenderableWidget(Button.builder(text.get(), clicked -> {
            if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id | observed(id) << 2);
        }).bounds(leftPos + x, topPos + y, width, 15).tooltip(Tooltip.create(label(hint))).build());
        button.setTooltipDelay(java.time.Duration.ofMillis(850));
        controls.add(new Control(button, text));
        return button;
    }

    private boolean industrial() {
        return menu.layout() == MachineMenu.Layout.BANK && menu.value(7) == 256
                || menu.layout() == MachineMenu.Layout.DOCK && menu.value(5) >= 64;
    }

    private int observed(int id) {
        return switch (menu.layout()) {
            case BANK -> switch (id) {
                case 0 -> menu.value(3);
                case 1 -> BatteryBankEntity.reserveSetting(menu.value(6), menu.value(1));
                default -> menu.value(2);
            };
            case FUSE -> switch (id) {
                case 0 -> FuseBoxEntity.limitSetting(menu.value(0));
                case 1 -> FuseBoxEntity.delaySetting(menu.value(1));
                case 2 -> 1;
                default -> menu.value(5);
            };
            default -> menu.value(id);
        };
    }

    @Override protected void instruments(GuiGraphics g) {
        if (industrial()) g.fill(4, 4, 128, 24, 0xff805027);
        g.fill(8, 42, 184, 107, SLATE);
        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.getSlot(i);
            if (i < menu.layout().slots()) {
                MachinePanel.slot(g, slot.x, slot.y, menu.layout() == MachineMenu.Layout.FUSE ? Role.FITTING : Role.SERVICE);
            } else {
                g.fill(slot.x - 1, slot.y - 1, slot.x + 16, slot.y + 16, EDGE);
                g.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0xffa3b7ae);
            }
        }
        if (ports) return;
        switch (menu.layout()) {
            case BANK -> {
                MachinePanel.gauge(g, 75, 56, 107, 10, menu.value(0), menu.value(6), LIVE);
                if (menu.value(1) > 0) MachinePanel.mark(g, 75, 56, 107, 10, menu.value(1), menu.value(6));
            }
            case DOCK -> {
                var storage = menu.getSlot(0).getItem().getCapability(Capabilities.EnergyStorage.ITEM);
                MachinePanel.gauge(g, 58, 56, 124, 10, storage == null ? 0 : storage.getEnergyStored(),
                        storage == null ? 0 : storage.getMaxEnergyStored(), LIVE);
            }
            case FUSE -> MachinePanel.gauge(g, 57, 56, 125, 10, menu.value(3), menu.value(1), MachinePanel.FAULT);
            default -> {}
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        line(g, playerInventoryTitle, 96, 109, 166, FAINT);
        if (ports) {
            g.drawWordWrap(font, routing(), 76, 46, 104, PAPER);
            return;
        }
        switch (menu.layout()) {
            case BANK -> {
                line(g, label(industrial() ? "bank.trays_ii" : "bank.cell_trays"), 41, 46, 59, PAPER);
                line(g, MachinePanel.energy(menu.value(0), menu.value(6)), 128, 45, 105, PAPER);
                line(g, MachinePanel.rate(menu.value(5), menu.value(7)), 41, 79, 58, LIVE);
            }
            case DOCK -> {
                var storage = menu.getSlot(0).getItem().getCapability(Capabilities.EnergyStorage.ITEM);
                line(g, MachinePanel.energy(storage == null ? 0 : storage.getEnergyStored(),
                        storage == null ? 0 : storage.getMaxEnergyStored()), 120, 45, 118, PAPER);
                line(g, label("dock.cradle"), 33, 77, 43, PAPER);
                line(g, MachinePanel.rate(menu.value(3), menu.value(6)), 33, 89, 44, LIVE);
                if (menu.value(6) < menu.value(5)) line(g, label("dock.socket", menu.value(5)), 33, 98, 44, GOLD);
            }
            case FUSE -> {
                line(g, label("fuse.timer", menu.value(3), menu.value(1)), 119, 45, 119, PAPER);
                line(g, label("fuse.cartridge"), 33, 46, 42, PAPER);
                line(g, label("fuse.load"), 33, 79, 43, FAINT);
                line(g, label(menu.value(2) > menu.value(0) ? "fuse.over" : "common.rate",
                        Math.min(menu.value(0), menu.value(2))), 33, 91, 44, GOLD);
            }
            default -> {}
        }
    }

    private Component bankAxis() { return label(menu.value(3) == 0 ? "bank.left_in" : "bank.right_in"); }

    @Override protected Component status() {
        return switch (menu.layout()) {
            case BANK -> menu.value(4) != 0 ? label("common.paused") : menu.value(5) > 0
                    ? label("bank.flow", menu.value(8), menu.value(9), menu.value(7) - menu.value(5)) : menu.value(0) == 0 ? label("bank.empty")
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
            case FUSE -> menu.value(4) == 2 ? label(menu.getSlot(0).hasItem() ? "fuse.refit" : "fuse.tripped") : menu.value(4) == 0 ? label("fuse.missing")
                    : menu.value(3) != 0 ? label("fuse.overload") : label(menu.value(6) == 0 ? "fuse.unpowered" : "fuse.armed");
            default -> Component.empty();
        };
    }

    @Override protected Component routing() {
        return label(switch (menu.layout()) {
            case BANK -> menu.value(3) == 0 ? "bank.map_left" : "bank.map_right";
            case DOCK -> menu.value(0) == 0 ? "dock.ports_charge" : "dock.ports_supply";
            default -> "fuse.ports";
        });
    }

    private static Component label(String key, Object... args) {
        return Component.translatable("utility.exora." + key, args);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        for (Control control : controls) {
            control.button().visible = !ports;
            control.button().setMessage(control.label().get());
        }
        if (reset != null) reset.active = menu.value(4) == 2 && menu.getSlot(0).hasItem();
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
