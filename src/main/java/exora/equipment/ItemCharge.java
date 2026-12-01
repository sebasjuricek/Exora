package exora.equipment;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Charge and service condition for portable Exora equipment. Both live on the stack itself so a
 * tool keeps its state through crafting, containers, death and world reload without a registry.
 *
 * <p>Wear uses the specification's rule: every 100 completed wear units remove 100 FE of maximum
 * capacity, with a floor of 2,000 FE. Residual wear below the next threshold is kept.</p>
 */
public final class ItemCharge {
    public static final int BASE_CAPACITY = 4000;
    public static final int MINIMUM_CAPACITY = 2000;
    public static final int WEAR_PER_STEP = 100;
    public static final int CAPACITY_PER_STEP = 100;
    public static final int MAX_USEFUL_WEAR = (BASE_CAPACITY - MINIMUM_CAPACITY) / CAPACITY_PER_STEP * WEAR_PER_STEP;

    private static final String ENERGY = "exora_energy";
    private static final String WEAR = "exora_wear";

    private ItemCharge() {}

    public static int energy(ItemStack stack) {
        return read(stack).getInt(ENERGY);
    }

    public static void setEnergy(ItemStack stack, int value) {
        int clamped = Math.max(0, Math.min(capacity(stack), value));
        write(stack, tag -> tag.putInt(ENERGY, clamped));
    }

    public static int wear(ItemStack stack) {
        return read(stack).getInt(WEAR);
    }

    public static void setWear(ItemStack stack, int value) {
        int clamped = Math.max(0, value);
        write(stack, tag -> tag.putInt(WEAR, clamped));
        if (energy(stack) > capacity(stack)) setEnergy(stack, capacity(stack));
    }

    /** Adds wear from a successful powered action and clamps the charge to any lowered capacity. */
    public static void addWear(ItemStack stack, int amount) {
        if (amount <= 0) return;
        int wear = wear(stack);
        if (wear >= MAX_USEFUL_WEAR) return;
        setWear(stack, Math.min(MAX_USEFUL_WEAR, wear + amount));
    }

    public static int capacity(ItemStack stack) {
        int base = stack.getItem() instanceof Chargeable piece ? piece.capacity() : BASE_CAPACITY;
        if (!(stack.getItem() instanceof Chargeable piece) || !piece.wears()) return base;
        int steps = Math.min(wear(stack), MAX_USEFUL_WEAR) / WEAR_PER_STEP;
        int reduced = base - steps * CAPACITY_PER_STEP;
        return Math.max(Math.min(MINIMUM_CAPACITY, base), reduced);
    }

    public static int cost(ItemStack stack) {
        return stack.getItem() instanceof Chargeable piece ? piece.actionCost() : 20;
    }

    public static boolean hasCharge(ItemStack stack, int cost) {
        return energy(stack) >= cost;
    }

    /** @return whether the piece can pay for one powered action right now. */
    public static boolean isPowered(ItemStack stack) {
        return hasCharge(stack, cost(stack));
    }

    /** Spends charge for one powered action. */
    public static boolean spend(ItemStack stack, int cost) {
        if (!hasCharge(stack, cost)) return false;
        setEnergy(stack, energy(stack) - cost);
        return true;
    }

    /** Moves up to {@code amount} FE into the stack and returns what was accepted. */
    public static int insert(ItemStack stack, int amount) {
        if (amount <= 0) return 0;
        int room = capacity(stack) - energy(stack);
        int accepted = Math.min(room, amount);
        if (accepted > 0) setEnergy(stack, energy(stack) + accepted);
        return Math.max(0, accepted);
    }

    /** Removes up to {@code amount} FE from the stack and returns what was taken. */
    public static int extract(ItemStack stack, int amount) {
        if (amount <= 0) return 0;
        int taken = Math.min(energy(stack), amount);
        if (taken > 0) setEnergy(stack, energy(stack) - taken);
        return taken;
    }

    /** Clears all wear and restores the original capacity without adding charge. */
    public static void service(ItemStack stack) {
        write(stack, tag -> tag.putInt(WEAR, 0));
        if (energy(stack) > capacity(stack)) setEnergy(stack, capacity(stack));
    }

    public static boolean needsService(ItemStack stack) {
        return wear(stack) > 0;
    }

    private static CompoundTag read(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    private static void write(ItemStack stack, java.util.function.Consumer<CompoundTag> action) {
        stack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(action));
    }
}
