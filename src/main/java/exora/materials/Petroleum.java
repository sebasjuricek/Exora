package exora.materials;

import exora.core.Exora;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.*;

public enum Petroleum implements StringRepresentable {
    CRUDE("crude_oil"),
    FIELD("field_oil"),
    BOTTOMS("still_bottoms"), BITUMEN("bitumen"),
    SETTLED("settled_oil"), WET("wet_gas"), GAS("industrial_gas"), CONDENSATE("condensate"), FEED("petrochemical_feedstock"), NAPHTHA("naphtha"), MOTOR("motor_fuel"), STATION_OIL("station_oil");

    private static final DeferredRegister<FluidType> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Exora.MOD_ID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, Exora.MOD_ID);
    public final String id;
    public DeferredHolder<FluidType, FluidType> type;
    private DeferredHolder<Fluid, BaseFlowingFluid.Source> source;
    private DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing;

    Petroleum(String id) { this.id = id; }
    public Fluid fluid() { return source.get(); }
    @Override
    public String getSerializedName() {
        return id;
    }

    private BaseFlowingFluid.Properties properties() { return new BaseFlowingFluid.Properties(type, source, flowing); }

    public static void register(IEventBus bus) {
        for (var grade : values()) {
            grade.type = TYPES.register(grade.id, () -> new FluidType(FluidType.Properties.create()));
            grade.source = FLUIDS.register(grade.id, () -> new BaseFlowingFluid.Source(grade.properties()));
            grade.flowing =
                    FLUIDS.register("flowing_" + grade.id, () -> new BaseFlowingFluid.Flowing(grade.properties()));
        }
        TYPES.register(bus);
        FLUIDS.register(bus);
    }
}
