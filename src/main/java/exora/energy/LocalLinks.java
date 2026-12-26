package exora.energy;

import exora.core.Exora;
import exora.core.LoadedBlocks;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = Exora.MOD_ID)
public final class LocalLinks {
    static final int REACH = 8;
    private static final int ATTEMPTS = 24;
    private static final Map<ServerLevel, LinkedHashSet<BlockPos>> QUEUES = new WeakHashMap<>();

    private LocalLinks() {}

    static void enqueue(ServerLevel level, BlockPos pos) {
        QUEUES.computeIfAbsent(level, ignored -> new LinkedHashSet<>()).add(pos.immutable());
    }

    @SubscribeEvent
    public static void run(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var queue = QUEUES.get(level);
        if (queue == null) return;
        int attempts = Math.min(queue.size(), ATTEMPTS);
        for (int i = 0; i < attempts; i++) {
            BlockPos pos = queue.removeFirst();
            if (ChestAccess.active(level, pos) && level.getBlockEntity(pos) instanceof LocalStockEntity source)
                source.dispatch(level);
        }
    }

    /** A unique path has exactly one continuation at every step. Refuse forks,
     * rings, unobserved boundaries and any extra arm at the far clip. */
    static LocalStockEntity other(ServerLevel level, LocalStockEntity start, Player player) {
        BlockPos previous = null, pos = start.getBlockPos();
        for (int step = 0; step <= REACH + 1; step++) {
            if (!ChestAccess.active(level, pos) || !level.mayInteract(player, pos)) return null;
            var state = level.getBlockState(pos);
            boolean clip = state.is(UtilityBlocks.CLIP.get());
            if (!clip && !state.is(UtilityBlocks.LINK.get())) return null;
            BlockPos next = null;
            for (var side : Direction.values()) {
                if (clip && state.getValue(LocalStockBlock.FACING) == side.getOpposite()) continue;
                var adjacent = pos.relative(side);
                if (adjacent.equals(previous)) continue;
                var candidate = LoadedBlocks.loadedState(level, adjacent);
                if (candidate == null) return null;
                if (!ItemLinkBlock.connects(candidate, side)) continue;
                if (next != null) return null;
                next = adjacent;
            }
            if (clip && step > 0) {
                return step > 1 && next == null && level.getBlockEntity(pos) instanceof LocalStockEntity end
                        && end != start && !end.isRemoved() ? end : null;
            }
            if (next == null) return null;
            previous = pos;
            pos = next;
        }
        return null;
    }
}
