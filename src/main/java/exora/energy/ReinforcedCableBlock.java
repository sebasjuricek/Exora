package exora.energy;

import com.mojang.serialization.MapCodec;

public final class ReinforcedCableBlock extends CableBlock {
    private static final MapCodec<ReinforcedCableBlock> CODEC = simpleCodec(ReinforcedCableBlock::new);

    public ReinforcedCableBlock(Properties properties) { super(properties, 128); }

    @Override protected MapCodec<ReinforcedCableBlock> codec() { return CODEC; }
}
