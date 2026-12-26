package exora.computing;

import exora.core.Station;
import exora.industry.*;
import exora.logistics.BufferCrateEntity;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** A bounded view, rebuilt on demand. No independent item balances or deferred writes. */
final class FactorySite {
    static final int LIMIT = 162;
    private record Bin(Container store, int slot, int reserve) {
        ItemStack stack() { return store.getItem(slot); }
        int available() { return Math.max(0, stack().getCount() - reserve); }
        void take(int count) { store.removeItem(slot, count); store.setChanged(); }
        int room(ItemStack sample) {
            if (!store.canPlaceItem(slot, sample) || !stack().isEmpty() && !same(sample, stack())) return 0;
            return Math.max(0, Math.min(store.getMaxStackSize(), sample.getMaxStackSize()) - stack().getCount());
        }
    }

    private final List<Bin> bins = new ArrayList<>();
    final List<BlockEntity> machines = new ArrayList<>();
    boolean limited;
    int stores;

    private static boolean allowed(Player p, BlockEntity be) {
        var pos = be.getBlockPos();
        var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
        var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p, InteractionHand.MAIN_HAND, pos, hit));
        return !event.isCanceled() && event.getUseBlock() != TriState.FALSE && !be.isRemoved();
    }

    FactorySite(FactoryNode desk, Player p) { this(desk, p, false); }

    FactorySite(FactoryNode desk, Player p, boolean automatic) {
        if (!(desk.getLevel() instanceof ServerLevel world) || desk.isRemoved() || !desk.canUse(p)
                || (automatic ? !desk.owns(p) || !allowed(p, desk) : !desk.accessible(p))) return;
        var seen = new HashSet<BlockPos>();
        var queue = new ArrayDeque<BlockPos>();
        queue.add(desk.getBlockPos());
        seen.add(desk.getBlockPos());
        int nodes = 0;
        while (!queue.isEmpty()) {
            if (++nodes > 32) { limited = true; break; }
            var origin = queue.remove();
            for (Direction face : Direction.values()) {
                var pos = origin.relative(face);
                if (!seen.add(pos) || !Station.permitted(world, pos, p)) continue;
                var be = world.getBlockEntity(pos);
                if (be instanceof FactoryNode node && desk.sameSite(node) && allowed(p, node)) {
                    if (node.folios != null) add(node.folios, 0);
                    else queue.add(pos);
                } else if (be instanceof BaseContainerBlockEntity box) {
                    boolean crate = box instanceof BufferCrateEntity;
                    if (!crate && !box.getBlockState().is(Blocks.BARREL)
                            && !(box.getBlockState().is(Blocks.CHEST)
                            && box.getBlockState().getValue(ChestBlock.TYPE) == ChestType.SINGLE
                            && !world.getBlockState(pos.above()).isRedstoneConductor(world, pos.above()))) continue;
                    if (!allowed(p, box) || !box.canOpen(p)) continue;
                    if (box instanceof RandomizableContainerBlockEntity loot && loot.getLootTable() != null) continue;
                    add(box, crate ? ((BufferCrateEntity) box).reserve() : 0);
                } else if ((be instanceof FoundryEntity || be instanceof FieldUnit unit && unit.permitsDesk(p))
                        && allowed(p, be)) {
                    if (machines.size() < 16) machines.add(be);
                    else limited = true;
                }
            }
        }
    }

    private void add(Container store, int reserve) {
        if (bins.size() + store.getContainerSize() > LIMIT) { limited = true; return; }
        for (int i = 0; i < store.getContainerSize(); i++) bins.add(new Bin(store, i, reserve));
        stores++;
    }

    private static boolean same(ItemStack a, ItemStack b) { return ItemStack.isSameItemSameComponents(a, b); }

    private record Key(ItemStack value) {
        @Override public int hashCode() { return ItemStack.hashItemAndComponents(value); }
        @Override public boolean equals(Object other) { return other instanceof Key key && same(value, key.value); }
    }

    List<ItemStack> summary() {
        var groups = new LinkedHashMap<Key, ItemStack>();
        for (var bin : bins) {
            if (bin.available() == 0) continue;
            var prior = groups.putIfAbsent(new Key(bin.stack()), bin.stack().copyWithCount(bin.available()));
            if (prior != null) prior.grow(bin.available());
        }
        return List.copyOf(groups.values());
    }

    ItemStack take(ItemStack sample, int max) {
        int count = 0;
        for (var bin : bins) {
            if (count >= max) break;
            if (!same(bin.stack(), sample)) continue;
            int n = Math.min(max - count, bin.available());
            if (n > 0) { bin.take(n); count += n; }
        }
        return sample.copyWithCount(count);
    }

    /** Prefer an existing stack. Full stores leave the remainder in the original owner's hands. */
    int put(ItemStack sample, boolean simulate) {
        int count = 0;
        for (boolean empty : new boolean[]{false, true}) {
            for (var bin : bins) {
                if (sample.getCount() == count) return count;
                if (bin.stack().isEmpty() != empty) continue;
                int n = Math.min(bin.room(sample), sample.getCount() - count);
                if (n > 0 && !simulate) {
                    bin.store.setItem(bin.slot, sample.copyWithCount(bin.stack().getCount() + n));
                    bin.store.setChanged();
                }
                count += n;
            }
        }
        return count;
    }

    record Quote(List<ItemStack> parts, int missing) {}

    Quote quote(BlockEntity be) {
        var stock = summary();
        var parts = new ArrayList<ItemStack>();
        int missing = 0;
        if (be instanceof FoundryEntity machine && machine.requestedRecipe() != null) {
            for (var part : machine.requestedRecipe().parts()) {
                var match = stock.stream().filter(part::matches).findFirst().orElse(ItemStack.EMPTY);
                if (match.isEmpty()) {
                    missing |= 1 << parts.size();
                    parts.add(part.examples().stream().findFirst().orElse(ItemStack.EMPTY));
                } else {
                    parts.add(match.copyWithCount(part.count()));
                    match.shrink(part.count());
                }
            }
        } else if (be instanceof FieldUnit unit && unit.takesHeatStock()) {
            var coal = new ItemStack(Items.CHARCOAL);
            parts.add(coal);
            if (stock.stream().noneMatch(s -> same(s, coal))) missing = 1;
        }
        return new Quote(parts, missing);
    }

    int stage(BlockEntity be, Player p) {
        if (!machines.contains(be)) return 0;
        var order = quote(be);
        if (order.missing != 0 || order.parts.isEmpty()) return 0;
        boolean accepted = be instanceof FoundryEntity machine
                ? machine.stage(machine.requestedRecipe(), order.parts)
                : ((FieldUnit) be).supplyHeat(p, order.parts.getFirst());
        if (!accepted) return 0;
        int total = 0;
        for (var part : order.parts) total += take(part, part.getCount()).getCount();
        return total;
    }

    int collect(BlockEntity be, Player player) {
        if (!machines.contains(be)) return 0;
        var preview = output(be, player, true);
        if (preview.isEmpty() || put(preview, true) != preview.getCount()) return 0;
        return put(output(be, player, false), false);
    }

    private ItemStack output(BlockEntity be, Player p, boolean simulate) {
        if (be instanceof FoundryEntity f) return f.product(simulate);
        return ((FieldUnit) be).collectStock(p, simulate);
    }
}
