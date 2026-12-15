package exora.industry;

import exora.materials.Petroleum;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

/** A metered request owns the inserted can only. The inlet remains the sole source of fuel. */
final class FuelService {
    private final FieldUnit u;
    private boolean filling;
    int requested, delivered;
    FuelService(FieldUnit u) { this.u = u; }
    boolean active() { return requested > delivered; }
    void replaced() {
        if (!filling) {
            requested = delivered = 0;
            u.revision++;
        }
    }
    boolean request() {
        var stock = ServiceCan.read(u.slots.getStackInSlot(0));
        if (active() || stock == null || stock.amount() == 1000
                || stock.amount() > 0 && stock.grade() != Petroleum.MOTOR)
            return false;
        requested = Math.min(1000 - stock.amount(), switch (u.mode) {
            case 0 -> 250;
            case 1 -> 500;
            default -> 1000;
        });
        delivered = 0;
        return true;
    }
    void tick() {
        if (!active() || u.paused()) return;
        var can = u.slots.getStackInSlot(0).copy();
        int n = fill(can, requested - delivered);
        if (n == 0) return;
        filling = true;
        try {
            delivered += n;
            u.slots.setStackInSlot(0, can);
        } finally {
            filling = false;
        }
        if (!active()) {
            u.revision++;
            u.sound(SoundEvents.BUCKET_FILL, .95f);
        }
    }
    int fill(ItemStack can, int limit) {
        var stock = ServiceCan.read(can);
        if (stock == null || stock.amount() > 0 && stock.grade() != Petroleum.MOTOR || !u.usable() || u.review
                || u.paused())
            return 0;
        int n = u.tanks[0].port(false, () -> true).drain(Math.min(1000 - stock.amount(), limit), EXECUTE).getAmount();
        if (n > 0) ServiceCan.write(can, Petroleum.MOTOR, stock.amount() + n);
        return n;
    }
    void save(CompoundTag tag) {
        tag.putInt("requested", requested);
        tag.putInt("delivered", delivered);
    }
    void restore(CompoundTag tag) {
        requested = FieldSave.value(tag, "requested", 1000);
        delivered = FieldSave.value(tag, "delivered", requested);
        var stock = ServiceCan.read(u.slots.getStackInSlot(0));
        if (requested > 0
                && (stock == null || stock.amount() < delivered || stock.amount() + requested - delivered > 1000))
            throw new IllegalArgumentException("inconsistent service request");
    }
}
