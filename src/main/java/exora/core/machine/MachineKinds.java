package exora.core.machine;

import java.util.List;

/**
 * The named panel layouts. Each constant matches a machine block; the shared menu and screen read
 * their slots and gauges from here so a machine panel needs no client code of its own.
 */
public final class MachineKinds {
    public static final MachineKind COAL_GENERATOR = MachineKind.builder("coal_generator")
            .slot(56, 40).output(112, 40).progress(72, 62, 44).energyGauge(12, 22, 58).build();
    public static final MachineKind ELECTRIC_PRESS = MachineKind.builder("electric_press")
            .slot(29, 44).output(147, 44).progress(66, 58, 58).energyGauge(12, 22, 58).build();
    public static final MachineKind ELECTRIC_FURNACE = MachineKind.builder("electric_furnace")
            .slot(56, 44).output(116, 44).progress(80, 46, 24).energyGauge(12, 22, 58).build();
    public static final MachineKind ORE_CRUSHER = MachineKind.builder("ore_crusher").width(200)
            .slot(44, 42).output(112, 34).output(112, 58).progress(72, 46, 28).energyGauge(12, 22, 58).build();
    public static final MachineKind WIRE_MILL = MachineKind.builder("wire_mill")
            .slot(44, 44).output(124, 44).progress(72, 46, 32).energyGauge(12, 22, 58).build();
    public static final MachineKind ELECTRONICS_WORKBENCH = MachineKind.builder("electronics_workbench")
            .width(200).inventoryY(138)
            .slot(40, 30).slot(40, 50).slot(40, 70).slot(40, 90)
            .slot(96, 30).output(140, 60)
            .progress(88, 96, 44).energyGauge(12, 22, 96).build();
    public static final MachineKind BATTERY_BANK = MachineKind.builder("battery_bank").width(200).inventoryY(138)
            .slot(44, 30).slot(68, 30).slot(92, 30).slot(116, 30)
            .progress(0, 0, 0).energyGauge(12, 22, 96).build();
    public static final MachineKind CHARGING_DOCK = MachineKind.builder("charging_dock")
            .slot(80, 40).progress(72, 66, 48).energyGauge(12, 22, 58).build();

    public static final List<MachineKind> ALL = List.of(COAL_GENERATOR, ELECTRIC_PRESS, ELECTRIC_FURNACE,
            ORE_CRUSHER, WIRE_MILL, ELECTRONICS_WORKBENCH, BATTERY_BANK, CHARGING_DOCK);

    private MachineKinds() {}
}
