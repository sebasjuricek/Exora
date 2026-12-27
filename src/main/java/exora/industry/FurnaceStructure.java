package exora.industry;

import static exora.core.LoadedBlocks.loadedState;
import static exora.industry.FoundryMachines.ITEM_PORT;
import static exora.industry.FurnacePlan.SLAG;

import exora.core.Exora;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;

/** Numbered cells read left to right from outside, bottom first, front plane before back. */
@EventBusSubscriber(modid = Exora.MOD_ID)
final class FurnaceStructure {
    static final int UNLOADED = FurnacePlan.SIZE, CONFLICT = 25;
    private static final Map<ServerLevel, Revision> REVISIONS = new WeakHashMap<>();
    private static final class Revision { long value; }

    private final BlockPos origin;
    private Direction front;
    private Revision revision;
    private long checked = -1;
    private long retryAt;
    private int fault;
    private boolean recovery;

    FurnaceStructure(BlockPos origin) { this.origin = origin; }

    static void invalidate(Level level) {
        if (level instanceof ServerLevel server) {
            Revision revision = REVISIONS.get(server);
            if (revision != null) revision.value++;
        }
    }

    @SubscribeEvent public static void load(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel server) invalidate(server);
    }

    @SubscribeEvent public static void unload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel server) invalidate(server);
    }

    int check(ServerLevel level, Direction facing) {
        if (revision == null) revision = REVISIONS.computeIfAbsent(level, ignored -> new Revision());
        // Chunk load events can precede publication through getChunkNow.
        if (front != facing || checked != revision.value
                || (fault > UNLOADED && fault < CONFLICT && level.getGameTime() >= retryAt)) {
            front = facing;
            checked = revision.value;
            var plan = new FurnacePlan(origin, front, false);
            fault = plan.firstFault(level);
            retryAt = level.getGameTime() + 20;
            if (fault == 0 && plan.conflicts(level) != 0) fault = CONFLICT;
            recovery = fault == 0 && loadedState(level, plan.pos(SLAG)).is(ITEM_PORT.get());
        }
        return fault;
    }

    boolean recovery() { return recovery; }
}
