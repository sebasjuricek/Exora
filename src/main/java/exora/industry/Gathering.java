package exora.industry;

import exora.core.LoadedBlocks;
import exora.energy.*;
import exora.industry.FieldBlock.Kind;
import exora.industry.FieldUnit.State;
import exora.materials.Petroleum;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import static exora.energy.FluidPipeBlock.Connection;
import static exora.industry.FieldBlock.*;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

/** Behaviors on the existing field controller. A fitting always ends the incoming discovery. */
final class Gathering {
    private final FieldUnit u;
    final GreaseMill mill;
    private final History meter;
    private boolean latched, connected, pulling, stalled;
    private int floorIndex, delivered;
    private int observed, observedCapacity;
    private long lastFlow = -100;
    private FluidRoutes.Inspection route;
    private long inspectTick = Long.MIN_VALUE;
    private FluidStack unexpected = FluidStack.EMPTY;
    private Petroleum across = Petroleum.CRUDE;

    Gathering(FieldUnit unit) {
        u = unit;
        mill = u.kind == Kind.MILL ? new GreaseMill(u) : null;
        meter = u.kind == Kind.METER ? new History() : null;
    }
    void listen() {
        if (u.kind == Kind.STATION || u.kind.inline())
            for (int i = 0; i < u.tanks.length; i++) {
                if (i == 0 && u.kind == Kind.STATION) continue;
                u.tanks[i].onDischarge(n -> {
                    lastFlow = u.now();
                    stalled = false;
                    if (meter != null) meter.record(u.now(), n);
                    if (u.kind == Kind.STATION) delivered = Math.min(Integer.MAX_VALUE - n, delivered) + n;
                });
            }
    }

    // Signed, one-based tank index. Positive is an inlet. A crossing's second arrow runs operator-left.
    static int socket(Kind k, Direction front, Direction side) {
        if (side == null || side.getAxis().isVertical() || k.sensor()) return 0;
        if (k == Kind.MILL) return side == front.getClockWise() ? 1 : side == front.getOpposite() ? -2 : 0;
        if (side == front.getOpposite()) return 1;
        if (k == Kind.PRIORITY) return side.getAxis() != front.getAxis() ? -1 : 0;
        if (side == front) return k == Kind.STATION ? -2 : -1;
        if (k == Kind.CROSS) return side == front.getClockWise() ? -2 : 2;
        return 0;
    }

    static Connection connection(Kind k, BlockState s, Direction side, Fluid fluid) {
        int slot = socket(k, s.getValue(FACING), side);
        if (slot == 0) return Connection.NONE;
        var oil = k == Kind.MILL && slot < 0             ? Petroleum.BITUMEN
                : k == Kind.CROSS && Math.abs(slot) == 2 ? s.getValue(SECOND)
                                                         : s.getValue(MEDIUM);
        if (oil.fluid() != fluid) return Connection.NONE;
        return slot > 0 ? Connection.INPUT : Connection.OUTPUT;
    }
    private Direction primary() {
        return u.mode == 0 ? u.plan.facing.getClockWise() : u.plan.facing.getCounterClockWise();
    }
    private int floor() { return floorIndex == 0 ? 0 : floorIndex == 1 ? 25 : 100; }
    private int goal() { return u.mode == 0 ? Integer.MAX_VALUE : u.mode == 1 ? 1000 : 4000; }
    private int active() { return u.kind == Kind.CROSS ? u.mode : 0; }
    private boolean isolated() { return u.kind.inline() && u.paused(); }
    boolean call() { return connected && !u.held && !u.review && u.quarantine == null && (latched != (u.mode == 1)); }
    int signal() { return call() ? 15 : 0; }
    boolean busy() { return pulling; }
    boolean hasUnexpected() { return !unexpected.isEmpty(); }
    boolean running() { return mill != null && mill.running != null; }
    IItemHandler items(Direction side) { return mill == null ? null : mill.port(side); }

    IFluidHandler port(Direction face) {
        if (face == Direction.UP && u.kind == Kind.STATION) return recoveryPort();
        var f = u.plan.facing;
        int socket = socket(u.kind, f, face);
        if (socket == 0) return null;
        int index = Math.abs(socket) - 1;
        var grade = u.medium(index);
        return u.tanks[index].port(socket > 0,
                ()
                        -> u.usable() && u.plan.facing == f && u.medium(index) == grade && !u.review && !pulling
                        && !isolated() && (socket < 0 || mill == null || mill.selected.feed != 0),
                () -> u.kind == Kind.PRIORITY && face != primary() ? floor() : 0);
    }

    // A provider breaking the exact-drain contract cannot silently mix or void fluid. Hold for top extraction.
    private IFluidHandler recoveryPort() {
        return new IFluidHandler() {
            public int getTanks() {
                return 1;
            }
            public FluidStack getFluidInTank(int i) {
                return unexpected.copy();
            }
            public int getTankCapacity(int i) {
                return Math.max(64, unexpected.getAmount());
            }
            public boolean isFluidValid(int i, FluidStack stack) {
                return false;
            }
            public int fill(FluidStack stack, FluidAction action) {
                return 0;
            }
            public FluidStack drain(FluidStack stack, FluidAction action) {
                return FluidStack.isSameFluidSameComponents(stack, unexpected) ? drain(stack.getAmount(), action)
                                                                               : FluidStack.EMPTY;
            }
            public FluidStack drain(int n, FluidAction action) {
                if (!u.usable() || u.review || pulling || !u.held || unexpected.isEmpty() || n <= 0)
                    return FluidStack.EMPTY;
                var result = unexpected.copyWithAmount(Math.min(n, unexpected.getAmount()));
                if (action.execute()) {
                    unexpected.shrink(result.getAmount());
                    u.dirty();
                }
                return result;
            }
        };
    }

    int trayIndex(int service) {
        if (service == 5) return -1;
        return service == 2 && (mill != null || u.kind == Kind.STATION) ? 1 : active();
    }
    boolean validService(int service) {
        if (service == 0) return true;
        if (u.kind.sensor()) return false;
        return service == 1 || service == 2 || service == 4 || (service == 5 && mill != null);
    }
    boolean trayAllowed() {
        return !pulling && (u.service != 1 || !isolated() && (mill == null || mill.selected.feed != 0))
                && (u.service != 2 || !isolated());
    }

    void before(ServerLevel l) {
        if (mill != null) mill.refresh(l.getRecipeManager());
        if (u.kind.sensor()) {
            boolean previous = call();
            var pos = u.getBlockPos().relative(u.plan.facing.getOpposite());
            connected = false;
            observed = observedCapacity = 0;
            var neighbor = LoadedBlocks.loadedState(l, pos) == null ? null : l.getBlockEntity(pos);
            if (u.kind == Kind.RELAY) {
                if (neighbor instanceof exora.energy.BatteryBankEntity bank && !bank.isRemoved()) {
                    int floor = bank.neutralReserve();
                    observed = Math.max(0, bank.stored() - floor);
                    observedCapacity = bank.capacity() - floor;
                    connected = observedCapacity > 0;
                    // At either threshold the previous call survives, including across a reload.
                    boolean old = latched;
                    if (4L * observed < observedCapacity) latched = true;
                    else if (4L * observed > 3L * observedCapacity) latched = false;
                    if (old != latched) u.dirty();
                }
            } else if (neighbor instanceof FieldUnit tank
                    && tank.kind.storage() && tank.usable()) {
                observed = tank.tanks[0].amount();
                connected = true;
                boolean old = latched;
                observedCapacity = FieldUnit.capacity(tank.kind, 0);
                int quarter = observedCapacity / 4;
                if (observed <= quarter)
                    latched = true;
                else if (observed >= 3 * quarter)
                    latched = false;
                if (old != latched) u.dirty();
            }
            if (previous != call()) notifySwitch();
        }
    }

    void notifySwitch() {
        if (u.kind.sensor()) u.server().updateNeighborsAt(u.getBlockPos(), u.getBlockState().getBlock());
    }

    void dispatch(ServerLevel l, boolean batch) {
        var f = u.plan.facing;
        var pos = u.getBlockPos();
        if (batch && !isolated()) {
            if (mill != null)
                u.tanks[1].push(l, pos, f.getOpposite(), 64);
            else if (u.kind == Kind.STATION)
                u.tanks[1].push(l, pos, f, 64);
            else if (u.kind == Kind.PRIORITY) {
                int sent = u.tanks[0].push(l, pos, primary(), 64);
                if (u.usable() && !isolated())
                    u.tanks[0].push(
                            l, pos, primary().getOpposite(), Math.min(64 - sent, u.tanks[0].amount() - floor()));
            } else if (u.kind.inline()) {
                int sent = u.tanks[0].push(l, pos, f, 64);
                stalled = sent == 0 && u.tanks[0].amount() > 0;
                if (u.kind == Kind.CROSS && u.usable()) u.tanks[1].push(l, pos, f.getClockWise(), 64);
            }
        }
        if (u.kind != Kind.STATION || u.paused() || hasUnexpected() || !u.usable() || u.tanks[1].space() == 0
                || u.tanks[0].amount() != 0 || u.tanks[0].receivedSince(u.now() - 1) || u.lifted >= goal())
            return;
        var neighbor = pos.relative(f.getOpposite());
        var state = LoadedBlocks.loadedState(l, neighbor);
        if (state == null || state.isAir() || state.getBlock() instanceof FluidPipeBlock) return;
        if (state.getBlock() instanceof FieldBlock block
                && (block.kind != Kind.TANK || !(l.getBlockEntity(neighbor) instanceof FieldUnit t) || t.mode != 0))
            return;
        pulling = true;
        try {
            var source = l.getCapability(Capabilities.FluidHandler.BLOCK, neighbor, f);
            unexpected = u.tanks[0].pull(source, Math.min(64, goal() - u.lifted),
                    () -> u.usable() && !u.paused() && LoadedBlocks.loadedState(l, neighbor) == state);
            if (hasUnexpected()) {
                u.held = true;
                u.revision++;
                u.dirty();
            }
        } finally {
            pulling = false;
        }
    }

    State condition() {
        if (u.kind.sensor()) return !connected ? State.DISCONNECTED : call() ? State.CALL : State.IDLE;
        if (mill != null) return mill.condition();
        if (u.kind == Kind.STATION) {
            if (hasUnexpected()) return State.REJECT;
            if (u.lifted >= goal()) return State.COMPLETE;
            if (u.tanks[1].space() == 0) return State.DELIVERY_FULL;
            return u.tanks[0].amount() == 0 ? State.NEED_FEED : State.RUN;
        }
        if (meter != null && stalled && u.tanks[0].amount() > 0) {
            var info = inspect();
            if (info.oversized()) return State.OVERSIZE;
            if (info.edge() && info.boundary() != null && LoadedBlocks.loadedState(u.server(), info.boundary()) == null)
                return State.EDGE;
            return info.boundary() == null ? State.NO_ROUTE : State.STALLED;
        }
        if (u.now() - lastFlow < 5) return State.FLOW;
        return u.tanks[active()].space() == 0     ? State.CHAMBER_FULL
                : u.tanks[active()].amount() == 0 ? State.EMPTY
                                                  : State.IDLE;
    }
    private FluidRoutes.Inspection inspect() {
        if (route == null || inspectTick != u.now()) {
            route = FluidRoutes.inspect(u.server(), u.getBlockPos(), u.plan.facing, u.medium(0).fluid());
            inspectTick = u.now();
        }
        return route;
    }

    int demand() {
        if (mill != null) return mill.demand();
        return Math.min(Math.min(16, u.tanks[0].amount()), Math.min(u.tanks[1].space(), goal() - u.lifted));
    }
    void work() {
        if (!u.usable()) return;
        if (mill != null) {
            mill.work();
            return;
        }
        int n = Math.min(demand(), u.power.getEnergyStored());
        if (n <= 0
                || !MachineTank.exchange(
                        EXECUTE, new MachineTank.Change(u.tanks[0], -n), new MachineTank.Change(u.tanks[1], n)))
            return;
        u.grant = u.power.spend(n);
        u.lifted += n;
        u.phase = (u.phase + n) % 256;
        if (u.lifted == goal()) {
            u.sound(SoundEvents.TRIPWIRE_CLICK_ON, 1.25f);
            u.revision++;
        }
        u.dirty();
    }

    void setGrade(Petroleum grade, boolean second) {
        var pos = u.getBlockPos();
        if (second) across = grade;
        u.server().setBlockAndUpdate(pos, u.getBlockState().setValue(second ? SECOND : MEDIUM, grade));
        WorksSection.changed(u.server(), pos);
        inspectTick = Long.MIN_VALUE;
    }
    void restoreAcross() {
        if (u.kind == Kind.CROSS) setGrade(across, true);
    }
    boolean command(int action) {
        if (pulling) return false;
        switch (action) {
            case 1 -> {
                if (u.kind == Kind.STATION) {
                    if (u.lifted > 0 && u.lifted < goal() && u.mode != 0 && !u.held) return false;
                    u.lifted = 0;
                    u.mode = (u.mode + 1) % 3;
                } else if (mill != null)
                    u.mode = (u.mode + 1) % 3;
                else if (u.kind == Kind.SWITCH || u.kind == Kind.CROSS || u.kind == Kind.PRIORITY)
                    u.mode = 1 - u.mode;
                else
                    return false;
            }
            case 3 -> {
                if (mill != null) return mill.select();
                int i = active();
                if (u.kind.sensor() || u.tanks[i].amount() != 0
                        || u.kind == Kind.STATION
                                && (u.tanks[1].amount() != 0 || hasUnexpected() || u.power.getEnergyStored() != 0
                                        || u.mode != 0 && u.lifted != 0 && u.lifted < goal()))
                    return false;
                var grades = Petroleum.values();
                setGrade(grades[(u.medium(i).ordinal() + 1) % grades.length], i == 1);
                if (u.kind == Kind.STATION) {
                    u.lifted = 0;
                    delivered = 0;
                }
                if (meter != null) meter.reset();
                stalled = false;
            }
            case 4 -> {
                if (mill != null) return mill.cancel();
                if (u.kind == Kind.PRIORITY)
                    floorIndex = (floorIndex + 1) % 3;
                else if (u.kind == Kind.STATION && u.lifted == goal())
                    u.lifted = 0;
                else
                    return false;
            }
            default -> {
                return false;
            }
        }
        return true;
    }
    int read(int i) {
        if (mill != null && i == 13) return mill.terms() == null ? 0 : mill.terms().energy();
        if (i == 19) return running() ? 1 : 0;
        if (i == 12) return mill != null ? u.progress : u.lifted;
        if (i == 23) return mill == null ? 16 : mill.terms() == null ? 0 : mill.terms().rate();
        if (i == 28)
            return mill != null               ? mill.selected.ordinal()
                    : u.kind == Kind.PRIORITY ? floor()
                    : u.kind.sensor()   ? observed
                                              : delivered;
        if (i == 29) return u.medium(active()).ordinal();
        if (i == 30) return u.tanks[active()].lastSecond();
        if (i == 31 && u.kind.sensor()) return observedCapacity;
        if (i == 31) return u.tanks.length > 1 ? u.tanks[1].lastSecond() : 0;
        if (meter != null) {
            if (i == 32) return meter.total(u.now(), 20);
            if (i == 33) return meter.total(u.now(), 200);
            var info = inspect();
            var dest = info.boundary();
            if (i == 34) return info.nodes() + (info.edge() ? 256 : 0) + (dest == null ? 512 : 0);
            if (i == 35)
                return dest == null
                        ? 0
                        : dest.getX() - u.getBlockPos().getX() + (dest.getY() - u.getBlockPos().getY()) * 512
                                + (dest.getZ() - u.getBlockPos().getZ()) * 262144;
        }
        return 0;
    }

    void save(CompoundTag n, HolderLookup.Provider registry, boolean sealed) {
        n.putInt("gathering", 1);
        n.putInt("floor", floorIndex);
        n.putInt("delivered", delivered);
        n.putBoolean("latched", latched);
        if (u.kind == Kind.CROSS) n.putString("across", u.medium(1).id);
        if (hasUnexpected()) n.put("unexpected", unexpected.save(registry));
        if (mill != null) mill.save(n, sealed);
    }
    void load(CompoundTag n, HolderLookup.Provider registry, boolean placing) {
        if (n.getInt("gathering") != 1) throw new IllegalArgumentException("gathering version");
        floorIndex = FieldSave.value(n, "floor", 2);
        delivered = FieldSave.value(n, "delivered", Integer.MAX_VALUE);
        latched = n.getBoolean("latched");
        if (u.kind == Kind.CROSS) {
            across = FieldSave.grade(n, "across");
            if (!placing && across != u.medium(1)) throw new IllegalArgumentException("crossing grade");
        }
        if (n.contains("unexpected")) {
            if (u.kind != Kind.STATION) throw new IllegalArgumentException("unexpected receipt");
            unexpected = FluidStack.parse(registry, n.getCompound("unexpected")).orElseThrow();
        }
        if (u.kind == Kind.STATION && (u.lifted > goal() || u.phase >= 256))
            throw new IllegalArgumentException("parcel");
        if (u.kind != Kind.STATION && u.lifted != 0 || u.kind != Kind.PRIORITY && floorIndex != 0
                || u.kind != Kind.STATION && delivered != 0 || !u.kind.sensor() && latched
                || mill == null && n.contains("mill"))
            throw new IllegalArgumentException("unsupported gathering state");
        if (mill != null) mill.load(n);
    }

    /** Sliding windows of completed ticks, no tick-rate extrapolation and no offline throughput. */
    private static final class History {
        final long[] stamps = new long[201];
        final int[] amounts = new int[201];
        void reset() { java.util.Arrays.fill(amounts, 0); }
        void record(long tick, int n) {
            int i = Math.floorMod(tick, 201);
            if (stamps[i] != tick) {
                amounts[i] = 0;
                stamps[i] = tick;
            }
            amounts[i] += n;
        }
        int total(long tick, int span) {
            int result = 0;
            for (int i = 0; i < 201; i++)
                if (stamps[i] < tick && stamps[i] >= tick - span) result += amounts[i];
            return result;
        }
    }
}
