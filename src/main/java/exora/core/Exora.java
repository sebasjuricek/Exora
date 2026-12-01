package exora.core;

import exora.equipment.WorkshopEquipment;
import exora.energy.WorkshopGrid;
import exora.industry.ElectricalMachines;
import exora.industry.WorkshopMachines;
import exora.materials.WorkshopMaterials;
import exora.science.WorkshopResearch;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Exora.MOD_ID)
public final class Exora {
    public static final String MOD_ID = "exora";

    public Exora(IEventBus modBus) {
        WorkshopEquipment.register(modBus);
        WorkshopMaterials.register(modBus);
        WorkshopMachines.register(modBus);
        WorkshopGrid.register(modBus);
        ElectricalMachines.register(modBus);
        WorkshopResearch.register(modBus);
        ExoraCreativeTab.register(modBus);
    }
}
