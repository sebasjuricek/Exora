package exora.compat.jei;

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
import net.minecraft.world.item.crafting.SmeltingRecipe;

/** Presents vanilla smelting recipes with the Electric Furnace's fixed FE cost. */
final class ElectricFurnaceRecipeCategory extends AbstractRecipeCategory<RecipeHolder<SmeltingRecipe>> {
    private static final int WIDTH = 118;
    public static final int ENERGY = 800;
    private final IDrawable arrow;

    ElectricFurnaceRecipeCategory(IGuiHelper gui) {
        super(ExoraJeiPlugin.ELECTRIC_SMELTING, Component.translatable("jei.exora.electric_smelting"),
                gui.createDrawableItemLike(ElectricalMachines.ELECTRIC_FURNACE.get()), WIDTH, 44);
        arrow = gui.getRecipeArrow();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<SmeltingRecipe> holder, IFocusGroup focuses) {
        builder.addInputSlot(9, 4).setStandardSlotBackground()
                .addIngredients(holder.value().getIngredients().getFirst());
        builder.addOutputSlot(91, 4).setOutputSlotBackground()
                .addItemStack(holder.value().getResultItem(Minecraft.getInstance().level.registryAccess()));
    }

    @Override
    public void draw(RecipeHolder<SmeltingRecipe> recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        arrow.draw(graphics, 47, 5);
        var font = Minecraft.getInstance().font;
        Component cost = Component.translatable("jei.exora.electric_pressing.cost", ENERGY);
        graphics.drawString(font, cost, (WIDTH - font.width(cost)) / 2, 27, 0xff404040, false);
    }
}
