package exora.core.machine;

import exora.core.Exora;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers one menu type per {@link MachineKind}. Every machine panel shares
 * {@link MachineMenu} and {@link exora.core.client.MachineScreen}; the kind carries the layout.
 */
public final class MachineMenus {
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Exora.MOD_ID);

    private MachineMenus() {}

    public static void register(IEventBus modBus) {
        for (MachineKind kind : MachineKinds.ALL) {
            DeferredHolder<MenuType<?>, MenuType<MachineMenu>> holder = MENUS.register(kind.id(),
                    () -> new MenuType<MachineMenu>(
                            (id, inventory) -> new MachineMenu(kind, id, inventory),
                            FeatureFlags.DEFAULT_FLAGS));
            kind.bindMenuType(holder);
        }
        MENUS.register(modBus);
    }
}
