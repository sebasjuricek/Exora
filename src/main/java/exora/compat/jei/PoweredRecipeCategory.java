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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

final class PoweredRecipeCategory<T extends Recipe<?>> extends AbstractRecipeCategory<RecipeHolder<T>> {
    private static final int WIDTH = 143;
    private final IDrawable arrow;
    private final Function<T, List<ProductionRecipe.Part>> parts;
    private final ToIntFunction<T> energy;
    private final int rate;
    private final Function<T, ItemStack> secondary;

    PoweredRecipeCategory(IGuiHelper gui, RecipeType<RecipeHolder<T>> type, ItemLike device, int rate,
            Function<T, List<ProductionRecipe.Part>> parts, ToIntFunction<T> energy) {
        this(gui, type, device, rate, parts, energy, recipe -> ItemStack.EMPTY);
    }

    PoweredRecipeCategory(IGuiHelper gui, RecipeType<RecipeHolder<T>> type, ItemLike device, int rate,
            Function<T, List<ProductionRecipe.Part>> parts, ToIntFunction<T> energy, Function<T, ItemStack> secondary) {
        super(type, Component.translatable("jei.exora." + type.getUid().getPath()), gui.createDrawableItemLike(device), WIDTH, 42);
        arrow = gui.getRecipeArrow();
        this.parts = parts;
        this.energy = energy;
        this.rate = rate;
        this.secondary = secondary;
    }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<T> holder, IFocusGroup focuses) {
        var inputs = parts.apply(holder.value());
        for (int i = 0; i < inputs.size(); i++)
            builder.addInputSlot(6 + 19 * i, 5).setStandardSlotBackground().addItemStacks(inputs.get(i).examples());
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var byproduct = secondary.apply(holder.value());
        builder.addOutputSlot(byproduct.isEmpty() ? 118 : 101, 5).setOutputSlotBackground()
                .addItemStack(holder.value().getResultItem(level.registryAccess()));
        if (!byproduct.isEmpty()) builder.addOutputSlot(122, 5).setOutputSlotBackground().addItemStack(byproduct);
    }

    @Override public void draw(RecipeHolder<T> holder, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, secondary.apply(holder.value()).isEmpty() ? 87 : 68, 5);
        var font = Minecraft.getInstance().font;
        var cost = Component.translatable("jei.exora.powered_cost", energy.applyAsInt(holder.value()), rate);
        graphics.drawString(font, cost, (WIDTH - font.width(cost)) / 2, 29, 0xff404040, false);
    }
}
