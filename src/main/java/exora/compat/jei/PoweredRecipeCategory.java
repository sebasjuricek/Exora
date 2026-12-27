package exora.compat.jei;

import exora.industry.ProductionRecipe;
import exora.equipment.ElectricalEquipment;
import exora.equipment.EngineerEquipment;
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
        boolean service = holder.value() instanceof ProductionRecipe recipe && recipe.service();
        if (service) {
            var examples = inputs.getFirst().examples().stream().filter(EngineerEquipment::isPiece).toList();
            for (var sample : examples) {
                sample.set(ElectricalEquipment.WEAR.get(), 100);
                sample.set(ElectricalEquipment.CHARGE.get(), 2400);
            }
            var worn = builder.addInputSlot(6, 5).setStandardSlotBackground().addItemStacks(examples);
            var restored = builder.addOutputSlot(118, 5).setOutputSlotBackground()
                    .addItemStacks(examples.stream().map(EngineerEquipment::serviced).toList());
            builder.createFocusLink(worn, restored);
        }
        for (int i = service ? 1 : 0; i < inputs.size(); i++)
            builder.addInputSlot(6 + 19 * i, 5).setStandardSlotBackground().addItemStacks(inputs.get(i).examples());
        var level = Minecraft.getInstance().level;
        if (level == null || service) return;
        var byproduct = secondary.apply(holder.value());
        builder.addOutputSlot(byproduct.isEmpty() ? 118 : 85, 5).setOutputSlotBackground()
                .addItemStack(holder.value().getResultItem(level.registryAccess()));
        if (!byproduct.isEmpty()) builder.addOutputSlot(121, 5).setOutputSlotBackground().addItemStack(byproduct);
    }

    @Override public void draw(RecipeHolder<T> holder, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        boolean paired = !secondary.apply(holder.value()).isEmpty();
        arrow.draw(graphics, paired ? 42 : 87, 5);
        if (paired) graphics.drawString(Minecraft.getInstance().font, Component.literal("+"),
                108, 9, 0xff315c55, false);
        var font = Minecraft.getInstance().font;
        int total = energy.applyAsInt(holder.value());
        var cost = Component.translatable("jei.exora.powered_cost", total, rate, Math.ceilDiv(total, rate));
        exora.core.client.MachinePanel.reading(graphics, font, cost, WIDTH / 2, 29, WIDTH - 4, 0xff404040);
    }
}
