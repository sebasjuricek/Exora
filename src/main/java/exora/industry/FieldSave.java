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
        n.putInt("creditSchema", 1);
        n.putInt("shaft", u.engine.phase());
        n.putInt("phase", u.phase);
        n.putInt("lifted", u.lifted);
        n.putInt("recovery", sealed && u.job != null ? u.job.crude() : u.recovery.amount());
        if (u.line != null) u.line.save(n, registry, sealed);
        if (!sealed && u.job != null) {
            var order = (CompoundTag) StillRecipe.CODEC.codec().encodeStart(NbtOps.INSTANCE, u.job).getOrThrow();
            order.putInt("schema", 1);
            order.putString("recipe", FieldUnit.RAW.toString());
            order.putInt("paid", u.progress);
            order.putBoolean("charcoal", true);
            n.put("order", order);
        }
        for (int i = 0; i < u.tanks.length; i++) n.putInt("tank" + i, u.tanks[i].amount());
        for (int i = 0; i < u.slots.getSlots(); i++) {
            var stack = sealed && u.kind == Kind.MILL && i == 3 && u.line.running() ? u.line.mill.selected.input()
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
                case ENGINE, TANK, CROSS, SWITCH, PRIORITY -> 1;
                case STOP, CHECK, METER -> 0;
                default -> 2;
            });
            u.review = n.getBoolean("review");
            u.held = u.review || n.getBoolean("held");
            u.service = value(n, "service", 5);
            if (!u.validService(u.service)) throw new IllegalArgumentException("service");
            var medium = grade(n);
            if ((!placing || u.kind != Kind.TANK && u.line == null) && medium != u.getBlockState().getValue(MEDIUM))
                throw new IllegalArgumentException("medium does not match placed unit");
            u.power.restore(value(n, "energy", u.kind.powered() ? u.power.getMaxEnergyStored() : 0));
            u.engine.restore(value(n, "credit", u.kind == Kind.ENGINE ? 9999 : 0), value(n, "shaft", 1599));
            u.phase = value(n, "phase", u.kind == Kind.PUMP ? 119 : 999);
            u.lifted = value(n, "lifted", u.kind == Kind.PUMP && u.mode == 0 ? 1000 : Integer.MAX_VALUE);
            u.recovery.restore(value(n, "recovery", u.kind == Kind.STILL || u.kind == Kind.MILL ? 2000 : 0));
            u.job = null;
            u.progress = 0;
            if (u.line != null) u.line.load(n, registry, placing);
            if (n.contains("order")) {
                var order = n.getCompound("order");
                if (u.kind != Kind.STILL || u.recovery.amount() != 0 || order.getInt("schema") != 1
                        || !order.getBoolean("charcoal") || !order.getString("recipe").equals(FieldUnit.RAW.toString()))
                    throw new IllegalArgumentException("order");
                u.job = StillRecipe.CODEC.codec().parse(NbtOps.INSTANCE, order).getOrThrow();
                u.progress = value(order, "paid", u.job.energy());
                if (u.progress == 0) throw new IllegalArgumentException("unpaid");
            }
            for (int i = 0; i < u.tanks.length; i++)
                u.tanks[i].restore(value(n, "tank" + i, FieldUnit.capacity(u.kind, i)));
            for (int i = 0; i < u.slots.getSlots(); i++) {
                var key = "slot" + i;
                if (!n.contains(key))
                    u.slots.setStackInSlot(i, ItemStack.EMPTY);
                else {
                    var s = ItemStack.parse(registry, n.get(key)).orElseThrow();
                    if (!(u.kind == Kind.MILL && i != 0 ? u.line.mill.validSaved(i, s) : u.slots.isItemValid(i, s))
                            || s.getCount() > s.getMaxStackSize())
                        throw new IllegalArgumentException(key);
                    u.slots.setStackInSlot(i, s);
                }
            }
        } catch (RuntimeException e) {
            u.quarantine = n.copy();
            com.mojang.logging.LogUtils.getLogger().warn(
                    "Suspending Exora unit at {} ({}). Restore from backup or repair sealed data.", u.getBlockPos(),
                    e.getMessage());
        }
    }
}
