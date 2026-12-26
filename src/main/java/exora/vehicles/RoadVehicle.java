package exora.vehicles;

import exora.core.Station;
import exora.equipment.*;
import exora.industry.*;
import exora.materials.*;
import exora.vehicles.Fleet.Body;
import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Riders send vanilla directional input. No client is the vehicle movement authority. */
public final class RoadVehicle extends Entity {
    private static final EntityDataAccessor<Integer> MODEL = SynchedEntityData.defineId(RoadVehicle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PAINT = SynchedEntityData.defineId(RoadVehicle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DAMAGE = SynchedEntityData.defineId(RoadVehicle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SPEED = SynchedEntityData.defineId(RoadVehicle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STEER = SynchedEntityData.defineId(RoadVehicle.class, EntityDataSerializers.INT);
    private static final Body[] MODELS = Body.values();
    private UUID owner;
    private int energy, occupied;
    private double velocity;
    private SimpleContainer cargo;
    private double tx, ty, tz;
    private float yaw;
    private int interpolation;
    public float travel;

    public RoadVehicle(EntityType<? extends RoadVehicle> type, Level level) {
        super(type, level);
        blocksBuilding = true;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(MODEL, 0).define(PAINT, -1).define(DAMAGE, 0).define(SPEED, 0).define(STEER, 0);
    }

    public Body body() { return MODELS[entityData.get(MODEL)]; }
    public int color() { return entityData.get(PAINT); }
    public int damage() { return entityData.get(DAMAGE); }
    public float speed() { return entityData.get(SPEED) / 1000f; }
    public int steer() { return entityData.get(STEER); }
    public int reserve() { return energy; }

    void configure(Body type, UUID owner, CompoundTag n) {
        this.owner = owner;
        entityData.set(MODEL, type.ordinal());
        entityData.set(DAMAGE, Math.clamp(n.getInt("Damage"), 0, 100));
        entityData.set(PAINT, n.contains("Color") ? n.getInt("Color") : -1);
        energy = Math.clamp(n.getInt("Reserve"), 0, type.capacity());
        cargo = new SimpleContainer(9 * type.rows) {
            @Override public boolean stillValid(Player p) { return permitted(p) && !isVehicle() && velocity == 0; }
        };
        cargo.addListener(c -> countLoad());
    }

    private void countLoad() {
        occupied = 0;
        for (var stack : cargo.getItems()) if (!stack.isEmpty()) occupied++;
    }

    private CompoundTag serviceRecord() {
        var n = new CompoundTag();
        n.putString("Body", body().id());
        n.putInt("Color", color());
        n.putInt("Damage", damage());
        n.putInt("Reserve", energy);
        return n;
    }

    @Override protected void addAdditionalSaveData(CompoundTag n) {
        n.merge(serviceRecord());
        if (owner != null) n.putUUID("Owner", owner);
        if (cargo != null) ContainerHelper.saveAllItems(n, cargo.getItems(), registryAccess());
    }

    @Override protected void readAdditionalSaveData(CompoundTag n) {
        Body type = Body.read(n.getString("Body"));
        configure(type == null ? Body.JUNIPER : type, n.hasUUID("Owner") ? n.getUUID("Owner") : null, n);
        ContainerHelper.loadAllItems(n, cargo.getItems(), registryAccess());
        countLoad();
    }

    @Override public boolean isPickable() { return isAlive(); }
    @Override public boolean canBeCollidedWith() { return isAlive(); }
    @Override public float maxUpStep() { return body() == Body.KESTREL ? .55f : 1.02f; }
    @Override protected Vec3 getPassengerAttachmentPoint(Entity p, EntityDimensions dimensions, float partial) {
        return new Vec3(0, .61, 0);
    }

    private boolean permitted(Player p) {
        return isAlive() && (p.getUUID().equals(owner) || p.hasPermissions(2)) && level() instanceof ServerLevel world
                && Station.permitted(world, blockPosition(), p) && p.distanceToSqr(this) <= 36;
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || amount <= 0 || source.getEntity() instanceof Player p && !permitted(p)) return false;
        wear(Math.clamp(Mth.ceil(amount), 1, 25));
        return true;
    }

    private void wear(int points) {
        entityData.set(DAMAGE, Math.min(100, damage() + Math.max(1, points / body().tune().armor())));
    }

    @Override public InteractionResult interact(Player p, InteractionHand hand) {
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (!permitted(p)) { Station.tell(p, "locked"); return InteractionResult.FAIL; }
        if (isVehicle() || velocity != 0) return InteractionResult.FAIL;
        ItemStack held = p.getItemInHand(hand);
        var can = ServiceCan.read(held);
        if (held.is(WorkshopEquipment.WORKSHOP_HAMMER.get())) {
            if (!cargo.isEmpty()) Station.tell(p, "unload");
            else {
                var cradle = new ItemStack(Fleet.CRATE.get());
                cradle.set(DataComponents.CUSTOM_DATA, CustomData.of(serviceRecord()));
                discard();
                p.getInventory().placeItemBackInInventory(cradle);
            }
        } else if (can != null && can.grade() == Petroleum.MOTOR && !body().electric()) {
            int accepted = Math.min(can.amount(), body().capacity() - energy);
            ServiceCan.write(held, Petroleum.MOTOR, can.amount() - accepted);
            energy += accepted;
            dashboard(p);
        } else if (body().electric() && (held.is(ElectricalEquipment.PORTABLE_BATTERY.get()) || held.is(ElectricalEquipment.PACK_II.get()))) {
            int charge = ((RechargeableItem)held.getItem()).charge(held);
            int accepted = Math.min(charge, body().capacity() - energy);
            held.set(ElectricalEquipment.CHARGE.get(), charge - accepted);
            energy += accepted;
            dashboard(p);
        } else if (held.is(FoundryMaterials.STEEL_INGOT.get()) && damage() > 0) {
            entityData.set(DAMAGE, Math.max(0, damage() - 40));
            held.shrink(1);
            dashboard(p);
        } else if (held.getItem() instanceof DyeItem dye) {
            entityData.set(PAINT, dye.getDyeColor().getTextureDiffuseColor() & 0xffffff);
            held.shrink(1);
        } else if (!held.isEmpty()) Station.tell(p, body().electric() ? "charge" : "fuel");
        else if (p.isShiftKeyDown()) {
            var menus = new MenuType<?>[]{MenuType.GENERIC_9x1, MenuType.GENERIC_9x2, MenuType.GENERIC_9x3};
            p.openMenu(new SimpleMenuProvider((id,inv,user) -> new ChestMenu(menus[body().rows-1], id, inv, cargo, body().rows),
                    Component.translatable("vehicle.exora." + body().id())));
        } else {
            p.startRiding(this);
            dashboard(p);
        }
        return InteractionResult.CONSUME;
    }

    private void dashboard(Player p) {
        Station.tell(p, "dashboard", Math.round(Math.abs(velocity)*72), energy, body().electric() ? "FE" : "mB", 100-damage(), occupied, cargo.getContainerSize());
    }

    @Override public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        tx = x; ty = y; tz = z; yaw = yRot; interpolation = 3;
    }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (interpolation > 0) lerpPositionAndRotationStep(interpolation--, tx, ty, tz, yaw, 0);
            travel += speed();
            return;
        }
        Player rider = getFirstPassenger() instanceof Player p ? p : null;
        if (rider != null && !permitted(rider)) { ejectPassengers(); rider = null; }
        if (rider == null) {
            if (velocity == 0 && onGround() && tickCount % 10 != 0) return;
            velocity = 0;
            entityData.set(STEER, 0);
        } else drive(rider);
        double r = Math.toRadians(getYRot());
        Vec3 movement = new Vec3(-Math.sin(r) * velocity, Math.max(-1, getDeltaMovement().y - .08), Math.cos(r) * velocity);
        AABB area = getBoundingBox().expandTowards(movement).inflate(1);
        if (!level().hasChunksAt(BlockPos.containing(area.minX,area.minY,area.minZ), BlockPos.containing(area.maxX,area.maxY,area.maxZ))
                || !level().getWorldBorder().isWithinBounds(getBoundingBox().move(movement))) {
            velocity = 0;
            setDeltaMovement(Vec3.ZERO);
        } else {
            move(MoverType.SELF, movement);
            setDeltaMovement(0, verticalCollision ? 0 : movement.y, 0);
            if (horizontalCollision) {
                if (Math.abs(velocity) > .32) {
                    wear(14);
                    playSound(SoundEvents.ANVIL_LAND, .45f, .8f);
                }
                velocity = 0;
            }
        }
        entityData.set(SPEED, (int) Math.round(velocity * 1000));
    }

    private void drive(Player p) {
        var tune = body().tune();
        double load = 1 + .025 * occupied;
        var road = level().getBlockState(getOnPos());
        boolean rough = road.is(net.minecraft.tags.BlockTags.DIRT) || road.is(net.minecraft.tags.BlockTags.SAND);
        double grip = isInWater() ? .15 : rough ? tune.rough() : road.is(FieldWorks.ASPHALT.get()) ? 1.12 : 1;
        int throttle = Float.compare(p.zza, 0);
        int turn = Float.compare(p.xxa, 0);
        entityData.set(STEER, turn);
        boolean brake = throttle * velocity < 0;
        int cost = tune.consumption();
        if (damage() >= 100 || energy < cost || !onGround()) throttle = 0;
        if (brake || throttle == 0) {
            velocity = Mth.approach((float)velocity, 0, brake ? .085f : .015f);
        } else {
            if (tickCount % 4 == 0 || velocity == 0) energy -= cost;
            double cap = tune.speed() * grip / load;
            velocity = Mth.clamp(velocity + throttle*tune.acceleration()*grip/load, -cap*.38, cap);
        }
        if (velocity != 0 && onGround())
            setYRot(getYRot() - (float)(turn*tune.steering()*Mth.clamp(velocity*5,-1,1)*grip));
        if (tickCount % 10 == 0) {
            dashboard(p);
            if (velocity != 0) playSound(body().electric() ? Fleet.MOTOR.get() : Fleet.DRIVE.get(), .42f, .76f + (float)Math.abs(velocity));
        }
    }
}
