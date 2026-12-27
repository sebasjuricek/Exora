package exora.equipment;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.industry.ElectricPressRecipe;
import exora.industry.ElectricalMachines;
import exora.industry.ProductionMachines;
import exora.materials.ElectricalMaterials;
import exora.materials.WorkshopMaterials;
import net.minecraft.resources.ResourceLocation;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EngineerEquipmentTest {
    static FakePlayer technician(GameTestHelper helper) {
        return new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "ServiceTech"));
    }

    static IEnergyStorage cell(ItemStack stack) { return stack.getCapability(Capabilities.EnergyStorage.ITEM); }

    @GameTest(template = "empty")
    public static void nineKitsHaveDistinctRecipesAndVanillaRatings(GameTestHelper h) {
        var level = h.getLevel();
        var enchantments = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().toList();
        for (var item : EngineerEquipment.PIECES) {
            var id = item.getId();
            var recipe = (ShapedRecipe) level.getRecipeManager().byKey(id).orElseThrow().value();
            var entries = recipe.getIngredients().stream().map(i -> i.isEmpty() ? ItemStack.EMPTY : i.getItems()[0].copy()).toList();
            var input = CraftingInput.of(recipe.getWidth(), recipe.getHeight(), entries);
            var matches = level.getRecipeManager().getRecipesFor(RecipeType.CRAFTING, input, level);
            h.assertTrue(matches.size() == 1 && matches.getFirst().id().equals(id), "Ambiguous pattern for " + id);
            ItemStack piece = recipe.assemble(input, level.registryAccess());
            h.assertTrue(piece.is(item.get()) && cell(piece).getEnergyStored() == 0, "Crafted reserve " + id);
            String kind = id.getPath().substring("engineer_".length());
            for (int fe : List.of(0, 19, 20, 4000)) {
                cell(piece).receiveEnergy(fe - cell(piece).getEnergyStored(), false);
                var material = fe < 20 ? "iron_" : "netherite_";
                var reference = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(material + kind)).getDefaultInstance();
                h.assertTrue(piece.getAttributeModifiers().equals(reference.getAttributeModifiers()), "Attributes at " + fe + " for " + id);
                for (var block : List.of(Blocks.OBSIDIAN, Blocks.STONE, Blocks.OAK_LOG, Blocks.DIRT, Blocks.HAY_BLOCK, Blocks.COBWEB)) {
                    var state = block.defaultBlockState();
                    h.assertTrue(piece.getDestroySpeed(state) == reference.getDestroySpeed(state)
                            && piece.isCorrectToolForDrops(state) == reference.isCorrectToolForDrops(state), "Tool profile for " + block + " at " + fe);
                }
                if (fe == 4000) {
                    h.assertTrue(piece.isEnchantable() && piece.getEnchantmentValue() == reference.getEnchantmentValue(), "Enchantability " + id);
                    for (var enchant : enchantments)
                        h.assertTrue(piece.supportsEnchantment(enchant) == reference.supportsEnchantment(enchant)
                                && piece.isPrimaryItemFor(enchant) == reference.isPrimaryItemFor(enchant), "Enchantment " + enchant.key() + " for " + id);
                }
            }
            var copies = CraftingInput.of(2, 1, List.of(piece, piece.copy()));
            h.assertTrue(level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, copies, level).isEmpty(), "Copies combine " + id);
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void anvilBooksPreserveWearAndRejectCopyAndMaterialRepairs(GameTestHelper h) {
        var player = technician(h);
        var pick = EngineerEquipment.PIECES.getFirst().toStack();
        pick.set(ElectricalEquipment.CHARGE.get(), 321);
        pick.set(ElectricalEquipment.WEAR.get(), 101);
        var anvil = new AnvilMenu(1, player.getInventory());
        anvil.getSlot(0).set(pick);
        anvil.getSlot(1).set(pick.copy());
        h.assertTrue(anvil.getSlot(2).getItem().isEmpty(), "Anvil combined two drives");
        anvil.getSlot(1).set(new ItemStack(Items.NETHERITE_INGOT));
        h.assertTrue(anvil.getSlot(2).getItem().isEmpty(), "Material repaired drive wear");
        var grindstone = new GrindstoneMenu(2, player.getInventory());
        grindstone.getSlot(0).set(pick);
        grindstone.getSlot(1).set(pick.copy());
        h.assertTrue(grindstone.getSlot(2).getItem().isEmpty(), "Grindstone merged two drives");
        var silk = h.getLevel().registryAccess().holderOrThrow(Enchantments.SILK_TOUCH);
        anvil.getSlot(1).set(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(silk, 1)));
        var enchanted = anvil.getSlot(2).getItem().copy();
        h.assertTrue(enchanted.getEnchantmentLevel(silk) == 1 && EngineerEquipment.wear(enchanted) == 101
                && EngineerEquipment.charge(enchanted) == 321, "Book changed service condition");
        anvil.getSlot(0).set(enchanted);
        var fortune = h.getLevel().registryAccess().holderOrThrow(Enchantments.FORTUNE);
        anvil.getSlot(1).set(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(fortune, 1)));
        h.assertTrue(anvil.getSlot(2).getItem().isEmpty(), "Anvil ignored vanilla incompatibility");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void pressCountsAndDriveRejectsChargedCells(GameTestHelper h) {
        var level = h.getLevel();
        for (var fitting : List.of(ElectricalMaterials.CONTACT_STRIP, ElectricalMaterials.CERAMIC_INSULATOR)) {
            var plates = WorkshopMaterials.IRON_PRESSED_PLATE.toStack();
            var input = new ElectricPressRecipe.Input(plates, fitting.toStack());
            h.assertTrue(level.getRecipeManager().getRecipeFor(ElectricalMachines.PRESSING.get(), input, level).isEmpty(), "One plate made a two-plate fitting");
            plates.grow(1);
            var order = level.getRecipeManager().getRecipeFor(ElectricalMachines.PRESSING.get(), input, level).orElseThrow().value();
            var expected = fitting == ElectricalMaterials.CONTACT_STRIP ? EngineerEquipment.HEAD : EngineerEquipment.PANEL;
            h.assertTrue(order.inputCount() == 2 && order.energy() == 960 && order.result().is(expected.get()), "Wrong press job");
        }
        var drive = level.getRecipeManager().getAllRecipesFor(ProductionMachines.ASSEMBLY.get()).stream()
                .filter(r -> r.value().result().is(EngineerEquipment.DRIVE.get())).findFirst().orElseThrow().value();
        var cell = ElectricalEquipment.BATTERY_CELL.toStack();
        var wire = ElectricalMaterials.COPPER_WIRE.toStack(2);
        var input = CraftingInput.of(4, 1, List.of(ElectricalMaterials.ELECTRIC_MOTOR.toStack(), ElectricalMaterials.BASIC_CIRCUIT.toStack(), wire, cell));
        h.assertTrue(drive.matches(input, level) && drive.energy() == 1280, "Drive bill of materials");
        wire.shrink(1);
        h.assertFalse(drive.matches(input, level), "Missing second wire");
        wire.grow(1);
        cell(cell).receiveEnergy(1, false);
        h.assertFalse(drive.matches(input, level), "Drive consumed a charged cell");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void wearThresholdFloorAndOddOrbRepairs(GameTestHelper h) {
        var player = technician(h);
        var pick = EngineerEquipment.PIECES.getFirst().toStack();
        player.setItemSlot(EquipmentSlot.MAINHAND, pick);
        pick.set(ElectricalEquipment.WEAR.get(), 99);
        cell(pick).receiveEnergy(4000, false);
        EngineerEquipment.spend(pick, player);
        h.assertTrue(EngineerEquipment.wear(pick) == 100 && cell(pick).getMaxEnergyStored() == 3900
                && cell(pick).getEnergyStored() == 3900, "Threshold failed to clamp surplus charge");
        pick.enchant(h.getLevel().registryAccess().holderOrThrow(Enchantments.MENDING), 1);
        orb(player, 1);
        h.assertTrue(EngineerEquipment.wear(pick) == 98 && cell(pick).getMaxEnergyStored() == 4000
                && cell(pick).getEnergyStored() == 3900 && player.totalExperience == 0, "Orb failed across the first threshold");
        pick.set(ElectricalEquipment.WEAR.get(), 3);
        orb(player, 1);
        h.assertTrue(EngineerEquipment.wear(pick) == 1 && player.totalExperience == 0, "First fractional repair");
        orb(player, 4);
        h.assertTrue(EngineerEquipment.wear(pick) == 0 && player.totalExperience == 3, "Odd final wear consumed wrong XP");
        pick.set(ElectricalEquipment.WEAR.get(), 1999);
        pick.set(ElectricalEquipment.CHARGE.get(), 2100);
        EngineerEquipment.spend(pick, player);
        EngineerEquipment.spend(pick, player);
        h.assertTrue(EngineerEquipment.wear(pick) == 2000 && cell(pick).getEnergyStored() == 1980 && !pick.isEmpty(), "Capacity floor");
        pick.enchant(h.getLevel().registryAccess().holderOrThrow(Enchantments.UNBREAKING), 3);
        pick.set(ElectricalEquipment.WEAR.get(), 0);
        cell(pick).receiveEnergy(4000, false);
        for (int i = 0; i < 80; i++) EngineerEquipment.spend(pick, player);
        h.assertTrue(EngineerEquipment.wear(pick) < 80 && cell(pick).getEnergyStored() == 2400, "Unbreaking changed FE or failed to roll wear");
        h.succeed();
    }

    private static void orb(FakePlayer player, int value) {
        player.takeXpDelay = 0;
        new ExperienceOrb(player.level(), player.getX(), player.getY(), player.getZ(), value).playerTouch(player);
    }

    @GameTest(template = "empty")
    public static void worldActionsChargeOnceAfterSuccess(GameTestHelper h) {
        var level = h.getLevel();
        var player = technician(h);
        var pick = EngineerEquipment.PIECES.getFirst().toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, pick);
        BlockPos pos = h.absolutePos(new BlockPos(1, 2, 1));
        level.setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState());
        cell(pick).receiveEnergy(39, false);
        h.assertTrue(player.gameMode.destroyBlock(pos) && level.isEmptyBlock(pos), "Server failed to remove block");
        h.assertTrue(cell(pick).getEnergyStored() == 19 && EngineerEquipment.wear(pick) == 1, "Break cost");
        level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        player.gameMode.destroyBlock(pos);
        h.assertTrue(cell(pick).getEnergyStored() == 19 && EngineerEquipment.wear(pick) == 1, "Manual work consumed FE");
        var hoe = EngineerEquipment.PIECES.get(3).toStack();
        cell(hoe).receiveEnergy(60, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, hoe);
        level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        var use = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
        hoe.useOn(use);
        hoe.useOn(use);
        h.assertTrue(level.getBlockState(pos).is(Blocks.FARMLAND) && cell(hoe).getEnergyStored() == 40, "Successful then ineffective till");
        level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
        hoe.set(ElectricalEquipment.WEAR.get(), 0);
        java.util.function.Consumer<net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent> veto = event -> {
            if (pos.equals(event.getPos()) && event.getEntity() == player) event.setCanceled(true);
        };
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        bus.addListener(veto);
        try {
            hoe.useOn(use);
        } finally {
            bus.unregister(veto);
        }
        h.assertTrue(level.getBlockState(pos).is(Blocks.DIRT) && cell(hoe).getEnergyStored() == 40
                && EngineerEquipment.wear(hoe) == 0, "Veto left " + level.getBlockState(pos) + ", charge " + cell(hoe).getEnergyStored() + ", wear " + EngineerEquipment.wear(hoe));
        player.getAbilities().instabuild = true;
        level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
        hoe.useOn(use);
        h.assertTrue(cell(hoe).getEnergyStored() == 40 && EngineerEquipment.wear(hoe) == 0, "Creative till charged wear or FE");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void armorAndSwordSettleEachHitIndependently(GameTestHelper h) {
        var victim = h.spawn(EntityType.HUSK, new BlockPos(1, 2, 1));
        var slots = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
        for (int i = 0; i < slots.size(); i++) {
            var piece = EngineerEquipment.PIECES.get(5 + i).toStack();
            cell(piece).receiveEnergy(i == 0 ? 19 : 20, false);
            victim.setItemSlot(slots.get(i), piece);
        }
        victim.hurt(victim.damageSources().magic(), 1);
        h.assertTrue(cell(victim.getItemBySlot(EquipmentSlot.CHEST)).getEnergyStored() == 20, "Armor bypass cost");
        victim.invulnerableTime = 0;
        var attacker = technician(h);
        var sword = EngineerEquipment.PIECES.get(4).toStack();
        cell(sword).receiveEnergy(40, false);
        attacker.setItemInHand(InteractionHand.MAIN_HAND, sword);
        attacker.attack(victim);
        h.assertTrue(cell(sword).getEnergyStored() == 20 && EngineerEquipment.wear(sword) == 1, "Sword hit cost");
        for (var slot : slots) {
            var piece = victim.getItemBySlot(slot);
            boolean active = slot != EquipmentSlot.HEAD;
            h.assertTrue(cell(piece).getEnergyStored() == (active ? 0 : 19)
                    && EngineerEquipment.wear(piece) == (active ? 1 : 0), "Per-piece hit settlement " + slot);
        }
        attacker.attack(victim);
        h.assertTrue(cell(sword).getEnergyStored() == 20, "Invulnerable hit cost");
        h.assertTrue(attacker.getAttributeValue(Attributes.ATTACK_DAMAGE) == 8, "First hit did not sample charged sword");
        sword.set(ElectricalEquipment.CHARGE.get(), 19);
        attacker.attack(victim);
        h.assertTrue(attacker.getAttributeValue(Attributes.ATTACK_DAMAGE) == 6, "Same-tick sword retained powered damage");
        victim.invulnerableTime = 0;
        victim.hurt(victim.damageSources().cactus(), 1);
        h.assertTrue(victim.getAttributeValue(Attributes.ARMOR_TOUGHNESS) == 0, "Same-tick armor retained spent powered attributes");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void lastPlateRemovalRetiresModifiersBeforeNextHit(GameTestHelper h) {
        var target = h.spawn(EntityType.HUSK, new BlockPos(1, 2, 1));
        var chest = EngineerEquipment.PIECES.get(6).toStack();
        cell(chest).receiveEnergy(40, false);
        target.setItemSlot(EquipmentSlot.CHEST, chest);
        target.hurt(target.damageSources().cactus(), 1);
        h.assertTrue(target.getAttributeValue(Attributes.ARMOR_TOUGHNESS) == 3
                && EngineerEquipment.charge(chest) == 20, "First plate did not engage");
        target.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        target.invulnerableTime = 0;
        target.hurt(target.damageSources().cactus(), 1);
        h.assertTrue(target.getAttributeValue(Attributes.ARMOR_TOUGHNESS) == 0
                && EngineerEquipment.charge(chest) == 20, "Removed plate still engaged");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void allPiecesKeepComponentsAcrossTransferAndService(GameTestHelper h) {
        var registry = h.getLevel().registryAccess();
        var first = technician(h);
        var second = technician(h);
        for (var item : EngineerEquipment.PIECES) {
            var stack = item.toStack();
            var port = cell(stack);
            h.assertTrue(port.receiveEnergy(4000, true) == 4000 && port.getEnergyStored() == 0, "Simulation");
            port.receiveEnergy(4000, false);
            stack.set(ElectricalEquipment.WEAR.get(), 199);
            h.assertTrue(port.getEnergyStored() == 3900 && port.extractEnergy(10, false) == 0, "Stale FE view");
            stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Pit 7"));
            stack.enchant(registry.holderOrThrow(Enchantments.MENDING), 1);
            first.setItemInHand(InteractionHand.MAIN_HAND, stack);
            var serialized = first.getInventory().removeItemNoUpdate(first.getInventory().selected).save(registry);
            var handed = ItemStack.parse(registry, serialized).orElseThrow();
            second.setItemInHand(InteractionHand.MAIN_HAND, handed);
            h.assertTrue(first.getMainHandItem().isEmpty() && ItemStack.matches(handed, stack), "Transfer or save " + item);
            var expected = stack.copy();
            expected.set(ElectricalEquipment.CHARGE.get(), 3900);
            expected.set(ElectricalEquipment.WEAR.get(), 0);
            var fixed = EngineerEquipment.serviced(handed);
            h.assertTrue(ItemStack.matches(expected, fixed) && EngineerEquipment.serviced(fixed).isEmpty()
                    && EngineerEquipment.wear(handed) == 199, "Extra charge or lost components " + item);
            orb(second, 1);
            h.assertTrue(EngineerEquipment.wear(handed) == 197 && EngineerEquipment.charge(handed) == 3900
                    && second.totalExperience == 0, "Transferred Mending");
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void deathDropsKeepOnlySurvivingGear(GameTestHelper h) {
        var player = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "ShiftTech")) {
            void dropGear() { super.dropEquipment(); }
        };
        var boots = EngineerEquipment.PIECES.getLast().toStack();
        boots.set(ElectricalEquipment.WEAR.get(), 417);
        cell(boots).receiveEnergy(751, false);
        boots.enchant(h.getLevel().registryAccess().holderOrThrow(Enchantments.FEATHER_FALLING), 3);
        var copy = boots.copy();
        var tool = EngineerEquipment.PIECES.getFirst().toStack();
        tool.enchant(h.getLevel().registryAccess().holderOrThrow(Enchantments.VANISHING_CURSE), 1);
        player.setItemSlot(EquipmentSlot.FEET, boots);
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        var drops = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>();
        player.captureDrops(drops);
        player.dropGear();
        player.dropGear();
        player.captureDrops(null);
        h.assertTrue(player.getInventory().isEmpty() && drops.size() == 1
                && ItemStack.matches(drops.getFirst().getItem(), copy), "Lost, duplicated or retained cursed equipment");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void lastStrokeStripsAndPathsOnce(GameTestHelper h) {
        var player = technician(h);
        var pos = h.absolutePos(new BlockPos(1, 2, 1));
        for (int i = 1; i <= 2; i++) {
            var tool = EngineerEquipment.PIECES.get(i).toStack();
            player.setItemInHand(InteractionHand.OFF_HAND, tool);
            cell(tool).receiveEnergy(20, false);
            h.getLevel().setBlockAndUpdate(pos, (i == 1 ? Blocks.OAK_LOG : Blocks.DIRT).defaultBlockState());
            var use = new UseOnContext(player, InteractionHand.OFF_HAND,
                    new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
            tool.useOn(use);
            tool.useOn(use);
            h.assertTrue(h.getLevel().getBlockState(pos).is(i == 1 ? Blocks.STRIPPED_OAK_LOG : Blocks.DIRT_PATH)
                    && EngineerEquipment.charge(tool) == 0 && EngineerEquipment.wear(tool) == 1, "Last stroke " + i);
        }
        h.succeed();
    }
}
