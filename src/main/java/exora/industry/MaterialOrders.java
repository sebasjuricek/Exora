package exora.industry;

import exora.industry.ProductionRecipe.Part;
import exora.materials.Petroleum;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;

/** Read-only bill of materials. No menu, transfers, recipe selection or simulated machine inventory. */
public final class MaterialOrders {
    public record Bill(ResourceLocation id, ItemStack station, List<Part> parts, int columns,
                       ItemStack result, ItemStack secondary, int energy, int strokes, Petroleum fluid, int millibuckets) {
        public boolean uses(ItemStack stock) {
            return parts.stream().anyMatch(p -> !p.ingredient().isEmpty() && p.ingredient().test(stock));
        }

        public boolean makes(ItemStack stock) {
            return ItemStack.isSameItemSameComponents(stock, result)
                    || !secondary.isEmpty() && ItemStack.isSameItemSameComponents(stock, secondary);
        }

        /** First unsatisfied lane in recipe order. Separate grid cells may mix variants, a machine stack cannot. */
        public Shortage shortage(List<ItemStack> inventory) {
            var piles = matchingStacks(inventory, this::uses);
            return station.is(Items.CRAFTING_TABLE) ? gridShortage(piles) : assign(piles, 0);
        }

        // One unit per occupied cell. Move an earlier choice to a different compatible stack when
        // a later cell is more restrictive. This bounds even a nine-cell grid with overlapping tags.
        private Shortage gridShortage(List<ItemStack> piles) {
            var units = new ArrayList<ItemStack>();
            for (var pile : piles)
                for (int i = 0; i < Math.min(parts.size(), pile.getCount()); i++) units.add(pile);
            int[] owner = new int[units.size()];
            java.util.Arrays.fill(owner, -1);
            int first = -1, missing = 0;
            for (int i = 0; i < parts.size(); i++) {
                var ingredient = parts.get(i).ingredient();
                if (ingredient.isEmpty() || place(i, units, owner, new boolean[units.size()])) continue;
                if (first < 0) first = i;
                if (sameRequirement(ingredient, parts.get(first).ingredient())) missing++;
            }
            return first < 0 ? null : new Shortage(first, missing);
        }

        private static boolean sameRequirement(Ingredient left, Ingredient right) {
            if (left.equals(right)) return true;
            // A shaped key shares one ingredient on the server. Each grid cell crosses the wire
            // separately and DataComponentIngredient itself uses object identity.
            return left.getCustomIngredient() instanceof DataComponentIngredient a
                    && right.getCustomIngredient() instanceof DataComponentIngredient b
                    && a.isStrict() == b.isStrict() && a.components().equals(b.components())
                    && a.items().stream().toList().equals(b.items().stream().toList());
        }

        private boolean place(int cell, List<ItemStack> units, int[] owner, boolean[] seen) {
            for (int i = 0; i < owner.length; i++) {
                if (seen[i] || !parts.get(cell).ingredient().test(units.get(i))) continue;
                seen[i] = true;
                if (owner[i] < 0 || place(owner[i], units, owner, seen)) {
                    owner[i] = cell;
                    return true;
                }
            }
            return false;
        }

        private Shortage assign(List<ItemStack> piles, int index) {
            if (index == parts.size()) return null;
            var part = parts.get(index);
            if (part.ingredient().isEmpty()) return assign(piles, index + 1);
            Shortage best = new Shortage(index, part.count());
            // Equivalent piles lead to the same search. At most four counted machine feeds.
            var tried = new java.util.HashSet<Integer>();
            for (var pile : piles) {
                if (pile.isEmpty() || !part.ingredient().test(pile)) continue;
                int available = Math.min(pile.getCount(), pile.getMaxStackSize());
                if (available < part.count()) {
                    if (best.slot == index && part.count() - available < best.missing)
                        best = new Shortage(index, part.count() - available);
                    continue;
                }
                int key = pile.getCount()*65 + pile.getMaxStackSize();
                for (int i = index + 1; i < parts.size(); i++)
                    key = key * 2 + (parts.get(i).ingredient().test(pile) ? 1 : 0);
                if (!tried.add(key)) continue;
                pile.shrink(part.count());
                Shortage next = assign(piles, index + 1);
                pile.grow(part.count());
                if (next == null) return null;
                if (next.slot > best.slot || next.slot == best.slot && next.missing < best.missing) best = next;
            }
            return best;
        }
    }

    public record Shortage(int slot, int missing) {}

    public static List<ItemStack> matchingStacks(List<ItemStack> inventory, java.util.function.Predicate<ItemStack> accepts) {
        List<ItemStack> piles = new ArrayList<>();
        for (var stack : inventory) {
            if (stack.isEmpty() || !accepts.test(stack)) continue;
            var same = piles.stream().filter(s -> ItemStack.isSameItemSameComponents(stack, s)).findFirst();
            if (same.isPresent()) same.get().grow(stack.getCount());
            else piles.add(stack.copy());
        }
        return piles;
    }

    /** Rebuild only when the loaded catalog changes. Keep station groups together across reloads. */
    public static List<Bill> catalog(Level level) {
        List<Bill> orders = new ArrayList<>();
        for (var holder : level.getRecipeManager().getRecipes()) {
            Bill bill = describe(level, holder);
            if (bill != null) orders.add(bill);
        }
        orders.sort(Comparator.comparing((Bill b) -> b.station().getDescriptionId()).thenComparing(Bill::id));
        return List.copyOf(orders);
    }

    private static Bill describe(Level level, RecipeHolder<?> holder) {
        var id = holder.id();
        var recipe = holder.value();
        var none = ItemStack.EMPTY;
        if (recipe instanceof FoundryRecipe r)
            return new Bill(id, new ItemStack(r.kind().block()), r.parts(), r.parts().size(), r.result(),
                    r.secondary(), r.energy(), 0, null, 0);
        if (recipe instanceof ProductionRecipe r && !r.service()) {
            var station = switch (r.kind()) {
                case MILL -> ProductionMachines.WIRE_MILL;
                case BENCH -> ProductionMachines.ELECTRONICS_WORKBENCH;
                case CRUSHER -> ProductionMachines.ORE_CRUSHER;
                case FURNACE -> ProductionMachines.ELECTRIC_FURNACE;
            };
            return new Bill(id, station.toStack(), r.parts(), r.parts().size(), r.result(), r.secondary(), r.energy(), 0, null, 0);
        }
        if (recipe instanceof ElectricPressRecipe r) {
            List<Part> parts = new ArrayList<>();
            parts.add(new Part(r.ingredient(), r.inputCount()));
            if (!r.fitting().isEmpty()) parts.add(new Part(r.fitting(), 1));
            return new Bill(id, ElectricalMachines.ELECTRIC_PRESS.toStack(), parts, parts.size(), r.result(), none, r.energy(), 0, null, 0);
        }
        if (recipe instanceof PressingRecipe r)
            return new Bill(id, WorkshopMachines.MECHANICAL_PRESS.toStack(), List.of(new Part(r.ingredient(), 1)),
                    1, r.result(), none, 0, r.work(), null, 0);
        if (recipe instanceof MillRecipe r && r.order() == MillRecipe.Order.BEARINGS && id.equals(r.order().key()))
            return new Bill(id, FieldWorks.UNITS.get(FieldBlock.Kind.MILL).toStack(), List.of(), 1, r.order().output(),
                    none, r.energy(), 0, r.order().grade, r.order().feed);
        if (recipe instanceof GasRecipe r && r.order().kind == FieldBlock.Kind.PROCESSOR && id.equals(r.order().key())) {
            var liner = GasProcess.linerStock();
            List<Part> parts = r.order() == GasRecipe.Order.LINER
                    ? List.of(new Part(DataComponentIngredient.of(true, liner), liner.getCount())) : List.of();
            return new Bill(id, FieldWorks.UNITS.get(r.order().kind).toStack(), parts, 1, r.order().product(),
                    none, r.energy(), 0, r.order().grades.getFirst(), r.amount(0));
        }
        if (!(recipe instanceof ShapedRecipe || recipe instanceof ShapelessRecipe || recipe instanceof SmeltingRecipe))
            return null;
        var result = recipe.getResultItem(level.registryAccess());
        if (result.isEmpty() || recipe.getIngredients().size() > 9) return null;
        var parts = recipe.getIngredients().stream().map(i -> new Part(i, 1)).toList();
        var station = recipe instanceof SmeltingRecipe ? Items.FURNACE : Items.CRAFTING_TABLE;
        return new Bill(id, new ItemStack(station), parts, recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3,
                result, none, 0, 0, null, 0);
    }

    private MaterialOrders() {}
}
