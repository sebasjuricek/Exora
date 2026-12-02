package exora.industry.client;

import exora.industry.ProcessingMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class ElectricFurnaceScreen extends ProcessingScreen {
    public ElectricFurnaceScreen(ProcessingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }
}
