package exora.compat.jei;

import exora.industry.FoundryKind;
import exora.industry.FoundryRecipe;
import java.util.EnumMap;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

final class FoundryRecipeCategory extends AbstractRecipeCategory<RecipeHolder<FoundryRecipe>> {
    private static final EnumMap<FoundryKind, RecipeType<RecipeHolder<FoundryRecipe>>> TYPES =
            new EnumMap<>(FoundryKind.class);
    private static final int WIDTH = 156;
    private final IDrawable arrow;

    static RecipeType<RecipeHolder<FoundryRecipe>> type(FoundryKind kind) {
        return TYPES.computeIfAbsent(kind, key ->
                RecipeType.createRecipeHolderType(BuiltInRegistries.RECIPE_TYPE.getKey(key.type())));
    }

    FoundryRecipeCategory(IGuiHelper gui, FoundryKind kind) {
        super(type(kind), Component.translatable("jei.exora." + type(kind).getUid().getPath()),
                gui.createDrawableItemLike(kind.block()), WIDTH, kind == FoundryKind.FURNACE ? 58 : 44);
        arrow = gui.getRecipeArrow();
    }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<FoundryRecipe> holder, IFocusGroup focuses) {
        var recipe = holder.value();
        boolean furnace = recipe.kind() == FoundryKind.FURNACE;
        for (int i = 0; i < recipe.parts().size(); i++) {
            var slot = builder.addInputSlot(5 + i * (furnace ? 26 : 20), 6).setStandardSlotBackground()
                    .addItemStacks(recipe.parts().get(i).examples());
            if (furnace) {
                var role = Component.translatable("jei.exora.steelmaking.input_" + i);
                slot.addRichTooltipCallback((view, tooltip) -> tooltip.add(role));
            }
        }
        builder.addOutputSlot(furnace ? 111 : 127, 6).setOutputSlotBackground().addItemStack(recipe.result().copy());
        if (furnace) {
            builder.addOutputSlot(134, 6).setOutputSlotBackground().addItemStack(recipe.secondary().copy())
                    .addRichTooltipCallback((view, tooltip) ->
                            tooltip.add(Component.translatable("jei.exora.steelmaking.recovery")));
        }
    }

    @Override public void draw(RecipeHolder<FoundryRecipe> holder, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        var recipe = holder.value();
        boolean furnace = recipe.kind() == FoundryKind.FURNACE;
        arrow.draw(graphics, furnace ? 80 : 90, 6);
        var font = Minecraft.getInstance().font;
        int rate = recipe.kind().rate();
        var cost = Component.translatable("jei.exora.foundry_cost", recipe.energy(), rate, Math.ceilDiv(recipe.energy(), rate));
        graphics.drawString(font, cost, (WIDTH - font.width(cost)) / 2, 31, 0xff363e45, false);
        if (furnace) {
            var note = Component.translatable("jei.exora.steelmaking.note");
            graphics.drawString(font, note, (WIDTH - font.width(note)) / 2, 44, 0xff914217, false);
        }
    }
}
