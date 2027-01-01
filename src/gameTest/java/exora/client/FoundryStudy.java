package exora.client;

import static exora.client.FoundationStudy.capture;
import static exora.client.FoundationStudy.finish;

import exora.core.Exora;
import exora.equipment.ConstructionSetter;
import exora.equipment.ElectricalEquipment;
import exora.industry.FoundryEntity;
import exora.industry.FoundryMenu;
import exora.industry.FurnacePlan;
import exora.industry.Hearth;
import exora.industry.client.FoundryScreen;
import exora.materials.FoundryMaterials;
import java.io.IOException;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.lwjgl.glfw.GLFW;

/** Isolated controller study. The only supply is a finite FE budget through the real inlet. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class FoundryStudy {
    private static final String MODE = System.getProperty("exora.foundry");
    private static final FurnacePlan PLAN = new FurnacePlan(new BlockPos(0, 100, 0), Direction.SOUTH, true);
    private static boolean opened;
    private static int tick, budget;

    private static void check(boolean ok, String why) {
        if (!ok) throw new AssertionError(why);
    }

    @SubscribeEvent public static void power(ServerTickEvent.Pre event) {
        if (MODE == null || budget <= 0) return;
        var inlet = event.getServer().overworld().getCapability(Capabilities.EnergyStorage.BLOCK,
                PLAN.anchor(), Direction.DOWN);
        budget -= inlet.receiveEnergy(Math.min(24, budget), false);
    }

    private static void prepare(ServerPlayer player) {
        var level = player.serverLevel();
        FoundationStudy.courtyard(player);
        player.getInventory().clearContent();
        for (int cell : FurnacePlan.ORDER) level.removeBlock(PLAN.pos(cell), false);
        for (int cell : FurnacePlan.ORDER) level.setBlockAndUpdate(PLAN.pos(cell), PLAN.expected(cell));
        var port = level.getCapability(Capabilities.ItemHandler.BLOCK, PLAN.pos(3), Direction.UP);
        var hatch = level.getCapability(Capabilities.ItemHandler.BLOCK, PLAN.pos(1), Direction.DOWN);
        check(port.insertItem(0, new ItemStack(Items.IRON_INGOT, 4), false).isEmpty()
                && port.insertItem(1, new ItemStack(Items.COAL), false).isEmpty()
                && hatch.insertItem(0, new ItemStack(Items.CHARCOAL), false).isEmpty(), "Charge rejected");
    }

    private static void verify(ServerLevel level, int spent) {
        var machine = (FoundryEntity) level.getBlockEntity(PLAN.anchor());
        check(budget == 0 && machine.read(1) == spent && machine.read(4) == 1, "Wrong order or energy");
        System.out.println("FOUNDRY paid " + spent + " FE, batches " + machine.completedBatches());
    }

    private static void press(Minecraft mc, String key) {
        var label = Component.translatable("plan.exora." + key).getString();
        for (var element : mc.screen.children()) {
            if (element instanceof Button button && button.getMessage().getString().equals(label)) {
                button.onPress();
                return;
            }
        }
        throw new AssertionError("No button " + key);
    }

    static void book(String entry, int page) {
        try {
            var api = Class.forName("vazkii.patchouli.api.PatchouliAPI").getMethod("get").invoke(null);
            api.getClass().getMethod("openBookEntry", ResourceLocation.class, ResourceLocation.class, int.class)
                    .invoke(api, ResourceLocation.parse("exora:guidebook"), ResourceLocation.parse("exora:" + entry), page);
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) throws IOException {
        if (MODE == null) return;
        boolean restore = MODE.equals("restore");
        var mc = Minecraft.getInstance();
        if (!opened) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            opened = true;
            check(restore || MODE.equals("capture"), "Mode");
            check(ElectricalStudy.open(mc, "foundry", "Foundry-A2") || !restore, "Capture first");
            return;
        }
        var server = mc.getSingleplayerServer();
        if (mc.player == null || mc.level == null || server == null || mc.getOverlay() != null
                || tick == 0 && mc.screen != null) return;
        var player = server.getPlayerList().getPlayer(mc.player.getUUID());
        if (player == null) return;
        var level = server.overworld();
        tick++;
        if (tick == 1) {
            mc.getToasts().clear();
            server.submit(() -> {
                if (!restore) prepare(player);
                player.teleportTo(level, 1.92, 100, 4.22, 159, 10);
            }).join();
        }
        if (tick < 30) return;
        var client = (FoundryEntity) mc.level.getBlockEntity(PLAN.anchor());
        if (restore) {
            if (tick == 35) {
                check((client.hearth() & Hearth.HOLD) != 0, "Lost stop on restart");
                capture("restart");
                server.submit(() -> {
                    verify(level, 2400);
                    budget = 2400;
                }).join();
            }
            if (tick == 77) capture("running");
            if (tick == 148) {
                check((client.hearth() & (Hearth.STEEL | Hearth.SLAG)) == (Hearth.STEEL | Hearth.SLAG), "Trays");
                capture("returns");
                server.submit(() -> {
                    verify(level, 0);
                    var lower = level.getCapability(Capabilities.ItemHandler.BLOCK, PLAN.pos(3), Direction.UP);
                    var upper = level.getCapability(Capabilities.ItemHandler.BLOCK, PLAN.pos(6), Direction.UP);
                    var iron = lower.extractItem(2, 64, false);
                    var slag = upper.extractItem(0, 64, false);
                    check(iron.is(FoundryMaterials.STEEL_INGOT) && iron.getCount() == 4
                            && slag.is(FoundryMaterials.FURNACE_SLAG) && slag.getCount() == 1, "Settlement");
                    player.teleportTo(level, .5, 100, 4.22, 180, 10);
                }).join();
            }
            if (tick == 163) {
                check(client.hearth() == (Hearth.FORMED | Hearth.UPPER), "Did not clear returns");
                capture("cold");
                if (!ModList.get().isLoaded("jei") && !ModList.get().isLoaded("patchouli")) {
                    finish();
                    return;
                }
            }
            if (ModList.get().isLoaded("jei")) {
                if (tick == 166) server.submit(() -> ElectricalStudy.use(player, PLAN.anchor())).join();
                if (tick == 180) {
                    var panel = (FoundryScreen) mc.screen;
                    int x = panel.getGuiLeft() + 108, y = panel.getGuiTop() + 67;
                    ClientHooks.onScreenMouseClickedPre(panel, x, y, 0);
                    ClientHooks.onScreenMouseReleasedPre(panel, x, y, 0);
                }
                if (tick == 195) {
                    check(mc.screen != null && mc.screen.getClass().getName().startsWith("mezz.jei"), "JEI gauge");
                    capture("jei");
                    mc.player.closeContainer();
                    mc.setScreen(null);
                }
            }
            if (ModList.get().isLoaded("patchouli")) {
                if (tick == 210 || tick == 232) book("mechanized_furnace", tick == 210 ? 4 : 8);
                if (tick == 227 || tick == 249) {
                    check(mc.screen != null && mc.screen.getClass().getName().contains("GuiBookEntry"), "Guidebook");
                    capture(tick == 227 ? "guide" : "guide-repair");
                    mc.setScreen(null);
                }
            }
            if (tick == 260) finish();
            return;
        }
        if (tick == 35) {
            capture("loaded");
            server.submit(() -> budget = 2400).join();
        }
        if (tick == 61) {
            check((client.hearth() & Hearth.STEP) > 0 && (client.hearth() & Hearth.STEP) < 5, "Heating");
            capture("heating");
        }
        if (tick == 91) {
            check((client.hearth() & Hearth.STEP) >= 5 && (client.hearth() & Hearth.HOLD) == 0, "Refining");
            capture("refining");
            server.submit(() -> player.teleportTo(level, .5, 100, 4.22, 180, 10)).join();
        }
        if (tick == 118) capture("front");
        if (tick == 148) {
            check((client.hearth() & Hearth.HOLD) != 0, "Did not stop");
            capture("held");
            server.submit(() -> {
                verify(level, 2400);
                ElectricalStudy.use(player, PLAN.pos(3));
            }).join();
        }
        if (tick == 161) {
            check(mc.screen instanceof FoundryScreen && mc.player.containerMenu instanceof FoundryMenu menu
                    && menu.paid(false).getCount() == 4 && menu.paid(true).getCount() == 1, "Paid returns");
            capture("panel");
            server.submit(() -> level.removeBlock(PLAN.pos(6), false)).join();
        }
        if (tick == 170) mc.screen.keyPressed(GLFW.GLFW_KEY_P, 0, 0);
        if (tick == 181) {
            capture("plan");
            mc.screen.keyPressed(GLFW.GLFW_KEY_ESCAPE, 0, 0);
            press(mc, "plans");
        }
        if (tick == 192) {
            capture("repair");
            press(mc, "pin");
        }
        if (tick == 202) {
            check(client.hearth() == (Hearth.HOLD | Hearth.BOUND), "Lost paid port");
            capture("incomplete");
            server.submit(() -> {
                player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                var setter = ElectricalEquipment.SETTER.toStack();
                setter.getCapability(Capabilities.EnergyStorage.ITEM).receiveEnergy(80, false);
                player.setItemInHand(InteractionHand.MAIN_HAND, setter);
                player.getInventory().setItem(1, FurnacePlan.Part.PORT.item());
            }).join();
        }
        if (tick == 220) KeyMapping.click(mc.options.keyUse.getKey());
        if (tick == 236) {
            server.submit(() -> {
                verify(level, 2400);
                check(PLAN.next(level, 0) == 0 && ConstructionSetter.charge(player.getMainHandItem()) == 40
                        && FurnacePlan.Part.PORT.inventory(player) == 0, "Setter repair");
                player.getInventory().clearContent();
                System.out.println("FOUNDRY repaired cell 6 for 40 FE");
            }).join();
            finish();
        }
    }

    private FoundryStudy() {}
}
