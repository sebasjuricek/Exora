package exora.equipment;

import com.mojang.serialization.Codec;
import exora.core.Exora;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ElectricalEquipment {
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHARGE =
            COMPONENTS.register("charge", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.intRange(0, Integer.MAX_VALUE)).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> WEAR =
            COMPONENTS.register("service_wear", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.intRange(0, EngineerEquipment.MAX_WEAR)).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static final DeferredItem<RechargeableItem> BATTERY_CELL =
            ITEMS.register("battery_cell", () -> new RechargeableItem(RechargeableItem.Use.STORAGE, 4_000, 16, 0, properties()));
    public static final DeferredItem<RechargeableItem> PORTABLE_BATTERY =
            ITEMS.register("portable_battery", () -> new RechargeableItem(RechargeableItem.Use.STORAGE, 8_000, 16, 0, properties()));
    public static final DeferredItem<RechargeableItem> CELL_II =
            ITEMS.register("level_ii_battery_cell", () -> new RechargeableItem(RechargeableItem.Use.STORAGE, 16_000, 16, 0, properties()));
    public static final DeferredItem<RechargeableItem> PACK_II =
            ITEMS.register("level_ii_portable_battery", () -> new RechargeableItem(RechargeableItem.Use.STORAGE, 64_000, 64, 0, properties()));

    static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> TRANSFER =
            COMPONENTS.register("transfer_window", () -> DataComponentType.<Long>builder()
                    .persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG).build());

    public static final DeferredItem<RechargeableItem> WORK_LIGHT =
            ITEMS.register("rechargeable_work_light", () -> new RechargeableItem(RechargeableItem.Use.LIGHT, 4_000, 0, 200, properties()));
    public static final DeferredItem<ConstructionSetter> SETTER =
            ITEMS.register("construction_setter", () -> new ConstructionSetter(properties()));
    public static final DeferredItem<RechargeableItem> FIELD_METER =
            ITEMS.register("field_meter", () -> new RechargeableItem(RechargeableItem.Use.METER, 4_000, 0, 20, properties()));

    /** The Level I socket allowance follows the stack through tray changes. Ordinary
     * item capability calls retain their existing contract. Level II meters itself. */
    public static int socketTransfer(net.minecraft.world.item.ItemStack stack,
            net.neoforged.neoforge.energy.IEnergyStorage storage, int request, boolean simulate, boolean charging) {
        if (request <= 0 || stack.getCount() != 1) return 0;
        if (storage instanceof ItemCharge charge && !stack.is(PACK_II.get()) && !stack.is(CELL_II.get()))
            return charge.socket(request, simulate, charging);
        return charging ? storage.receiveEnergy(request, simulate) : storage.extractEnergy(request, simulate);
    }

    private ElectricalEquipment() {}
    private static Item.Properties properties() { return new Item.Properties().stacksTo(1).component(CHARGE.get(), 0); }

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
        ITEMS.register(bus);
        bus.addListener(exora.industry.SetterActions::register);
        bus.addListener((RegisterCapabilitiesEvent event) -> event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, ignored) -> new ItemCharge(stack, () -> ConstructionSetter.CAPACITY, 0), SETTER.get()));
        bus.addListener((RegisterCapabilitiesEvent event) -> event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, ignored) -> ((RechargeableItem) stack.getItem()).energy(stack),
                BATTERY_CELL.get(), PORTABLE_BATTERY.get(), CELL_II.get(), PACK_II.get(), WORK_LIGHT.get(), FIELD_METER.get()));
    }
}
