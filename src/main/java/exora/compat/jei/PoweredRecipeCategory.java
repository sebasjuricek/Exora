package exora.compat.jei;

import exora.industry.ProductionRecipe;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToIntFunction;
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
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

final class PoweredRecipeCategory<T extends Recipe<?>> extends AbstractRecipeCategory<RecipeHolder<T>> {
    private static final int WIDTH = 143;
    private final IDrawable arrow;
    private final Function<T, List<ProductionRecipe.Part>> parts;
    private final ToIntFunction<T> energy;
    private final int rate;

    PoweredRecipeCategory(IGuiHelper gui, RecipeType<RecipeHolder<T>> type, ItemLike device, int rate,
            Function<T, List<ProductionRecipe.Part>> parts, ToIntFunction<T> energy) {
        super(type, Component.translatable("jei.exora." + type.getUid().getPath()), gui.createDrawableItemLike(device), WIDTH, 42);
        arrow = gui.getRecipeArrow();
        this.parts = parts;
        this.energy = energy;
        this.rate = rate;
    }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<T> holder, IFocusGroup focuses) {
        var inputs = parts.apply(holder.value());
        for (int i = 0; i < inputs.size(); i++)
            builder.addInputSlot(6 + 19 * i, 5).setStandardSlotBackground().addItemStacks(inputs.get(i).examples());
        var level = Minecraft.getInstance().level;
        if (level != null) builder.addOutputSlot(118, 5).setOutputSlotBackground()
                .addItemStack(holder.value().getResultItem(level.registryAccess()));
    }

    @Override public void draw(RecipeHolder<T> holder, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, 87, 5);
        var font = Minecraft.getInstance().font;
        var cost = Component.translatable("jei.exora.powered_cost", energy.applyAsInt(holder.value()), rate);
        graphics.drawString(font, cost, (WIDTH - font.width(cost)) / 2, 29, 0xff404040, false);
    }
}
