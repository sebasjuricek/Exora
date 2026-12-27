package exora.client;

import static exora.client.FoundationStudy.capture;
import static exora.materials.FoundryMaterials.*;
import static net.minecraft.core.Direction.*;

import exora.core.Exora;
import exora.energy.UtilityBlocks;
import exora.equipment.ElectricalEquipment;
import exora.industry.FieldWorks;
import exora.industry.FoundryEntity;
import exora.industry.FoundryKind;
import exora.industry.MaterialOrders;
import exora.industry.client.FoundryScreen;
import exora.industry.client.MaterialsScreen;
import exora.logistics.Handling;
import exora.materials.ElectricalMaterials;
import exora.materials.IndustrialBlocks;
import exora.materials.WorkshopMaterials;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import org.lwjgl.glfw.GLFW;

/** Real server reloads, client ingredient sync and actual stock models in a disposable courtyard. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class MaterialsStudy {
    private static final BlockPos BENCH = new BlockPos(0, 101, -1);
    private static final String MODE = System.getProperty("exora.materials", "");
    private static final List<DeferredItem<Item>> PARTS =
            List.of(STEEL_INGOT, FURNACE_SLAG, STEEL_ROD, DRIVEN_AXLE, STEEL_FRAME, LINEAR_ACTUATOR,
                    CONTROL_ASSEMBLY, DRIVETRAIN_ASSEMBLY);
    private static final String PACK = "file/a1-substitute";
    private static boolean opened;
    private static int tick, resumed;
    private static CompletableFuture<Void> reload;

    private static void check(boolean ok, String why) {
        if (!ok) throw new AssertionError(why);
    }

    private static void setup(ServerPlayer player) {
        FoundationStudy.courtyard(player);
        var level = player.serverLevel();
        player.setGameMode(GameType.SURVIVAL);
        level.setBlockAndUpdate(new BlockPos(0,101,7), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        player.teleportTo(level, .02, 102, 7.2, 180, 24);
        var bag = player.getInventory();
        bag.clearContent();
        bag.selected = 0;
        for (int i = 0; i < PARTS.size(); i++) {
            bag.setItem(i, PARTS.get(i).toStack());
            var pos = new BlockPos(i-4,100,1);
            level.removeBlock(pos, false);
            level.setBlockAndUpdate(pos, Handling.BELT_CONVEYOR.get().defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
            var belt = level.getCapability(Capabilities.ItemHandler.BLOCK,pos,UP);
            check(belt.insertItem(0,PARTS.get(i).toStack(),false).isEmpty(),"Stage cargo");
        }
        bag.setItem(8, new ItemStack(Items.IRON_INGOT));
        bag.setItem(11, WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.toStack());
        bag.setItem(12, ElectricalMaterials.BASIC_CIRCUIT.toStack());
        bag.setItem(9, WorkshopMaterials.IRON_PRESSED_PLATE.toStack(2));
        bag.setItem(10, new ItemStack(Items.BLAZE_ROD,4));
        level.removeBlock(BENCH, false);
        // Removing a previous rig releases its reservations and parcels into the fixture.
        level.getEntitiesOfClass(ItemEntity.class, new AABB(BENCH).inflate(15)).forEach(ItemEntity::discard);
        level.setBlockAndUpdate(BENCH.below(), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        level.setBlockAndUpdate(BENCH, FoundryKind.BENCH.block().defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
        var input = level.getCapability(Capabilities.ItemHandler.BLOCK,BENCH,UP);
        check(input.insertItem(0,STEEL_ROD.toStack(4),false).isEmpty()
                && input.insertItem(1,WorkshopMaterials.IRON_PRESSED_PLATE.toStack(2),false).isEmpty(),"Bench input");
        check(level.getCapability(Capabilities.EnergyStorage.BLOCK,BENCH,UP).receiveEnergy(48,false)==48,"Payment");
    }

    private static void pack(MinecraftServer server, boolean enable) throws IOException {
        var folder = server.getWorldPath(LevelResource.DATAPACK_DIR).resolve("a1-substitute");
        if (enable) {
            var tags = folder.resolve("data/c/tags/item");
            Files.createDirectories(tags.resolve("rods"));
            Files.createDirectories(tags.resolve("ingots"));
            Files.writeString(folder.resolve("pack.mcmeta"), "{\"pack\":{\"pack_format\":48,\"description\":\"A1 fixture\"}}");
            Files.writeString(tags.resolve("rods/steel.json"),"{\"values\":[\"minecraft:blaze_rod\"]}");
            Files.writeString(tags.resolve("ingots/steel.json"),"{\"values\":[\"minecraft:gold_ingot\"]}");
        }
        reload = server.submit(() -> {
            var repository = server.getPackRepository();
            repository.reload();
            var ids = new ArrayList<>(repository.getSelectedIds());
            ids.remove(PACK);
            if (enable) ids.add(PACK);
            return server.reloadResources(ids);
        }).thenCompose(f -> f);
    }

    private static void verify(Minecraft mc, boolean enabled) {
        mc.getSingleplayerServer().submit(() -> {
            var level = mc.getSingleplayerServer().overworld();
            var recipes = level.getRecipeManager();
            var rods = new ItemStack(Items.BLAZE_ROD, 4);
            var plate = WorkshopMaterials.IRON_PRESSED_PLATE.toStack(2);
            var frame = CraftingInput.of(2, 1, List.of(rods, plate));
            var turn = CraftingInput.of(1, 1, List.of(new ItemStack(Items.GOLD_INGOT)));
            var glass = new ItemStack(Items.GLASS);
            var can = CraftingInput.of(3, 2, List.of(rods, glass, rods, plate, glass, plate));
            check(recipes.getRecipeFor(FoundryKind.BENCH.type(), frame, level)
                    .filter(r -> r.value().result().is(STEEL_FRAME)).isPresent()==enabled,"Server frame");
            check(recipes.getRecipeFor(FoundryKind.LATHE.type(), turn, level).isPresent()==enabled,"Server turning");
            check(recipes.getRecipeFor(RecipeType.CRAFTING, can, level).isEmpty(),"Server literal rod");
            var rod = STEEL_ROD.toStack();
            var ordinary = CraftingInput.of(3, 2, List.of(rod, glass, rod, plate, glass, plate));
            check(recipes.getRecipeFor(RecipeType.CRAFTING, ordinary, level)
                    .filter(r -> r.value().assemble(ordinary, level.registryAccess()).is(FieldWorks.CAN)).isPresent(),
                    "Ordinary Service Can");
        }).join();
        var catalog = MaterialOrders.catalog(mc.level);
        var alt = new ItemStack(Items.BLAZE_ROD);
        var frame = catalog.stream().filter(b -> b.result().is(STEEL_FRAME)).findFirst().orElseThrow();
        check(frame.uses(alt)==enabled && (frame.shortage(mc.player.getInventory().items)==null)==enabled,"Frame tag");
        check(catalog.stream().noneMatch(b -> b.result().is(FieldWorks.CAN) && b.uses(alt)),"Literal rod");
        check(catalog.stream().anyMatch(b -> b.result().is(STEEL_ROD) && b.uses(new ItemStack(Items.GOLD_INGOT)))==enabled,"Ingot");
        for (var part : PARTS) {
            check(catalog.stream().anyMatch(b -> b.makes(part.toStack())), "Missing source "+part);
            check(catalog.stream().anyMatch(b -> b.uses(part.toStack())), "Missing use "+part);
        }
        var bench = catalog.stream().filter(b -> b.result().is(FoundryKind.BENCH.block().asItem())).findFirst().orElseThrow();
        var mixed = List.of(STEEL_ROD.toStack(), alt, new ItemStack(Items.CRAFTING_TABLE), STEEL_INGOT.toStack(2),
                ElectricalMaterials.BASIC_CIRCUIT.toStack(), WorkshopMaterials.IRON_PRESSED_PLATE.toStack(2),
                ElectricalMaterials.INSULATED_CABLE.toStack());
        check((bench.shortage(mixed)==null)==enabled, "Grid mixes accepted rods");
        check(frame.shortage(List.of(STEEL_ROD.toStack(2), alt.copyWithCount(2),
                WorkshopMaterials.IRON_PRESSED_PLATE.toStack(2)))!=null, "Feed must be one stack");
        var charged = ElectricalEquipment.PACK_II.toStack();
        charged.set(ElectricalEquipment.CHARGE.get(), 1);
        var bank = catalog.stream().filter(b -> b.result().is(UtilityBlocks.BANK_II.asItem())).findFirst().orElseThrow();
        check(!bank.uses(charged) && bank.uses(ElectricalEquipment.PACK_II.toStack()), "Client pack components");
        var missing = bank.shortage(List.of(charged));
        check(missing.missing()==4, "Client grid count "+missing);
        var axle = catalog.stream().filter(b -> b.result().is(DRIVEN_AXLE)).findFirst().orElseThrow();
        check(!axle.uses(FieldWorks.BEARING.toStack()) && axle.uses(WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.toStack()),
                "Dry shaft");
        check(catalog.stream().filter(b -> b.result().is(IndustrialBlocks.INDUSTRIAL_FLOORING.asItem())
                && b.result().getCount()==4).count()==2, "Flooring bills");
        check(mc.screen instanceof MaterialsScreen, "Lost open guide");
        System.out.println("MATERIALS Verified synchronized substitutes enabled="+enabled);
    }

    private static void press(Minecraft mc, Component name) {
        for (var child : mc.screen.children()) if (child instanceof Button button
                && button.active && button.getMessage().getString().equals(name.getString())) {
            button.onPress();
            return;
        }
        throw new AssertionError(name);
    }

    @SubscribeEvent public static void resume(net.neoforged.neoforge.event.tick.ServerTickEvent.Pre event) {
        if (!MODE.equals("restart") || !fund) return;
        var power = event.getServer().overworld().getCapability(Capabilities.EnergyStorage.BLOCK, BENCH, UP);
        resumed += power.receiveEnergy(48, false);
    }

    private static volatile boolean fund;

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) throws IOException {
        if (!MODE.equals("capture") && !MODE.equals("restart")) return;
        var mc = Minecraft.getInstance();
        if (!opened) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay()!=null) return;
            opened = true;
            boolean restart = ElectricalStudy.open(mc,"materials","Materials-A1");
            check(restart || !MODE.equals("restart"), "Run capture before restart");
            return;
        }
        var server = mc.getSingleplayerServer();
        if (mc.player==null || mc.level==null || server==null || mc.getOverlay()!=null || tick==0 && mc.screen!=null) return;
        var player = server.getPlayerList().getPlayer(mc.player.getUUID());
        if (player==null) return;
        if (reload!=null) {
            if (!reload.isDone()) return;
            reload.join();
            reload = null;
        }
        tick++;
        mc.getToasts().clear();
        if (MODE.equals("restart")) {
            if (tick==30) {
                check(((FoundryEntity)mc.level.getBlockEntity(BENCH)).displayPart().is(STEEL_FRAME), "Rejoin profile");
                fund = true;
            }
            if (tick==60) {
                check(((FoundryEntity)mc.level.getBlockEntity(BENCH)).displayPart().is(STEEL_FRAME), "Running profile");
                capture("running");
            }
            if (tick==110) {
                check(((FoundryEntity)mc.level.getBlockEntity(BENCH)).displayPart().isEmpty(), "Settled profile");
                server.submit(() -> {
                    fund = false;
                    check(resumed==2832, "Paid amount after restart");
                    var out = player.serverLevel().getCapability(Capabilities.ItemHandler.BLOCK,BENCH,DOWN);
                    check(ItemStack.matches(out.getStackInSlot(0), STEEL_FRAME.toStack()), "Restart settlement");
                }).join();
                System.out.println("MATERIALS Resumed and settled one frame after restart");
                FoundationStudy.finish();
            }
            return;
        }
        if (tick==1) {
            mc.options.fov().set(52);
            server.submit(() -> setup(player)).join();
            pack(server,false);
        }
        if (tick==40) capture("line");
        if (tick==43) {
            mc.options.hideGui=false;
            mc.setScreen(new InventoryScreen(mc.player));
        }
        if (tick==53) capture("inventory");
        if (tick==55) press(mc, Component.translatable("materials.exora.short"));
        if (tick==61) press(mc, STEEL_FRAME.toStack().getHoverName());
        if (tick==70) {
            verify(mc,false);
            capture("frame");
            pack(server,true);
        }
        if (tick==93) {
            verify(mc,true);
            capture("substitute");
            pack(server,false);
        }
        if (tick==118) {
            verify(mc,false);
            capture("restored");
            press(mc, STEEL_ROD.toStack().getHoverName());
            long count = MaterialOrders.catalog(mc.level).stream().filter(b -> b.uses(STEEL_ROD.toStack())).count();
            press(mc, Component.translatable("materials.exora.uses", count));
        }
        if (tick==129) capture("uses");
        if (tick==131) {
            mc.screen.keyPressed(GLFW.GLFW_KEY_RIGHT,0,0);
            mc.screen.keyPressed(GLFW.GLFW_KEY_BACKSPACE,0,0);
            mc.screen.onClose();
            check(mc.screen instanceof InventoryScreen, "Return to inventory");
            mc.screen.onClose();
            server.submit(() -> {
                player.teleportTo(player.serverLevel(),1.55,100,1.25,150,6);
                player.getInventory().selected=5;
            }).join();
        }
        if (tick==140) mc.player.getInventory().selected=5;
        if (tick==155) {
            check(((FoundryEntity)mc.level.getBlockEntity(BENCH)).displayPart().is(STEEL_FRAME),"Held profile");
            capture("held");
            mc.options.hideGui=true;
        }
        if (tick==160) capture("bench");
        if (tick==164) {
            mc.options.hideGui=false;
            server.submit(() -> ElectricalStudy.use(player,BENCH)).join();
        }
        if (tick==174) {
            check(mc.screen instanceof FoundryScreen,"Bench ghosts");
            capture("ghosts");
            mc.screen.onClose();
            mc.options.hideGui=true;
            server.submit(() -> {
                var level = player.serverLevel();
                for (int i=0; i<PARTS.size(); i++) {
                    var part = new ItemEntity(level, (i-3.5)*.82, 100, 4.5, PARTS.get(i).toStack(), 0, 0, 0);
                    part.setNeverPickUp();
                    level.addFreshEntity(part);
                }
                level.removeBlock(new BlockPos(0,101,7), false);
                player.teleportTo(level, 0, 100, 9.4, 180, 20);
            }).join();
        }
        if (tick==193) capture("dropped");
        if ((tick==196 || tick==218) && ModList.get().isLoaded("patchouli")) {
            try {
                var api = Class.forName("vazkii.patchouli.api.PatchouliAPI").getMethod("get").invoke(null);
                api.getClass().getMethod("openBookEntry",ResourceLocation.class,ResourceLocation.class,int.class)
                        .invoke(api,ResourceLocation.parse("exora:guidebook"),ResourceLocation.parse("exora:mechanized_overview"),tick==196 ? 4 : 6);
            } catch (ReflectiveOperationException error) { throw new AssertionError(error); }
        }
        if (tick==212 && ModList.get().isLoaded("patchouli")) {
            check(mc.screen!=null && mc.screen.getClass().getName().contains("GuiBookEntry"),"Materials book");
            capture("guide");
        }
        if (tick==219 && ModList.get().isLoaded("patchouli")) capture("yard");
        if (tick==220 && mc.screen!=null) mc.screen.onClose();
        if (tick==220) {
            mc.options.hideGui=false;
            server.submit(() -> player.teleportTo(player.serverLevel(),1.55,100,1.25,150,6)).join();
        }
        if (tick>=224 && tick<304) {
            int i = (tick-224)/10;
            if ((tick-224)%10==0) mc.player.getInventory().selected=i;
            if ((tick-224)%10==9) capture("hand-"+i);
        }
        if (tick==305) KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_J));
        if (tick==314) {
            check(mc.screen instanceof MaterialsScreen, "Held lookup");
            capture("drive");
            mc.screen.onClose();
            mc.options.hideGui=true;
        }
        if (tick==321) FoundationStudy.finish();
    }
}
