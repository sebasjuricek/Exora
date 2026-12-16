package exora.industry;

import com.mojang.serialization.MapCodec;
import exora.core.LoadedBlocks;
import exora.energy.*;
import exora.materials.Petroleum;
import java.util.Locale;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import static exora.energy.FluidPipeBlock.Connection;

public final class WorksSection extends HorizontalDirectionalBlock implements FluidPipeBlock.Terminal {
    /** Offsets looking at the front. Unique roles give a reversible, inventory-free link to C. */
    public enum Role implements StringRepresentable {
        FREE(0, 0, 0),
        OUT(-2, 0, 0),
        DRIVE(-1, 0, 0),
        BED(1, 0, 0),
        HEAD(2, 0, 0),
        CRANK(-2, 1, 0),
        POST(0, 1, 0),
        ROD(2, 1, 0),
        TAIL(-2, 2, 0),
        LINK(-1, 2, 0),
        HUB(0, 2, 0),
        ARM(1, 2, 0),
        NOSE(2, 2, 0),
        IN(-1, 0, 0),
        HEAT(1, 0, 0),
        A(-1, 0, 1),
        BACK(0, 0, 1),
        B(1, 0, 1),
        BOILER(-1, 1, 0),
        POT(0, 1, 0),
        HOOD(1, 1, 0),
        RISER(-1, 1, 1),
        CAP(0, 1, 1),
        RETURN(1, 1, 1),
        SEPARATOR_IN(FieldBlock.Kind.SEPARATOR, -1, 0, 0),
        SEPARATOR_200(FieldBlock.Kind.SEPARATOR, 1, 0, 0),
        SEPARATOR_A(FieldBlock.Kind.SEPARATOR, -1, 0, 1),
        SEPARATOR_101(FieldBlock.Kind.SEPARATOR, 0, 0, 1),
        SEPARATOR_B(FieldBlock.Kind.SEPARATOR, 1, 0, 1),
        SEPARATOR_110(FieldBlock.Kind.SEPARATOR, 0, 1, 0),
        SEPARATOR_210(FieldBlock.Kind.SEPARATOR, 1, 1, 0),
        SEPARATOR_111(FieldBlock.Kind.SEPARATOR, 0, 1, 1),
        SEPARATOR_211(FieldBlock.Kind.SEPARATOR, 1, 1, 1),
        DRESSER_IN(FieldBlock.Kind.DRESSER, -1, 0, 0),
        DRESSER_A(FieldBlock.Kind.DRESSER, -1, 0, 1),
        DRESSER_B(FieldBlock.Kind.DRESSER, 0, 0, 1),
        DRESSER_010(FieldBlock.Kind.DRESSER, -1, 1, 0),
        DRESSER_110(FieldBlock.Kind.DRESSER, 0, 1, 0),
        DRESSER_011(FieldBlock.Kind.DRESSER, -1, 1, 1),
        DRESSER_111(FieldBlock.Kind.DRESSER, 0, 1, 1),
        DRESSER_120(FieldBlock.Kind.DRESSER, 0, 2, 0),
        DRESSER_121(FieldBlock.Kind.DRESSER, 0, 2, 1),
        GAS_ENGINE_IN(FieldBlock.Kind.GAS_ENGINE, -1, 0, 0),
        GAS_ENGINE_E(FieldBlock.Kind.GAS_ENGINE, 1, 0, 0),
        GAS_ENGINE_010(FieldBlock.Kind.GAS_ENGINE, -1, 1, 0),
        GAS_ENGINE_110(FieldBlock.Kind.GAS_ENGINE, 0, 1, 0),
        GAS_ENGINE_210(FieldBlock.Kind.GAS_ENGINE, 1, 1, 0),
        SILO_IN(FieldBlock.Kind.SILO, -1, 0, 0),
        SILO_200(FieldBlock.Kind.SILO, 1, 0, 0),
        SILO_001(FieldBlock.Kind.SILO, -1, 0, 1),
        SILO_101(FieldBlock.Kind.SILO, 0, 0, 1),
        SILO_201(FieldBlock.Kind.SILO, 1, 0, 1),
        SILO_002(FieldBlock.Kind.SILO, -1, 0, 2),
        SILO_A(FieldBlock.Kind.SILO, 0, 0, 2),
        SILO_202(FieldBlock.Kind.SILO, 1, 0, 2),
        SILO_010(FieldBlock.Kind.SILO, -1, 1, 0),
        SILO_110(FieldBlock.Kind.SILO, 0, 1, 0),
        SILO_210(FieldBlock.Kind.SILO, 1, 1, 0),
        SILO_011(FieldBlock.Kind.SILO, -1, 1, 1),
        SILO_111(FieldBlock.Kind.SILO, 0, 1, 1),
        SILO_211(FieldBlock.Kind.SILO, 1, 1, 1),
        SILO_012(FieldBlock.Kind.SILO, -1, 1, 2),
        SILO_112(FieldBlock.Kind.SILO, 0, 1, 2),
        SILO_212(FieldBlock.Kind.SILO, 1, 1, 2),
        SILO_020(FieldBlock.Kind.SILO, -1, 2, 0),
        SILO_120(FieldBlock.Kind.SILO, 0, 2, 0),
        SILO_220(FieldBlock.Kind.SILO, 1, 2, 0),
        SILO_021(FieldBlock.Kind.SILO, -1, 2, 1),
        SILO_121(FieldBlock.Kind.SILO, 0, 2, 1),
        SILO_221(FieldBlock.Kind.SILO, 1, 2, 1),
        SILO_022(FieldBlock.Kind.SILO, -1, 2, 2),
        SILO_122(FieldBlock.Kind.SILO, 0, 2, 2),
        SILO_222(FieldBlock.Kind.SILO, 1, 2, 2),
        SILO_130(FieldBlock.Kind.SILO, 0, 3, 0),
        SILO_031(FieldBlock.Kind.SILO, -1, 3, 1),
        SILO_131(FieldBlock.Kind.SILO, 0, 3, 1),
        SILO_231(FieldBlock.Kind.SILO, 1, 3, 1),
        SILO_132(FieldBlock.Kind.SILO, 0, 3, 2),
        TOWER_IN(FieldBlock.Kind.TOWER, -2, 0, 0),
        TOWER_100(FieldBlock.Kind.TOWER, -1, 0, 0),
        TOWER_300(FieldBlock.Kind.TOWER, 1, 0, 0),
        TOWER_HEAT(FieldBlock.Kind.TOWER, 2, 0, 0),
        TOWER_001(FieldBlock.Kind.TOWER, -2, 0, 1),
        TOWER_101(FieldBlock.Kind.TOWER, -1, 0, 1),
        TOWER_201(FieldBlock.Kind.TOWER, 0, 0, 1),
        TOWER_301(FieldBlock.Kind.TOWER, 1, 0, 1),
        TOWER_401(FieldBlock.Kind.TOWER, 2, 0, 1),
        TOWER_002(FieldBlock.Kind.TOWER, -2, 0, 2),
        TOWER_102(FieldBlock.Kind.TOWER, -1, 0, 2),
        TOWER_D(FieldBlock.Kind.TOWER, 0, 0, 2),
        TOWER_302(FieldBlock.Kind.TOWER, 1, 0, 2),
        TOWER_402(FieldBlock.Kind.TOWER, 2, 0, 2),
        TOWER_010(FieldBlock.Kind.TOWER, -2, 1, 0),
        TOWER_110(FieldBlock.Kind.TOWER, -1, 1, 0),
        TOWER_210(FieldBlock.Kind.TOWER, 0, 1, 0),
        TOWER_310(FieldBlock.Kind.TOWER, 1, 1, 0),
        TOWER_410(FieldBlock.Kind.TOWER, 2, 1, 0),
        TOWER_011(FieldBlock.Kind.TOWER, -2, 1, 1),
        TOWER_111(FieldBlock.Kind.TOWER, -1, 1, 1),
        TOWER_211(FieldBlock.Kind.TOWER, 0, 1, 1),
        TOWER_311(FieldBlock.Kind.TOWER, 1, 1, 1),
        TOWER_411(FieldBlock.Kind.TOWER, 2, 1, 1),
        TOWER_012(FieldBlock.Kind.TOWER, -2, 1, 2),
        TOWER_112(FieldBlock.Kind.TOWER, -1, 1, 2),
        TOWER_212(FieldBlock.Kind.TOWER, 0, 1, 2),
        TOWER_312(FieldBlock.Kind.TOWER, 1, 1, 2),
        TOWER_412(FieldBlock.Kind.TOWER, 2, 1, 2),
        TOWER_121(FieldBlock.Kind.TOWER, -1, 2, 1),
        TOWER_221(FieldBlock.Kind.TOWER, 0, 2, 1),
        TOWER_321(FieldBlock.Kind.TOWER, 1, 2, 1),
        TOWER_131(FieldBlock.Kind.TOWER, -1, 3, 1),
        TOWER_TRAY_3(FieldBlock.Kind.TOWER, 0, 3, 1),
        TOWER_B(FieldBlock.Kind.TOWER, 1, 3, 1),
        TOWER_141(FieldBlock.Kind.TOWER, -1, 4, 1),
        TOWER_241(FieldBlock.Kind.TOWER, 0, 4, 1),
        TOWER_341(FieldBlock.Kind.TOWER, 1, 4, 1),
        TOWER_151(FieldBlock.Kind.TOWER, -1, 5, 1),
        TOWER_251(FieldBlock.Kind.TOWER, 0, 5, 1),
        TOWER_351(FieldBlock.Kind.TOWER, 1, 5, 1),
        TOWER_A(FieldBlock.Kind.TOWER, -1, 6, 1),
        TOWER_TRAY_6(FieldBlock.Kind.TOWER, 0, 6, 1),
        TOWER_361(FieldBlock.Kind.TOWER, 1, 6, 1),
        TOWER_171(FieldBlock.Kind.TOWER, -1, 7, 1),
        TOWER_271(FieldBlock.Kind.TOWER, 0, 7, 1),
        TOWER_371(FieldBlock.Kind.TOWER, 1, 7, 1),
        TOWER_281(FieldBlock.Kind.TOWER, 0, 8, 1),
        MOTOR_IN(FieldBlock.Kind.MOTOR, -1, 0, 0),
        MOTOR_E(FieldBlock.Kind.MOTOR, 1, 0, 0),
        MOTOR_001(FieldBlock.Kind.MOTOR, -1, 0, 1),
        MOTOR_101(FieldBlock.Kind.MOTOR, 0, 0, 1),
        MOTOR_201(FieldBlock.Kind.MOTOR, 1, 0, 1),
        MOTOR_010(FieldBlock.Kind.MOTOR, -1, 1, 0),
        MOTOR_110(FieldBlock.Kind.MOTOR, 0, 1, 0),
        MOTOR_210(FieldBlock.Kind.MOTOR, 1, 1, 0),
        MOTOR_111(FieldBlock.Kind.MOTOR, 0, 1, 1),
        CONVERTER_IN(FieldBlock.Kind.CONVERTER, -1, 0, 0),
        CONVERTER_SECOND(FieldBlock.Kind.CONVERTER, 1, 0, 0),
        CONVERTER_300(FieldBlock.Kind.CONVERTER, 2, 0, 0),
        CONVERTER_001(FieldBlock.Kind.CONVERTER, -1, 0, 1),
        CONVERTER_101(FieldBlock.Kind.CONVERTER, 0, 0, 1),
        CONVERTER_A(FieldBlock.Kind.CONVERTER, 1, 0, 1),
        CONVERTER_301(FieldBlock.Kind.CONVERTER, 2, 0, 1),
        CONVERTER_010(FieldBlock.Kind.CONVERTER, -1, 1, 0),
        CONVERTER_110(FieldBlock.Kind.CONVERTER, 0, 1, 0),
        CONVERTER_210(FieldBlock.Kind.CONVERTER, 1, 1, 0),
        CONVERTER_310(FieldBlock.Kind.CONVERTER, 2, 1, 0),
        CONVERTER_011(FieldBlock.Kind.CONVERTER, -1, 1, 1),
        CONVERTER_111(FieldBlock.Kind.CONVERTER, 0, 1, 1),
        CONVERTER_211(FieldBlock.Kind.CONVERTER, 1, 1, 1),
        CONVERTER_311(FieldBlock.Kind.CONVERTER, 2, 1, 1),
        CONVERTER_120(FieldBlock.Kind.CONVERTER, 0, 2, 0),
        CONVERTER_220(FieldBlock.Kind.CONVERTER, 1, 2, 0),
        CONVERTER_121(FieldBlock.Kind.CONVERTER, 0, 2, 1),
        CONVERTER_221(FieldBlock.Kind.CONVERTER, 1, 2, 1),
        DIESEL_IN(FieldBlock.Kind.DIESEL, -2, 0, 0),
        DIESEL_100(FieldBlock.Kind.DIESEL, -1, 0, 0),
        DIESEL_300(FieldBlock.Kind.DIESEL, 1, 0, 0),
        DIESEL_E(FieldBlock.Kind.DIESEL, 2, 0, 0),
        DIESEL_001(FieldBlock.Kind.DIESEL, -2, 0, 1),
        DIESEL_101(FieldBlock.Kind.DIESEL, -1, 0, 1),
        DIESEL_201(FieldBlock.Kind.DIESEL, 0, 0, 1),
        DIESEL_301(FieldBlock.Kind.DIESEL, 1, 0, 1),
        DIESEL_401(FieldBlock.Kind.DIESEL, 2, 0, 1),
        DIESEL_010(FieldBlock.Kind.DIESEL, -2, 1, 0),
        DIESEL_110(FieldBlock.Kind.DIESEL, -1, 1, 0),
        DIESEL_210(FieldBlock.Kind.DIESEL, 0, 1, 0),
        DIESEL_310(FieldBlock.Kind.DIESEL, 1, 1, 0),
        DIESEL_410(FieldBlock.Kind.DIESEL, 2, 1, 0),
        DIESEL_011(FieldBlock.Kind.DIESEL, -2, 1, 1),
        DIESEL_111(FieldBlock.Kind.DIESEL, -1, 1, 1),
        DIESEL_211(FieldBlock.Kind.DIESEL, 0, 1, 1),
        DIESEL_311(FieldBlock.Kind.DIESEL, 1, 1, 1),
        DIESEL_411(FieldBlock.Kind.DIESEL, 2, 1, 1),
        DIESEL_120(FieldBlock.Kind.DIESEL, -1, 2, 0),
        DIESEL_220(FieldBlock.Kind.DIESEL, 0, 2, 0),
        DIESEL_320(FieldBlock.Kind.DIESEL, 1, 2, 0),
        DIESEL_121(FieldBlock.Kind.DIESEL, -1, 2, 1),
        DIESEL_221(FieldBlock.Kind.DIESEL, 0, 2, 1),
        DIESEL_321(FieldBlock.Kind.DIESEL, 1, 2, 1),
        TURBINE_E(FieldBlock.Kind.TURBINE, -3, 0, 0),
        TURBINE_100(FieldBlock.Kind.TURBINE, -2, 0, 0),
        TURBINE_200(FieldBlock.Kind.TURBINE, -1, 0, 0),
        TURBINE_400(FieldBlock.Kind.TURBINE, 1, 0, 0),
        TURBINE_500(FieldBlock.Kind.TURBINE, 2, 0, 0),
        TURBINE_F(FieldBlock.Kind.TURBINE, 3, 0, 0),
        TURBINE_001(FieldBlock.Kind.TURBINE, -3, 0, 1),
        TURBINE_101(FieldBlock.Kind.TURBINE, -2, 0, 1),
        TURBINE_201(FieldBlock.Kind.TURBINE, -1, 0, 1),
        TURBINE_301(FieldBlock.Kind.TURBINE, 0, 0, 1),
        TURBINE_401(FieldBlock.Kind.TURBINE, 1, 0, 1),
        TURBINE_501(FieldBlock.Kind.TURBINE, 2, 0, 1),
        TURBINE_601(FieldBlock.Kind.TURBINE, 3, 0, 1),
        TURBINE_002(FieldBlock.Kind.TURBINE, -3, 0, 2),
        TURBINE_102(FieldBlock.Kind.TURBINE, -2, 0, 2),
        TURBINE_202(FieldBlock.Kind.TURBINE, -1, 0, 2),
        TURBINE_IN(FieldBlock.Kind.TURBINE, 0, 0, 2),
        TURBINE_402(FieldBlock.Kind.TURBINE, 1, 0, 2),
        TURBINE_502(FieldBlock.Kind.TURBINE, 2, 0, 2),
        TURBINE_602(FieldBlock.Kind.TURBINE, 3, 0, 2),
        TURBINE_010(FieldBlock.Kind.TURBINE, -3, 1, 0),
        TURBINE_110(FieldBlock.Kind.TURBINE, -2, 1, 0),
        TURBINE_210(FieldBlock.Kind.TURBINE, -1, 1, 0),
        TURBINE_310(FieldBlock.Kind.TURBINE, 0, 1, 0),
        TURBINE_410(FieldBlock.Kind.TURBINE, 1, 1, 0),
        TURBINE_510(FieldBlock.Kind.TURBINE, 2, 1, 0),
        TURBINE_610(FieldBlock.Kind.TURBINE, 3, 1, 0),
        TURBINE_011(FieldBlock.Kind.TURBINE, -3, 1, 1),
        TURBINE_111(FieldBlock.Kind.TURBINE, -2, 1, 1),
        TURBINE_211(FieldBlock.Kind.TURBINE, -1, 1, 1),
        TURBINE_ROTOR(FieldBlock.Kind.TURBINE, 0, 1, 1),
        TURBINE_411(FieldBlock.Kind.TURBINE, 1, 1, 1),
        TURBINE_511(FieldBlock.Kind.TURBINE, 2, 1, 1),
        TURBINE_611(FieldBlock.Kind.TURBINE, 3, 1, 1),
        TURBINE_012(FieldBlock.Kind.TURBINE, -3, 1, 2),
        TURBINE_112(FieldBlock.Kind.TURBINE, -2, 1, 2),
        TURBINE_212(FieldBlock.Kind.TURBINE, -1, 1, 2),
        TURBINE_312(FieldBlock.Kind.TURBINE, 0, 1, 2),
        TURBINE_412(FieldBlock.Kind.TURBINE, 1, 1, 2),
        TURBINE_512(FieldBlock.Kind.TURBINE, 2, 1, 2),
        TURBINE_612(FieldBlock.Kind.TURBINE, 3, 1, 2),
        TURBINE_120(FieldBlock.Kind.TURBINE, -2, 2, 0),
        TURBINE_220(FieldBlock.Kind.TURBINE, -1, 2, 0),
        TURBINE_320(FieldBlock.Kind.TURBINE, 0, 2, 0),
        TURBINE_420(FieldBlock.Kind.TURBINE, 1, 2, 0),
        TURBINE_520(FieldBlock.Kind.TURBINE, 2, 2, 0),
        TURBINE_021(FieldBlock.Kind.TURBINE, -3, 2, 1),
        TURBINE_121(FieldBlock.Kind.TURBINE, -2, 2, 1),
        TURBINE_221(FieldBlock.Kind.TURBINE, -1, 2, 1),
        TURBINE_321(FieldBlock.Kind.TURBINE, 0, 2, 1),
        TURBINE_421(FieldBlock.Kind.TURBINE, 1, 2, 1),
        TURBINE_521(FieldBlock.Kind.TURBINE, 2, 2, 1),
        TURBINE_621(FieldBlock.Kind.TURBINE, 3, 2, 1),
        TURBINE_122(FieldBlock.Kind.TURBINE, -2, 2, 2),
        TURBINE_222(FieldBlock.Kind.TURBINE, -1, 2, 2),
        TURBINE_322(FieldBlock.Kind.TURBINE, 0, 2, 2),
        TURBINE_422(FieldBlock.Kind.TURBINE, 1, 2, 2),
        TURBINE_522(FieldBlock.Kind.TURBINE, 2, 2, 2),
        TURBINE_131(FieldBlock.Kind.TURBINE, -2, 3, 1),
        TURBINE_231(FieldBlock.Kind.TURBINE, -1, 3, 1),
        TURBINE_331(FieldBlock.Kind.TURBINE, 0, 3, 1),
        TURBINE_431(FieldBlock.Kind.TURBINE, 1, 3, 1),
        TURBINE_531(FieldBlock.Kind.TURBINE, 2, 3, 1);
        public final int x, y, z;
        private final FieldBlock.Kind structure;
        Role(int x, int y, int z) { this(null, x, y, z); }
        Role(FieldBlock.Kind structure, int x, int y, int z) {
            this.structure = structure;
            this.x = x;
            this.y = y;
            this.z = z;
        }
        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
        public BlockPos at(BlockPos origin, Direction f, int sign) {
            return origin.relative(f.getCounterClockWise(), x * sign).above(y * sign).relative(f, -z * sign);
        }
        public boolean pump() { return ordinal() > 0 && ordinal() < IN.ordinal(); }
        public boolean belongs(FieldBlock.Kind kind) {
            return structure != null
                    ? kind == structure
                    : this != FREE && (pump() ? kind == FieldBlock.Kind.PUMP : kind == FieldBlock.Kind.STILL);
        }
        public boolean inlet() {
            return this == IN || this == HEAT || this == SEPARATOR_IN || this == DRESSER_IN || this == GAS_ENGINE_IN
                    || this == TURBINE_IN || this == DIESEL_IN || this == CONVERTER_IN || this == CONVERTER_SECOND
                    || this == SILO_IN || this == MOTOR_IN || this == TOWER_IN || this == TOWER_HEAT;
        }
        boolean variable() { return this == CONVERTER_A || this == IN || this == SILO_IN || this == SILO_A; }
        public Direction side(Direction f) {
            return switch (this) {
                case OUT, TOWER_A -> f.getClockWise();
                case HEAT, TOWER_HEAT, TOWER_B -> f.getCounterClockWise();
                case TURBINE_IN, CONVERTER_A, A, B, TOWER_D, SEPARATOR_A, SEPARATOR_B, DRESSER_A, DRESSER_B, SILO_A -> f.getOpposite();
                default -> f;
            };
        }
        public int tank() {
            return switch (this) {
                case OUT, IN, TURBINE_IN, DIESEL_IN, CONVERTER_IN, MOTOR_IN, TOWER_IN, SEPARATOR_IN, DRESSER_IN, GAS_ENGINE_IN, SILO_IN, SILO_A -> 0;
                case CONVERTER_SECOND, A, TOWER_A, SEPARATOR_A, DRESSER_A -> 1;
                case CONVERTER_A, B, TOWER_B, SEPARATOR_B, DRESSER_B -> 2;
                case HEAT, TOWER_D -> 3;
                case TOWER_HEAT -> 4;
                default -> -1;
            };
        }
        public boolean tray() { return this == TOWER_TRAY_3 || this == TOWER_TRAY_6; }
        public boolean heater() { return this == HEAT || this == TOWER_HEAT; }
        public boolean terminal() { return this == GAS_ENGINE_E || this == MOTOR_E || this == DIESEL_E
                || this == TURBINE_E || this == TURBINE_F; }
        public Block part() {
            if (this == TURBINE_ROTOR) return FieldWorks.ROTOR.get();
            return heater() ? FieldWorks.HEATER.get() : tray() ? FieldWorks.TRAY.get() : FieldWorks.SECTION.get();
        }
        boolean matches(BlockState state, Direction f) {
            return state != null && state.is(part()) && state.getValue(FACING) == f;
        }
    }
    public static final EnumProperty<Role> ROLE = EnumProperty.create("role", Role.class);
    WorksSection(Properties p) {
        super(p);
        registerDefaultState(
                defaultBlockState().setValue(ROLE, Role.FREE).setValue(FieldBlock.MEDIUM, Petroleum.CRUDE));
    }
    @Override
    protected MapCodec<WorksSection> codec() {
        return simpleCodec(WorksSection::new);
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, ROLE, FieldBlock.MEDIUM);
    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }
    @Override
    protected BlockState rotate(BlockState s, Rotation r) {
        return s.setValue(FACING, r.rotate(s.getValue(FACING)));
    }
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        var role = state.getValue(ROLE);
        if (!role.pump() || role.y == 0) return Shapes.block();
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? box(0, 0, 2, 16, 16, 14)
                                                                    : box(2, 0, 0, 14, 16, 16);
    }
    static FieldUnit owner(Level l, BlockPos pos, BlockState state) {
        Role role = state.getValue(ROLE);
        if (role == Role.FREE || !(l instanceof ServerLevel server)) return null;
        var f = state.getValue(FACING);
        var target = role.at(pos, f, -1);
        return LoadedBlocks.loadedState(server, target) != null && server.getBlockEntity(target) instanceof FieldUnit u
                        && u.owns(role, f)
                ? u
                : null;
    }
    @Override
    public Connection connection(BlockState s, Direction face, Fluid fluid) {
        Role role = s.getValue(ROLE);
        if (role.tank() < 0 || role.side(s.getValue(FACING)) != face) return Connection.NONE;
        Petroleum oil = switch (role) {
            case HEAT, TOWER_HEAT, DRESSER_A, GAS_ENGINE_IN, TURBINE_IN -> Petroleum.GAS;
            case MOTOR_IN -> Petroleum.MOTOR;
            case DIESEL_IN -> Petroleum.STATION_OIL;
            case CONVERTER_IN -> Petroleum.BOTTOMS;
            case CONVERTER_SECOND -> Petroleum.CONDENSATE;
            case CONVERTER_A -> s.getValue(FieldBlock.MEDIUM);
            case TOWER_A -> Petroleum.NAPHTHA;
            case SEPARATOR_A, TOWER_IN -> Petroleum.SETTLED;
            case SEPARATOR_B, DRESSER_IN -> Petroleum.WET;
            case DRESSER_B -> Petroleum.CONDENSATE;
            case A, TOWER_B -> Petroleum.FIELD;
            case B, TOWER_D -> Petroleum.BOTTOMS;
            case IN, SILO_IN, SILO_A -> s.getValue(FieldBlock.MEDIUM);
            default -> Petroleum.CRUDE;
        };
        if (oil.fluid() != fluid) return Connection.NONE;
        return role.inlet() ? Connection.INPUT : Connection.OUTPUT;
    }
    @Override
    protected ItemInteractionResult useItemOn(ItemStack item, BlockState s, Level l, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (!item.isEmpty() && !item.is(FieldWorks.CAN.get()))
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (item.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        var unit = owner(l, pos, s);
        if (unit != null) unit.direct(player, item, s.getValue(ROLE), hit.getDirection());
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        var unit = owner(l, pos, s);
        if (unit != null) unit.inspect(p, s.getValue(ROLE));
        return s.getValue(ROLE) == Role.FREE ? InteractionResult.PASS : InteractionResult.sidedSuccess(l.isClientSide);
    }

    static void changed(Level level, BlockPos pos) {
        if (level instanceof ServerLevel server) {
            FieldPlan.changed(server, ChunkPos.asLong(pos));
            FluidRoutes.invalidate(server);
            server.invalidateCapabilities(pos);
        }
    }
    @Override
    protected void onPlace(BlockState state, Level l, BlockPos pos, BlockState old, boolean moved) {
        changed(l, pos);
    }
    @Override
    protected void onRemove(BlockState state, Level l, BlockPos pos, BlockState next, boolean moved) {
        changed(l, pos);
        super.onRemove(state, l, pos, next, moved);
    }
}
