package exora.industry;

import exora.energy.LocalPowerGrid;
import exora.energy.PowerBuffer;
import exora.industry.FieldUnit.State;
import exora.industry.GasRecipe.Order;
import exora.worlds.ReserveProfile;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** A ratio applies to accepted FE, never to independently offered engine loads. */
final class LoadGovernor {
    private static final int CAP = 4096, IN = 192, OUT = 256;
    private final FieldUnit unit;
    private final PowerBuffer left, right;
    private int remainder, exported;
    private long tick = Long.MIN_VALUE;
    private boolean alternate, offering, compatible;
    private Object recipes;

    LoadGovernor(FieldUnit unit) {
        this.unit = unit;
        left = new PowerBuffer(CAP, IN, 0, unit::now, unit::dirty);
        right = new PowerBuffer(CAP, IN, 0, unit::now, unit::dirty);
    }
    private int weight() { return alternate ? 5 : 25; }
    private int period() { return alternate ? 9 : 49; }
    private static boolean matches(RecipeManager manager, Order order, int... amounts) {
        var recipe = order.find(manager);
        if (recipe == null) return false;
        for (int i = 0; i < amounts.length; i++)
            if (recipe.amount(i) != amounts[i]) return false;
        return true;
    }
    private boolean calibrated() {
        var manager = unit.server().getRecipeManager();
        if (recipes != manager.getRecipes()) {
            recipes = manager.getRecipes();
            compatible = matches(manager, Order.SEPARATE, 1000, 800, 200) && matches(manager, Order.DRESS, 200, 150, 50)
                    && matches(manager, Order.TOWER, 800, 250, 350, 200)
                    && matches(manager, Order.GAS_ORDER, 200, 50, 250)
                    && matches(manager, Order.STATION_BLEND, 250, 350, 600);
        }
        return compatible && ReserveProfile.current().gas() == 160;
    }
    private int cost(int n) {
        return switch (unit.mode) {
            case 1 -> n;
            case 2 -> 0;
            default -> (remainder + n * weight()) / period();
        };
    }
    private int delivered() { return tick == unit.now() ? exported : 0; }
    // Both costs are monotone even across a fractional carry.
    private int affordable(int max) {
        int lo = 0, hi = Math.min(max, OUT - delivered());
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2;
            int l = cost(mid);
            if (l <= left.getEnergyStored() && mid - l <= right.getEnergyStored())
                lo = mid;
            else
                hi = mid - 1;
        }
        return lo;
    }
    private void debit(int n) {
        if (n <= 0) return;
        int l = cost(n);
        left.spend(l);
        right.spend(n - l);
        if (unit.mode == 0) remainder = (remainder + weight() * n) % period();
        exported = delivered() + n;
        tick = unit.now();
        unit.phase = (unit.phase + n) % 1000;
        unit.dirty();
    }
    State condition() {
        if (unit.mode == 0 && !calibrated()) return State.CALIBRATION;
        if (delivered() > 0) return State.RUN;
        return affordable(1) > 0 ? State.IDLE : State.NO_FE;
    }
    boolean busy() { return offering; }
    boolean retained() { return left.getEnergyStored() + right.getEnergyStored() + remainder > 0 || alternate; }
    boolean control(int id) {
        if (id == 1)
            unit.mode = (unit.mode + 1) % 3;
        else if (id == 5 && unit.held) {
            alternate = !alternate;
            remainder = 0;
        } else
            return false;
        return true;
    }
    int read(int i) {
        return switch (i) {
            case 28 -> left.getEnergyStored();
            case 29 -> right.getEnergyStored();
            case 30 -> remainder;
            case 31 -> alternate ? 1 : 0;
            default -> 0;
        };
    }
    int stock() {
        return ((left.getEnergyStored() + 255) / 256) | (((right.getEnergyStored() + 255) / 256) << 5)
                | (unit.mode << 10) | (alternate ? 4096 : 0);
    }
    IEnergyStorage port(Direction face) {
        Direction f = unit.plan.facing;
        boolean output = face == f.getOpposite();
        var buffer = face == f.getClockWise() ? left : right;
        if (!output && face != f.getClockWise() && face != f.getCounterClockWise()) return null;
        return new IEnergyStorage() {
            private boolean live() {
                return !offering && !unit.review && f == unit.plan.facing && unit.usable();
            }
            public boolean canExtract() {
                return output;
            }
            public boolean canReceive() {
                return !output;
            }
            public int getMaxEnergyStored() {
                return output ? CAP * 2 : CAP;
            }
            public int getEnergyStored() {
                return output ? left.getEnergyStored() + right.getEnergyStored() : buffer.getEnergyStored();
            }
            public int receiveEnergy(int max, boolean sim) {
                return !output && live() ? buffer.receiveEnergy(max, sim) : 0;
            }
            public int extractEnergy(int max, boolean sim) {
                if (!output || !live() || unit.paused() || unit.mode == 0 && !calibrated()) return 0;
                int n = affordable(max);
                if (!sim) debit(n);
                return n;
            }
        };
    }
    int distribute(ServerLevel level) {
        Direction rear = unit.plan.facing.getOpposite();
        int bound = port(rear).extractEnergy(OUT, true);
        if (bound > 0) {
            offering = true;
            try {
                var receiver = LocalPowerGrid.endpoint(level, unit.getBlockPos().relative(rear), rear.getOpposite());
                if (receiver != null && receiver.canReceive()) {
                    while (bound > 0) {
                        int ask = Math.clamp(receiver.receiveEnergy(bound, true), 0, bound);
                        if (ask == 0 || !unit.usable() || unit.paused()) break;
                        int got = Math.clamp(receiver.receiveEnergy(ask, false), 0, ask);
                        debit(got);
                        if (got < ask) break;
                        bound -= got;
                    }
                }
            } finally {
                offering = false;
            }
        }
        // Downstream capability pulls can arrive after source dispatch. Keep that sample
        // for one panel update, without carrying over any part of the tick allowance.
        return tick >= unit.now() - 1 ? exported : 0;
    }
    void save(CompoundTag n) {
        n.putInt("dispatchVersion", 1);
        n.putInt("left", left.getEnergyStored());
        n.putInt("right", right.getEnergyStored());
        n.putInt("remainder", remainder);
        n.putInt("ratio", alternate ? 1 : 0);
    }
    void load(CompoundTag n) {
        if (n.getInt("dispatchVersion") != 1) throw new IllegalArgumentException("dispatch version");
        alternate = FieldSave.value(n, "ratio", 1) == 1;
        left.restore(FieldSave.value(n, "left", CAP));
        right.restore(FieldSave.value(n, "right", CAP));
        remainder = FieldSave.value(n, "remainder", period() - 1);
    }
}
