package exora.industry;

import exora.core.LoadedBlocks;
import exora.core.Exora;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import exora.industry.FieldBlock.Kind;
import exora.industry.WorksSection.Role;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import static exora.industry.FieldBlock.FACING;
import static exora.industry.WorksSection.ROLE;

/** Reversible part addresses, derived once per facing. No ticking section entities or inventory proxies. */
@EventBusSubscriber(modid = Exora.MOD_ID)
final class FieldPlan {
    // Values contain only immutable coordinates and plan state. They cannot retain a level.
    private static final Map<ServerLevel, Map<Long, Set<FieldPlan>>> INDEX = new WeakHashMap<>();
    private final Set<Long> chunks = new HashSet<>();
    private boolean indexed, dirty = true, conflict;
    private long checkAt;

    static void changed(ServerLevel level, long chunk) {
        var index = INDEX.get(level);
        if (index != null && index.containsKey(chunk))
            for (var plan : index.get(chunk)) plan.dirty = true;
    }

    @SubscribeEvent
    public static void loaded(ChunkEvent.Load e) {
        if (e.getLevel() instanceof ServerLevel l) changed(l, e.getChunk().getPos().toLong());
    }
    @SubscribeEvent
    public static void unloaded(ChunkEvent.Unload e) {
        if (e.getLevel() instanceof ServerLevel l) changed(l, e.getChunk().getPos().toLong());
    }

    void detach(ServerLevel level) {
        if (!indexed) return;
        var index = INDEX.get(level);
        for (long chunk : chunks) {
            var plans = index.get(chunk);
            plans.remove(this);
            if (plans.isEmpty())
                index.remove(chunk);
            else
                changed(level, chunk);
        }
        indexed = false;
        dirty = true;
    }

    private boolean complete(ServerLevel level) {
        for (var c : cells)
            if (!c.role.matches(LoadedBlocks.loadedState(level, c.pos), facing)) return false;
        return true;
    }

    private boolean overlaps(ServerLevel level) {
        for (long chunk : chunks)
            for (var other : INDEX.get(level).get(chunk)) {
                if (other == this || other.facing != facing) continue;
                for (var c : cells)
                    for (var b : other.cells)
                        if (c.pos.equals(b.pos) && other.complete(level)) return true;
            }
        return false;
    }

    record Cell(Role role, BlockPos pos) {}
    final List<Cell> cells = new ArrayList<>();
    final Direction facing;
    int count;
    Role missing = Role.FREE;
    boolean formed;

    FieldPlan(Kind k, BlockPos origin, Direction f) {
        facing = f;
        for (var r : Role.values())
            if (r.belongs(k)) cells.add(new Cell(r, r.at(origin, f, 1)));
        formed = cells.isEmpty();
        for (var c : cells) chunks.add(ChunkPos.asLong(c.pos));
    }

    boolean accessible(ServerLevel level, Player player) {
        for (var c : cells)
            if (LoadedBlocks.loadedState(level, c.pos) != null && !level.mayInteract(player, c.pos)) return false;
        return true;
    }

    boolean intact(ServerLevel level) {
        if (!formed || conflict) return false;
        if (cells.isEmpty() || !dirty) return true;
        for (var c : cells) {
            var state = LoadedBlocks.loadedState(level, c.pos);
            if (!c.role.matches(state, facing) || state.getValue(ROLE) != c.role) return false;
        }
        return true;
    }

    void grade(ServerLevel level, exora.materials.Petroleum oil) {
        for (var c : cells)
            if (c.role.variable()) {
                var s = LoadedBlocks.loadedState(level, c.pos);
                if (c.role.matches(s, facing) && s.getValue(ROLE) == c.role && s.getValue(FieldBlock.MEDIUM) != oil) {
                    level.setBlockAndUpdate(c.pos, s.setValue(FieldBlock.MEDIUM, oil));
                    WorksSection.changed(level, c.pos);
                }
            }
    }
    void check(ServerLevel level, UUID owner, exora.materials.Petroleum oil) {
        if (cells.isEmpty()) return;
        if (!indexed) {
            var index = INDEX.computeIfAbsent(level, k -> new HashMap<>());
            for (long chunk : chunks) {
                index.computeIfAbsent(chunk, k -> new HashSet<>()).add(this);
                changed(level, chunk);
            }
            indexed = true;
        }
        if (!dirty && level.getGameTime() < checkAt) return;
        checkAt = level.getGameTime() + 20;
        count = 0;
        missing = Role.FREE;
        boolean fit = false;
        for (var c : cells) {
            var s = LoadedBlocks.loadedState(level, c.pos);
            if (c.role.matches(s, facing) && level.getWorldBorder().isWithinBounds(c.pos)) {
                var role = s.getValue(ROLE);
                if (role == c.role) {
                    count++;
                    continue;
                }
                if (role == Role.FREE
                        || (LoadedBlocks.loadedState(level, role.at(c.pos, facing, -1)) != null
                                && WorksSection.owner(level, c.pos, s) == null)) {
                    fit = true;
                    count++;
                    continue;
                }
            }
            if (missing == Role.FREE) missing = c.role;
        }
        conflict = complete(level) && overlaps(level);
        boolean ready = !conflict && missing == Role.FREE;
        if (ready && fit) {
            var p = owner == null ? null : level.getPlayerByUUID(owner);
            if (owner != null && (p == null || !accessible(level, p)))
                ready = false;
            else
                for (var c : cells) {
                    var s = level.getBlockState(c.pos);
                    if (s.getValue(ROLE) != c.role) {
                        level.setBlock(c.pos, s.setValue(ROLE, c.role), Block.UPDATE_ALL);
                        WorksSection.changed(level, c.pos);
                    }
                }
        }
        if (ready) grade(level, oil);
        if (ready != formed) {
            formed = ready;
            for (var c : cells)
                if (LoadedBlocks.loadedState(level, c.pos) != null
                        && (c.role.tank() >= 0 || c.role == Role.GAS_ENGINE_E))
                    WorksSection.changed(level, c.pos);
        }
        dirty = false;
    }

    boolean conflict() { return conflict; }

    void release(ServerLevel level) {
        detach(level);
        formed = false;
        for (var c : cells) {
            var state = LoadedBlocks.loadedState(level, c.pos);
            if (c.role.matches(state, facing) && state.getValue(ROLE) == c.role) {
                level.setBlock(c.pos, state.setValue(ROLE, Role.FREE), Block.UPDATE_ALL);
                WorksSection.changed(level, c.pos);
            }
        }
    }
}
