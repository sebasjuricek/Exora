package exora.industry.client;

import exora.core.Exora;
import exora.energy.HandCrankBlock;
import exora.energy.HandCrankBlockEntity;
import exora.industry.MechanicalPressEntity;
import exora.industry.PressActions;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Vanilla repeats Use every four ticks. Consume repeats here so one hold cannot claim another blank. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class PressGrip {
    private static HandCrankBlockEntity grip;
    private static boolean held;

    @SubscribeEvent
    public static void use(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem()) return;
        if (held) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        var mc = Minecraft.getInstance();
        if (event.getHand() != InteractionHand.MAIN_HAND || mc.level == null || mc.player == null
                || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        var target = mc.level.getBlockEntity(hit.getBlockPos());
        if (target instanceof MechanicalPressEntity) {
            // Guard direct load and unload against the same key repeating with a newly empty hand.
            held = true;
        } else if (target instanceof HandCrankBlockEntity crank) {
            var face = crank.getBlockState().getValue(HandCrankBlock.FACING);
            if (mc.level.getBlockEntity(hit.getBlockPos().relative(face.getOpposite())) instanceof MechanicalPressEntity) {
                held = true;
                crank.disarm();
                grip = crank;
            }
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (!mc.options.keyUse.isDown() || mc.level == null || mc.player == null) held = false;
        if (grip == null) return;
        if (!held || mc.screen != null || !mc.isWindowActive() || grip.getLevel() != mc.level || grip.isRemoved()
                || !mc.player.getMainHandItem().isEmpty() || mc.player.isUsingItem() || !mc.player.isAlive()
                || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
                || !grip.getBlockPos().equals(hit.getBlockPos()) || !mc.player.canInteractWithBlock(grip.getBlockPos(), 0)) {
            if (grip.disarm() && mc.level != null && grip.getLevel() == mc.level && !grip.isRemoved()) {
                var pos = grip.getBlockPos();
                mc.level.playLocalSound(pos.getX()+.5, pos.getY()+.5, pos.getZ()+.5,
                        exora.industry.WorkshopSound.STOP.get(), net.minecraft.sounds.SoundSource.BLOCKS, .12f, 1.2f, false);
            }
            grip = null;
            return;
        }
        var grant = grip.takeTurn();
        if (grant != null) PacketDistributor.sendToServer(new PressActions.Turn(grip.getBlockPos(), grant));
    }
}
