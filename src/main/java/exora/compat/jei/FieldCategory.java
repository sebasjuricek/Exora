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
        ENGINE("field_generation", Kind.ENGINE),
        MILL("grease_milling", Kind.MILL),
        STATION("fluid_lift", Kind.STATION),
        SEPARATOR("separation", Kind.SEPARATOR),
        DRESSER("dressing", Kind.DRESSER),
        GAS_ENGINE("gas_generation", Kind.GAS_ENGINE),
        DRUM("blending", Kind.DRUM),
        PROCESSOR("molding", Kind.PROCESSOR),
        TOWER("fractionation", Kind.TOWER),
        TURBINE("turbine_generation", Kind.TURBINE),
        DIESEL("diesel_generation", Kind.DIESEL),
        CONVERTER("conversion", Kind.CONVERTER),
        MOTOR("motor_generation", Kind.MOTOR),
        DEPOT("fuel_service", Kind.DEPOT);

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
    record Step(String id, int grade, StillRecipe recipe, MillRecipe mill, GasRecipe gas) {
        Step(String id, int grade, StillRecipe recipe) {
            this(id, grade, recipe, null, null);
        }
    }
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
            case STILL -> {
                for (var key : List.of(FieldUnit.RAW, FieldUnit.SETTLED))
                    manager.byKey(key).ifPresent(h -> {
                        if (h.value() instanceof StillRecipe r
                                && r.input() == (key.equals(FieldUnit.RAW) ? Petroleum.CRUDE : Petroleum.SETTLED)) {
                            steps.add(new Step("heat", 0, r));
                            steps.add(new Step("heat", 1, r));
                        }
                    });
            }
            case GAS_ENGINE -> steps.add(new Step("gas_engine", 0, null));
            case TURBINE -> steps.add(new Step("turbine", 0, null));
            case DIESEL -> steps.add(new Step("diesel", 0, null));
            case MOTOR -> steps.add(new Step("motor", 0, null));
            case DEPOT -> steps.add(new Step("service", 0, null));
            case CONVERTER, TOWER, DRUM, PROCESSOR, SEPARATOR, DRESSER -> {
                for (var order : GasRecipe.Order.values())
                    if (order.kind == group.kind) {
                        var recipe = order.find(manager);
                        if (recipe != null) {
                            steps.add(new Step("process", 0, null, null, recipe));
                            if (group == Group.TOWER) steps.add(new Step("process", 1, null, null, recipe));
                        }
                    }
            }
            case MILL -> {
                for (var order : MillRecipe.Order.values()) {
                    var recipe = order.find(manager);
                    if (recipe != null) steps.add(new Step("mill", 0, null, recipe, null));
                }
            }
            case STATION -> {
                for (var grade : Petroleum.values()) steps.add(new Step("station", grade.ordinal(), null));
            }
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
                b.addOutputSlot(119, 7)
                        .setOutputSlotBackground()
                        .setFluidRenderer(1000, false, 16, 16)
                        .addFluidStack(Petroleum.CRUDE.fluid(), 1000);
            }
            case "heat" -> {
                var r = step.recipe;
                b.addInputSlot(15, 7)
                        .setStandardSlotBackground()
                        .setFluidRenderer(r.crude(), false, 16, 16)
                        .addFluidStack(r.input().fluid(), r.crude());
                if (step.grade == 0)
                    b.addInputSlot(42, 7).setStandardSlotBackground().addItemStack(new ItemStack(Items.CHARCOAL));
                else
                    b.addInputSlot(42, 7)
                            .setStandardSlotBackground()
                            .setFluidRenderer(25, false, 16, 16)
                            .addFluidStack(Petroleum.GAS.fluid(), 25);
                b.addOutputSlot(109, 7)
                        .setOutputSlotBackground()
                        .setFluidRenderer(r.field(), false, 16, 16)
                        .addFluidStack(Petroleum.FIELD.fluid(), r.field());
                b.addOutputSlot(136, 7)
                        .setOutputSlotBackground()
                        .setFluidRenderer(r.bottoms(), false, 16, 16)
                        .addFluidStack(Petroleum.BOTTOMS.fluid(), r.bottoms());
            }
            case "mill" -> {
                var order = step.mill.order();
                if (order.feed > 0)
                    b.addInputSlot(15, 7)
                            .setStandardSlotBackground()
                            .setFluidRenderer(order.feed, false, 16, 16)
                            .addFluidStack(order.grade.fluid(), order.feed);
                if (!order.input().isEmpty())
                    b.addInputSlot(42, 7).setStandardSlotBackground().addItemStack(order.input());
                if (!order.output().isEmpty())
                    b.addOutputSlot(109, 7).setOutputSlotBackground().addItemStack(order.output());
                if (order.product > 0)
                    b.addOutputSlot(136, 7)
                            .setOutputSlotBackground()
                            .setFluidRenderer(order.product, false, 16, 16)
                            .addFluidStack(Petroleum.BITUMEN.fluid(), order.product);
            }
            case "station" -> {
                var fluid = Petroleum.values()[step.grade].fluid();
                b.addInputSlot(30, 7)
                        .setStandardSlotBackground()
                        .setFluidRenderer(1000, false, 16, 16)
                        .addFluidStack(fluid, 1000);
                b.addOutputSlot(119, 7)
                        .setOutputSlotBackground()
                        .setFluidRenderer(1000, false, 16, 16)
                        .addFluidStack(fluid, 1000);
            }
            case "diesel", "motor" -> {
                boolean diesel = step.id.equals("diesel");
                b.addSlot(RecipeIngredientRole.CATALYST, 15, 7)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(FieldWorks.SECTION.get(), diesel ? 25 : 9));
                b.addInputSlot(42, 7)
                        .setStandardSlotBackground()
                        .setFluidRenderer(1, false, 16, 16)
                        .addFluidStack((diesel ? Petroleum.STATION_OIL : Petroleum.MOTOR).fluid(), 1);
            }
            case "service" -> {
                b.addInputSlot(15, 7).setStandardSlotBackground().addItemStack(new ItemStack(FieldWorks.CAN.get()));
                b.addInputSlot(42, 7).setStandardSlotBackground().addFluidStack(Petroleum.MOTOR.fluid(), 1000);
                var full = new ItemStack(FieldWorks.CAN.get());
                ServiceCan.write(full, Petroleum.MOTOR, 1000);
                b.addOutputSlot(119, 7).setOutputSlotBackground().addItemStack(full);
            }
            case "turbine" -> {
                b.addSlot(RecipeIngredientRole.CATALYST, 4, 7).setStandardSlotBackground()
                        .addItemStack(new ItemStack(FieldWorks.SECTION.get(), 62));
                b.addSlot(RecipeIngredientRole.CATALYST, 26, 7).setStandardSlotBackground()
                        .addItemStack(new ItemStack(FieldWorks.ROTOR.get()));
                b.addInputSlot(48, 7).setStandardSlotBackground().setFluidRenderer(2, false, 16, 16)
                        .addFluidStack(Petroleum.GAS.fluid(), 2);
            }
            case "gas_engine" -> {
                b.addSlot(RecipeIngredientRole.CATALYST, 15, 7)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(FieldWorks.SECTION.get(), 5));
                b.addInputSlot(42, 7)
                        .setStandardSlotBackground()
                        .setFluidRenderer(1, false, 16, 16)
                        .addFluidStack(Petroleum.GAS.fluid(), 1);
            }
            case "process" -> {
                var recipe = step.gas;
                boolean tower = recipe.order() == GasRecipe.Order.TOWER;
                int in = tower ? 5 : 15, out = tower ? 91 : 109;
                if (tower) {
                    if (step.grade == 0)
                        b.addInputSlot(30, 7).setStandardSlotBackground().addItemStack(new ItemStack(Items.CHARCOAL));
                    else
                        b.addInputSlot(30, 7)
                                .setStandardSlotBackground()
                                .setFluidRenderer(25, false, 16, 16)
                                .addFluidStack(Petroleum.GAS.fluid(), 25);
                    b.addSlot(RecipeIngredientRole.CATALYST, 52, 7)
                            .setStandardSlotBackground()
                            .addItemStack(new ItemStack(FieldWorks.TRAY.get(), 2));
                }
                if (recipe.order() == GasRecipe.Order.LINER)
                    b.addInputSlot(42, 7).setStandardSlotBackground().addItemStack(
                            new ItemStack(FieldWorks.POLYMER.get(), 2));
                for (var p : recipe.ports()) {
                    if (p.delta() < 0) {
                        b.addInputSlot(in, 7)
                                .setStandardSlotBackground()
                                .setFluidRenderer(-p.delta(), false, 16, 16)
                                .addFluidStack(p.grade().fluid(), -p.delta());
                        in += 27;
                    } else {
                        b.addOutputSlot(out, 7)
                                .setOutputSlotBackground()
                                .setFluidRenderer(p.delta(), false, 16, 16)
                                .addFluidStack(p.grade().fluid(), p.delta());
                        out += tower ? 25 : 27;
                    }
                }
                if (recipe.order() == GasRecipe.Order.STATION_BLEND)
                    b.addSlot(RecipeIngredientRole.CATALYST, 64, 7).setStandardSlotBackground().addItemStack(new ItemStack(FieldWorks.HEAD.get()));
                if (recipe.order().kind == Kind.CONVERTER) {
                    b.addSlot(RecipeIngredientRole.CATALYST, 64, 7).setStandardSlotBackground().addItemStack(new ItemStack(FieldWorks.SECTION.get(), 19));
                    if (recipe.order() == GasRecipe.Order.CARBON)
                        b.addOutputSlot(136, 7).setOutputSlotBackground().addItemStack(recipe.order().product());
                } else if (recipe.order().kind == Kind.PROCESSOR)
                    b.addOutputSlot(119, 7).setOutputSlotBackground().addItemStack(recipe.order().product());
                else if (!tower && recipe.order().kind != Kind.DRUM)
                    b.addSlot(RecipeIngredientRole.CATALYST, 42, 7)
                            .setStandardSlotBackground()
                            .addItemStack(new ItemStack(FieldWorks.SECTION.get(), 9));
            }
            case "engine" -> {
                b.addSlot(RecipeIngredientRole.CATALYST, 15, 7)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(FieldWorks.UNITS.get(FieldBlock.Kind.ENGINE).get()));
                b.addInputSlot(42, 7)
                        .setStandardSlotBackground()
                        .setFluidRenderer(1, false, 16, 16)
                        .addFluidStack(Petroleum.FIELD.fluid(), 1);
            }
        }
    }
    @Override
    public void draw(Step step, IRecipeSlotsView slots, GuiGraphics g, double x, double y) {
        if (step.gas != null && (step.gas.order().kind == Kind.CONVERTER || step.gas.order() == GasRecipe.Order.STATION_BLEND))
            g.drawString(Minecraft.getInstance().font, "→", 90, 11, 0xff85432a, false);
        else if (step.gas == null || step.gas.order() != GasRecipe.Order.TOWER)
            arrow.draw(g, 72, 7);
        else
            g.drawString(Minecraft.getInstance().font, "→", 74, 11, 0xff85432a, false);
        var font = Minecraft.getInstance().font;
        var r = step.recipe;
        int rate = step.grade * 2;
        var label = switch (step.id) {
            case "process" ->
                Component.translatable("jei.exora.field.process",
                        Component.translatable("field.exora.job." + step.gas.order().getSerializedName()),
                        step.gas.energy(), step.gas.rate(), Math.ceilDiv(step.gas.energy(), step.gas.rate()));
            case "mill" ->
                Component.translatable("jei.exora.field.mill",
                        Component.translatable("field.exora.order." + step.mill.order().ordinal()), step.mill.energy(),
                        step.mill.rate(), Math.ceilDiv(step.mill.energy(), step.mill.rate()));
            case "lift" ->
                Component.translatable("jei.exora.field.lift", rate, 12 + 4 * step.grade, Math.ceilDiv(1000, rate));
            case "heat" ->
                Component.translatable(
                        "jei.exora.field.heat", r.energy(), r.rate(), Math.ceilDiv(r.energy(), r.rate()));
            default -> Component.translatable("jei.exora.field." + step.id);
        };
        if (step.id.equals("process") && step.gas.order() == GasRecipe.Order.TOWER)
            g.drawString(font, Component.translatable("jei.exora.field.tower"), 2, 58, 0xff85432a, false);
        if (step.id.equals("motor") || step.id.equals("diesel")) g.drawString(font, "192 FE/t", 110, 12, 0xff85432a, false);
        if (step.id.equals("turbine")) g.drawString(font, "384 FE/t", 110, 12, 0xff85432a, false);
        if (step.id.equals("gas_engine")) g.drawString(font, "160 FE/t", 110, 12, 0xff85432a, false);
        if (step.id.equals("engine")) g.drawString(font, "80 FE/t", 110, 12, 0xff85432a, false);
        int top = 32;
        for (var line : font.split(label, 160)) {
            g.drawString(font, line, 2, top, 0xff333b42, false);
            top += 10;
        }
    }
}
