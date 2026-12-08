package exora.equipment.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface EquipmentUpdates {
    /** Bring equipped attributes up to date before sampling an action between inventory ticks. */
    @Invoker("detectEquipmentUpdates")
    void exora$refreshEquipment();
}
