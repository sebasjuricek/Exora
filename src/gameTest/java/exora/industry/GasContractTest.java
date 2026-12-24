package exora.industry;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import exora.core.Exora;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GasContractTest {
    @GameTest(template = "empty")
    public static void offlineContractsMatchInstalledCodec(GameTestHelper helper) throws IOException {
        try (var reader = new InputStreamReader(GasContractTest.class.getResourceAsStream(
                "/exora/gas_orders.json"), StandardCharsets.UTF_8)) {
            var specs = JsonParser.parseReader(reader).getAsJsonObject();
            helper.assertTrue(specs.size() == GasRecipe.Order.values().length, "Gas order count changed");
            for (var order : GasRecipe.Order.values()) {
                var spec = specs.getAsJsonObject(order.getSerializedName());
                var recipe = order.find(helper.getLevel().getRecipeManager());
                helper.assertTrue(recipe != null && spec.get("id").getAsString().equals(order.key().getPath()),
                        "Missing runtime lookup for " + order.key());
                var ports = spec.getAsJsonArray("ports");
                helper.assertTrue(ports.size() == order.grades.size(), "Port count " + order);
                for (int i = 0; i < ports.size(); i++) {
                    String expected = (i < order.inputs ? "-" : "+") + order.grades.get(i).getSerializedName();
                    helper.assertTrue(expected.equals(ports.get(i).getAsString()), order + " port " + i);
                }
                var codec = GasRecipe.CODEC.codec();
                var data = codec.encodeStart(JsonOps.INSTANCE, recipe).getOrThrow().getAsJsonObject();
                int limit = spec.get("max_rate").getAsInt();
                data.addProperty("rate", limit);
                helper.assertTrue(codec.parse(JsonOps.INSTANCE, data).isSuccess(), "Rejected legal rate " + order);
                data.addProperty("rate", limit + 1);
                helper.assertTrue(codec.parse(JsonOps.INSTANCE, data).error().isPresent(),
                        order.key() + " accepted " + (limit + 1) + " FE/t");
                data.addProperty("rate", limit);
                data.getAsJsonArray("ports").get(0).getAsJsonObject().addProperty("delta", 0);
                helper.assertTrue(codec.parse(JsonOps.INSTANCE, data).error().isPresent(), "Zero input " + order);
            }
        }
        helper.succeed();
    }
}
