package exora.industry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Shared layout and registration data for the furnace, mill, and workbench. */
public enum ProcessingKind {
    ELECTRIC_FURNACE("electric_furnace", 1, new int[][] {{30, 55}}, 146, 55,
            67, 57, 58, 84, 122, 204, 4000, 20, false),
    WIRE_MILL("wire_mill", 1, new int[][] {{30, 55}}, 146, 55,
            67, 57, 58, 84, 122, 204, 4000, 16, false),
    ELECTRONICS_WORKBENCH("electronics_workbench", 4,
            new int[][] {{26, 44}, {48, 44}, {26, 66}, {48, 66}}, 146, 55,
            76, 57, 52, 94, 130, 212, 4000, 16, true);

    private final String id;
    private final int inputCount;
    private final int[][] inputPositions;
    private final int outputX;
    private final int outputY;
    private final int progressX;
    private final int progressY;
    private final int progressWidth;
    private final int energyY;
    private final int playerY;
    private final int imageHeight;
    private final int capacity;
    private final int rate;
    private final boolean selector;

    ProcessingKind(String id, int inputCount, int[][] inputPositions, int outputX, int outputY,
            int progressX, int progressY, int progressWidth, int energyY, int playerY, int imageHeight,
            int capacity, int rate, boolean selector) {
        this.id = id;
        this.inputCount = inputCount;
        this.inputPositions = inputPositions;
        this.outputX = outputX;
        this.outputY = outputY;
        this.progressX = progressX;
        this.progressY = progressY;
        this.progressWidth = progressWidth;
        this.energyY = energyY;
        this.playerY = playerY;
        this.imageHeight = imageHeight;
        this.capacity = capacity;
        this.rate = rate;
        this.selector = selector;
    }

    public int inputCount() { return inputCount; }
    public int[] inputPosition(int index) { return inputPositions[index]; }
    public int outputX() { return outputX; }
    public int outputY() { return outputY; }
    public int progressX() { return progressX; }
    public int progressY() { return progressY; }
    public int progressWidth() { return progressWidth; }
    public int energyY() { return energyY; }
    public int playerY() { return playerY; }
    public int imageHeight() { return imageHeight; }
    public int capacity() { return capacity; }
    public int rate() { return rate; }
    public boolean selector() { return selector; }
    public String id() { return id; }
    public String titleKey() { return "block.exora." + id; }

    public MenuType<ProcessingMenu> menu() {
        return switch (this) {
            case ELECTRIC_FURNACE -> ElectricalMachines.FURNACE_MENU.get();
            case WIRE_MILL -> ElectricalMachines.MILL_MENU.get();
            case ELECTRONICS_WORKBENCH -> ElectricalMachines.WORKBENCH_MENU.get();
        };
    }

    public BlockEntityType<?> entityType() {
        return switch (this) {
            case ELECTRIC_FURNACE -> ElectricalMachines.FURNACE_ENTITY.get();
            case WIRE_MILL -> ElectricalMachines.MILL_ENTITY.get();
            case ELECTRONICS_WORKBENCH -> ElectricalMachines.WORKBENCH_ENTITY.get();
        };
    }

    public Block block() {
        return switch (this) {
            case ELECTRIC_FURNACE -> ElectricalMachines.ELECTRIC_FURNACE.get();
            case WIRE_MILL -> ElectricalMachines.WIRE_MILL.get();
            case ELECTRONICS_WORKBENCH -> ElectricalMachines.ELECTRONICS_WORKBENCH.get();
        };
    }

    public BlockEntity createEntity(BlockPos pos, BlockState state) {
        return switch (this) {
            case ELECTRIC_FURNACE -> new ElectricFurnaceEntity(pos, state);
            case WIRE_MILL -> new WireMillEntity(pos, state);
            case ELECTRONICS_WORKBENCH -> new ElectronicsWorkbenchEntity(pos, state);
        };
    }
}
