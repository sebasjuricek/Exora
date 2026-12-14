package exora.industry;

import exora.energy.MachineTank;
import exora.industry.FieldUnit.State;
import exora.industry.MillRecipe.Order;
import exora.materials.Petroleum;
import net.minecraft.core.Direction;
import net.minecraft.nbt.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

/** One input slot, a right-side chute and a separate, player-only return drawer. */
final class GreaseMill {
    private final FieldUnit u;
    Order selected = Order.BEARINGS;
    MillRecipe running;
    private MillRecipe recipe;
    private Object recipes;
    long settled;

    GreaseMill(FieldUnit unit) { u = unit; }
    MillRecipe terms() { return running != null ? running : recipe; }

    void refresh(RecipeManager manager) {
        if (recipes != manager.getRecipes()) {
            recipes = manager.getRecipes();
            recipe = selected.find(manager);
            u.revision++;
        }
    }

    boolean select() {
        if (running != null || u.recovery.amount() != 0 || !u.slots.getStackInSlot(3).isEmpty()) return false;
        Order next = Order.values()[(selected.ordinal() + 1) % Order.values().length];
        if (u.tanks[0].amount() != 0 && (next.grade != selected.grade || next.feed == 0)) return false;
        if (!u.slots.getStackInSlot(1).isEmpty()
                && !ItemStack.isSameItemSameComponents(u.slots.getStackInSlot(1), next.input()))
            return false;
        selected = next;
        recipes = null;
        refresh(u.server().getRecipeManager());
        u.line.setGrade(next.grade, false);
        return true;
    }

    boolean accepts(ItemStack stack) {
        return !selected.input().isEmpty() && ItemStack.isSameItemSameComponents(stack, selected.input());
    }
    boolean validSaved(int slot, ItemStack s) {
        if (slot == 1 || slot == 3) return accepts(s) && (slot != 3 || s.getCount() <= selected.input().getCount());
        for (var order : Order.values())
            if (!order.output().isEmpty() && ItemStack.isSameItemSameComponents(s, order.output())) return true;
        return false;
    }
    IItemHandler port(Direction face) {
        var f = u.plan.facing;
        boolean input = face == Direction.UP;
        if (!input && face != f.getCounterClockWise()) return null;
        int slot = input ? 1 : 2;
        return new RangedWrapper(u.slots, slot, slot + 1) {
            private boolean available() {
                return !u.review && u.usable() && u.plan.facing == f;
            }
            @Override
            public ItemStack insertItem(int i, ItemStack s, boolean simulate) {
                return input && available() && accepts(s) ? super.insertItem(i, s, simulate) : s;
            }
            @Override
            public ItemStack extractItem(int i, int n, boolean simulate) {
                return !input && available() ? super.extractItem(i, n, simulate) : ItemStack.EMPTY;
            }
        };
    }
    State condition() {
        if (u.recovery.amount() > 0 || !u.slots.getStackInSlot(3).isEmpty()) return State.RECOVER;
        if (running == null && u.mode == 2) return State.IDLE;
        if (terms() == null) return State.NO_ORDER;
        if (u.tanks[1].space() < selected.product) return State.BITUMEN_FULL;
        if (!selected.output().isEmpty() && !BatchStock.fits(u.slots, 2, selected.output())) return State.CHUTE_FULL;
        if (running == null) {
            if (u.tanks[0].amount() < selected.feed) return State.NEED_FEED;
            var item = selected.input();
            var queued = u.slots.getStackInSlot(1);
            if (!item.isEmpty() && (!accepts(queued) || queued.getCount() < item.getCount())) return State.NEED_ITEM;
        }
        return State.RUN;
    }
    int demand() { return Math.min(terms().rate(), terms().energy() - u.progress); }
    void work() {
        if (running == null) {
            if (u.power.getEnergyStored() == 0
                    || !MachineTank.exchange(EXECUTE, new MachineTank.Change(u.tanks[0], -selected.feed)))
                return;
            if (!selected.input().isEmpty()) u.slots.extractItem(1, selected.input().getCount(), false);
            running = recipe;
            u.serial++;
            u.revision++;
        }
        u.grant = u.power.spend(demand());
        u.progress += u.grant;
        // All writes are local. Inventory and tank callbacks only mark the owning chunk dirty.
        if (u.progress == running.energy() && condition() == State.RUN
                && MachineTank.exchange(EXECUTE, new MachineTank.Change(u.tanks[1], selected.product))) {
            var result = selected.output();
            if (!result.isEmpty()) {
                BatchStock.merge(u.slots, 2, result);
                u.phase = (u.phase + 1) % 1000;
            }
            settled = u.serial;
            running = null;
            u.progress = 0;
            if (u.mode == 0) u.mode = 2;
            u.revision++;
            u.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.2f);
        }
        u.dirty();
    }
    boolean cancel() {
        if (!u.held || running == null || !u.slots.getStackInSlot(3).isEmpty() || u.recovery.amount() != 0)
            return false;
        u.recovery.restore(selected.feed);
        u.slots.setStackInSlot(3, selected.input());
        u.service = selected.feed == 0 ? 0 : 5;
        running = null;
        u.progress = 0;
        return true;
    }

    void save(CompoundTag n, boolean sealed) {
        n.putString("selection", selected.id);
        n.putLong("settled", settled);
        if (running == null) return;
        if (sealed) {
            n.putInt("recovery", selected.feed);
            return;
        }
        var order = (CompoundTag) MillRecipe.CODEC.codec().encodeStart(NbtOps.INSTANCE, running).getOrThrow();
        order.putString("recipe", selected.key().toString());
        order.putInt("schema", 1);
        order.putInt("paid", u.progress);
        n.put("mill", order);
    }
    void load(CompoundTag n) {
        selected = Order.valueOf(n.getString("selection").toUpperCase(java.util.Locale.ROOT));
        if (FieldSave.grade(n) != selected.grade) throw new IllegalArgumentException("mill inlet");
        settled = n.getLong("settled");
        recipes = null;
        if (settled < 0 || settled > u.serial || u.recovery.amount() > selected.feed)
            throw new IllegalArgumentException("mill ledger");
        if (n.contains("mill")) {
            var order = n.getCompound("mill");
            running = MillRecipe.CODEC.codec().parse(NbtOps.INSTANCE, order).getOrThrow();
            u.progress = FieldSave.value(order, "paid", running.energy());
            if (order.getInt("schema") != 1 || !selected.key().toString().equals(order.getString("recipe"))
                    || running.order() != selected || settled >= u.serial || u.progress == 0 || u.recovery.amount() != 0
                    || n.contains("slot3"))
                throw new IllegalArgumentException("mill order");
        }
    }
}
