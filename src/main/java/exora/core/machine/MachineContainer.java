package exora.core.machine;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The server-side view a machine offers to its menu. A container that implements this contract can
 * be opened by the shared {@link MachineMenu} without a machine-specific menu or screen.
 */
public interface MachineContainer extends Container {
    MachineKind kind();

    /** @return whether {@code stack} may be placed in {@code slot} by a player or a hopper. */
    boolean canPlaceIn(int slot, ItemStack stack);

    int energyStored();

    int energyCapacity();

    /** @return the work already accepted for the current job. */
    int progress();

    /** @return the work the current job needs, or zero when no job is active. */
    int required();

    MachineStatus status();

    /** @return whether the machine holds a reservation a player may take back. */
    default boolean canCancel() {
        return false;
    }

    /** Returns the reserved stock of the current job to a player; a no-op with no job. */
    default void cancel(Player player) {}

    /** Server-side handling of a panel button; unknown ids are ignored. */
    default void runAction(Player player, int id) {}
}
