package exora.robotics;

import exora.core.*;
import exora.security.*;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Short straight out-and-back missions. No inventory, combat authority, chunk tickets or off-screen travel. */
public final class Scout extends Entity {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, Exora.MOD_ID);
    public static final Supplier<EntityType<Scout>> TYPE = TYPES.register("scout",
            () -> EntityType.Builder.<Scout>of(Scout::new, MobCategory.MISC)
                    .sized(.67f,.5f).clientTrackingRange(5).updateInterval(2).build("exora:scout"));

    private BlockPos home, contact;
    private Direction facing;
    private UUID pilot;
    private int charge;
    private boolean returning;

    public static void register(IEventBus bus) { TYPES.register(bus); }
    public Scout(EntityType<? extends Scout> type, Level world) { super(type, world); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}
    @Override public boolean isPickable() { return isAlive(); }

    public static UUID launch(Outpost dock, Player operator) {
        if (!(dock.getLevel() instanceof ServerLevel world) || !dock.owns(operator) || !dock.accessible(operator)) return null;
        if (dock.power.getEnergyStored() < 240) { Station.tell(operator, "scout_fe"); return null; }
        var bot = new Scout(TYPE.get(), world);
        bot.home = dock.getBlockPos();
        bot.facing = dock.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        bot.pilot = operator.getUUID();
        bot.charge = 240;
        bot.moveTo(bot.home.getX()+.5, bot.home.getY()+.28, bot.home.getZ()+.5, bot.facing.toYRot(), 0);
        if (!world.noCollision(bot) || !world.addFreshEntity(bot)) return null;
        dock.power.spend(240);
        Station.tell(operator, "patrol");
        return bot.getUUID();
    }

    public void recall() { returning = true; }

    @Override public InteractionResult interact(Player p, InteractionHand hand) {
        if (!level().isClientSide && p.getUUID().equals(pilot)) recall();
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel world) || home == null || pilot == null) return;
        if (LoadedBlocks.loadedState(world, home) == null) return;
        if (!(world.getBlockEntity(home) instanceof Outpost dock) || !dock.assigned(getUUID())) { discard(); return; }
        var operator = world.getServer().getPlayerList().getPlayer(pilot);
        if (operator == null || !Station.permitted(world, home, operator)) return;
        Vec3 start = home.getCenter().add(0,-.22,0);
        double distance = position().distanceTo(start);
        if (!returning && (distance >= 8 || charge <= 110)) recall();
        if (returning && distance <= .13) {
            dock.returned(getUUID(), charge, contact);
            Station.tell(operator, "returned", contact == null ? "—" : contact.toShortString());
            discard();
            return;
        }
        if (tickCount % 10 == 0) {
            var sight = DefensePolicy.detect(world, operator, blockPosition(), true, 7);
            if (sight != null) contact = sight.blockPosition();
        }
        var heading = returning ? facing.getOpposite() : facing;
        var step = Vec3.atLowerCornerOf(heading.getNormal()).scale(.125);
        var next = position().add(step);
        var leading = BlockPos.containing(next.add(step.scale(2.7)));
        if (charge <= 0 || !Station.permitted(world, leading, operator) || !world.noCollision(this, getBoundingBox().move(step))) {
            recall();
            return;
        }
        setYRot(heading.toYRot());
        setPos(next);
        charge--;
    }

    @Override protected void addAdditionalSaveData(CompoundTag n) {
        if (home == null) return;
        n.putLong("Dock", home.asLong());
        n.putInt("Heading", facing.get2DDataValue());
        n.putUUID("Pilot", pilot);
        n.putBoolean("Recall", returning);
        n.putInt("Charge", charge);
        if (contact != null) n.putLong("Sight", contact.asLong());
    }

    @Override protected void readAdditionalSaveData(CompoundTag n) {
        home = BlockPos.of(n.getLong("Dock"));
        facing = Direction.from2DDataValue(n.getInt("Heading"));
        pilot = n.getUUID("Pilot");
        returning = n.getBoolean("Recall");
        charge = n.getInt("Charge");
        contact = n.contains("Sight") ? BlockPos.of(n.getLong("Sight")) : null;
    }
}
