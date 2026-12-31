package exora.industry;

import exora.materials.FoundryMaterials;
import net.minecraft.world.item.ItemStack;

/** Normalized paid travel, in sixteenths of a block. The tool approaches from the aisle. */
public enum Turning {
    RODS, AXLE, OTHER;

    public static Turning profile(ItemStack result) {
        if (result.is(FoundryMaterials.STEEL_ROD)) return RODS;
        if (result.is(FoundryMaterials.DRIVEN_AXLE)) return AXLE;
        return OTHER;
    }

    public enum Phase { APPROACH, SIZE, PART, SHOULDER, CLEAR, WITHDRAW, RETURN }

    public Phase phase(float t) {
        if (t < .12F) return Phase.APPROACH;
        if (t >= .88F) return Phase.RETURN;
        if (t >= .78F) return Phase.WITHDRAW;
        if (this == AXLE) return t < .32F || t >= .58F ? Phase.SHOULDER : Phase.CLEAR;
        if (this == RODS && t >= .54F) return t < .68F ? Phase.CLEAR : Phase.PART;
        return Phase.SIZE;
    }

    private static float ramp(float t, float start, float end) {
        return Math.clamp((t - start) / (end - start), 0, 1);
    }

    public record Pose(float feed, float plunge, float turn, float wheel, float progress, Phase phase) {
        public boolean contact() {
            return phase == Phase.SIZE || phase == Phase.SHOULDER || phase == Phase.PART && progress >= .72F;
        }
    }

    public Pose pose(float progress, boolean animate) {
        float t = Math.clamp(progress, 0, 1);
        float feed, plunge = 1.5F * (ramp(t, 0, .12F) - ramp(t, .78F, .88F));
        if (this == AXLE) {
            // Two bearing lands. Back out before crossing the raised central boss.
            feed = 1.625F * ramp(t, .12F, .32F) + 2.75F * ramp(t, .4F, .5F)
                    + 1.625F * ramp(t, .58F, .78F);
            plunge -= 1.5F * (ramp(t, .32F, .4F) - ramp(t, .5F, .58F));
        } else if (this == RODS) {
            // Size the whole length, clear the shoulder, then part at the supported midpoint.
            feed = 6 * ramp(t, .12F, .54F) - 3 * ramp(t, .6F, .68F);
            plunge -= 1.5F * (ramp(t, .54F, .6F) - ramp(t, .68F, .72F));
            plunge += .75F * (ramp(t, .72F, .78F) - ramp(t, .78F, .88F));
        } else {
            feed = 6 * ramp(t, .12F, .78F);
        }
        feed *= 1 - ramp(t, .88F, 1);
        return new Pose(feed, plunge, animate ? -360 * (this == AXLE ? 6 : 4) * t : 0,
                animate ? feed * 60 : 0, t, phase(t));
    }
}
