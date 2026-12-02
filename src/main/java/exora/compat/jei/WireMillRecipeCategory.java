package exora.compat.jei;

import exora.industry.ElectricalMachines;
import exora.industry.WireMillRecipe;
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

final class WireMillRecipeCategory extends AbstractRecipeCategory<RecipeHolder<WireMillRecipe>> {
    private static final int WIDTH = 118;
    private final IDrawable arrow;

    WireMillRecipeCategory(IGuiHelper gui) {
        super(ExoraJeiPlugin.WIRE_MILLING, Component.translatable("jei.exora.wire_milling"),
                gui.createDrawableItemLike(ElectricalMachines.WIRE_MILL.get()), WIDTH, 44);
        arrow = gui.getRecipeArrow();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<WireMillRecipe> holder, IFocusGroup focuses) {
        builder.addInputSlot(9, 4).setStandardSlotBackground().addIngredients(holder.value().ingredient());
        builder.addOutputSlot(91, 4).setOutputSlotBackground().addItemStack(holder.value().result());
    }

    @Override
    public void draw(RecipeHolder<WireMillRecipe> recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        arrow.draw(graphics, 47, 5);
        var font = Minecraft.getInstance().font;
        Component cost = Component.translatable("jei.exora.electric_pressing.cost", recipe.value().energy());
        graphics.drawString(font, cost, (WIDTH - font.width(cost)) / 2, 27, 0xff404040, false);
    }
}
