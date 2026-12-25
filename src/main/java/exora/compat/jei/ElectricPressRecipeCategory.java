package exora.compat.jei;

import exora.core.client.MachinePanel;
import exora.industry.ElectricPressEntity;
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
    private static final int WIDTH = 140;
    private final IDrawable arrow;

    ElectricPressRecipeCategory(IGuiHelper gui) {
        super(ExoraJeiPlugin.ELECTRIC_PRESSING, Component.translatable("jei.exora.electric_pressing"),
                gui.createDrawableItemLike(ElectricalMachines.ELECTRIC_PRESS.get()), WIDTH, 44);
        arrow = gui.getRecipeArrow();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<ElectricPressRecipe> holder, IFocusGroup focuses) {
        builder.addInputSlot(20, 4).setStandardSlotBackground().addItemStacks(
                java.util.Arrays.stream(holder.value().ingredient().getItems())
                        .map(stack -> stack.copyWithCount(holder.value().inputCount())).toList());
        if (!holder.value().fitting().isEmpty())
            builder.addInputSlot(39, 4).setStandardSlotBackground().addIngredients(holder.value().fitting());
        builder.addOutputSlot(102, 4).setOutputSlotBackground().addItemStack(holder.value().result());
    }

    @Override
    public void draw(RecipeHolder<ElectricPressRecipe> recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        arrow.draw(graphics, 64, 5);
        var font = Minecraft.getInstance().font;
        int energy = recipe.value().energy();
        Component cost = Component.translatable("jei.exora.electric_pressing.cost", energy,
                Math.ceilDiv(energy, ElectricPressEntity.RATE));
        MachinePanel.reading(graphics, font, cost, WIDTH / 2, 27, WIDTH - 4, 0xff404040);
    }
}
