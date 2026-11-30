package exora.equipment;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.materials.WorkshopMaterials;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WorkshopCraftingTest {
    @GameTest(template = "empty")
    public static void shapeBlanksAtCraftingTable(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "WorkshopTester"));
        var table = new CraftingMenu(1, player.getInventory(), ContainerLevelAccess.create(level, helper.absolutePos(BlockPos.ZERO)));
        table.getSlot(1).set(new ItemStack(Items.IRON_INGOT));
        table.getSlot(2).set(new ItemStack(Items.STICK));
        table.getSlot(3).set(new ItemStack(Items.IRON_INGOT));
        table.getSlot(5).set(new ItemStack(Items.STICK));
        table.clicked(0, 0, ClickType.PICKUP, player);
        ItemStack hammer = table.getCarried();
        helper.assertTrue(hammer.is(WorkshopEquipment.WORKSHOP_HAMMER) && hammer.getCount() == 1, "Expected one crafted hammer");

        Component name = Component.literal("First hammer");
        hammer.set(DataComponents.CUSTOM_NAME, name);
        table.clicked(6, 0, ClickType.PICKUP, player);
        table.getSlot(8).set(new ItemStack(Items.COPPER_INGOT));
        helper.assertTrue(table.getSlot(6).getItem().getDamageValue() == 0, "Preview wore the hammer");
        table.clicked(0, 0, ClickType.QUICK_MOVE, player);
        helper.assertTrue(player.getInventory().countItem(WorkshopMaterials.COPPER_METAL_BLANK.get()) == 1, "Expected one copper blank");
        ItemStack returned = table.getSlot(6).getItem();
        helper.assertTrue(returned.is(WorkshopEquipment.WORKSHOP_HAMMER) && returned.getCount() == 1 && returned.getDamageValue() == 1,
                "Expected one worn hammer in its original slot");
        helper.assertTrue(name.equals(returned.get(DataComponents.CUSTOM_NAME)), "Lost the hammer's name");
        helper.assertTrue(!table.getSlot(8).hasItem(), "Copper ingot was not consumed");

        int remainingUses = returned.getMaxDamage() - returned.getDamageValue();
        table.getSlot(8).set(new ItemStack(Items.IRON_INGOT, remainingUses + 1));
        table.clicked(0, 0, ClickType.QUICK_MOVE, player);
        helper.assertTrue(player.getInventory().countItem(WorkshopMaterials.IRON_METAL_BLANK.get()) == remainingUses,
                "Batch crafting did not produce one iron blank per remaining use");
        helper.assertTrue(!table.getSlot(6).hasItem(), "Expected the hammer to break on its last use");
        helper.assertTrue(!table.getSlot(0).getItem().is(WorkshopMaterials.IRON_METAL_BLANK), "Blank still offered without the hammer");
        helper.assertTrue(table.getSlot(8).getItem().getCount() == 1, "Expected one unused iron ingot");
        helper.succeed();
    }
}
