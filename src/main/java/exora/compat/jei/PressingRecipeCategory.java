package exora.compat.jei;

import exora.industry.PressingRecipe;
import exora.industry.WorkshopMachines;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

final class PressingRecipeCategory extends AbstractRecipeCategory<RecipeHolder<PressingRecipe>> {
    private static final int WIDTH = 112;
    private static final int HEIGHT = 44;
    private final IDrawable arrow;

    PressingRecipeCategory(IGuiHelper guiHelper) {
        super(ExoraJeiPlugin.PRESSING, Component.translatable("jei.exora.pressing"),
                guiHelper.createDrawableItemLike(WorkshopMachines.MECHANICAL_PRESS.get()), WIDTH, HEIGHT);
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<PressingRecipe> holder, IFocusGroup focuses) {
        PressingRecipe recipe = holder.value();
        builder.addInputSlot(4, 4).setStandardSlotBackground().addIngredients(recipe.ingredient());
        builder.addOutputSlot(86, 4).setOutputSlotBackground().addItemStack(recipe.result());
    }

    @Override
    public void draw(RecipeHolder<PressingRecipe> recipe, IRecipeSlotsView recipeSlots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        arrow.draw(graphics, 32, 5);
        Component work = Component.translatable("jei.exora.pressing.work", recipe.value().work());
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, work, (WIDTH - font.width(work)) / 2, 27, 0xFF404040, false);
    }
}
