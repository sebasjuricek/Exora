package exora.industry;

import exora.materials.FoundryMaterials;
import net.minecraft.world.item.ItemStack;

/** Contact points on the A1 meshes at half width/depth and 40% height, in sixteenths.
 * The parked driver is at (12, 9.375, 10.625). The table surface is y=6. */
public enum AssemblyStroke {
    FRAME(.75F, 4.875F, 11.125F, 10.625F, 8.2F, 8.2F),
    ACTUATOR(.25F, 5.25F, 8.75F, 7.5F, 8.4F, 8.4F),
    CONTROL(.75F, 7, 9.75F, 7.5F, 7.9F, 7.2F),
    DRIVE(.25F, 7.75F, 9.75F, 7.5F, 9, 9),
    MOUNT(.75F, 5.5F, 10.5F, 7.5F, 8.25F, 8.25F);

    private final float travel, left, right, depth, first, second;

    AssemblyStroke(float travel, float left, float right, float depth, float first, float second) {
        this.travel = travel;
        this.left = left;
        this.right = right;
        this.depth = depth;
        this.first = first;
        this.second = second;
    }

    public static AssemblyStroke forResult(ItemStack result) {
        if (result.is(FoundryMaterials.STEEL_FRAME)) return FRAME;
        if (result.is(FoundryMaterials.LINEAR_ACTUATOR)) return ACTUATOR;
        if (result.is(FoundryMaterials.CONTROL_ASSEMBLY)) return CONTROL;
        if (result.is(FoundryMaterials.DRIVETRAIN_ASSEMBLY)) return DRIVE;
        return MOUNT;
    }

    public ItemStack sample() {
        return switch (this) {
            case FRAME -> FoundryMaterials.STEEL_FRAME.toStack();
            case ACTUATOR -> FoundryMaterials.LINEAR_ACTUATOR.toStack();
            case CONTROL -> FoundryMaterials.CONTROL_ASSEMBLY.toStack();
            case DRIVE -> FoundryMaterials.DRIVETRAIN_ASSEMBLY.toStack();
            case MOUNT -> ItemStack.EMPTY;
        };
    }

    public enum Phase { LOCATE, LOCK, FASTEN, TRAVERSE, RELEASE }

    public static Phase phase(float t) {
        if (t < .12F) return Phase.LOCATE;
        if (t < .24F) return Phase.LOCK;
        if (t < .37F || t >= .65F && t < .78F) return Phase.FASTEN;
        return t < .86F ? Phase.TRAVERSE : Phase.RELEASE;
    }

    private static float ramp(float t, float from, float to) {
        return Math.clamp((t - from) / (to - from), 0, 1);
    }

    public record Pose(float jaw, float x, float z, float down, float angle) {}

    public Pose pose(float t, boolean spin) {
        float seat = ramp(t, 0, .12F) - ramp(t, .88F, 1);
        float head = ramp(t, .04F, .16F) - ramp(t, .86F, .98F);
        float joint = left + (right - left) * ramp(t, .45F, .57F);
        float down = (9.375F - first) * (ramp(t, .16F, .24F) - ramp(t, .37F, .45F))
                + (9.375F - second) * (ramp(t, .57F, .65F) - ramp(t, .78F, .86F));
        float angle = spin ? 360 * (ramp(t, .24F, .37F) + ramp(t, .65F, .78F)) : 0;
        return new Pose(seat * travel, head * (joint - 12), head * (depth - 10.625F), down, angle);
    }
}
