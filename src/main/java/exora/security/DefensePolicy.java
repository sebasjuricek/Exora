package exora.security;

import exora.core.Station;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

public final class DefensePolicy {
    public static GameRules.Key<GameRules.BooleanValue> DEFENSE;

    public static void register(net.neoforged.bus.api.IEventBus bus) {
        bus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) ->
                event.enqueueWork(() -> DEFENSE = GameRules.register("exoraDefense",
                        GameRules.Category.MOBS, GameRules.BooleanValue.create(false))));
    }

    public static boolean enabled(ServerLevel world) {
        return world.getGameRules().getBoolean(DEFENSE) && world.getDifficulty() != Difficulty.PEACEFUL;
    }

    public static boolean candidate(Player owner, Monster mob, boolean broad) {
        return mob.isAlive() && !mob.isAlliedTo(owner) && !mob.hasCustomName() && !mob.isPassenger() && !mob.isVehicle()
                && (mob.getClass() == Zombie.class || broad && mob.getClass() == Skeleton.class);
    }

    public static Monster detect(ServerLevel world, Player owner, BlockPos origin, boolean broad, int radius) {
        if (owner == null || !Station.permitted(world, origin, owner)) return null;
        Vec3 lens = origin.getCenter().add(0, .56, 0);
        if (!world.hasChunksAt(origin.offset(-radius, 0, -radius), origin.offset(radius, 0, radius))) return null;
        Monster found = null;
        double best = radius * radius;
        var nearby = new java.util.ArrayList<Monster>();
        world.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(Monster.class),
                new AABB(origin).inflate(radius), mob -> true, nearby, 24);
        for (var mob : nearby) {
            if (!candidate(owner, mob, broad) || !Station.permitted(world, mob.blockPosition(), owner)) continue;
            double distance = mob.distanceToSqr(lens);
            if (distance >= best) continue;
            if (world.clip(new ClipContext(lens, mob.getEyePosition(), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, mob)).getType() != HitResult.Type.MISS) continue;
            found = mob;
            best = distance;
        }
        return found;
    }

    static boolean pulse(ServerLevel world, BlockPos pos, Player owner, Monster target) {
        if (!enabled(world) || NeoForge.EVENT_BUS.post(new AttackEntityEvent(owner, target)).isCanceled()
                || !candidate(owner, target, true) || !Station.permitted(world, target.blockPosition(), owner)) return false;
        if (!target.hurt(world.damageSources().indirectMagic(null, owner), 5)) return false;
        var start = pos.getCenter().add(0,.58,0);
        var step = target.getEyePosition().subtract(start).scale(.1);
        for (int i = 0; i < 10; i++) {
            var at = start.add(step.scale(i));
            world.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
        return true;
    }
}
