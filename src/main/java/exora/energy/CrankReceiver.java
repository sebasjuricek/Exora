package exora.energy;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * A block entity that accepts work from an adjacent hand crank.
 */
public interface CrankReceiver {
    /**
     * @return whether the crank mounted on {@code port} can drive this receiver.
     */
    boolean acceptsCrank(Direction port);

    boolean crank(Direction port, Player operator);

    Component status();

    default Component status(Player player) { return status(); }
}
