package exora.equipment.client;

import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Keep vanilla poses, slot masks, trims and foil. Bake rigid fittings once in the unused hat UV. */
public final class EngineerShell implements IClientItemExtensions {
    private final HumanoidArmorModel<LivingEntity> outer;

    public EngineerShell() {
        var mesh = HumanoidArmorModel.createBodyLayer(new CubeDeformation(1));
        var root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.getChild("head").addOrReplaceChild("visor", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-5.5f, -7.3f, -6.3f, 11, 1, 2)
                .texOffs(32, 4).addBox(-5.85f, -5.5f, -2, 1, 4, 4)
                .texOffs(32, 4).addBox(4.85f, -5.5f, -2, 1, 4, 4)
                .texOffs(58, 4).addBox(-1, -8.4f, -5.8f, 2, 1, 1), PartPose.ZERO);
        root.getChild("body").addOrReplaceChild("regulator", CubeListBuilder.create()
                .texOffs(42, 4).addBox(-3, 1, 2.8f, 6, 7, 2), PartPose.ZERO);
        outer = new HumanoidArmorModel<>(LayerDefinition.create(mesh, 64, 32).bakeRoot());
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity user, ItemStack stack, EquipmentSlot slot,
                                                  HumanoidModel<?> original) {
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST ? outer : original;
    }
}
