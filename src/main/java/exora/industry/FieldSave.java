package exora.industry;

import exora.industry.FieldBlock.Kind;
import exora.materials.Petroleum;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.world.item.ItemStack;
import static exora.industry.FieldBlock.MEDIUM;

/** Validate before restoring. Sealing changes a paid job to recoverable feed, never to fresh heat or FE. */
final class FieldSave {
    static CompoundTag save(FieldUnit u, HolderLookup.Provider registry, boolean sealed) {
        if (u.quarantine != null) return u.quarantine.copy();
        var n = new CompoundTag();
        n.putInt("schema", 1);
        n.putString("unit", u.kind.id);
        n.putUUID("id", u.id);
        if (!sealed && u.owner != null) n.putUUID("owner", u.owner);
        n.putLong("serial", u.serial);
        n.putInt("mode", u.mode);
        n.putBoolean("held", u.held || sealed);
        n.putBoolean("review", u.review || sealed);
        n.putInt("service", sealed ? 0 : u.service);
        n.putString("grade", u.getBlockState().getValue(MEDIUM).id);
        n.putInt("energy", u.power.getEnergyStored());
        n.putInt("credit", u.engine.credit());
        if (u.kind == Kind.TURBINE) n.putInt("isolated", u.isolated);
        n.putInt("creditSchema", 1);
        n.putInt("shaft", u.engine.phase());
        n.putInt("phase", u.phase);
        n.putInt("lifted", u.lifted);
        n.putInt("recovery", sealed && u.job != null ? u.job.crude() : u.recovery.amount());
        if (u.depot != null) u.depot.save(n);
        if (u.governor != null) u.governor.save(n);
        if (u.kind == Kind.STILL || u.kind == Kind.TOWER) n.putInt("heatMode", u.heatMode);
        if (u.kind == Kind.SILO || u.kind == Kind.MOTOR) n.putInt("floor", u.floor);
        if (u.process != null) u.process.save(n, sealed);
        if (u.line != null) u.line.save(n, registry, sealed);
        if (!sealed && u.job != null) {
            var order = (CompoundTag) StillRecipe.CODEC.codec().encodeStart(NbtOps.INSTANCE, u.job).getOrThrow();
            order.putInt("schema", 1);
            order.putString("recipe", u.stillKey().toString());
            order.putInt("paid", u.progress);
            order.putBoolean("charcoal", !u.burnedGas);
            order.putBoolean("gas", u.burnedGas);
            n.put("order", order);
        }
        for (int i = 0; i < u.tanks.length; i++) n.putInt("tank" + i, u.tanks[i].amount());
        for (int i = 0; i < u.slots.getSlots(); i++) {
            var stack = sealed && u.kind == Kind.PROCESSOR && i == 3 && u.process.linerReserved()
                    ? GasProcess.linerStock()
                    : sealed && u.kind == Kind.MILL && i == 3 && u.line.running() ? u.line.mill.selected.input()
                                                                                  : u.slots.getStackInSlot(i);
            if (!stack.isEmpty()) n.put("slot" + i, stack.save(registry));
        }
        return n;
    }

    static int value(CompoundTag n, String key, int max) {
        int v = n.getInt(key);
        if (!n.contains(key, Tag.TAG_INT) || v < 0 || v > max) throw new IllegalArgumentException(key);
        return v;
    }

    static Petroleum grade(CompoundTag n) { return grade(n, "grade"); }
    static Petroleum grade(CompoundTag n, String key) {
        for (var grade : Petroleum.values())
            if (grade.id.equals(n.getString(key))) return grade;
        throw new IllegalArgumentException("unknown medium");
    }

    static void load(FieldUnit u, CompoundTag n, HolderLookup.Provider registry) { load(u, n, registry, false); }

    static void load(FieldUnit u, CompoundTag n, HolderLookup.Provider registry, boolean placing) {
        try {
            if (n.getInt("schema") != 1 || n.getInt("creditSchema") != 1 || !n.getString("unit").equals(u.kind.id))
                throw new IllegalArgumentException("schema or unit");
            u.id = n.getUUID("id");
            u.owner = n.hasUUID("owner") ? n.getUUID("owner") : null;
            u.serial = n.getLong("serial");
            if (u.serial < 0) throw new IllegalArgumentException("serial");
            u.mode = value(n, "mode", switch (u.kind) {
                case TURBINE, DIESEL, MOTOR, GAS_ENGINE, SILO, ENGINE, TANK, CROSS, SWITCH, PRIORITY -> 1;
                case RELAY, STOP, CHECK, METER -> 0;
                default -> 2;
            });
            u.review = n.getBoolean("review");
            u.held = u.review || n.getBoolean("held");
            u.service = value(n, "service", 11);
            if (u.kind == Kind.MOTOR) u.floor = value(n, "floor", 1);
            if (u.kind == Kind.TOWER || u.kind == Kind.STILL && n.contains("heatMode"))
                u.heatMode = value(n, "heatMode", 2);
            if (u.kind == Kind.SILO) u.floor = value(n, "floor", 3);
            if (!u.validService(u.service)) throw new IllegalArgumentException("service");
            var medium = grade(n);
            if (u.kind == Kind.STILL && medium != Petroleum.CRUDE && medium != Petroleum.SETTLED)
                throw new IllegalArgumentException("still inlet");
            if ((!placing || !u.kind.storage() && u.kind != Kind.STILL && u.line == null && u.process == null)
                    && medium != u.getBlockState().getValue(MEDIUM))
                throw new IllegalArgumentException("medium does not match placed unit");
            u.power.restore(value(n, "energy", u.kind.powered() ? u.power.getMaxEnergyStored() : 0));
            if (u.kind == Kind.TURBINE) u.isolated = value(n, "isolated", 3);
            int maxCredit = u.kind == Kind.TURBINE ? 191 : u.kind.generator() ? 9999 : 0;
            u.engine.restore(value(n, "credit", maxCredit), value(n, "shaft", u.kind == Kind.TURBINE ? 12799 : 1599));
            u.phase = value(n, "phase", u.kind == Kind.PUMP ? 119 : 999);
            u.lifted = value(n, "lifted", u.kind == Kind.PUMP && u.mode == 0 ? 1000 : Integer.MAX_VALUE);
            u.recovery.restore(
                    value(n, "recovery", u.process != null || u.kind == Kind.STILL || u.kind == Kind.MILL ? 2000 : 0));
            u.job = null;
            u.progress = 0;
            if (u.process != null) {
                u.process.load(n);
                if (GasProcess.marker(u.process.selection) != medium) throw new IllegalArgumentException("order grade");
            } else if (n.contains("process"))
                throw new IllegalArgumentException("unexpected process");
            if (u.line != null) u.line.load(n, registry, placing);
            if (n.contains("order")) {
                var order = n.getCompound("order");
                if (u.kind != Kind.STILL || u.recovery.amount() != 0 || order.getInt("schema") != 1
                        || order.getBoolean("charcoal") == order.getBoolean("gas")
                        || !order.getString("recipe").equals(u.stillKey().toString()))
                    throw new IllegalArgumentException("order");
                u.job = StillRecipe.CODEC.codec().parse(NbtOps.INSTANCE, order).getOrThrow();
                u.burnedGas = order.getBoolean("gas");
                if (u.job.input() != medium) throw new IllegalArgumentException("reserved grade");
                u.progress = value(order, "paid", u.job.energy());
                if (u.progress == 0) throw new IllegalArgumentException("unpaid");
            }
            for (int i = 0; i < u.tanks.length; i++)
                u.tanks[i].restore(u.kind == Kind.STILL && i == 3 && !n.contains("tank3") && !n.contains("heatMode")
                                ? 0
                                : value(n, "tank" + i, FieldUnit.capacity(u.kind, i)));
            for (int i = 0; i < u.slots.getSlots(); i++) {
                var key = "slot" + i;
                if (!n.contains(key))
                    u.slots.setStackInSlot(i, ItemStack.EMPTY);
                else {
                    var s = ItemStack.parse(registry, n.get(key)).orElseThrow();
                    if (!(u.kind == Kind.PROCESSOR && i == 3
                                        ? ItemStack.isSameItemSameComponents(s, GasProcess.linerStock())
                                                && s.getCount() <= 2 && !u.process.running()
                                        : u.kind == Kind.PROCESSOR && i == 1
                                        ? ItemStack.isSameItemSameComponents(s, GasRecipe.Order.LINER.product())
                                                || ItemStack.isSameItemSameComponents(
                                                        s, GasRecipe.Order.RIGID.product())
                                                || ItemStack.isSameItemSameComponents(
                                                        s, GasRecipe.Order.RESILIENT.product())
                                        : u.kind == Kind.CONVERTER && i == 1
                                        ? ItemStack.isSameItemSameComponents(s, GasRecipe.Order.CARBON.product())
                                        : u.kind == Kind.DRUM && i == 1
                                        ? ItemStack.isSameItemSameComponents(s, new ItemStack(FieldWorks.HEAD.get()))
                                        : u.kind == Kind.MILL && i != 0 ? u.line.mill.validSaved(i, s)
                                                                        : u.slots.isItemValid(i, s))
                            || s.getCount() > s.getMaxStackSize())
                        throw new IllegalArgumentException(key);
                    u.slots.setStackInSlot(i, s);
                }
            }
            if (u.depot != null) u.depot.restore(n);
            if (u.governor != null) u.governor.load(n);
            if (u.kind == Kind.DRUM && u.process.running() && u.process.selection == GasRecipe.Order.STATION_BLEND
                    && !u.process.fitted()) throw new IllegalArgumentException("missing fitting");
        } catch (RuntimeException e) {
            u.quarantine = n.copy();
            com.mojang.logging.LogUtils.getLogger().warn(
                    "Suspending Exora unit at {} ({}). Restore from backup or repair sealed data.", u.getBlockPos(),
                    e.getMessage());
        }
    }
}
