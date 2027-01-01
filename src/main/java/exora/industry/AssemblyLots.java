package exora.industry;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

/** Local custody only. One admission, at most one stack of pending receipts and the last pickup.
 * Never owns items. The slot and FoundryOrder remain the sole sources of physical recovery. */
final class AssemblyLots {
    record Receipt(UUID id, ResourceLocation recipe, int count, int hand, int port) {
        int left() { return count - hand - port; }

        CompoundTag save() {
            var tag = new CompoundTag();
            tag.putUUID("Id", id);
            tag.putString("Recipe", recipe.toString());
            tag.putInt("Count", count);
            tag.putInt("Hand", hand);
            tag.putInt("Port", port);
            return tag;
        }

        static Receipt read(CompoundTag tag) {
            var recipe = ResourceLocation.tryParse(tag.getString("Recipe"));
            if (recipe == null || !tag.hasUUID("Id") || !tag.contains("Count", Tag.TAG_INT)
                    || !tag.contains("Hand", Tag.TAG_INT) || !tag.contains("Port", Tag.TAG_INT)) return null;
            int count = tag.getInt("Count"), hand = tag.getInt("Hand"), port = tag.getInt("Port");
            if (count < 1 || count > 99 || hand < 0 || hand > count || port < 0 || port > count - hand) return null;
            return new Receipt(tag.getUUID("Id"), recipe, count, hand, port);
        }
    }

    private UUID active;
    private final ArrayDeque<Receipt> tray = new ArrayDeque<>();
    private Receipt pickup;
    private int tracked;

    UUID active() { return active; }
    Receipt pickup() { return pickup; }
    Receipt first() { return tray.peekFirst(); }
    int tracked() { return tracked; }

    void admit() { active = UUID.randomUUID(); }

    void settle(FoundryOrder order) {
        int count = order.output().getCount();
        tray.addLast(new Receipt(active, order.recipe(), count, 0, 0));
        tracked += count;
        active = null;
    }

    void withdraw(int before, int removed, boolean port) {
        // Older material already in A (including legacy saves) is always first out.
        int credit = removed - Math.max(0, before - tracked);
        while (credit > 0 && !tray.isEmpty()) {
            var lot = tray.removeFirst();
            int amount = Math.min(credit, lot.left());
            pickup = new Receipt(lot.id, lot.recipe, lot.count,
                    lot.hand + (port ? 0 : amount), lot.port + (port ? amount : 0));
            if (pickup.left() > 0) tray.addFirst(pickup);
            tracked -= amount;
            credit -= amount;
        }
    }

    void save(CompoundTag owner) {
        if (active == null && tray.isEmpty() && pickup == null) return;
        var tag = new CompoundTag();
        tag.putInt("Version", 1);
        if (active != null) tag.putUUID("Active", active);
        var ready = new ListTag();
        for (var lot : tray) ready.add(lot.save());
        tag.put("Tray", ready);
        if (pickup != null) tag.put("Pickup", pickup.save());
        owner.put("Lots", tag);
    }

    /** Read after the v1 inventory and job checks. A receipt can describe only physical tray stock. */
    static AssemblyLots load(CompoundTag owner, FoundryOrder job, int available) {
        var result = new AssemblyLots();
        if (!owner.contains("Lots")) {
            if (job != null) result.admit();
            return result;
        }
        var tag = owner.getCompound("Lots");
        if (!tag.contains("Version", Tag.TAG_INT) || tag.getInt("Version") != 1
                || !(tag.get("Tray") instanceof ListTag ready) || ready.size() > available
                || tag.contains("Active") != (job != null)) return null;
        var seen = new HashSet<UUID>();
        if (job != null) {
            if (!tag.hasUUID("Active")) return null;
            result.active = tag.getUUID("Active");
            seen.add(result.active);
        }
        for (int i = 0; i < ready.size(); i++) {
            var lot = Receipt.read(ready.getCompound(i));
            if (lot == null || !seen.add(lot.id) || lot.left() <= 0
                    || i > 0 && lot.left() != lot.count) return null;
            result.tracked += lot.left();
            if (result.tracked > available) return null;
            result.tray.add(lot);
        }
        if (tag.contains("Pickup")) {
            var last = Receipt.read(tag.getCompound("Pickup"));
            if (last == null || last.left() == last.count
                    || (last.left() > 0 ? !last.equals(result.first()) : seen.contains(last.id))) return null;
            result.pickup = last;
        }
        var first = result.first();
        if (first != null && first.left() < first.count && !first.equals(result.pickup)) return null;
        return result;
    }
}
