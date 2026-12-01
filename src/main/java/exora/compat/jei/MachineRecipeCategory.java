package exora.compat.jei;

import exora.industry.MachineRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * One category class for the three data-driven machine recipe families. The slots show the real
 * ingredients and results, and the footer names the electrical cost of the job.
 */
final class MachineRecipeCategory extends AbstractRecipeCategory<RecipeHolder<MachineRecipe>> {
    private static final int WIDTH = 104;
    private static final int HEIGHT = 62;
    private final IDrawable arrow;

    MachineRecipeCategory(IGuiHelper guiHelper, RecipeType<RecipeHolder<MachineRecipe>> type, Component title,
            ItemStack icon) {
        super(type, title, guiHelper.createDrawableItemStack(icon), WIDTH, HEIGHT);
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<MachineRecipe> holder, IFocusGroup focuses) {
        MachineRecipe recipe = holder.value();
        for (int index = 0; index < recipe.ingredients().size() && index < 4; index++) {
            builder.addInputSlot(4, 4 + index * 18).setStandardSlotBackground()
                    .addIngredients(recipe.ingredients().get(index));
        }
        for (int index = 0; index < recipe.results().size() && index < 2; index++) {
            builder.addOutputSlot(80, 4 + index * 22).setOutputSlotBackground()
                    .addItemStack(recipe.results().get(index));
        }
    }

    @Override
    public void draw(RecipeHolder<MachineRecipe> holder, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        arrow.draw(graphics, 46, 14);
        Component energy = Component.translatable("jei.exora.energy", holder.value().energy());
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, energy, (WIDTH - font.width(energy)) / 2, HEIGHT - 12, 0xFF404040, false);
    }
}
