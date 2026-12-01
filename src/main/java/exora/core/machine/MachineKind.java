package exora.core.machine;

import java.util.List;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * One entry per machine panel. The kind carries the slot layout, the panel size and the gauge
 * positions so the server menu and the client screen agree without a per-machine screen class.
 *
 * <p>Coordinates are relative to the panel origin. The player inventory starts at
 * {@link #inventoryY()} and the panel is tall enough to hold it.</p>
 */
public final class MachineKind {
    public record SlotSpec(int x, int y, boolean output) {}

    private final String id;
    private final int width;
    private final int inventoryY;
    private final List<SlotSpec> slots;
    private final int progressX;
    private final int progressY;
    private final int progressWidth;
    private final int energyX;
    private final int energyY;
    private final int energyHeight;
    private DeferredHolder<MenuType<?>, MenuType<MachineMenu>> menuHolder;

    private MachineKind(Builder builder) {
        this.id = builder.id;
        this.width = builder.width;
        this.inventoryY = builder.inventoryY;
        this.slots = List.copyOf(builder.slots);
        this.progressX = builder.progressX;
        this.progressY = builder.progressY;
        this.progressWidth = builder.progressWidth;
        this.energyX = builder.energyX;
        this.energyY = builder.energyY;
        this.energyHeight = builder.energyHeight;
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public String id() {
        return id;
    }

    public int width() {
        return width;
    }

    public int inventoryY() {
        return inventoryY;
    }

    /** The panel is the machine area plus the three player rows, the hotbar and a margin. */
    public int height() {
        return inventoryY + 82;
    }

    public List<SlotSpec> slots() {
        return slots;
    }

    public int slotCount() {
        return slots.size();
    }

    public boolean isOutput(int slot) {
        return slot >= 0 && slot < slots.size() && slots.get(slot).output();
    }

    public int progressX() {
        return progressX;
    }

    public int progressY() {
        return progressY;
    }

    public int progressWidth() {
        return progressWidth;
    }

    public boolean hasProgressBar() {
        return progressWidth > 0;
    }

    public int energyX() {
        return energyX;
    }

    public int energyY() {
        return energyY;
    }

    public int energyHeight() {
        return energyHeight;
    }

    public boolean hasEnergyGauge() {
        return energyHeight > 0;
    }

    public String titleKey() {
        return "container.exora." + id;
    }

    public MenuType<MachineMenu> menuType() {
        return menuHolder.get();
    }

    void bindMenuType(DeferredHolder<MenuType<?>, MenuType<MachineMenu>> holder) {
        this.menuHolder = holder;
    }

    @Override
    public String toString() {
        return id;
    }

    /** Fluent layout helper; only the values a machine actually uses need to be set. */
    public static final class Builder {
        private final String id;
        private int width = 192;
        private int inventoryY = 120;
        private final List<SlotSpec> slots = new java.util.ArrayList<>();
        private int progressX = 66;
        private int progressY = 46;
        private int progressWidth = 58;
        private int energyX = 8;
        private int energyY = 22;
        private int energyHeight = 0;

        private Builder(String id) {
            this.id = id;
        }

        public Builder width(int width) {
            this.width = width;
            return this;
        }

        public Builder inventoryY(int inventoryY) {
            this.inventoryY = inventoryY;
            return this;
        }

        public Builder slot(int x, int y) {
            slots.add(new SlotSpec(x, y, false));
            return this;
        }

        public Builder output(int x, int y) {
            slots.add(new SlotSpec(x, y, true));
            return this;
        }

        public Builder progress(int x, int y, int width) {
            this.progressX = x;
            this.progressY = y;
            this.progressWidth = width;
            return this;
        }

        public Builder energyGauge(int x, int y, int height) {
            this.energyX = x;
            this.energyY = y;
            this.energyHeight = height;
            return this;
        }

        public MachineKind build() {
            return new MachineKind(this);
        }
    }
}
