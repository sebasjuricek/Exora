package exora.core;

import exora.energy.ElectricalBlocks;
import exora.energy.UtilityBlocks;
import exora.energy.SteamWorks;
import exora.materials.OreMaterials;
import exora.equipment.ElectricalEquipment;
import exora.equipment.EngineerEquipment;
import exora.equipment.WorkshopEquipment;
import exora.industry.WorkshopMachines;
import exora.industry.ElectricalMachines;
import exora.industry.ProductionMachines;
import exora.industry.FoundryMachines;
import exora.materials.FoundryMaterials;
import exora.logistics.Handling;
import exora.materials.ElectricalMaterials;
import exora.materials.IndustrialBlocks;
import exora.materials.WorkshopMaterials;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Exora.MOD_ID)
public final class Exora {
    public static final String MOD_ID = "exora";

    public Exora(IEventBus modBus) {
        WorkshopEquipment.register(modBus);
        WorkshopMaterials.register(modBus);
        WorkshopMachines.register(modBus);
        ElectricalMaterials.register(modBus);
        ElectricalBlocks.register(modBus);
        ElectricalMachines.register(modBus);
        ProductionMachines.register(modBus);
        ElectricalEquipment.register(modBus);
        EngineerEquipment.register(modBus);
        UtilityBlocks.register(modBus);
        SteamWorks.register(modBus);
        OreMaterials.register(modBus);
        IndustrialBlocks.register(modBus);
        FoundryMaterials.register(modBus);
        FoundryMachines.register(modBus);
        Handling.register(modBus);
        exora.security.DefensePolicy.register(modBus);
        exora.robotics.Scout.register(modBus);
        Stations.register(modBus);
        exora.vehicles.Fleet.register(modBus);
        exora.equipment.SurveyKit.register(modBus);
        exora.materials.Petroleum.register(modBus);
        exora.industry.FieldWorks.register(modBus);
        ExoraCreativeTab.register(modBus);
    }
}
