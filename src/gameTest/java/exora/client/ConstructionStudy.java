package exora.client;

import static exora.client.FoundationStudy.capture;
import static exora.client.FoundationStudy.finish;
import static exora.industry.FurnacePlan.Part.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;

import exora.core.Exora;
import exora.energy.ElectricalBlocks;
import exora.energy.SteamWorks;
import exora.energy.UtilityBlocks;
import exora.energy.WaterStorageTankEntity;
import exora.equipment.ConstructionSetter;
import exora.equipment.ElectricalEquipment;
import exora.industry.FoundryEntity;
import exora.industry.FurnacePlan;
import exora.industry.client.ConstructionPlans;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Two launches of one disposable survival yard. Supply the recipe inputs and 4,000 metered FE. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class ConstructionStudy {
    private static final String MODE = System.getProperty("exora.construction");
    private static final BlockPos TANK = new BlockPos(-3,100,0), SIGNAL = TANK.west(), DOCK = TANK.east();
    private static final FurnacePlan MANUAL = new FurnacePlan(new BlockPos(4,100,-2), SOUTH, false);
    private static final FurnacePlan SITE = new FurnacePlan(new BlockPos(1,100,1), SOUTH, true);
    private static boolean opened;
    private static int tick, budget;

    private static void check(boolean ok, String why) {
        if (!ok) throw new AssertionError(why);
    }

    private static ItemStack craft(ServerLevel level, String name) {
        var recipe = (ShapedRecipe) level.getRecipeManager().byKey(ResourceLocation.parse("exora:"+name)).orElseThrow().value();
        var cells = recipe.getIngredients().stream().map(i -> i.isEmpty() ? ItemStack.EMPTY : i.getItems()[0].copy()).toList();
        var grid = CraftingInput.of(recipe.getWidth(),recipe.getHeight(),cells);
        var match = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,grid,level).orElseThrow().value();
        check(match == recipe,"Recipe shadowed "+name);
        var result = recipe.assemble(grid,level.registryAccess());
        for (var cell : cells) if (!cell.isEmpty()) cell.shrink(1);
        return result;
    }

    @SubscribeEvent public static void supply(ServerTickEvent.Post event) {
        if (MODE == null || budget <= 0) return;
        budget -= event.getServer().overworld().getCapability(Capabilities.EnergyStorage.BLOCK, DOCK, NORTH)
                .receiveEnergy(Math.min(32,budget),false);
    }

    private static void place(ServerPlayer player, BlockPos pos, ItemStack stack) {
        player.setItemInHand(MAIN_HAND, stack);
        var hit = new BlockHitResult(Vec3.atBottomCenterOf(pos),UP,pos.below(),false);
        player.getMainHandItem().useOn(new UseOnContext(player,MAIN_HAND,hit));
        check(!player.level().isEmptyBlock(pos) && player.getMainHandItem().isEmpty(),"Placement "+pos);
    }

    private static void setup(ServerPlayer player) {
        var level = player.serverLevel();
        FoundationStudy.courtyard(player);
        player.getInventory().clearContent();
        player.setGameMode(GameType.SURVIVAL);
        player.teleportTo(level,-3.5,100,4.3,180,16);
        for (var pos : BlockPos.betweenClosed(new BlockPos(-6,100,-3),new BlockPos(6,102,3))) level.removeBlock(pos,false);
        for (String recipe : List.of("industrial_flooring","metal_grating","ash_aggregate","tailings_aggregate",
                "iron_casing","copper_panel")) {
            var supply = craft(level,recipe);
            System.out.println("FABRICATED "+supply);
            while (!supply.isEmpty()) {
                int i = supply.getCount()-1;
                var pos = switch (recipe) {
                    case "industrial_flooring" -> new BlockPos(-5+i,99,1);
                    case "metal_grating" -> new BlockPos(-5+i,99,2);
                    case "ash_aggregate" -> new BlockPos(-5+i,100,-2);
                    case "tailings_aggregate" -> new BlockPos(-5+i,101,-2);
                    case "iron_casing" -> new BlockPos(-6+i,99,0);
                    default -> new BlockPos(-6+i,102,-2);
                };
                if (pos.getY()==99 || level.isEmptyBlock(pos.below())) level.setBlockAndUpdate(pos.below(),Blocks.DEEPSLATE.defaultBlockState());
                level.removeBlock(pos,false);
                place(player,pos,supply.split(1));
            }
        }
        place(player,TANK,new ItemStack(SteamWorks.WATER_STORAGE_TANK.get()));
        place(player,SIGNAL,new ItemStack(ElectricalBlocks.STATUS_INDICATOR.get()));
        place(player,DOCK,new ItemStack(UtilityBlocks.DOCK.get()));
        level.setBlockAndUpdate(SIGNAL.north(),Blocks.REDSTONE_BLOCK.defaultBlockState());
        ElectricalStudy.use(player,SIGNAL);
        ElectricalStudy.use(player,SIGNAL);
        var running = SIGNAL.west();
        var supply = SIGNAL.west(2);
        place(player,running,new ItemStack(ElectricalBlocks.STATUS_INDICATOR.get()));
        place(player,supply,new ItemStack(ElectricalBlocks.STATUS_INDICATOR.get()));
        ElectricalStudy.use(player,running);
        place(player,running.north(),new ItemStack(ElectricalBlocks.COAL_GENERATOR.get()));
        level.getCapability(Capabilities.ItemHandler.BLOCK,running.north(),UP).insertItem(0,new ItemStack(Items.COAL),false);
        level.setBlockAndUpdate(supply.north(),ElectricalBlocks.DYNAMO.get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,NORTH));
        check(((exora.energy.DynamoEntity)level.getBlockEntity(supply.north())).crank(NORTH,player),"Supply");
        for (int i=0;i<5;i++) {
            player.setItemInHand(MAIN_HAND,new ItemStack(Items.WATER_BUCKET));
            level.getBlockState(TANK).useItemOn(player.getMainHandItem(),level,player,MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(TANK),SOUTH,TANK,false));
            check(player.getMainHandItem().is(Items.BUCKET),"Bucket cost");
        }
        player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
        var setter = craft(level,"construction_setter");
        check(setter.is(ElectricalEquipment.SETTER.get()) && ConstructionSetter.charge(setter)==0,"Fresh setter");
        check(level.getCapability(Capabilities.ItemHandler.BLOCK,DOCK,UP).insertItem(0,setter,false).isEmpty(),"Load dock");
        budget = 4000;
    }

    private static void manual(ServerPlayer player) {
        for (int id : FurnacePlan.ORDER) place(player,MANUAL.pos(id),MANUAL.part(id).item());
        var controller = (FoundryEntity) player.level().getBlockEntity(MANUAL.anchor());
        check(controller.read(3)==0 && controller.read(4)==0,"Hand formation");
        System.out.println("FORMED standard by hand");
    }

    private static void parts(ServerPlayer player) {
        var level = player.serverLevel();
        var setter = level.getCapability(Capabilities.ItemHandler.BLOCK,DOCK,DOWN).extractItem(0,1,false);
        check(budget == 0 && ConstructionSetter.charge(setter)==4000,"Metered dock");
        player.setItemInHand(MAIN_HAND,setter);
        var inventory = player.getInventory();
        inventory.setItem(1,CASING.item().copyWithCount(8));
        inventory.setItem(2,HATCH.item());
        inventory.setItem(3,CONTROL.item());
        inventory.setItem(4,PORT.item().copyWithCount(2));
    }

    private static void button(Minecraft mc, String key) {
        var label = Component.translatable("plan.exora."+key).getString();
        for (var child : mc.screen.children()) if (child instanceof Button button && button.getMessage().getString().equals(label)) {
            button.onPress();
            return;
        }
        throw new AssertionError("Missing "+key);
    }

    private static void verify(ServerPlayer player, int done) {
        var level = player.serverLevel();
        var fe = ConstructionSetter.charge(player.getMainHandItem());
        var count = CASING.inventory(player)+HATCH.inventory(player)+CONTROL.inventory(player)+PORT.inventory(player);
        int next = SITE.next(level,0);
        System.out.println("CHECK "+done+" next "+next+" FE "+fe+" remaining "+count);
        check(next == (done == 12 ? 0 : FurnacePlan.ORDER.get(done)) && fe==4000-done*40 && count==12-done,"Work accounting");
        check(((WaterStorageTankEntity) level.getBlockEntity(TANK)).read(1)==5000,"Tank contents");
        if (done == 12) {
            var controller = (FoundryEntity) level.getBlockEntity(SITE.anchor());
            check(controller.read(3)==0 && controller.read(4)==1,"Slag recovery");
        }
    }

    private static void guide(int index) {
        try {
            var api = Class.forName("vazkii.patchouli.api.PatchouliAPI").getMethod("get").invoke(null);
            var name = List.of("electrical_water_storage","electrical_status_indicators",
                    "electrical_industrial_construction","electrical_industrial_construction").get(index);
            api.getClass().getMethod("openBookEntry", ResourceLocation.class, ResourceLocation.class, int.class)
                    .invoke(api,ResourceLocation.parse("exora:guidebook"),ResourceLocation.parse("exora:"+name),
                            index < 2 ? 0 : index == 2 ? 4 : 6);
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) throws IOException {
        if (MODE == null) return;
        var mc = Minecraft.getInstance();
        boolean restore = MODE.equals("restore");
        if (!opened) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay()!=null) return;
            opened = true;
            check(restore || MODE.equals("capture"),"Mode");
            check(ElectricalStudy.open(mc,"construction","Electrical-F") || !restore,"Capture first");
            return;
        }
        var server = mc.getSingleplayerServer();
        if (mc.player==null || mc.level==null || server==null || mc.getOverlay()!=null || tick==0 && mc.screen!=null) return;
        var player = server.getPlayerList().getPlayer(mc.player.getUUID());
        if (player==null) return;
        var level = server.overworld();
        tick++;
        if (tick==1) {
            mc.getToasts().clear();
            mc.options.fov().set(53);
            if (restore) server.submit(() -> {
                verify(player,11);
                player.teleportTo(level,1.5,100,4.5,180,17);
            }).join();
            else server.submit(() -> setup(player)).join();
        }
        if (restore) {
            if (tick==20) {
                mc.options.hideGui = false;
                ConstructionPlans.open(true);
                button(mc,"basic");
                button(mc,"pin");
            }
            if (tick==32) capture("restart");
            if (tick==35) KeyMapping.click(mc.options.keyUse.getKey());
            if (tick==50) server.submit(() -> verify(player,12)).join();
            if (tick==55) {
                ConstructionPlans.open(false);
                button(mc,"clear");
                mc.options.hideGui = true;
                server.submit(() -> player.teleportTo(level,3.95,100,4.95,145,11)).join();
            }
            if (tick==75) capture("slag");
            if (tick>=82 && tick<162 && net.neoforged.fml.ModList.get().isLoaded("patchouli")) {
                int page = (tick-82)/20;
                if ((tick-82)%20==0) guide(page);
                if ((tick-82)%20==16) {
                    check(mc.screen!=null && mc.screen.getClass().getName().contains("GuiBookEntry"),"Book");
                    capture("guide-"+page);
                    mc.setScreen(null);
                }
            }
            if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                if (tick==165) {
                    var inventory = new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player);
                    mc.setScreen(inventory);
                    var window = mc.getWindow();
                    org.lwjgl.glfw.GLFW.glfwSetCursorPos(window.getWindow(),(inventory.getGuiLeft()+15)*window.getGuiScale(),
                            (inventory.getGuiTop()+149)*window.getGuiScale());
                }
                if (tick==174) {
                    capture("inventory");
                    var screen = mc.screen;
                    int key = org.lwjgl.glfw.GLFW.GLFW_KEY_R;
                    if (!net.neoforged.neoforge.client.ClientHooks.onScreenKeyPressedPre(screen,key,0,0))
                        net.neoforged.neoforge.client.ClientHooks.onScreenKeyPressedPost(screen,key,0,0);
                }
                if (tick==186) {
                    check(mc.screen != null && mc.screen.getClass().getName().startsWith("mezz.jei"),"JEI crafting");
                    capture("jei");
                    mc.setScreen(null);
                }
            }
            if (tick==195) finish();
            return;
        }
        if (tick==35) {
            capture("services");
            server.submit(() -> {
                for (int i=0;i<=2;i++) check(level.getBlockState(SIGNAL.west(i))
                        .getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)==(i!=1),"Lamp "+i);
                // Neighbour power pauses the generator. Cut the signal and watch the gear take over.
                level.removeBlock(SIGNAL.north(),false);
            }).join();
        }
        if (tick==46) {
            capture("running");
            server.submit(() -> {
                check(level.getBlockState(SIGNAL.west()).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)
                        && !level.getBlockState(SIGNAL).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT),
                        "Generator resumed");
                ElectricalStudy.use(player,TANK);
            }).join();
        }
        if (tick==55) { capture("tank"); mc.player.closeContainer(); }
        if (tick==65) server.submit(() -> ElectricalStudy.use(player,DOCK)).join();
        if (tick==80) { capture("charging"); mc.player.closeContainer(); }
        if (tick==90) server.submit(() -> player.teleportTo(level,4.5,100,1.5,180,10)).join();
        if (tick==105) server.submit(() -> manual(player)).join();
        if (tick==126) capture("manual");
        if (tick==145) server.submit(() -> {
            parts(player);
            player.teleportTo(level,1.5,100,4.5,180,28);
            level.setBlockAndUpdate(SITE.pos(7),PORT.block().defaultBlockState());
        }).join();
        if (tick==165) {
            mc.options.hideGui = false;
            ConstructionPlans.open(true);
            button(mc,"basic");
        }
        if (tick==168) button(mc,"help");
        if (tick==173) { capture("help"); button(mc,"back"); }
        if (tick==178) capture("bill");
        if (tick==182) button(mc,"pin");
        if (tick==186) server.submit(() -> player.teleportTo(level,3.55,100,4.55,151,10)).join();
        if (tick==205) capture("fault");
        if (tick==208) server.submit(() -> level.removeBlock(SITE.pos(7),false)).join();
        if (tick==219) capture("preview");
        if (tick==225) mc.options.keyUse.setDown(true);
        if (tick>=226 && tick<265 && ConstructionSetter.charge(mc.player.getMainHandItem())<=3880)
            mc.options.keyUse.setDown(false);
        if (tick==260) server.submit(() -> verify(player,3)).join();
        if (tick>=265 && tick<=335 && (tick-265)%10==0) KeyMapping.click(mc.options.keyUse.getKey());
        if (tick==292) capture("lower");
        if (tick==346) server.submit(() -> verify(player,11)).join();
        if (tick>=190 && tick<346) ElectricalStudy.frame(mc,tick-190);
        if (tick==350) {
            ElectricalStudy.awaitFrames();
            finish();
        }
    }

    private ConstructionStudy() {}
}
