package exora.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Walks one local, two-port line. The walk is bounded even if the route loops. */
public final class ShaftRoute {
    public static final int MAX_CONNECTORS = 16;

    private ShaftRoute() {}

    private enum Stop { ENDPOINT, OPEN, MISALIGNED, UNLOADED, LIMIT }

    public record End(BlockPos pos, Direction port, BlockState state, Stop stop) {
        public boolean reachesEndpoint() { return stop == Stop.ENDPOINT; }

        public Component status() {
            return switch (stop) {
                case ENDPOINT -> Component.translatable("drive.exora.no_connection");
                case OPEN -> Component.translatable("drive.exora.open");
                case MISALIGNED -> Component.translatable("drive.exora.misaligned");
                case UNLOADED -> Component.translatable("drive.exora.unloaded");
                case LIMIT -> Component.translatable("drive.exora.limit", MAX_CONNECTORS);
            };
        }

        public boolean reachesWheel() {
            return reachesEndpoint() && state.getBlock() instanceof WaterWheelBlock
                    && state.getValue(WaterWheelBlock.FACING) == port;
        }
    }

    public static End trace(ServerLevel level, BlockPos start, Direction direction) {
        BlockPos pos = start;
        for (int connectors = 0; ; connectors++) {
            pos = pos.relative(direction);
            Direction inlet = direction.getOpposite();
            if (!level.isLoaded(pos)) return new End(pos, inlet, null, Stop.UNLOADED);
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof ShaftSegmentBlock) {
                if (state.getValue(ShaftSegmentBlock.AXIS) != direction.getAxis())
                    return new End(pos, inlet, state, Stop.MISALIGNED);
            } else if (state.getBlock() instanceof ShaftCouplerBlock) {
                Direction outlet = ShaftCouplerBlock.outlet(state, inlet);
                if (outlet == null) return new End(pos, inlet, state, Stop.MISALIGNED);
                if (!state.getValue(ShaftCouplerBlock.ENGAGED)) return new End(pos, inlet, state, Stop.OPEN);
                direction = outlet;
            } else {
                return new End(pos, inlet, state, Stop.ENDPOINT);
            }
            if (connectors == MAX_CONNECTORS) return new End(pos, inlet, state, Stop.LIMIT);
        }
    }
}
