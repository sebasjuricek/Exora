package exora.industry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Uniform light for rigid press and handle parts. Keep scratch arrays per renderer, never cache a baked model. */
public final class WorkshopPart {
    private static final Direction[] SIDES = {null, Direction.DOWN, Direction.UP, Direction.NORTH,
            Direction.SOUTH, Direction.WEST, Direction.EAST};
    private final RandomSource random = RandomSource.create();
    private final int[] lights = new int[4];
    private final float[] tint = {1, 1, 1, 1};

    public void draw(PoseStack.Pose pose, VertexConsumer out, BlockState state, BakedModel model,
                     int light, int overlay, RenderType layer) {
        Arrays.fill(lights, light);
        for (var side : SIDES) {
            random.setSeed(42);
            var faces = model.getQuads(state, side, random, ModelData.EMPTY, layer);
            for (int i = 0; i < faces.size(); i++) {
                out.putBulkData(pose, faces.get(i), tint, 1, 1, 1, 1, lights, overlay, false);
            }
        }
    }
}
