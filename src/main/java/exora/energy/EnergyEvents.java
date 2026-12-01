package exora.energy;

import exora.core.Exora;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Drives the conductor index once per server tick and releases it when a dimension unloads.
 * Nothing here runs on the client.
 */
@EventBusSubscriber(modid = Exora.MOD_ID)
public final class EnergyEvents {
    private EnergyEvents() {}

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        for (ServerLevel level : event.getServer().getAllLevels()) {
            CableNetworks.of(level).tick();
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel server) CableNetworks.forget(server);
    }
}
