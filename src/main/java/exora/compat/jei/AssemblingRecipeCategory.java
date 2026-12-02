package exora.compat.jei;

import exora.industry.AssemblingRecipe;
import exora.industry.ElectricalMachines;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

final class AssemblingRecipeCategory extends AbstractRecipeCategory<RecipeHolder<AssemblingRecipe>> {
    private static final int WIDTH = 140;
    private static final int[][] SLOTS = {{9, 4}, {33, 4}, {9, 26}, {33, 26}};
    private final IDrawable arrow;

    AssemblingRecipeCategory(IGuiHelper gui) {
        super(ExoraJeiPlugin.ASSEMBLING, Component.translatable("jei.exora.assembling"),
                gui.createDrawableItemLike(ElectricalMachines.ELECTRONICS_WORKBENCH.get()), WIDTH, 54);
        arrow = gui.getRecipeArrow();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<AssemblingRecipe> holder, IFocusGroup focuses) {
        var ingredients = holder.value().ingredients();
        for (int index = 0; index < Math.min(SLOTS.length, ingredients.size()); index++) {
            Ingredient ingredient = ingredients.get(index);
            builder.addInputSlot(SLOTS[index][0], SLOTS[index][1]).setStandardSlotBackground().addIngredients(ingredient);
        }
        builder.addOutputSlot(106, 15).setOutputSlotBackground().addItemStack(holder.value().result());
    }

    @Override
    public void draw(RecipeHolder<AssemblingRecipe> recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        arrow.draw(graphics, 76, 16);
        var font = Minecraft.getInstance().font;
        Component cost = Component.translatable("jei.exora.electric_pressing.cost", recipe.value().energy());
        graphics.drawString(font, cost, (WIDTH - font.width(cost)) / 2, 45, 0xff404040, false);
    }
}
