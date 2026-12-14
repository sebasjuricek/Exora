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
        EMPTY
    }
    public static final ResourceLocation RAW = ResourceLocation.fromNamespaceAndPath("exora", "raw_field_oil");
    public final Kind kind;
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
        int limit = line == null ? 24 : 16;
        power = new PowerBuffer(limit, limit, 0, this::now, this::dirty);
        slots = new MachineInventory(kind.layout().slots()) {
            @Override
            public boolean isItemValid(int slot, ItemStack s) {
                if (quarantine != null) return false;
                if (kind == Kind.MILL && slot != 0) return slot == 1 && line.mill.accepts(s);
                if (slot == 1) return ItemStack.isSameItemSameComponents(s, new ItemStack(Items.CHARCOAL));
                var stock = ServiceCan.read(s);
                if (stock == null) return false;
                var clean = new ItemStack(FieldWorks.CAN.get());
                ServiceCan.write(clean, stock.grade(), stock.amount());
                return ItemStack.isSameItemSameComponents(s, clean);
            }
            @Override
            protected void onContentsChanged(int slot) {
                dirty();
            }
        };
        tanks = new MachineTank[kind == Kind.STILL                                        ? 3
                        : kind == Kind.MILL || kind == Kind.STATION || kind == Kind.CROSS ? 2
                                                                                          : 1];
        for (int i = 0; i < tanks.length; i++) {
            int index = i;
            tanks[i] =
                    new MachineTank(() -> medium(index).fluid(), capacity(kind, i), rating(), this::now, this::dirty);
        }
        if (line != null) line.listen();
        recovery = new MachineTank(()
                                           -> kind == Kind.MILL ? medium(0).fluid() : Petroleum.CRUDE.fluid(),
                2000, 64, this::now, this::dirty);
        engine = new FieldPower(
                tanks[0], this::now, () -> usable() && !paused(), () -> ReserveProfile.current().fuel(), this::dirty);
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
            case STATION -> 2000;
            case STOP, CHECK, CROSS, PRIORITY, METER -> 250;
            case SWITCH -> 1;
            case ENGINE -> 4000;
            default -> i == 0 ? 2000 : 4000;
        };
    }
    private int rating() { return kind.inline() ? 128 : kind == Kind.PUMP || kind == Kind.ENGINE ? 32 : 64; }
    Petroleum medium(int i) {
        return switch (kind) {
            case TANK, STATION, STOP, CHECK, METER, PRIORITY -> getBlockState().getValue(MEDIUM);
            case CROSS -> getBlockState().getValue(i == 0 ? MEDIUM : SECOND);
            case MILL -> i == 0 ? getBlockState().getValue(MEDIUM) : Petroleum.BITUMEN;
            case SWITCH -> Petroleum.CRUDE;
            case ENGINE -> Petroleum.FIELD;
            default -> Petroleum.values()[i];
        };
    }
    boolean owns(Role role, Direction f) {
        return plan.facing == f && (role.pump() ? kind == Kind.PUMP : kind == Kind.STILL);
    }
    boolean usable() {
        return !isRemoved() && quarantine == null && level instanceof ServerLevel l
                && LoadedBlocks.loadedState(l, worldPosition) != null && l.getBlockEntity(worldPosition) == this
                && plan.facing == getBlockState().getValue(FACING) && plan.intact(l);
    }
    boolean permitted(Player player) {
        return owner == null || owner.equals(player.getUUID()) || player.hasPermissions(2);
    }

    boolean paused() {
        if (kind == Kind.SWITCH) return held;
        boolean signal = LoadedBlocks.hasNeighborSignal(server(), worldPosition);
        return held || (kind == Kind.ENGINE && mode == 1 ? !signal : signal);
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
        plan.check(l, owner);
        if (kind == Kind.STILL) {
            var manager = l.getRecipeManager();
            if (recipes != manager.getRecipes()) {
                recipes = manager.getRecipes();
                recipe = manager.byKey(RAW).map(h -> h.value() instanceof StillRecipe r ? r : null).orElse(null);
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
            if (service != 0 && !can.isEmpty()) {
                var copy = can.copy();
                if (service(copy) > 0) slots.setStackInSlot(0, copy);
            }
            if (line != null)
                line.dispatch(l, FluidRoutes.onBatch(l, worldPosition));
            else if (FluidRoutes.onBatch(l, worldPosition)) {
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
            int requested = input.receiveEnergy(24, true);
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
        if (kind == Kind.ENGINE && (state == State.IDLE || engine.delivered() > 0))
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
        if (paused()) return kind == Kind.TANK || kind.inline() ? State.ISOLATED : State.HELD;
        if (line != null) return line.condition();
        if (kind == Kind.ENGINE) return engine.getEnergyStored() == 0 ? State.NO_FUEL : State.IDLE;
        if (kind == Kind.TANK) return State.IDLE;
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
        if (job == null && slots.getStackInSlot(1).isEmpty()) return State.NO_HEAT;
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
            if (!MachineTank.exchange(EXECUTE, new MachineTank.Change(tanks[0], -recipe.crude()))) return;
            slots.extractItem(1, 1, false);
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
            int limit = line != null    ? line.demand()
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
        if (face != Direction.DOWN || !kind.powered() && kind != Kind.ENGINE) return null;
        return kind == Kind.ENGINE ? engine : input;
    }
    @Override
    public void distribute(ServerLevel level) {
        if (kind != Kind.ENGINE || !usable()) return;
        int before = engine.phase();
        engine.send(LocalPowerGrid.endpoint(level, worldPosition.below(), Direction.UP));
        grant = engine.delivered();
        if (grant > 0) {
            state = State.RUN;
            if (before > engine.phase()) sound(SoundEvents.PISTON_EXTEND, .55f);
        }
        sync();
    }
    void sound(SoundEvent event, float pitch) {
        level.playSound(null, worldPosition, event, SoundSource.BLOCKS, .28f, pitch);
    }

    private void push(Role r) {
        tanks[r.tank()].push(server(), r.at(worldPosition, plan.facing, 1), r.side(plan.facing), rating());
    }
    IFluidHandler sectionPort(Role r, Direction face) {
        if (r.tank() < 0 || face != r.side(plan.facing) || !usable()) return null;
        var facing = plan.facing;
        return tanks[r.tank()].port(r == Role.IN, () -> !review && plan.facing == facing && usable());
    }
    IFluidHandler port(Direction face) {
        if (line != null) return line.port(face);
        if (face == null || kind != Kind.ENGINE && kind != Kind.TANK) return null;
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
        if (face != plan.facing || kind != Kind.STILL || !usable()) return null;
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
        if (service == 4 && !paused()) return 0;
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
        var medium = index < 0 && kind != Kind.MILL ? Petroleum.CRUDE : medium(Math.max(0, index));
        if (stock.amount() > 0 && stock.grade() != medium) return 0;
        var port = (index < 0 ? recovery : tanks[index]).port(inlet, () -> true);
        int n = inlet ? port.fill(new FluidStack(medium.fluid(), stock.amount()), EXECUTE)
                      : port.drain(1000 - stock.amount(), EXECUTE).getAmount();
        if (n > 0) ServiceCan.write(can, medium, stock.amount() + (inlet ? -n : n));
        return n;
    }

    void direct(Player p, ItemStack can, Role role, Direction side) {
        if (!accessible(p) || !usable() || ServiceCan.read(can) == null) return;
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
        if (role == null) {
            if (port(side) == null || kind == Kind.TANK && paused()) return;
            inlet = side != plan.facing;
        } else {
            if (sectionPort(role, side) == null) return;
            inlet = role == Role.IN;
        }
        int n = transfer(can, role == null ? 0 : role.tank(), inlet);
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
                                       r == Role.IN          ? "01 ↓"
                                               : r == Role.B ? "B ↑"
                                                             : "A ↑",
                                       Component.translatable("fluid_type.exora." + medium(i).id), tanks[i].amount(),
                                       capacity(kind, i), rating(), tanks[i].lastSecond()),
                true);
    }
    int signal() { return tanks[0].amount() == 0 ? 0 : 1 + 14 * tanks[0].amount() / 16000; }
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
    public boolean control(Player player, int action) {
        if (quarantine != null || !accessible(player) || (action >>> 3) != revision || !usable() || !permitted(player)
                || review && (action & 7) != 0)
            return false;
        if (line != null && line.busy()) return false;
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
                    } else if (kind == Kind.STILL)
                        mode = (mode + 1) % 3;
                    else
                        mode = 1 - mode;
                }
                case 2 -> {
                    do {
                        service = (service + 1) % 6;
                    } while (!validService(service));
                }
                case 3 -> {
                    if (kind == Kind.PUMP && mode == 0 && lifted == 1000)
                        lifted = 0;
                    else if (kind == Kind.STILL && mode == 2 && job == null)
                        mode = 0;
                    else if (kind == Kind.TANK && tanks[0].amount() == 0) {
                        var next = Petroleum.values()[(medium(0).ordinal() + 1) % Petroleum.values().length];
                        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(MEDIUM, next));
                        WorksSection.changed(level, worldPosition);
                    } else
                        return false;
                }
                case 4 -> {
                    if (job == null || !held || recovery.amount() > 0) return false;
                    recovery.restore(job.crude());
                    job = null;
                    progress = 0;
                    service = 5;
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
        if (line != null) return line.validService(s);
        return switch (s) {
            case 0 -> true;
            case 1, 4 -> kind != Kind.PUMP;
            case 2 -> kind != Kind.ENGINE;
            case 3, 5 -> kind == Kind.STILL;
            default -> false;
        };
    }

    @Override
    public int read(int i) {
        if (line != null && (i == 12 || i == 13 || i == 19 || i == 23 || i >= 28)) return line.read(i);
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
            case 23 -> kind == Kind.ENGINE ? ReserveProfile.current().fuel() : r == null ? 0 : r.rate();
            case 24 -> plan.facing.get2DDataValue();
            case 25 -> site == null ? 0 : site.key().x();
            case 26 -> site == null ? 0 : site.key().z();
            case 27 -> site == null ? 0 : site.key().pocket();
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
            if (quarantine == null && (kind == Kind.TANK || line != null)) {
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
        boolean stock = quarantine != null || line != null && (line.running() || line.hasUnexpected()) || job != null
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
            if (kind == Kind.TANK && signal != signal()) {
                signal = signal();
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }
        int pos = kind == Kind.MILL   ? progress
                : kind == Kind.ENGINE ? engine.phase()
                : kind == Kind.STILL  ? phase * 2 + (job != null ? 1 : 0)
                                      : phase;
        int stock = kind == Kind.TANK                       ? tanks[0].amount() / 1000
                : kind == Kind.MILL                         ? phase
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
        velocity = state == State.RUN ? grant : 0;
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
    public boolean assembled() { return assembled; }
    public int stock() { return visualStock; }
    public State status() { return state; }
    public float motion(float partial) {
        return visualPhase + (kind == Kind.STILL ? 0 : velocity * Math.clamp(now() - visualTick + partial, 0f, 5f));
    }
    public float settlementAge(float partial) { return now() - settledAt + partial; }
}
