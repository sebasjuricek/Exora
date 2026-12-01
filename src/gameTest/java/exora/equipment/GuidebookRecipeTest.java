package exora.equipment;

import exora.core.Exora;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GuidebookRecipeTest {
    @GameTest(template = "empty")
    public static void guidebookIsAvailableWithPatchouli(GameTestHelper helper) {
        var level = helper.getLevel();
        var recipe = level.getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "guidebook"));
        if (ModList.get().isLoaded("patchouli")) {
            var crafting = (CraftingRecipe) recipe.orElseThrow().value();
            var ingredients = CraftingInput.of(2, 1, List.of(new ItemStack(Items.BOOK), new ItemStack(Items.COPPER_INGOT)));
            helper.assertTrue(crafting.matches(ingredients, level), "The guidebook recipe does not match its starter ingredients");
            var saved = crafting.assemble(ingredients, level.registryAccess()).save(level.registryAccess());
            helper.assertTrue(saved instanceof CompoundTag tag && tag.getString("id").equals("patchouli:guide_book")
                    && tag.getCompound("components").getString("patchouli:book").equals("exora:guidebook"),
                    "The result does not identify the Exora Guidebook");
        } else {
            helper.assertTrue(recipe.isEmpty(), "The guidebook recipe loaded without its optional item");
        }
        helper.succeed();
    }
}
