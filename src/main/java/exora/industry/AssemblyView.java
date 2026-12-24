package exora.industry;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/** Read-only observation. The revision covers recipe selection, not every tick of work. */
public record AssemblyView(UUID instance, long revision, Optional<ResourceLocation> recipe,
        Direction front, FoundryEntity.Status status, int spent, int cost, int buffer, int draw, int batches) {
    public enum Port { INPUT, PRODUCT }
    public enum Remedy { CHOOSE_RECIPE, SUPPLY_PARTS, CLEAR_OUTPUT, SUPPLY_POWER, RELEASE_HOLD, NONE }

    public Port port(Direction face) {
        return port(front, face);
    }

    static Port port(Direction front, Direction face) {
        return face == Direction.DOWN || face == front.getOpposite() ? Port.PRODUCT : Port.INPUT;
    }

    public Remedy remedy() {
        return switch (status) {
            case NO_RECIPE -> Remedy.CHOOSE_RECIPE;
            case INPUT -> Remedy.SUPPLY_PARTS;
            case OUTPUT, COMPLETE -> Remedy.CLEAR_OUTPUT;
            case NO_POWER, LIMITED -> Remedy.SUPPLY_POWER;
            case PAUSED -> Remedy.RELEASE_HOLD;
            default -> Remedy.NONE;
        };
    }
}
