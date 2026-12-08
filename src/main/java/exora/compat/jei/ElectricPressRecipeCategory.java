package exora.compat.jei;

import exora.industry.ElectricPressRecipe;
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
import net.minecraft.world.item.crafting.RecipeHolder;

final class ElectricPressRecipeCategory extends AbstractRecipeCategory<RecipeHolder<ElectricPressRecipe>> {
    private static final int WIDTH = 118;
    private final IDrawable arrow;

    ElectricPressRecipeCategory(IGuiHelper gui) {
        super(ExoraJeiPlugin.ELECTRIC_PRESSING, Component.translatable("jei.exora.electric_pressing"),
                gui.createDrawableItemLike(ElectricalMachines.ELECTRIC_PRESS.get()), WIDTH, 44);
        arrow = gui.getRecipeArrow();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<ElectricPressRecipe> holder, IFocusGroup focuses) {
        builder.addInputSlot(9, 4).setStandardSlotBackground().addItemStacks(
                java.util.Arrays.stream(holder.value().ingredient().getItems())
                        .map(stack -> stack.copyWithCount(holder.value().inputCount())).toList());
        if (!holder.value().fitting().isEmpty())
            builder.addInputSlot(28, 4).setStandardSlotBackground().addIngredients(holder.value().fitting());
        builder.addOutputSlot(91, 4).setOutputSlotBackground().addItemStack(holder.value().result());
    }

    @Override
    public void draw(RecipeHolder<ElectricPressRecipe> recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        arrow.draw(graphics, 53, 5);
        var font = Minecraft.getInstance().font;
        Component cost = Component.translatable("jei.exora.electric_pressing.cost", recipe.value().energy());
        graphics.drawString(font, cost, (WIDTH - font.width(cost)) / 2, 27, 0xff404040, false);
    }
}
