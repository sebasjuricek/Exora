package exora.compat.jei;

import exora.core.Exora;
import exora.energy.BoilerEntity;
import exora.energy.ElectricPumpEntity;
import exora.energy.SteamEngineEntity;
import exora.energy.SteamWorks;
import java.util.List;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;

final class ThermalRecipeCategory extends AbstractRecipeCategory<ThermalRecipeCategory.Process> {
    enum Process {
        BOILER("steam_boiling"), ENGINE("steam_drive"), PUMP("water_pumping");

        final RecipeType<Process> type;
        Process(String id) { type = RecipeType.create(Exora.MOD_ID, id, Process.class); }
        ItemStack machine() {
            return new ItemStack(switch (this) {
                case BOILER -> SteamWorks.BOILER.get();
                case ENGINE -> SteamWorks.ENGINE.get();
                case PUMP -> SteamWorks.PUMP.get();
            });
        }
    }

    private static final int WIDTH = 151;
    private final IDrawable arrow;

    ThermalRecipeCategory(IGuiHelper gui, Process process) {
        super(process.type, Component.translatable("jei.exora." + process.type.getUid().getPath()),
                gui.createDrawableItemStack(process.machine()), WIDTH, 56);
        arrow = gui.getRecipeArrow();
    }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, Process process, IFocusGroup focuses) {
        var steam = SteamWorks.STEAM.get();
        switch (process) {
            case BOILER -> {
                builder.addInputSlot(10, 8).setStandardSlotBackground()
                        .addItemStacks(List.of(new ItemStack(Items.COAL), new ItemStack(Items.CHARCOAL)));
                builder.addInputSlot(39, 8).setStandardSlotBackground()
                        .addFluidStack(Fluids.WATER, BoilerEntity.WATER_RATE * BoilerEntity.BURN_TICKS);
                builder.addOutputSlot(111, 8).setOutputSlotBackground()
                        .addFluidStack(steam, BoilerEntity.STEAM_RATE * BoilerEntity.BURN_TICKS);
            }
            case ENGINE -> builder.addInputSlot(37, 8).setStandardSlotBackground().addFluidStack(steam, SteamEngineEntity.STEAM_RATE);
            case PUMP -> {
                builder.addInputSlot(37, 8).setStandardSlotBackground().addFluidStack(Fluids.WATER, ElectricPumpEntity.WATER_BATCH);
                builder.addOutputSlot(111, 8).setOutputSlotBackground().addFluidStack(Fluids.WATER, ElectricPumpEntity.WATER_BATCH);
            }
        }
    }

    @Override public void draw(Process process, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, 67, 8);
        Component summary = switch (process) {
            case BOILER -> Component.translatable("jei.exora.boiler_ticks", BoilerEntity.BURN_TICKS);
            case ENGINE -> Component.translatable("jei.exora.shaft_output", SteamEngineEntity.POWER);
            case PUMP -> Component.translatable("jei.exora.pump_cost", ElectricPumpEntity.POWER_BATCH);
        };
        var font = Minecraft.getInstance().font;
        if (process == Process.ENGINE) {
            Component energy = Component.translatable("jei.exora.shaft_energy", SteamEngineEntity.POWER);
            graphics.drawString(font, energy, 121 - font.width(energy) / 2, 13, 0xff675133, false);
        }
        graphics.drawString(font, summary, (WIDTH - font.width(summary)) / 2, 34, 0xff404040, false);
    }
}
