package exora.energy.client;

import exora.core.Exora;
import exora.core.MachineMenu;
import exora.energy.BatteryBankEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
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
    private static final int GREEN = 0xff9cdda2;
    private static final int AMBER = 0xffe4a45d;
    private static final int RED = 0xffe2957f;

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
                button(12, 85, 80, 0, this::bankAxis);
                button(96, 85, 83, 1, () -> label("bank.reserve", menu.value(1)));
                button(80, 60, 99, 2, () -> label(menu.value(2) == 0 ? "bank.charge" : "bank.drain"));
            }
            case DOCK -> {
                button(57, 57, 122, 0, () -> label(menu.value(0) == 0 ? "dock.charge" : "dock.supply"));
                button(57, 79, 122, 1, () -> label(menu.value(1) == 0 ? "dock.full_only" : "dock.partial"));
            }
            case FUSE -> {
                button(57, 51, 68, 0, () -> label("fuse.threshold", menu.value(0)));
                button(128, 51, 51, 1, () -> label("fuse.delay", menu.value(1)));
                reset = button(128, 75, 51, 2, () -> label("fuse.reset"));
                button(57, 75, 68, 3, () -> label(menu.value(5) == 0 ? "fuse.left_in" : "fuse.right_in"));
            }
            default -> throw new IllegalArgumentException("Wrong menu for a Phase C utility");
        }
    }

    private Button button(int x, int y, int width, int id, Supplier<Component> text) {
        var button = addRenderableWidget(Button.builder(text.get(), clicked -> {
            if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }).bounds(leftPos + x, topPos + y, width, 15).build());
        controls.add(new Control(button, text));
        return button;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(PANEL, leftPos, topPos, 0, 0, imageWidth, imageHeight, 192, 202);
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos, topPos, 0);
        for (int slot = 0; slot < menu.layout().slots(); slot++) {
            int x = menu.layout().x(slot), y = menu.layout().y(slot);
            graphics.fill(x - 3, y - 3, x + 19, y + 19, 0xff77573f);
            graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xff242d2c);
            graphics.fill(x, y, x + 16, y + 16, 0xffa4a99a);
            graphics.hLine(x - 1, x + 17, y + 17, 0xffd4b997);
        }
        switch (menu.layout()) {
            case BANK -> bankGauge(graphics);
            case DOCK -> {
                var storage = menu.getSlot(0).getItem().getCapability(Capabilities.EnergyStorage.ITEM);
                int stored = storage == null ? 0 : storage.getEnergyStored();
                int capacity = storage == null ? 0 : storage.getMaxEnergyStored();
                gauge(graphics, 12, 35, 168, stored, capacity, -1, menu.value(0) == 0 ? GREEN : AMBER);
            }
            case FUSE -> gauge(graphics, 12, 35, 168, menu.value(3), menu.value(1), -1, RED);
            default -> {}
        }
        graphics.pose().popPose();
    }

    private void bankGauge(GuiGraphics graphics) {
        gauge(graphics, 12, 35, 168, menu.value(0), BatteryBankEntity.CAPACITY, menu.value(1), GREEN);
    }

    private void gauge(GuiGraphics graphics, int x, int y, int width, int value, int max, int threshold, int tint) {
        graphics.fill(x, y, x + width, y + 13, 0xff74513a);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 12, WELL);
        int track = width - 6;
        int filled = max < 1 ? 0 : (int) (Math.clamp((long) value, 0, max) * track / max);
        graphics.fill(x + 3, y + 10, x + 3 + filled, y + 12, tint);
        for (int offset = 14; offset < track; offset += 14)
            graphics.vLine(x + 3 + offset, y + 10, y + 11, WELL);
        if (threshold > 0 && max > 0) {
            int mark = x + 3 + threshold * track / max;
            graphics.fill(mark - 1, y + 8, mark + 1, y + 12, AMBER);
        }
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 15, 9, CREAM, false);
        graphics.fill(13, 24, 19, 29, statusColor());
        graphics.drawString(font, status(), 24, 23, INK, false);
        Component gauge;
        switch (menu.layout()) {
            case BANK -> {
                gauge = label("common.energy", menu.value(0), BatteryBankEntity.CAPACITY);
                centered(graphics, label("bank.cell_trays"), 45, 48, INK);
                centered(graphics, label("common.rate", BatteryBankEntity.RATE), 128, 49, INK);
            }
            case DOCK -> {
                var storage = menu.getSlot(0).getItem().getCapability(Capabilities.EnergyStorage.ITEM);
                gauge = label("common.energy", storage == null ? 0 : storage.getEnergyStored(),
                        storage == null ? 0 : storage.getMaxEnergyStored());
                centered(graphics, label("dock.cradle"), 34, 78, INK);
            }
            case FUSE -> {
                gauge = label("fuse.timer", menu.value(3), menu.value(1));
                centered(graphics, label("fuse.cartridge"), 34, 79, INK);
                int demand = menu.value(2), threshold = menu.value(0);
                centered(graphics, demand > threshold ? label("fuse.over_demand", threshold) : label("fuse.demand", demand), 119, 94, INK);
            }
            default -> { return; }
        }
        centered(graphics, gauge, 96, 37, CREAM);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, INK, false);
    }

    private Component bankAxis() { return label(menu.value(3) == 0 ? "bank.left_in" : "bank.right_in"); }

    private Component status() {
        return switch (menu.layout()) {
            case BANK -> menu.value(4) != 0 ? label("common.paused") : menu.value(5) > 0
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
            case BANK -> menu.value(4) == 0 && menu.value(5) > 0 ? 0xff4a804f : 0xff9b672f;
            case DOCK -> menu.value(2) == 0 && (menu.value(3) > 0 || dockFull()) ? 0xff4a804f : 0xff9b672f;
            case FUSE -> menu.value(4) == 2 ? 0xff933c2a : menu.value(4) == 1 && menu.value(3) == 0 ? 0xff4a804f : 0xff9b672f;
            default -> 0xff9b672f;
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
    }
}
