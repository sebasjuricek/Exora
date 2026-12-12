package exora.industry;

import exora.core.MachineMenu;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;

public enum FoundryKind implements StringRepresentable {
    FURNACE("furnace_controller", "steelmaking", 24, MachineMenu.Layout.STEELWORKS),
    LATHE("power_lathe", "turning", 48, MachineMenu.Layout.LATHE),
    BENCH("assembly_bench", "mechanized_assembly", 48, MachineMenu.Layout.ASSEMBLY);

    static final com.mojang.serialization.Codec<FoundryKind> CODEC = StringRepresentable.fromEnum(FoundryKind::values);
    private final String name;
    final String process;
    private final int rate;
    final MachineMenu.Layout layout;

    FoundryKind(String name, String process, int rate, MachineMenu.Layout layout) {
        this.name = name;
        this.process = process;
        this.rate = rate;
        this.layout = layout;
    }

    @Override public String getSerializedName() { return name; }
    public int rate() { return rate; }
    public RecipeType<FoundryRecipe> type() { return FoundryMachines.TYPES.get(this).get(); }
    public Block block() {
        return switch (this) {
            case FURNACE -> FoundryMachines.FURNACE_CONTROLLER.get();
            case LATHE -> FoundryMachines.POWER_LATHE.get();
            case BENCH -> FoundryMachines.ASSEMBLY_BENCH.get();
        };
    }

    public static FoundryKind from(MachineMenu.Layout layout) {
        return switch (layout) {
            case STEELWORKS -> FURNACE;
            case LATHE -> LATHE;
            case ASSEMBLY -> BENCH;
            default -> throw new IllegalArgumentException("Unrecognized foundry layout " + layout);
        };
    }
}
