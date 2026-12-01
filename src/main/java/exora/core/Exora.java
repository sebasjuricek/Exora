package exora.core;

import exora.core.machine.MachineMenus;
import exora.equipment.ElectricalEquipment;
import exora.equipment.WorkshopEquipment;
import exora.energy.EnergyContent;
import exora.industry.ElectricMachines;
import exora.industry.WorkshopMachines;
import exora.materials.ElectricalMaterials;
import exora.materials.WorkshopMaterials;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Exora.MOD_ID)
public final class Exora {
    public static final String MOD_ID = "exora";

    public Exora(IEventBus modBus) {
        MachineMenus.register(modBus);
        WorkshopEquipment.register(modBus);
        ElectricalEquipment.register(modBus);
        WorkshopMaterials.register(modBus);
        ElectricalMaterials.register(modBus);
        WorkshopMachines.register(modBus);
        EnergyContent.register(modBus);
        ElectricMachines.register(modBus);
        ExoraCreativeTab.register(modBus);
    }
}
