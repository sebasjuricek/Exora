package exora.equipment.mixin;

import exora.equipment.EngineerArmor;
import exora.equipment.EngineerEquipment;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @Shadow public abstract ItemStack getItemBySlot(EquipmentSlot slot);
    @Shadow private ItemStack getLastArmorItem(EquipmentSlot slot) { throw new AssertionError(); }

    // A second hit can arrive in the same tick as an equipment change or the last assisted hit.
    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("HEAD"))
    private void exora$sampleArmor(DamageSource source, float damage, CallbackInfoReturnable<Float> result) {
        if (damage <= 0 || source.is(DamageTypeTags.BYPASSES_ARMOR)) return;
        if (((LivingEntity)(Object)this).level().isClientSide) return;
        // Also retire modifiers when the last powered piece came off between hits.
        for (var slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR
                    && (getItemBySlot(slot).getItem() instanceof EngineerArmor
                    || getLastArmorItem(slot).getItem() instanceof EngineerArmor)) {
                ((EquipmentUpdates) this).exora$refreshEquipment();
                break;
            }
        }
    }

    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("RETURN"))
    private void exora$afterProtection(DamageSource source, float damage, CallbackInfoReturnable<Float> result) {
        if (damage <= 0 || source.is(DamageTypeTags.BYPASSES_ARMOR)) return;
        EngineerEquipment.protect((LivingEntity)(Object)this);
    }
}
