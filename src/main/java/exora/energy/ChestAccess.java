package exora.energy;

import exora.core.LoadedBlocks;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;

/** Resolve both halves on each attempt. Never unpack a loot table, open a locked
 * chest, or accidentally turn two views of the same inventory into a route. */
record ChestAccess(Container stock, List<ChestBlockEntity> halves) {
    private static final String ID = "exora:local_stock_id";

    static boolean active(ServerLevel level, BlockPos pos) {
        return LoadedBlocks.loadedState(level, pos) != null && level.shouldTickBlocksAt(ChunkPos.asLong(pos));
    }

    static ChestAccess at(ServerLevel level, BlockPos pos, Player user) {
        var first = half(level, pos, user);
        if (first == null) return null;
        var state = first.getBlockState();
        if (state.getValue(ChestBlock.TYPE) == ChestType.SINGLE) return new ChestAccess(first, List.of(first));
        Direction side = ChestBlock.getConnectedDirection(state);
        var second = half(level, pos.relative(side), user);
        if (second == null || second.getBlockState().getValue(ChestBlock.TYPE) == ChestType.SINGLE
                || ChestBlock.getConnectedDirection(second.getBlockState()) != side.getOpposite()) return null;
        Container both = ChestBlock.getContainer((ChestBlock) Blocks.CHEST, state, level, pos, true);
        return both != null && both.getContainerSize() == 54 ? new ChestAccess(both, List.of(first, second)) : null;
    }

    private static ChestBlockEntity half(ServerLevel level, BlockPos pos, Player player) {
        if (!active(level, pos) || !level.mayInteract(player, pos) || !level.getBlockState(pos).is(Blocks.CHEST)
                || !(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)
                || chest.getClass() != ChestBlockEntity.class || chest.isRemoved() || chest.getLootTable() != null
                || ChestBlock.isChestBlockedAt(level, pos) || chest.collectComponents().has(DataComponents.LOCK)) return null;
        return chest;
    }

    List<UUID> bind() {
        return halves.stream().map(chest -> {
            var data = chest.getPersistentData();
            if (!data.hasUUID(ID)) {
                data.putUUID(ID, UUID.randomUUID());
                chest.setChanged();
            }
            return data.getUUID(ID);
        }).toList();
    }

    boolean matches(List<UUID> ids) {
        if (ids.size() != halves.size()) return false;
        for (int i = 0; i < ids.size(); i++) {
            var data = halves.get(i).getPersistentData();
            if (!data.hasUUID(ID) || !ids.get(i).equals(data.getUUID(ID))) return false;
        }
        return true;
    }

    // One transfer fitting per physical chest, including its other half. Readers are passive.
    boolean exclusive(ServerLevel level, BlockPos clip) {
        for (var half : halves) for (var side : Direction.Plane.HORIZONTAL) {
            var other = half.getBlockPos().relative(side);
            var state = LoadedBlocks.loadedState(level, other);
            if (state == null || (!other.equals(clip) && state.is(UtilityBlocks.CLIP.get())
                    && state.getValue(LocalStockBlock.FACING) == side)) return false;
        }
        return true;
    }

    record Scan(int count, int first, int room) {}

    Scan scan(ItemStack filter) {
        int count = 0, first = -1, merge = -1, empty = -1;
        for (int i = 0; i < stock.getContainerSize(); i++) {
            var item = stock.getItem(i);
            if (item.isEmpty()) {
                if (empty < 0 && stock.canPlaceItem(i, filter)) empty = i;
            } else if (ItemStack.isSameItemSameComponents(item, filter)) {
                count += item.getCount();
                if (first < 0) first = i;
                if (merge < 0 && item.getCount() < stock.getMaxStackSize(item) && stock.canPlaceItem(i, item)) merge = i;
            }
        }
        return new Scan(count, first, merge < 0 ? empty : merge);
    }
}
