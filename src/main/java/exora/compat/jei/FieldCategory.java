package exora.compat.jei;

import exora.core.Exora;
import exora.equipment.SurveyKit;
import exora.equipment.WorkshopEquipment;
import exora.industry.*;
import exora.industry.FieldBlock.Kind;
import exora.materials.Petroleum;
import java.util.*;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeManager;

final class FieldCategory extends AbstractRecipeCategory<FieldCategory.Step> {
    enum Group {
        SURVEY("prospecting", null),
        PUMP("oil_lifting", Kind.PUMP),
        STILL("field_distillation", Kind.STILL),
        ENGINE("field_generation", Kind.ENGINE);

        final RecipeType<Step> type;
        final Kind kind;
        Group(String id, Kind kind) {
            this.type = RecipeType.create(Exora.MOD_ID, id, Step.class);
            this.kind = kind;
        }
        ItemStack icon() {
            return kind == null ? new ItemStack(SurveyKit.SCANNER.get())
                                : new ItemStack(FieldWorks.UNITS.get(kind).get());
        }
    }
    record Step(String id, int grade, StillRecipe recipe) {}
    private final IDrawable arrow;

    static List<Step> steps(Group group, RecipeManager manager) {
        List<Step> steps = new ArrayList<>();
        switch (group) {
            case SURVEY -> {
                steps.add(new Step("sample", 0, null));
                steps.add(new Step("open", 0, null));
            }
            case PUMP -> {
                for (int i = 1; i <= 3; i++) steps.add(new Step("lift", i, null));
            }
            case STILL ->
                manager.byKey(FieldUnit.RAW).ifPresent(h -> {
                    if (h.value() instanceof StillRecipe r) steps.add(new Step("heat", 0, r));
                });
            case ENGINE -> steps.add(new Step("engine", 0, null));
        }
        return steps;
    }

    FieldCategory(IGuiHelper gui, Group group) {
        super(group.type, group.icon().getHoverName(), gui.createDrawableItemStack(group.icon()), 164, 70);
        arrow = gui.getRecipeArrow();
    }
    @Override
    public void setRecipe(IRecipeLayoutBuilder b, Step step, IFocusGroup f) {
        switch (step.id) {
            case "sample" -> {
                b.addInputSlot(4, 7).setStandardSlotBackground().addItemStack(new ItemStack(SurveyKit.CANISTER.get()));
                b.addSlot(RecipeIngredientRole.CATALYST, 26, 7)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(WorkshopEquipment.WORKSHOP_HAMMER.get()));
                b.addSlot(RecipeIngredientRole.CATALYST, 48, 7)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(SurveyKit.SCANNER.get()));
                b.addOutputSlot(119, 7).setOutputSlotBackground().addItemStack(new ItemStack(SurveyKit.SAMPLE.get()));
            }
            case "open" -> {
                b.addInputSlot(22, 7).setStandardSlotBackground().addItemStack(new ItemStack(SurveyKit.SAMPLE.get()));
                b.addOutputSlot(109, 7).setOutputSlotBackground().addItemStack(
                        new ItemStack(SurveyKit.BAUXITE.get(), 4));
                b.addOutputSlot(136, 7).setOutputSlotBackground().addItemStack(new ItemStack(SurveyKit.CANISTER.get()));
            }
            case "lift" -> {
                b.addSlot(RecipeIngredientRole.CATALYST, 15, 7)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(FieldWorks.UNITS.get(FieldBlock.Kind.PUMP).get()));
                b.addSlot(RecipeIngredientRole.CATALYST, 42, 7)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(FieldWorks.SECTION.get(), 12));
                b.addOutputSlot(119, 7).setOutputSlotBackground().addFluidStack(Petroleum.CRUDE.fluid(), 1000);
            }
            case "heat" -> {
                var r = step.recipe;
                b.addInputSlot(15, 7).setStandardSlotBackground().addFluidStack(Petroleum.CRUDE.fluid(), r.crude());
                b.addInputSlot(42, 7).setStandardSlotBackground().addItemStack(new ItemStack(Items.CHARCOAL));
                b.addOutputSlot(109, 7).setOutputSlotBackground().addFluidStack(Petroleum.FIELD.fluid(), r.field());
                b.addOutputSlot(136, 7).setOutputSlotBackground().addFluidStack(Petroleum.BOTTOMS.fluid(), r.bottoms());
            }
            case "engine" -> {
                b.addSlot(RecipeIngredientRole.CATALYST, 15, 7)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(FieldWorks.UNITS.get(FieldBlock.Kind.ENGINE).get()));
                b.addInputSlot(42, 7).setStandardSlotBackground().addFluidStack(Petroleum.FIELD.fluid(), 1);
            }
        }
    }
    @Override
    public void draw(Step step, IRecipeSlotsView slots, GuiGraphics g, double x, double y) {
        arrow.draw(g, 72, 7);
        var font = Minecraft.getInstance().font;
        var r = step.recipe;
        int rate = step.grade * 2;
        var label = switch (step.id) {
            case "lift" ->
                Component.translatable("jei.exora.field.lift", rate, 12 + 4 * step.grade, Math.ceilDiv(1000, rate));
            case "heat" ->
                Component.translatable(
                        "jei.exora.field.heat", r.energy(), r.rate(), Math.ceilDiv(r.energy(), r.rate()));
            default -> Component.translatable("jei.exora.field." + step.id);
        };
        if (step.id.equals("engine")) g.drawString(font, "80 FE/t", 110, 12, 0xff85432a, false);
        int top = 32;
        for (var line : font.split(label, 160)) {
            g.drawString(font, line, 2, top, 0xff333b42, false);
            top += 10;
        }
    }
}
