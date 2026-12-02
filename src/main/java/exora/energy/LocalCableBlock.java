package exora.energy;

import com.mojang.serialization.MapCodec;

public final class LocalCableBlock extends CableBlock {
    private static final MapCodec<LocalCableBlock> CODEC = simpleCodec(LocalCableBlock::new);

    public LocalCableBlock(Properties properties) { super(properties, 32); }

    @Override protected MapCodec<LocalCableBlock> codec() { return CODEC; }
}
