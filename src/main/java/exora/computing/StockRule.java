package exora.computing;

import exora.core.Station;
import exora.industry.*;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

/** A durable low-water request holds no items. The machine's existing inventory is the only work queue. */
record StockRule(BlockPos pos, UUID instance, Tag terms) {
    static final int TARGET = 8;
    enum State { OFF, WAIT, STOCKED, MISSING, BUSY, FULL, CHECK, NO_POWER, RUN }

    private static Tag terms(FoundryEntity machine) {
        var recipe = machine.requestedRecipe();
        return recipe == null ? null : Recipe.CODEC.encodeStart(
                machine.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE), recipe).result().orElse(null);
    }

    static StockRule create(FoundryEntity machine) {
        Tag tag = terms(machine);
        return tag == null ? null : new StockRule(machine.getBlockPos(), machine.endpoint(), tag);
    }

    CompoundTag save() {
        var n = new CompoundTag();
        n.putLong("Pos", pos.asLong());
        n.putUUID("Instance", instance);
        n.put("Terms", terms.copy());
        return n;
    }

    static StockRule load(CompoundTag n) {
        if (!n.hasUUID("Instance") || !n.contains("Pos") || !n.contains("Terms")) return null;
        return new StockRule(BlockPos.of(n.getLong("Pos")), n.getUUID("Instance"), n.get("Terms").copy());
    }

    State run(FactoryNode desk, Player owner) {
        if (owner == null || !desk.owns(owner) || !(desk.getLevel() instanceof net.minecraft.server.level.ServerLevel world)
                || !Station.permitted(world, desk.getBlockPos(), owner) || !Station.permitted(world, pos, owner)) return State.WAIT;
        if (desk.power.getEnergyStored() < FactoryMenu.FEE) return State.NO_POWER;
        if (!(world.getBlockEntity(pos) instanceof FoundryEntity machine)
                || !machine.endpoint().equals(instance) || !terms.equals(terms(machine))) return State.CHECK;
        var site = new FactorySite(desk, owner, true);
        if (!site.machines.contains(machine) || !desk.active(this) || !terms.equals(terms(machine))) return State.WAIT;
        var recipe = machine.requestedRecipe();
        if (recipe == null) return State.CHECK;
        int moved;
        if (!machine.product(true).isEmpty()) {
            moved = site.collect(machine, owner);
            if (moved == 0) return State.FULL;
        } else {
            if (!machine.emptyFeed()) return State.BUSY;
            int stock = site.summary().stream().filter(s -> ItemStack.isSameItemSameComponents(s, recipe.result()))
                    .mapToInt(ItemStack::getCount).sum();
            if (stock >= TARGET) return State.STOCKED;
            if (site.quote(machine).missing() != 0) return State.MISSING;
            if (site.put(recipe.result(), true) != recipe.result().getCount()) return State.FULL;
            moved = site.stage(machine, owner);
            if (moved == 0) return State.BUSY;
        }
        desk.bill(moved);
        return State.RUN;
    }
}
