package exora.industry;

import exora.energy.FluidPipeBlock.Connection;
import exora.energy.MachineTank;
import exora.materials.Petroleum;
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
    boolean ejected;

    GasProcess(FieldUnit unit) {
        u = unit;
        selection = Order.first(u.kind);
        secondReturn =
                selection.inputs == 2 ? new MachineTank(() -> u.medium(1).fluid(), 2000, 64, u::now, u::dirty) : null;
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
    // Keep the existing B3 block state for the original feeds. The two new drum outputs distinguish the bulk orders.
    static Petroleum marker(Order o) {
        return switch (o) {
            case ROAD -> Petroleum.MOTOR;
            case STATION_BLEND -> Petroleum.STATION_OIL;
            case CARBON, GAS_ORDER -> Petroleum.GAS;
            case MATERIALS -> Petroleum.FEED;
            case LINER -> Petroleum.NAPHTHA;
            default -> Petroleum.CRUDE;
        };
    }
    boolean fitted() { return u.kind == Kind.DRUM && u.slots.getStackInSlot(1).is(FieldWorks.HEAD.get()); }
    boolean changeDie() {
        if (running() || u.recovery.amount() != 0 || extra() != 0) return false;
        var choices = switch (u.kind) {
            case PROCESSOR -> new Order[] {Order.RIGID, Order.RESILIENT, Order.LINER};
            case DRUM -> new Order[] {Order.BLEND, Order.ROAD, Order.MATERIALS, Order.STATION_BLEND};
            case CONVERTER -> new Order[] {Order.RETURN, Order.GAS_ORDER, Order.CARBON};
            default -> new Order[0];
        };
        for (int step = 1; step < choices.length; step++) {
            var next = choices[(java.util.Arrays.asList(choices).indexOf(selection) + step) % choices.length];
            if (next == Order.STATION_BLEND && !fitted()) continue;
            boolean fits = true;
            for (int i = 0; i < u.tanks.length; i++)
                if (next.grades.get(i) != selection.grades.get(i) && u.tanks[i].amount() != 0) fits = false;
            if (!fits) continue;
            selection = next;
            recipe = next.find(u.server().getRecipeManager());
            u.server().setBlockAndUpdate(u.getBlockPos(), u.getBlockState().setValue(FieldBlock.MEDIUM, marker(next)));
            if (u.kind == Kind.CONVERTER) {
                u.plan.grade(u.server(), next.grades.get(2));
                u.sound(FieldWorks.GATE.get(), .85f + .1f * (next.ordinal() - Order.RETURN.ordinal()));
            }
            WorksSection.changed(u.server(), u.getBlockPos());
            return true;
        }
        return false;
    }
    boolean linerReserved() { return running() && selection == Order.LINER; }
    static ItemStack linerStock() { return new ItemStack(FieldWorks.POLYMER.get(), 2); }
    boolean hasReturn() { return u.kind == Kind.PROCESSOR && !u.slots.getStackInSlot(3).isEmpty(); }

    State condition() {
        var r = terms();
        if (u.recovery.amount() > 0 || extra() > 0 || hasReturn()) return State.RECOVER;
        if (!running() && u.mode == 2) return State.IDLE;
        if (r == null) return State.NO_ORDER;
        if (selection == Order.STATION_BLEND && !fitted()) return State.NEED_HEAD;
        for (int i = selection.inputs; i < selection.grades.size(); i++)
            if (u.tanks[i].space() < r.amount(i))
                return i == selection.inputs ? State.FULL_A : i == 3 ? State.FULL_D : State.FULL_B;
        if ((u.kind == Kind.PROCESSOR || selection == Order.CARBON) && !BatchStock.fits(u.slots, 1, selection.product())) return State.CHUTE_FULL;
        if (!running())
            for (int i = 0; i < selection.inputs; i++)
                if (u.tanks[i].amount() < r.amount(i)) return i == 0 ? State.NEED_FEED : State.NEED_SECOND;
        if (!running()) {
            if (selection == Order.TOWER && !u.gasHeat()) {
                if (u.heatMode == 1) return State.NEED_GAS;
                if (u.slots.getStackInSlot(1).isEmpty()) return State.NO_HEAT;
            }
            if (selection == Order.LINER && u.slots.getStackInSlot(2).getCount() < 2) return State.NEED_ITEM;
        }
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
            if (u.power.getEnergyStored() == 0 || !u.usable() || condition() != State.RUN) return;
            if (selection == Order.TOWER) {
                boolean gas = u.gasHeat();
                if (!MachineTank.exchange(EXECUTE, new MachineTank.Change(u.tanks[0], -recipe.amount(0)),
                            new MachineTank.Change(u.tanks[4], gas ? -25 : 0)))
                    return;
                if (!gas) u.slots.extractItem(1, 1, false);
                u.burnedGas = gas;
            } else if (!apply(recipe, 0, selection.inputs))
                return;
            if (selection == Order.LINER) u.slots.extractItem(2, 2, false);
            job = recipe;
            u.serial++;
            u.revision++;
            if (u.kind == Kind.SEPARATOR) u.sound(SoundEvents.PISTON_CONTRACT, .6f);
        }
        u.grant = u.power.spend(demand());
        u.progress += u.grant;
        if (u.progress == job.energy() && condition() == State.RUN
                && apply(job, selection.inputs, selection.grades.size())) {
            if (u.kind == Kind.PROCESSOR || selection == Order.CARBON) BatchStock.merge(u.slots, 1, selection.product());
            if (selection == Order.TOWER) {
                var p = u.getBlockPos().relative(u.plan.facing.getCounterClockWise(), 2).relative(u.plan.facing);
                u.server().sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, p.getX() + .5,
                        p.getY() + .86, p.getZ() + .5, 2, .12, .05, .12, .025);
                u.sound(SoundEvents.FIRE_EXTINGUISH, .84f);
            }
            ejected = selection == Order.CARBON;
            settled = u.serial;
            job = null;
            u.progress = 0;
            u.phase = (u.phase + 1) % 1000;
            if (u.mode == 0) u.mode = 2;
            u.revision++;
            if (u.kind == Kind.DRESSER || u.kind == Kind.SEPARATOR) tap = 3;
            if (u.kind == Kind.CONVERTER)
                u.sound(FieldWorks.GATE.get(), selection == Order.CARBON ? .75f : 1.08f);
            else if (selection != Order.TOWER)
                u.sound(u.kind == Kind.PROCESSOR ? SoundEvents.IRON_TRAPDOOR_CLOSE : SoundEvents.TRIPWIRE_CLICK_ON, 1f);
        }
        u.dirty();
    }
    boolean cancel() {
        if (!u.held || !running() || u.recovery.amount() != 0 || extra() != 0) return false;
        if (linerReserved()) u.slots.setStackInSlot(3, linerStock());
        u.recovery.restore(job.amount(0));
        if (secondReturn != null) secondReturn.restore(job.amount(1));
        u.service = 5;
        u.progress = 0;
        job = null;
        return true;
    }
    void push(ServerLevel l) {
        switch (u.kind) {
            case TOWER -> {
                u.push(Role.TOWER_A);
                if (u.usable()) u.push(Role.TOWER_B);
                if (u.usable()) u.push(Role.TOWER_D);
            }
            case SEPARATOR, DRESSER -> {
                boolean sep = u.kind == Kind.SEPARATOR;
                u.push(sep ? Role.SEPARATOR_A : Role.DRESSER_A);
                if (u.usable()) u.push(sep ? Role.SEPARATOR_B : Role.DRESSER_B);
            }
            case CONVERTER -> u.push(Role.CONVERTER_A);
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
    static Connection connection(
            Kind k, net.minecraft.world.level.block.state.BlockState state, Direction side, Fluid fluid) {
        Direction f = state.getValue(FieldBlock.FACING);
        Petroleum m = state.getValue(FieldBlock.MEDIUM);
        var order = k == Kind.DRUM && m == Petroleum.STATION_OIL ? Order.STATION_BLEND
                : k == Kind.DRUM && m == Petroleum.MOTOR      ? Order.ROAD
                : k == Kind.DRUM && m == Petroleum.FEED         ? Order.MATERIALS
                : k == Kind.PROCESSOR && m == Petroleum.NAPHTHA ? Order.LINER
                                                                : Order.first(k);
        int i = socket(k, f, side);
        if (i < 0 || order.grades.get(i).fluid() != fluid) return Connection.NONE;
        return i == 2 ? Connection.OUTPUT : Connection.INPUT;
    }
    IFluidHandler port(Direction side) {
        var f = u.plan.facing;
        int i = socket(u.kind, f, side);
        var selected = selection;
        return i < 0
                ? null
                : u.tanks[i].port(i != 2, () -> selection == selected && u.usable() && !u.review && u.plan.facing == f);
    }
    IItemHandler items(Direction side) {
        if (u.kind != Kind.PROCESSOR) return null;
        if (side == Direction.UP)
            return new RangedWrapper(u.slots, 2, 3) {
                @Override
                public ItemStack insertItem(int i, ItemStack stack, boolean sim) {
                    return selection == Order.LINER && u.usable() && !u.review ? super.insertItem(i, stack, sim)
                                                                               : stack;
                }
                @Override
                public ItemStack extractItem(int i, int n, boolean sim) {
                    return ItemStack.EMPTY;
                }
            };
        if (side != u.plan.facing.getOpposite()) return null;
        return output(side);
    }
    IItemHandler carbonPort() { return output(Direction.DOWN); }
    private IItemHandler output(Direction side) {
        var facing = u.plan.facing;
        return new RangedWrapper(u.slots, 1, 2) {
            @Override
            public ItemStack insertItem(int i, ItemStack stack, boolean sim) {
                return stack;
            }
            @Override
            public ItemStack extractItem(int i, int amount, boolean sim) {
                return u.usable() && !u.review && facing == u.plan.facing && (side == Direction.DOWN || side == facing.getOpposite())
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
            if (selection == Order.TOWER) order.putString("heat", u.burnedGas ? "gas" : "charcoal");
            if (linerReserved()) order.putInt("polymer", 2);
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
            if (selection == Order.TOWER) {
                u.burnedGas = switch (order.getString("heat")) {
                    case "gas" -> true;
                    case "charcoal" -> false;
                    default -> throw new IllegalArgumentException("tower heat");
                };
            }
            if (linerReserved() && order.getInt("polymer") != 2) throw new IllegalArgumentException("liner stock");
            if (job.order() != selection || !selection.key().toString().equals(order.getString("recipe"))
                    || order.getLong("serial") != u.serial || settled >= u.serial || u.progress == 0 || other != 0
                    || u.recovery.amount() != 0)
                throw new IllegalArgumentException("process reservation");
        }
    }
}
