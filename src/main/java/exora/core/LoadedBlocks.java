package exora.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

public final class LoadedBlocks {
    private LoadedBlocks() {}

    /** Server thread only. A missing chunk ends a route without requesting a load. */
    public static @Nullable BlockState loadedState(ServerLevel level, BlockPos pos) {
        var chunk = level.getChunkSource().getChunkNow(
                SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        return chunk == null ? null : chunk.getBlockState(pos);
    }

    /** Preserve vanilla direct and conducted power checks without following a signal into an unloaded chunk. */
    public static boolean hasNeighborSignal(ServerLevel level, BlockPos pos) {
        return new LoadedSignals(level).hasNeighborSignal(pos);
    }

    public static boolean hasSignal(ServerLevel level, BlockPos pos, net.minecraft.core.Direction side) {
        return new LoadedSignals(level).hasSignal(pos, side);
    }

    private record LoadedSignals(ServerLevel level) implements SignalGetter {
        @Override public BlockState getBlockState(BlockPos pos) {
            var state = loadedState(level, pos);
            return state == null ? Blocks.AIR.defaultBlockState() : state;
        }
        @Override public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
            return loadedState(level, pos) == null ? null : level.getBlockEntity(pos);
        }
        @Override public FluidState getFluidState(BlockPos pos) { return getBlockState(pos).getFluidState(); }
        @Override public int getHeight() { return level.getHeight(); }
        @Override public int getMinBuildHeight() { return level.getMinBuildHeight(); }
    }
}
