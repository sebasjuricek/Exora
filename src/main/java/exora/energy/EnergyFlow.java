package exora.energy;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * The acceptance rule for every native transfer: simulate first, move once, and give back anything
 * that no destination accepted so a bounded pass can never create or destroy energy.
 */
public final class EnergyFlow {
    private record Pulled(IEnergyStorage storage, int amount) {}

    private EnergyFlow() {}

    /** Moves up to {@code budget} FE from the sources to the sinks. */
    public static int transfer(ServerLevel level, List<CableSegment.Endpoint> sources,
            List<CableSegment.Endpoint> sinks, int budget, long tick) {
        if (budget <= 0 || sources.isEmpty() || sinks.isEmpty()) return 0;
        budget = Math.min(budget, simulatePush(level, sinks, budget));
        if (budget <= 0) return 0;
        int buffer = 0;
        List<Pulled> pulled = new ArrayList<>();
        int count = sources.size();
        int offset = (int) Math.floorMod(tick, count);
        for (int index = 0; index < count && buffer < budget; index++) {
            CableSegment.Endpoint endpoint = sources.get((offset + index) % count);
            IEnergyStorage storage = storageAt(level, endpoint);
            if (storage == null || !storage.canExtract()) continue;
            int taken = storage.extractEnergy(budget - buffer, false);
            if (taken > 0) {
                buffer += taken;
                pulled.add(new Pulled(storage, taken));
            }
        }
        if (buffer <= 0) return 0;
        int delivered = push(level, sinks, buffer, tick);
        int leftover = buffer - delivered;
        for (int index = pulled.size() - 1; index >= 0 && leftover > 0; index--) {
            Pulled source = pulled.get(index);
            int returned = Math.min(leftover, source.amount());
            if (returned <= 0) continue;
            int restored = source.storage() instanceof EnergyStore store
                    ? store.insertInternal(returned) : source.storage().receiveEnergy(returned, false);
            leftover -= restored;
        }
        return delivered;
    }

    /** Offers up to {@code amount} FE to the sinks, sharing a single budget across all of them. */
    public static int push(ServerLevel level, List<CableSegment.Endpoint> sinks, int amount, long tick) {
        if (amount <= 0 || sinks.isEmpty()) return 0;
        List<IEnergyStorage> targets = new ArrayList<>();
        for (CableSegment.Endpoint endpoint : sinks) {
            IEnergyStorage storage = storageAt(level, endpoint);
            if (storage != null && storage.canReceive()) targets.add(storage);
        }
        if (targets.isEmpty()) return 0;
        int remaining = amount;
        int size = targets.size();
        int offset = (int) Math.floorMod(tick, size);
        for (int pass = 0; pass < 4 && remaining > 0; pass++) {
            boolean moved = false;
            for (int index = 0; index < size && remaining > 0; index++) {
                IEnergyStorage target = targets.get((offset + index) % size);
                int share = Math.max(1, remaining / Math.max(1, size - index));
                int accepted = target.receiveEnergy(Math.min(share, remaining), false);
                if (accepted > 0) {
                    remaining -= accepted;
                    moved = true;
                }
            }
            if (!moved) break;
        }
        return amount - remaining;
    }

    /** @return how much of {@code amount} the sinks would accept right now, without moving it. */
    public static int simulatePush(ServerLevel level, List<CableSegment.Endpoint> sinks, int amount) {
        if (amount <= 0 || sinks.isEmpty()) return 0;
        int remaining = amount;
        for (CableSegment.Endpoint endpoint : sinks) {
            IEnergyStorage storage = storageAt(level, endpoint);
            if (storage == null || !storage.canReceive()) continue;
            remaining -= storage.receiveEnergy(remaining, true);
            if (remaining <= 0) break;
        }
        return amount - remaining;
    }

    public static IEnergyStorage storageAt(ServerLevel level, CableSegment.Endpoint endpoint) {
        return level.getCapability(Capabilities.EnergyStorage.BLOCK, endpoint.pos(), endpoint.access());
    }
}
