package exora.industry;

import exora.core.*;
import exora.energy.*;
import exora.industry.FieldBlock.Kind;
import exora.industry.WorksSection.Role;
import exora.materials.Petroleum;
import exora.worlds.*;
import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import static exora.industry.FieldBlock.*;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

/** One controller owns all balances, including fitted ports and the recovery compartment. */
public final class FieldUnit extends BlockEntity implements MenuProvider, MachineMenu.View, LocalPowerGrid.Source {
    public enum State {
        IDLE,
        RUN,
        HELD,
        INCOMPLETE,
        NO_SITE,
        NO_FE,
        NO_CRUDE,
        NO_HEAT,
        FULL_A,
        FULL_B,
        RECOVER,
        NO_FUEL,
        NO_ORDER,
        QUARANTINE,
        FULL,
        WAIT,
        ISOLATED,
        CONFLICT,
        BITUMEN_FULL,
        CHUTE_FULL,
        NEED_FEED,
        NEED_ITEM,
        DELIVERY_FULL,
        COMPLETE,
        DISCONNECTED,
        CALL,
        REJECT,
        OVERSIZE,
        EDGE,
        NO_ROUTE,
        STALLED,
        FLOW,
        CHAMBER_FULL,
        EMPTY,
        NEED_SECOND,
        NEED_GAS,
        FULL_D,
        RESERVE,
        NEED_HEAD,
        CALIBRATION
    }
    public static final ResourceLocation RAW = ResourceLocation.fromNamespaceAndPath("exora", "raw_field_oil");
    public static final ResourceLocation SETTLED = ResourceLocation.fromNamespaceAndPath("exora", "settled_field_oil");
    public final Kind kind;
    final GasProcess process;
    final FuelService depot;
    final LoadGovernor governor;
    int heatMode, floor, isolated;
    boolean burnedGas;
    ResourceLocation stillKey() { return medium(0) == Petroleum.SETTLED ? SETTLED : RAW; }
    boolean gasHeat() { return heatMode != 0 && tanks[kind == Kind.TOWER ? 4 : 3].amount() >= 25; }
    private int price() {
        return kind == Kind.TURBINE ? 192 : kind == Kind.DIESEL ? 96 : kind == Kind.MOTOR ? 128
                : kind == Kind.GAS_ENGINE ? ReserveProfile.current().gas()
                                          : ReserveProfile.current().fuel();
    }
    final MachineTank[] tanks;
    final MachineTank recovery;
    final MachineInventory slots;
    final FieldPower engine;
    final PowerBuffer power;
    final Gathering line;
    FieldPlan plan;
    UUID id = UUID.randomUUID(), owner;
    long serial;
    int mode, service, progress, lifted, phase;
    boolean held, review;
    StillRecipe job;
    CompoundTag quarantine;
    private boolean changed, taking;
    int revision = java.util.concurrent.ThreadLocalRandom.current().nextInt(1 << 23), grant, signal, priorPhase = -1;
    private State state = State.IDLE, sent;
    private Reserves.Site site;
    private StillRecipe recipe;
    private Object recipes;
    private long visualTick, sequence, settledAt = -100;
    private int visualPhase, velocity, visualStock;
    private boolean assembled;

    FieldUnit(BlockPos pos, BlockState state) {
        super(FieldWorks.ENTITY.get(), pos, state);
        kind = ((FieldBlock) state.getBlock()).kind;
        plan = new FieldPlan(kind, pos, state.getValue(FACING));
        line = kind.gathering() ? new Gathering(this) : null;
        governor = kind == Kind.GOVERNOR ? new LoadGovernor(this) : null;
        depot = kind == Kind.DEPOT ? new FuelService(this) : null;
        process = kind.process() ? new GasProcess(this) : null;
        int limit = process != null ? process.selection.rate : line == null ? 24 : 16;
        power = new PowerBuffer(limit, limit, 0, this::now, this::dirty);
        slots = new MachineInventory(kind.layout().slots()) {
            @Override
            public boolean isItemValid(int slot, ItemStack s) {
                if (quarantine != null) return false;
                if (kind == Kind.DRUM && slot == 1)
                    return slotUnlocked(slot) && ItemStack.isSameItemSameComponents(s, new ItemStack(FieldWorks.HEAD.get()));
                if (kind == Kind.CONVERTER && slot == 1) return false;
                if (kind == Kind.MILL && slot != 0) return slot == 1 && line.mill.accepts(s);
                if (kind == Kind.PROCESSOR && slot != 0)
                    return slot == 2 && ItemStack.isSameItemSameComponents(s, GasProcess.linerStock());
                if (slot == 1) return ItemStack.isSameItemSameComponents(s, new ItemStack(Items.CHARCOAL));
                var stock = ServiceCan.read(s);
                if (stock == null || kind == Kind.DEPOT && stock.amount() > 0 && stock.grade() != Petroleum.MOTOR)
                    return false;
                var clean = new ItemStack(FieldWorks.CAN.get());
                ServiceCan.write(clean, stock.grade(), stock.amount());
                return ItemStack.isSameItemSameComponents(s, clean);
            }
            @Override
            protected void onContentsChanged(int slot) {
                if (depot != null) depot.replaced();
                dirty();
            }
        };
        tanks = new MachineTank[kind == Kind.TOWER ? 5
                        : kind == Kind.STILL       ? 4
                        : process != null          ? process.selection.grades.size()
                        : kind == Kind.MILL || kind == Kind.STATION || kind == Kind.CROSS ? 2
                                                                                          : 1];
        for (int i = 0; i < tanks.length; i++) {
            int index = i;
            tanks[i] =
                    new MachineTank(() -> medium(index).fluid(), capacity(kind, i), rating(i), this::now, this::dirty);
        }
        if (line != null) line.listen();
        recovery = new MachineTank(() -> medium(0).fluid(), 2000, 64, this::now, this::dirty);
        engine = new FieldPower(tanks[0], this::now,
                ()
                        -> usable() && !paused() && !review,
                this::price, this::generated,
                kind == Kind.TURBINE ? 384 : kind == Kind.MOTOR || kind == Kind.DIESEL ? 192
                        : kind == Kind.GAS_ENGINE ? 160
                                                  : 80,
                () -> kind == Kind.MOTOR ? 1000 * floor : 0, kind == Kind.TURBINE);
    }

    long now() { return level == null ? 0 : level.getGameTime(); }
    void dirty() {
        changed = true;
        // External pushes can arrive after the controller tick, immediately before a save.
        if (level != null && !level.isClientSide) level.blockEntityChanged(worldPosition);
    }
    ServerLevel server() { return (ServerLevel) level; }
    public static int capacity(Kind k, int i) {
        return switch (k) {
            case TANK -> 16000;
            case SILO -> 128000;
            case TOWER -> i == 4 ? 250 : i == 0 ? 2000 : 4000;
            case STILL -> i == 3 ? 250 : i == 0 ? 2000 : 4000;
            case DRUM, CONVERTER -> i < 2 ? 2000 : 4000;
            case STATION -> 2000;
            case STOP, CHECK, CROSS, PRIORITY, METER -> 250;
            case SWITCH, RELAY -> 1;
            case TURBINE, ENGINE, GAS_ENGINE, DIESEL, MOTOR, DEPOT -> 4000;
            default -> i == 0 ? 2000 : 4000;
        };
    }
    private int rating(int i) {
        return kind.inline() || kind == Kind.SILO ? 128
                : kind == Kind.PUMP || kind.generator() || kind == Kind.DEPOT || kind == Kind.TOWER && i == 4
                        || kind == Kind.STILL && i == 3
                ? 32
                : 64;
    }
    Petroleum medium(int i) {
        return switch (kind) {
            case TANK, SILO, STATION, STOP, CHECK, METER, PRIORITY -> getBlockState().getValue(MEDIUM);
            case CROSS -> getBlockState().getValue(i == 0 ? MEDIUM : SECOND);
            case MILL -> i == 0 ? getBlockState().getValue(MEDIUM) : Petroleum.BITUMEN;
            case SWITCH, RELAY -> Petroleum.CRUDE;
            case ENGINE -> Petroleum.FIELD;
            case TURBINE, GAS_ENGINE -> Petroleum.GAS;
            case MOTOR, DEPOT -> Petroleum.MOTOR;
            case DIESEL -> Petroleum.STATION_OIL;
            case TOWER -> i == 4 ? Petroleum.GAS : process.selection.grades.get(i);
            case CONVERTER, SEPARATOR, DRESSER, DRUM, PROCESSOR -> process.selection.grades.get(i);
            case STILL -> i == 0 ? getBlockState().getValue(MEDIUM) : i == 3 ? Petroleum.GAS : Petroleum.values()[i];
            default -> Petroleum.values()[i];
        };
    }
    boolean owns(Role role, Direction f) { return plan.facing == f && role.belongs(kind); }
    boolean usable() {
        return !isRemoved() && quarantine == null && level instanceof ServerLevel l
                && LoadedBlocks.loadedState(l, worldPosition) != null && l.getBlockEntity(worldPosition) == this
                && plan.facing == getBlockState().getValue(FACING) && plan.intact(l);
    }
    boolean permitted(Player player) {
        return owner == null || owner.equals(player.getUUID()) || player.hasPermissions(2);
    }

    boolean paused() {
        if (kind.sensor()) return held;
        boolean signal = LoadedBlocks.hasNeighborSignal(server(), worldPosition);
        return held || (kind.generator() && mode == 1 ? !signal : signal);
    }

    void tick(ServerLevel l) {
        if (quarantine != null) {
            state = State.QUARANTINE;
            sync();
            return;
        }
        var f = getBlockState().getValue(FACING);
        if (plan.facing != f) {
            release();
            plan = new FieldPlan(kind, worldPosition, f);
        }
        plan.check(l, owner, medium(kind == Kind.CONVERTER ? 2 : 0));
        if (process != null) process.refresh(l.getRecipeManager());
        if (kind == Kind.STILL) {
            var manager = l.getRecipeManager();
            if (recipes != manager.getRecipes()) {
                recipes = manager.getRecipes();
                recipe = manager.byKey(stillKey())
                                 .map(h -> h.value() instanceof StillRecipe r && r.input() == medium(0) ? r : null)
                                 .orElse(null);
                revision++;
            }
        } else if (kind == Kind.PUMP) {
            var head = Role.HEAD.at(worldPosition, f, 1);
            var base = LoadedBlocks.loadedState(l, head.below());
            site = plan.formed && base != null && base.isFaceSturdy(l, head.below(), Direction.UP)
                    ? Reserves.of(l).well(l, head)
                    : null;
            if (site != null && !Reserves.of(l).claim(site, worldPosition, head, id)) site = null;
        }
        if (line != null) line.before(l);
        if (state == State.WAIT) sync();
        grant = 0;
        if (plan.formed && !review) {
            var can = slots.getSlots() == 0 ? ItemStack.EMPTY : slots.getStackInSlot(0);
            if (depot != null) depot.tick();
            if (service != 0 && !can.isEmpty()) {
                var copy = can.copy();
                if (service(copy) > 0) slots.setStackInSlot(0, copy);
            }
            if (line != null)
                line.dispatch(l, FluidRoutes.onBatch(l, worldPosition));
            else if (FluidRoutes.onBatch(l, worldPosition)) {
                if (process != null) process.push(l);
                if (kind == Kind.SILO && mode == 1 && !paused())
                    tanks[0].push(l, Role.SILO_A.at(worldPosition, f, 1), f.getOpposite(),
                            Math.min(128, tanks[0].amount() - floor * 32000));
                if (kind == Kind.PUMP) push(Role.OUT);
                if (kind == Kind.STILL) {
                    push(Role.A);
                    if (usable()) push(Role.B);
                }
                if (kind == Kind.TANK && mode == 1 && !paused()) tanks[0].push(l, worldPosition, f, 64);
            }
        }
        state = condition();
        if (state == State.RUN && kind.powered()) {
            int requested = input.receiveEnergy(power.getMaxEnergyStored(), true);
            if (requested > 0) {
                taking = true;
                try {
                    int amount = LocalPowerGrid.pullExternal(l, worldPosition, Direction.DOWN, requested);
                    power.receiveEnergy(Math.clamp(amount, 0, requested), false);
                } finally {
                    taking = false;
                }
            }
            state = condition();
            if (state == State.RUN) {
                if (kind == Kind.PUMP) {
                    if (power.getEnergyStored() < site.price())
                        state = State.NO_FE;
                    else {
                        state = State.WAIT;
                        Reserves.of(l).request(site, worldPosition, id, this::stroke);
                    }
                } else if (process != null) {
                    if (power.getEnergyStored() > 0 || process.demand() == 0)
                        process.work();
                    else
                        state = State.NO_FE;
                } else if (line != null) {
                    if (power.getEnergyStored() > 0 || line.demand() == 0)
                        line.work();
                    else
                        state = State.NO_FE;
                } else if (power.getEnergyStored() > 0 || progress == terms().energy())
                    distill(l);
                else
                    state = State.NO_FE;
            }
        }
        if (governor != null && plan.formed || kind.generator() && (state == State.IDLE || engine.delivered() > 0))
            LocalPowerGrid.scheduleSource(l, worldPosition);
        else if (state != State.WAIT)
            sync();
    }

    private StillRecipe terms() { return job == null ? recipe : job; }
    private State condition() {
        if (quarantine != null) return State.QUARANTINE;
        if (plan.conflict()) return State.CONFLICT;
        if (!plan.formed) return State.INCOMPLETE;
        if (line != null && line.hasUnexpected() && !review) return State.REJECT;
        if (paused()) return kind.storage() || kind.inline() ? State.ISOLATED : State.HELD;
        if (governor != null) return governor.condition();
        if (line != null) return line.condition();
        if (process != null) return process.condition();
        if (depot != null)
            return depot.active()         ? (tanks[0].amount() == 0 ? State.NEED_FEED : State.RUN)
                    : depot.requested > 0 ? State.COMPLETE
                                          : State.IDLE;
        if (kind == Kind.MOTOR && floor > 0 && tanks[0].amount() > 0 && engine.getEnergyStored() == 0)
            return State.RESERVE;
        if (kind == Kind.TURBINE && isolated == 3) return State.ISOLATED;
        if (kind.generator()) return engine.getEnergyStored() == 0 ? State.NO_FUEL : State.IDLE;
        if (kind.storage()) return State.IDLE;
        if (kind == Kind.PUMP) {
            if (site == null) return State.NO_SITE;
            if (mode == 0 && lifted == 1000) return State.IDLE;
            return tanks[0].space() == 0 ? State.FULL : State.RUN;
        }
        var r = terms();
        if (recovery.amount() > 0) return State.RECOVER;
        if (mode == 2 && job == null) return State.IDLE;
        if (r == null) return State.NO_ORDER;
        if (tanks[1].space() < r.field()) return State.FULL_A;
        if (tanks[2].space() < r.bottoms()) return State.FULL_B;
        if (job == null && tanks[0].amount() < r.crude()) return State.NO_CRUDE;
        if (job == null && !gasHeat()) {
            if (heatMode == 1) return State.NEED_GAS;
            if (slots.getStackInSlot(1).isEmpty()) return State.NO_HEAT;
        }
        return State.RUN;
    }

    private boolean stroke(Reserves.Site s, UUID incarnation) {
        var head = Role.HEAD.at(worldPosition, plan.facing, 1);
        var support = LoadedBlocks.loadedState(server(), head.below());
        if (support == null || !support.isFaceSturdy(level, head.below(), Direction.UP) || !id.equals(incarnation)
                || !usable() || condition() != State.RUN || power.getEnergyStored() < s.price()
                || Reserves.of(server()).well(server(), Role.HEAD.at(worldPosition, plan.facing, 1)) != s)
            return false;
        return lift(s);
    }

    boolean lift(Reserves.Site s) {
        if (power.getEnergyStored() < s.price()) return false;
        int n = Math.min(tanks[0].space(), Math.min(s.rate(), mode == 0 ? 1000 - lifted : s.rate()));
        if (n <= 0 || !MachineTank.exchange(EXECUTE, new MachineTank.Change(tanks[0], n))) return false;
        power.spend(s.price());
        lifted = Math.min(Integer.MAX_VALUE - n, lifted) + n;
        grant = n;
        phase += n;
        state = State.RUN;
        if (mode == 1 && tanks[0].space() == 0) {
            held = true;
            revision++;
        }
        if (phase >= 120) {
            phase -= 120;
            sound(SoundEvents.PISTON_CONTRACT, .65f);
        }
        sync();
        return true;
    }

    private void distill(ServerLevel l) {
        if (!usable()) return;
        if (job == null) {
            boolean gas = gasHeat();
            if (power.getEnergyStored() == 0
                    || !MachineTank.exchange(EXECUTE, new MachineTank.Change(tanks[0], -recipe.crude()),
                            new MachineTank.Change(tanks[3], gas ? -25 : 0)))
                return;
            burnedGas = gas;
            if (!gas) slots.extractItem(1, 1, false);
            job = recipe;
            serial++;
            revision++;
        }
        grant = power.spend(Math.min(job.rate(), job.energy() - progress));
        progress += grant;
        if (progress == job.energy()
                && MachineTank.exchange(EXECUTE, new MachineTank.Change(tanks[1], job.field()),
                        new MachineTank.Change(tanks[2], job.bottoms()))) {
            job = null;
            progress = 0;
            if (mode == 0) mode = 2;
            revision++;
            phase = (phase + 1) % 1000;
            sound(SoundEvents.IRON_TRAPDOOR_CLOSE, .8f);
            l.sendParticles(ParticleTypes.SMOKE, worldPosition.getX() + .5, worldPosition.getY() + 2,
                    worldPosition.getZ() + .5, 2, .1, .1, .1, .01);
        }
        dirty();
    }

    private final IEnergyStorage input = new IEnergyStorage() {
        @Override
        public int receiveEnergy(int max, boolean simulate) {
            if (taking || !usable() || condition() != State.RUN) return 0;
            int limit = process != null ? process.demand()
                    : line != null      ? line.demand()
                    : kind == Kind.PUMP ? site.price()
                                        : Math.min(terms().rate(), terms().energy() - progress);
            return power.receiveEnergy(Math.min(max, limit - power.getEnergyStored()), simulate);
        }
        @Override
        public int extractEnergy(int max, boolean simulate) {
            return 0;
        }
        @Override
        public int getEnergyStored() {
            return power.getEnergyStored();
        }
        @Override
        public int getMaxEnergyStored() {
            return power.getMaxEnergyStored();
        }
        @Override
        public boolean canExtract() {
            return false;
        }
        @Override
        public boolean canReceive() {
            return true;
        }
    };

    IEnergyStorage energy(Direction face) {
        if (governor != null) return governor.port(face);
        if (face != Direction.DOWN || !kind.powered() && kind != Kind.ENGINE) return null;
        return kind == Kind.ENGINE ? engine : input;
    }
    private boolean connected(FieldPlan binding, Role role) {
        return plan == binding && (isolated & (role == Role.TURBINE_F ? 2 : 1)) == 0;
    }
    IEnergyStorage terminal(Role role) {
        if (kind != Kind.TURBINE) return engine;
        var binding = plan;
        return engine.terminal(role == Role.TURBINE_F, () -> connected(binding, role) && usable());
    }

    private void dispatch(ServerLevel level, Role role) {
        var binding = plan;
        if (!connected(binding, role)) return;
        var f = binding.facing;
        var target = LocalPowerGrid.endpoint(level, role.at(worldPosition, f, 1).relative(f), f.getOpposite());
        engine.send(target, role == Role.TURBINE_F, () -> connected(binding, role));
    }

    @Override
    public void distribute(ServerLevel level) {
        if (!usable()) return;
        if (governor != null) {
            grant = governor.distribute(level);
            if (grant > 0 && (state == State.IDLE || state == State.NO_FE)) state = State.RUN;
            sync();
            return;
        }
        if (!kind.generator()) return;
        if (kind == Kind.TURBINE) {
            // Alternate first call on shared or fuel-limited runs.
            boolean swap = (now() & 1) != 0;
            dispatch(level, swap ? Role.TURBINE_F : Role.TURBINE_E);
            if (usable()) dispatch(level, swap ? Role.TURBINE_E : Role.TURBINE_F);
        } else if (kind != Kind.ENGINE)
            dispatch(level, kind == Kind.MOTOR ? Role.MOTOR_E : kind == Kind.DIESEL ? Role.DIESEL_E : Role.GAS_ENGINE_E);
        else
            engine.send(LocalPowerGrid.endpoint(level, worldPosition.below(), Direction.UP));
        grant = engine.recentOutput();
        if (grant > 0) state = State.RUN;
        sync();
    }
    private void generated(int before) {
        dirty();
        grant = engine.delivered();
        state = State.RUN;
        if (kind == Kind.TURBINE) return; // One continuous client loop follows the combined draw.
        if (kind == Kind.DIESEL) {
            if (before > engine.phase()) {
                sound(FieldWorks.KNOCK.get(), .86f);
                var p = worldPosition.relative(plan.facing.getOpposite()).above(3);
                server().sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, p.getX() + .5,
                        p.getY(), p.getZ() + .5, 1, .04, .03, .04, .015);
            }
        } else if (kind == Kind.GAS_ENGINE) {
            if (before / 800 != engine.phase() / 800)
                sound(SoundEvents.PISTON_EXTEND, engine.phase() < 800 ? .68f : .82f);
        } else if (before > engine.phase())
            sound(SoundEvents.PISTON_EXTEND, .55f);
    }
    void sound(SoundEvent event, float pitch) {
        float volume = kind == Kind.GAS_ENGINE ? .18f : .28f;
        if (kind.generator())
            for (var d : Direction.values()) {
                var s = LoadedBlocks.loadedState(server(), worldPosition.relative(d));
                if (s != null && s.is(FieldWorks.PAD.get())) {
                    volume *= .5f;
                    break;
                }
            }
        level.playSound(null, worldPosition, event, SoundSource.BLOCKS, volume, pitch);
    }

    void push(Role r) {
        tanks[r.tank()].push(server(), r.at(worldPosition, plan.facing, 1), r.side(plan.facing), rating(r.tank()));
    }
    IFluidHandler sectionPort(Role r, Direction face) {
        if (!r.belongs(kind) || r.tank() < 0 || face != r.side(plan.facing) || !usable()) return null;
        var facing = plan.facing;
        var grade = medium(r.tank());
        return tanks[r.tank()].port(r.inlet(),
                ()
                        -> !review && !engine.busy() && plan.facing == facing && usable() && grade == medium(r.tank())
                        && (!kind.storage() || !paused()));
    }
    IFluidHandler port(Direction face) {
        if (process != null) return process.port(face);
        if (line != null) return line.port(face);
        if (face == null || kind != Kind.ENGINE && kind != Kind.TANK && kind != Kind.DEPOT) return null;
        var f = plan.facing;
        boolean inlet = face == (kind == Kind.ENGINE ? f.getClockWise() : f.getOpposite());
        if (!inlet && (kind != Kind.TANK || face != f)) return null;
        var oil = medium(0);
        return tanks[0].port(inlet,
                ()
                        -> !review && usable() && !engine.busy() && plan.facing == f && medium(0) == oil
                        && (kind != Kind.TANK || !paused()));
    }
    IItemHandler heatPort(Direction face) {
        if (face != plan.facing || kind != Kind.STILL && kind != Kind.TOWER || !usable()) return null;
        return new net.neoforged.neoforge.items.wrapper.RangedWrapper(slots, 1, 2) {
            @Override
            public ItemStack insertItem(int i, ItemStack s, boolean sim) {
                return !review && usable() && face == plan.facing ? super.insertItem(i, s, sim) : s;
            }
            @Override
            public ItemStack extractItem(int i, int n, boolean sim) {
                return ItemStack.EMPTY;
            }
        };
    }

    private int service(ItemStack can) {
        if (service == 0) return 0;
        // 1 = deposit, 2/3 = collect A/B, 4 = drain inlet, 5 = recovery
        if ((service == 4 || service == 7 || service == 10) && !paused()) return 0;
        if (service == 11) return transfer(can, 3, false);
        if (service >= 9) return transfer(can, kind == Kind.TOWER ? 4 : 3, service == 9);
        if (process != null) {
            int i = switch (service) {
                case 5 -> -1;
                case 8 -> -2;
                case 6, 7 -> 1;
                case 2 -> process.selection.inputs;
                case 3 -> 2;
                default -> 0;
            };
            return transfer(can, i, service == 1 || service == 6);
        }
        if (line != null) return line.trayAllowed() ? transfer(can, line.trayIndex(service), service == 1) : 0;
        return transfer(can,
                service == 5                                                   ? -1
                        : kind == Kind.STILL && (service == 2 || service == 3) ? service - 1
                                                                               : 0,
                service == 1);
    }
    private int transfer(ItemStack can, int index, boolean inlet) {
        var stock = ServiceCan.read(can);
        if (review || stock == null || engine.busy() || !usable()) return 0;
        var medium = medium(index < 0 ? -index - 1 : index);
        if (stock.amount() > 0 && stock.grade() != medium) return 0;
        var port = (index == -2 ? process.secondReturn : index < 0 ? recovery : tanks[index]).port(inlet, () -> true);
        int n = inlet ? port.fill(new FluidStack(medium.fluid(), stock.amount()), EXECUTE)
                      : port.drain(1000 - stock.amount(), EXECUTE).getAmount();
        if (n > 0) ServiceCan.write(can, medium, stock.amount() + (inlet ? -n : n));
        return n;
    }

    void direct(Player p, ItemStack can, Role role, Direction side) {
        if (!accessible(p) || !usable() || ServiceCan.read(can) == null) return;
        if (depot != null && side == plan.facing) {
            if (!depot.active()) {
                int n = depot.fill(can, 32);
                p.displayClientMessage(
                        Component.translatable("field.exora.moved", n, ServiceCan.read(can).amount()), true);
            }
            return;
        }
        if (line != null) {
            int socket = Gathering.socket(kind, plan.facing, side);
            var port = port(side);
            var stock = ServiceCan.read(can);
            if (socket == 0 || port == null || review) return;
            var grade = medium(Math.abs(socket) - 1);
            if (stock.amount() > 0 && stock.grade() != grade) return;
            int n = socket > 0 ? port.fill(new FluidStack(grade.fluid(), stock.amount()), EXECUTE)
                               : port.drain(1000 - stock.amount(), EXECUTE).getAmount();
            if (n > 0) ServiceCan.write(can, grade, stock.amount() + (socket > 0 ? -n : n));
            p.displayClientMessage(Component.translatable("field.exora.moved", n, ServiceCan.read(can).amount()), true);
            return;
        }
        boolean inlet;
        int index = role == null ? 0 : role.tank();
        if (role == null && process != null) {
            index = GasProcess.socket(kind, plan.facing, side);
            if (index < 0) return;
            inlet = index != 2;
        } else if (role == null) {
            if (port(side) == null || kind == Kind.TANK && paused()) return;
            inlet = side != plan.facing;
        } else {
            if (sectionPort(role, side) == null) return;
            if (kind.storage() && paused()) return;
            inlet = role.inlet();
        }
        int n = transfer(can, index, inlet);
        p.displayClientMessage(Component.translatable("field.exora.moved", n, ServiceCan.read(can).amount()), true);
    }
    void inspect(Player p, Role r) {
        if (!accessible(p)) return;
        int i = r.tank();
        if (!usable()) return;
        if (i < 0) {
            open(p);
            return;
        }
        p.displayClientMessage(Component.translatable("field.exora.port",
                                       r == Role.CONVERTER_SECOND ? "02 ↓"
                                               : r == Role.CONVERTER_A ? "A ↑"
                                               : r.inlet() ? (r.heater() ? "H ↓" : "01 ↓")
                                               : i == 3 ? "D ↑"
                                               : i == 2 ? "B ↑"
                                                        : "A ↑",
                                       Component.translatable("fluid_type.exora." + medium(i).id), tanks[i].amount(),
                                       capacity(kind, i), rating(i), tanks[i].lastSecond()),
                true);
    }
    int signal() { return tanks[0].amount() == 0 ? 0 : 1 + 14 * tanks[0].amount() / capacity(kind, 0); }
    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory inv, Player p) {
        return new MachineMenu(FieldWorks.PANELS.get(kind).get(), i, inv, kind.layout(), this, slots, this);
    }
    void open(Player p) {
        if (!accessible(p)) return;
        if (quarantine != null)
            p.displayClientMessage(Component.translatable("field.exora.quarantine"), true);
        else
            p.openMenu(this);
    }
    @Override
    public boolean accessible(Player p) {
        return !p.isSpectator() && p.mayBuild() && p.level() == level && server().mayInteract(p, worldPosition)
                && plan.accessible(server(), p);
    }

    @Override
    public boolean slotUnlocked(int slot) {
        return kind != Kind.DRUM || slot != 1 || !process.running() && !review && quarantine == null;
    }
    @Override
    public boolean control(Player player, int action) {
        if (quarantine != null || !accessible(player) || (action >>> 3) != revision || !usable() || !permitted(player)
                || review && (action & 7) != 0)
            return false;
        if (engine.busy() || governor != null && governor.busy() || line != null && line.busy()) return false;
        if (governor != null && (action & 7) != 0) {
            if (!governor.control(action & 7)) return false;
            revision = (revision + 1) & 0xffffff;
            setChanged();
            return true;
        } else if (depot != null && (action & 7) != 0) {
            switch (action & 7) {
                case 1 -> {
                    if (depot.active()) return false;
                    mode = (mode + 1) % 3;
                }
                case 2 -> {
                    if (!depot.request()) return false;
                }
                case 3 -> {
                    if (!depot.active()) return false;
                    depot.replaced();
                }
                default -> {
                    return false;
                }
            }
            revision = (revision + 1) & 0xffffff;
            setChanged();
            return true;
        }
        if (line != null && (action & 7) != 0 && (action & 7) != 2) {
            if (!line.command(action & 7)) return false;
        } else
            switch (action & 7) {
                case 0 -> {
                    held = !held;
                    review = false;
                }
                case 1 -> {
                    if (kind == Kind.PUMP) {
                        mode = (mode + 1) % 3;
                        lifted = 0;
                    } else if (kind == Kind.STILL || process != null)
                        mode = (mode + 1) % 3;
                    else
                        mode = 1 - mode;
                }
                case 2 -> {
                    do {
                        service = (service + 1) % 12;
                    } while (!validService(service));
                }
                case 3 -> {
                    if (kind == Kind.PUMP && mode == 0 && lifted == 1000)
                        lifted = 0;
                    else if ((kind == Kind.STILL || process != null && !process.running()) && mode == 2 && job == null)
                        mode = 0;
                    else if (kind.storage() && tanks[0].amount() == 0) {
                        var next = Petroleum.values()[(medium(0).ordinal() + 1) % Petroleum.values().length];
                        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(MEDIUM, next));
                        plan.grade(server(), next);
                        WorksSection.changed(level, worldPosition);
                    } else
                        return false;
                }
                case 4 -> {
                    if (process != null) {
                        if (!process.cancel()) return false;
                        break;
                    }
                    if (job == null || !held || recovery.amount() > 0) return false;
                    recovery.restore(job.crude());
                    job = null;
                    progress = 0;
                    service = 5;
                }
                case 5 -> {
                    if (kind == Kind.TURBINE) {
                        isolated ^= 1;
                    } else if (kind == Kind.STILL) {
                        if (job != null || tanks[0].amount() != 0 || recovery.amount() != 0) return false;
                        var grade = medium(0) == Petroleum.CRUDE ? Petroleum.SETTLED : Petroleum.CRUDE;
                        recipe = null;
                        recipes = null;
                        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(MEDIUM, grade));
                        plan.grade(server(), grade);
                        WorksSection.changed(level, worldPosition);
                    } else if (kind == Kind.MOTOR)
                        floor = 1 - floor;
                    else if (kind == Kind.SILO)
                        floor = (floor + 1) % 4;
                    else if (process == null || !process.changeDie())
                        return false;
                }
                case 6 -> {
                    if (kind == Kind.TURBINE) {
                        isolated ^= 2;
                        break;
                    }
                    if (kind != Kind.STILL && kind != Kind.TOWER || job != null || process != null && process.running())
                        return false;
                    heatMode = (heatMode + 1) % 3;
                }
                default -> {
                    return false;
                }
            }
        if (line != null) line.notifySwitch();
        revision = (revision + 1) & 0xffffff;
        setChanged();
        return true;
    }

    boolean validService(int s) {
        if (depot != null || governor != null) return s == 0;
        if (line != null) return s < 6 && line.validService(s);
        if (process != null)
            return switch (s) {
                case 0, 1, 4, 5 -> true;
                case 2 -> kind != Kind.PROCESSOR;
                case 9, 10, 11 -> kind == Kind.TOWER;
                case 3 -> kind == Kind.TOWER || kind == Kind.SEPARATOR || kind == Kind.DRESSER;
                case 6, 7, 8 -> process.selection.inputs == 2;
                default -> false;
            };
        return switch (s) {
            case 0 -> true;
            case 1, 4 -> kind != Kind.PUMP;
            case 2 -> !kind.generator();
            case 3, 5, 9, 10 -> kind == Kind.STILL;
            default -> false;
        };
    }

    @Override
    public int read(int i) {
        if (kind == Kind.TURBINE) {
            switch (i) {
                case 14: return engine.recentOutput();
                case 28: return isolated;
                case 29: return engine.recentOutput(false);
                case 30: return engine.recentOutput(true);
                case 35: return 384 - engine.recentOutput();
            }
        }
        if (governor != null && i >= 28) return governor.read(i);
        if (line != null && (i == 12 || i == 13 || i == 19 || i == 23 || i >= 28)) return line.read(i);
        if (depot != null) {
            if (i == 28) return depot.requested;
            if (i == 29) return depot.delivered;
            if (i == 30) {
                var can = ServiceCan.read(slots.getStackInSlot(0));
                return can == null ? -1 : can.amount();
            }
        }
        if (kind == Kind.MOTOR && i == 28) return floor * 1000;
        if (process != null) {
            var gas = process.terms();
            if (kind == Kind.TOWER) switch (i) {
                    case 28:
                        return heatMode;
                    case 29:
                        return tanks[4].amount();
                    case 30:
                        return !process.running() ? 0 : burnedGas ? 2 : 1;
                    case 35:
                        return tanks[3].amount();
                    case 36:
                        return gas == null ? 0 : gas.amount(3);
                    case 37:
                        return tanks[4].lastSecond();
                }
            switch (i) {
                case 13:
                    return gas == null ? 0 : gas.energy();
                case 19:
                    return process.running() ? 1 : 0;
                case 20, 21, 22:
                    return gas == null || i - 20 >= tanks.length ? 0 : gas.amount(i - 20);
                case 23:
                    return gas == null ? 0 : gas.rate();
                case 28:
                    return process.selection.ordinal();
                case 29:
                    return process.extra();
            }
        }
        var r = terms();
        return switch (i) {
            case 0 -> kind.ordinal();
            case 1 -> state.ordinal();
            case 2 -> revision;
            case 3 -> mode;
            case 4 -> service;
            case 5 -> held ? 1 : 0;
            case 6 -> medium(0).ordinal();
            case 7 -> tanks[0].amount();
            case 8, 9 -> i - 7 < tanks.length ? tanks[i - 7].amount() : 0;
            case 10 -> recovery.amount();
            case 11 -> power.getEnergyStored();
            case 12 -> kind == Kind.PUMP ? lifted : progress;
            case 13 -> r == null ? 0 : r.energy();
            case 14 -> grant;
            case 15 -> site == null ? 0 : site.grade();
            case 16 -> plan.count;
            case 17 -> plan.missing.ordinal();
            case 18 -> engine.credit();
            case 19 -> job != null ? 1 : 0;
            case 20 -> r == null ? 0 : r.crude();
            case 21 -> r == null ? 0 : r.field();
            case 22 -> r == null ? 0 : r.bottoms();
            case 23 -> kind.generator() ? price() : r == null ? 0 : r.rate();
            case 24 -> plan.facing.get2DDataValue();
            case 25 -> site == null ? 0 : site.key().x();
            case 26 -> site == null ? 0 : site.key().z();
            case 27 -> site == null ? 0 : site.key().pocket();
            case 28 -> kind == Kind.SILO ? floor : heatMode;
            case 29 -> kind == Kind.STILL ? tanks[3].amount() : 0;
            case 30 -> job == null ? 0 : burnedGas ? 2 : 1;
            case 31, 32, 33, 34 -> i - 31 < tanks.length ? tanks[i - 31].lastSecond() : 0;
            default -> 0;
        };
    }

    void placed(LivingEntity placer, ItemStack stack) {
        owner = placer == null ? null : placer.getUUID();
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            var n = stack.get(DataComponents.CUSTOM_DATA).copyTag();
            var nextOwner = owner;
            FieldSave.load(this, n, level.registryAccess(), true);
            id = UUID.randomUUID();
            owner = nextOwner;
            held = true;
            review = true;
            service = 0;
            if (quarantine == null && (kind.storage() || kind == Kind.STILL || process != null || line != null)) {
                var oil = FieldSave.grade(n);
                level.setBlockAndUpdate(worldPosition, getBlockState().setValue(MEDIUM, oil));
                if (line != null) line.restoreAcross();
                WorksSection.changed(level, worldPosition);
            }
        }
        setChanged();
    }
    ItemStack recoveryDrop() {
        var stack = new ItemStack(getBlockState().getBlock());
        boolean stock = governor != null && governor.retained() || process != null && (process.running() || process.extra() > 0) || quarantine != null
                || line != null && (line.running() || line.hasUnexpected()) || job != null
                || power.getEnergyStored() > 0 || engine.credit() > 0 || recovery.amount() > 0;
        for (var tank : tanks) stock |= tank.amount() > 0;
        for (int i = 0; i < slots.getSlots(); i++) stock |= !slots.getStackInSlot(i).isEmpty();
        if (stock) {
            stack.set(DataComponents.MAX_STACK_SIZE, 1);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(FieldSave.save(this, level.registryAccess(), true)));
        }
        return stack;
    }
    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel s) plan.detach(s);
        super.setRemoved();
    }
    @Override
    public void onChunkUnloaded() {
        if (level instanceof ServerLevel s) plan.detach(s);
        super.onChunkUnloaded();
    }
    void release() {
        if (kind == Kind.PUMP) Reserves.of(server()).release(worldPosition, id);
        plan.release(server());
    }
    @Override
    protected void saveAdditional(CompoundTag n, HolderLookup.Provider registries) {
        super.saveAdditional(n, registries);
        n.put("Field", FieldSave.save(this, registries, false));
    }
    @Override
    protected void loadAdditional(CompoundTag n, HolderLookup.Provider registries) {
        super.loadAdditional(n, registries);
        if (n.contains("Visual")) {
            long seq = n.getLong("seq");
            var incarnation = n.getUUID("Visual");
            if (incarnation.equals(id) && seq < sequence) return;
            // Only a newly observed completion moves the catches. First tracking and reopening are silent.
            if (kind == Kind.STILL && incarnation.equals(id) && n.getInt("phase") / 2 != visualPhase / 2)
                settledAt = n.getLong("tick");
            if (process != null && incarnation.equals(id) && n.getInt("stock") / 32 != visualStock / 32)
                settledAt = n.getLong("tick");
            if (kind == Kind.MILL && incarnation.equals(id) && n.getInt("stock") != visualStock)
                settledAt = n.getLong("tick");
            id = incarnation;
            sequence = seq;
            visualPhase = n.getInt("phase");
            visualTick = n.getLong("tick");
            velocity = n.getInt("speed");
            visualStock = n.getInt("stock");
            assembled = n.getBoolean("formed");
            state = State.values()[n.getInt("state")];
        } else
            FieldSave.load(this, n.getCompound("Field"), registries);
    }

    private void sync() {
        if (changed) {
            setChanged();
            changed = false;
            if (kind.storage() && signal != signal()) {
                signal = signal();
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }
        int pos = process != null && process.running() ? (int) (progress * 1000L / process.terms().energy())
                : kind == Kind.MILL                    ? progress
                : kind.generator()                     ? engine.phase()
                : kind == Kind.STILL                   ? phase * 2 + (job != null ? 1 : 0)
                                                       : phase;
        int stock = kind == Kind.TURBINE ? turbineSample()
                : governor != null ? governor.stock()
                : process != null ? phase * 32
                        + (kind == Kind.CONVERTER ? process.selection.ordinal() - GasRecipe.Order.RETURN.ordinal() + (process.ejected ? 4 : 0)
                           : process.fitted() ? 1 : 0)
                        + (kind == Kind.TOWER
                                        ? (tanks[1].lastSecond() > 0 ? 1 : 0) + (tanks[2].lastSecond() > 0 ? 2 : 0)
                                                + (tanks[3].lastSecond() > 0 ? 4 : 0)
                                        : kind == Kind.PROCESSOR ? (process.selection == GasRecipe.Order.LINER ? 8 : 0)
                                                + (slots.getStackInSlot(1).is(FieldWorks.LINER.get()) ? 16 : 0)
                                                                 : 0)
                        + (kind == Kind.PROCESSOR ? (slots.getStackInSlot(1).is(FieldWorks.RUBBER.get()) ? 4 : 0)
                                                + (process.selection == GasRecipe.Order.RESILIENT ? 2 : 0)
                                                + (slots.getStackInSlot(1).isEmpty() ? 0 : 1)
                                                  : 0)
                : kind == Kind.MOTOR      ? floor
                : depot != null           ? (slots.getStackInSlot(0).isEmpty() ? 0 : 1 + depot.delivered)
                : kind == Kind.SILO       ? tanks[0].amount() / 8000
                : kind == Kind.GAS_ENGINE ? Math.min(16, (tanks[0].amount() + 249) / 250)
                : kind == Kind.TANK       ? tanks[0].amount() / 1000
                : kind == Kind.MILL       ? phase
                : kind == Kind.METER && state == State.FLOW ? 1
                                                            : mode;
        if (sent == state && assembled == plan.formed && stock == visualStock
                && (pos == priorPhase || kind != Kind.STILL && now() - visualTick < 5))
            return;
        sent = state;
        assembled = plan.formed;
        priorPhase = pos;
        visualPhase = pos;
        visualTick = now();
        visualStock = stock;
        velocity = state == State.RUN && governor == null
                ? (process == null                    ? grant
                                  : process.running() ? (int) (grant * 1000L / process.terms().energy())
                                                      : 0)
                : 0;
        sequence++;
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registry) {
        var n = new CompoundTag();
        n.putUUID("Visual", id);
        n.putLong("seq", sequence);
        n.putLong("tick", visualTick);
        n.putInt("speed", velocity);
        n.putInt("stock", visualStock);
        n.putInt("phase", visualPhase);
        n.putInt("state", (sent == null ? state : sent).ordinal());
        n.putBoolean("formed", assembled);
        return n;
    }
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    private int turbineSample() {
        int e = state == State.RUN && (isolated & 1) == 0 ? engine.recentOutput(false) : 0;
        int f = state == State.RUN && (isolated & 2) == 0 ? engine.recentOutput(true) : 0;
        var base = LoadedBlocks.loadedState(server(), worldPosition.below());
        int damped = base != null && base.is(FieldWorks.PAD.get()) ? 16384 : 0;
        return (e + 5) / 6 | ((f + 5) / 6 << 6) | (isolated << 12) | damped;
    }
    public boolean assembled() { return assembled; }
    public int stock() { return visualStock; }
    public boolean permitsDesk(Player player) {
        return permitted(player) && accessible(player) && usable() && !review && quarantine == null;
    }

    public boolean takesHeatStock() { return kind == Kind.STILL || kind == Kind.TOWER; }

    public boolean supplyHeat(Player player, ItemStack fuel) {
        if (!takesHeatStock() || !permitsDesk(player) || fuel.isEmpty()) return false;
        return slots.insertItem(1, fuel, true).isEmpty() && slots.insertItem(1, fuel, false).isEmpty();
    }

    public ItemStack collectStock(Player player, boolean simulate) {
        if (!permitsDesk(player) || kind != Kind.PROCESSOR && kind != Kind.CONVERTER && kind != Kind.MILL)
            return ItemStack.EMPTY;
        return slots.extractItem(kind == Kind.MILL ? 2 : 1, 64, simulate);
    }

    public State status() { return state; }
    public float motion(float partial) {
        return visualPhase + (kind == Kind.STILL ? 0 : velocity * Math.clamp(now() - visualTick + partial, 0f, 5f));
    }
    public float settlementAge(float partial) { return now() - settledAt + partial; }
}
