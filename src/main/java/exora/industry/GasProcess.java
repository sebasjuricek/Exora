package exora.industry;

import exora.energy.FluidPipeBlock.Connection;
import exora.energy.MachineTank;
import exora.industry.FieldBlock.Kind;
import exora.industry.FieldUnit.State;
import exora.industry.GasRecipe.Order;
import exora.industry.WorksSection.Role;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

/** The gas house owns no network stock. Both sides of a split or blend always settle on one FieldUnit. */
final class GasProcess {
    private final FieldUnit u;
    final MachineTank secondReturn;
    Order selection;
    private GasRecipe recipe, job;
    private Object recipes;
    private long settled;
    private int tap;

    GasProcess(FieldUnit unit) {
        u = unit;
        selection = Order.first(u.kind);
        secondReturn =
                u.kind == Kind.DRUM ? new MachineTank(() -> u.medium(1).fluid(), 2000, 64, u::now, u::dirty) : null;
    }
    boolean running() { return job != null; }
    GasRecipe terms() { return running() ? job : recipe; }
    int extra() { return secondReturn == null ? 0 : secondReturn.amount(); }
    void refresh(RecipeManager manager) {
        if (recipes != manager.getRecipes()) {
            recipes = manager.getRecipes();
            recipe = selection.find(manager);
            u.revision++;
        }
        if (tap > 0 && --tap == 0) u.sound(SoundEvents.TRIPWIRE_CLICK_OFF, 1.35f);
    }
    boolean changeDie() {
        if (u.kind != Kind.PROCESSOR || running() || u.recovery.amount() > 0) return false;
        selection = selection == Order.RIGID ? Order.RESILIENT : Order.RIGID;
        recipe = selection.find(u.server().getRecipeManager());
        return true;
    }
    State condition() {
        var r = terms();
        if (u.recovery.amount() > 0 || extra() > 0) return State.RECOVER;
        if (!running() && u.mode == 2) return State.IDLE;
        if (r == null) return State.NO_ORDER;
        for (int i = selection.inputs; i < u.tanks.length; i++)
            if (u.tanks[i].space() < r.amount(i)) return i == selection.inputs ? State.FULL_A : State.FULL_B;
        if (u.kind == Kind.PROCESSOR && !BatchStock.fits(u.slots, 1, selection.product())) return State.CHUTE_FULL;
        if (!running())
            for (int i = 0; i < selection.inputs; i++)
                if (u.tanks[i].amount() < r.amount(i)) return i == 0 ? State.NEED_FEED : State.NEED_SECOND;
        return State.RUN;
    }
    int demand() { return Math.min(terms().energy() - u.progress, terms().rate()); }
    private boolean apply(GasRecipe r, int first, int end) {
        var changes = new MachineTank.Change[end - first];
        for (int i = first; i < end; i++)
            changes[i - first] = new MachineTank.Change(u.tanks[i], r.ports().get(i).delta());
        return MachineTank.exchange(EXECUTE, changes);
    }
    void work() {
        if (!running()) {
            if (u.power.getEnergyStored() == 0 || !apply(recipe, 0, selection.inputs)) return;
            job = recipe;
            u.serial++;
            u.revision++;
            if (u.kind == Kind.SEPARATOR) u.sound(SoundEvents.PISTON_CONTRACT, .6f);
        }
        u.grant = u.power.spend(demand());
        u.progress += u.grant;
        if (u.progress == job.energy() && condition() == State.RUN && apply(job, selection.inputs, u.tanks.length)) {
            if (u.kind == Kind.PROCESSOR) BatchStock.merge(u.slots, 1, selection.product());
            settled = u.serial;
            job = null;
            u.progress = 0;
            u.phase = (u.phase + 1) % 1000;
            if (u.mode == 0) u.mode = 2;
            u.revision++;
            if (u.kind == Kind.DRESSER || u.kind == Kind.SEPARATOR) tap = 3;
            u.sound(u.kind == Kind.PROCESSOR ? SoundEvents.IRON_TRAPDOOR_CLOSE : SoundEvents.TRIPWIRE_CLICK_ON, 1f);
        }
        u.dirty();
    }
    boolean cancel() {
        if (!u.held || !running() || u.recovery.amount() != 0 || extra() != 0) return false;
        u.recovery.restore(job.amount(0));
        if (secondReturn != null) secondReturn.restore(job.amount(1));
        u.service = 5;
        u.progress = 0;
        job = null;
        return true;
    }
    void push(ServerLevel l) {
        switch (u.kind) {
            case SEPARATOR, DRESSER -> {
                boolean sep = u.kind == Kind.SEPARATOR;
                u.push(sep ? Role.SEPARATOR_A : Role.DRESSER_A);
                if (u.usable()) u.push(sep ? Role.SEPARATOR_B : Role.DRESSER_B);
            }
            case DRUM -> u.tanks[2].push(l, u.getBlockPos(), u.plan.facing.getOpposite(), 64);
            default -> {
            }
        }
    }
    static int socket(Kind kind, Direction f, Direction face) {
        if (kind != Kind.DRUM && kind != Kind.PROCESSOR) return -1;
        if (face == f.getClockWise()) return 0;
        if (kind == Kind.DRUM) {
            if (face == f.getCounterClockWise()) return 1;
            if (face == f.getOpposite()) return 2;
        }
        return -1;
    }
    static Connection connection(Kind k, Direction f, Direction side, Fluid fluid) {
        int i = socket(k, f, side);
        if (i < 0 || Order.first(k).grades.get(i).fluid() != fluid) return Connection.NONE;
        return i == 2 ? Connection.OUTPUT : Connection.INPUT;
    }
    IFluidHandler port(Direction side) {
        var f = u.plan.facing;
        int i = socket(u.kind, f, side);
        return i < 0 ? null : u.tanks[i].port(i != 2, () -> u.usable() && !u.review && u.plan.facing == f);
    }
    IItemHandler items(Direction side) {
        if (u.kind != Kind.PROCESSOR || side != u.plan.facing.getOpposite()) return null;
        return new RangedWrapper(u.slots, 1, 2) {
            @Override
            public ItemStack insertItem(int i, ItemStack stack, boolean sim) {
                return stack;
            }
            @Override
            public ItemStack extractItem(int i, int amount, boolean sim) {
                return u.usable() && !u.review && side == u.plan.facing.getOpposite()
                        ? super.extractItem(i, amount, sim)
                        : ItemStack.EMPTY;
            }
        };
    }
    void save(CompoundTag n, boolean sealed) {
        n.putInt("processVersion", 1);
        n.putString("die", selection.getSerializedName());
        n.putLong("settled", settled);
        n.putInt("secondReturn", extra());
        if (!running()) return;
        if (sealed) {
            n.putInt("recovery", job.amount(0));
            if (secondReturn != null) n.putInt("secondReturn", job.amount(1));
        } else {
            var order = (CompoundTag) GasRecipe.CODEC.codec().encodeStart(NbtOps.INSTANCE, job).getOrThrow();
            order.putString("recipe", selection.key().toString());
            order.putInt("paid", u.progress);
            order.putLong("serial", u.serial);
            n.put("process", order);
        }
    }
    void load(CompoundTag n) {
        if (n.getInt("processVersion") != 1) throw new IllegalArgumentException("process version");
        selection = Order.valueOf(n.getString("die").toUpperCase(java.util.Locale.ROOT));
        settled = n.getLong("settled");
        if (selection.kind != u.kind || settled < 0 || settled > u.serial)
            throw new IllegalArgumentException("process identity");
        int other = FieldSave.value(n, "secondReturn", secondReturn == null ? 0 : 2000);
        if (secondReturn != null) secondReturn.restore(other);
        if (n.contains("process")) {
            var order = n.getCompound("process");
            job = GasRecipe.CODEC.codec().parse(NbtOps.INSTANCE, order).getOrThrow();
            u.progress = FieldSave.value(order, "paid", job.energy());
            if (job.order() != selection || !selection.key().toString().equals(order.getString("recipe"))
                    || order.getLong("serial") != u.serial || settled >= u.serial || u.progress == 0 || other != 0
                    || u.recovery.amount() != 0)
                throw new IllegalArgumentException("process reservation");
        }
    }
}
