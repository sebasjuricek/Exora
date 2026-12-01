package exora.science;

import exora.core.Exora;
import exora.core.WorkshopProgress;
import exora.core.WorkshopProgress.Stage;
import exora.industry.PlatePressedEvent;
import exora.industry.CircuitProductionEvent;
import exora.materials.WorkshopMaterials;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WorkshopResearch {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Exora.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Exora.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Exora.MOD_ID);
    public static final DeferredBlock<ResearchBenchBlock> BENCH = BLOCKS.register("research_bench",
            () -> new ResearchBenchBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredHolder<MenuType<?>, MenuType<ResearchBenchMenu>> MENU = MENUS.register("research_bench",
            () -> new MenuType<>(ResearchBenchMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private static final List<ResourceLocation> GRANTS = List.of(
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "mechanical_press"),
            ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "workshop_shaft_assembly"));
    private static final List<ResourceLocation> ELECTRICAL_GRANTS = List.of("copper_wire", "insulated_cable", "fired_ceramic_tile",
            "mechanical_dynamo", "low_voltage_cable", "power_meter", "circuit_bench").stream()
            .map(path -> ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, path)).toList();

    private WorkshopResearch() {}

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(BENCH);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        MENUS.register(bus);
        NeoForge.EVENT_BUS.addListener(WorkshopResearch::platePressed);
        NeoForge.EVENT_BUS.addListener(WorkshopResearch::circuitProduced);
        NeoForge.EVENT_BUS.addListener(WorkshopResearch::syncRecipeBook);
    }

    public static boolean requiresOperator(ResourceLocation recipe) { return GRANTS.contains(recipe) || ELECTRICAL_GRANTS.contains(recipe); }

    public static boolean mayCraft(ServerPlayer player, ResourceLocation recipe) {
        if (!requiresOperator(recipe)) return true;
        var stage = WorkshopProgress.get(player.serverLevel()).stage(player.getUUID());
        return stage.includes(ELECTRICAL_GRANTS.contains(recipe) ? Stage.ELECTRICAL_FUNDAMENTALS : Stage.MECHANICAL_WORKING);
    }

    private static void circuitProduced(CircuitProductionEvent event) {
        WorkshopProgress.get(event.level()).advance(event.operator(), Stage.METERED_CIRCUIT);
    }

    private static void platePressed(PlatePressedEvent event) {
        WorkshopProgress.get(event.level()).advance(event.operator(), Stage.POWERED_PRESSING);
    }

    static boolean shapedBlank(ServerPlayer player) {
        var stats = player.getStats();
        return stats.getValue(Stats.ITEM_CRAFTED, WorkshopMaterials.IRON_METAL_BLANK.get()) > 0
                || stats.getValue(Stats.ITEM_CRAFTED, WorkshopMaterials.COPPER_METAL_BLANK.get()) > 0;
    }

    static ItemStack carried(ServerPlayer player, Item item) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(item)) return stack;
        }
        return ItemStack.EMPTY;
    }

    static void grantRecipes(ServerPlayer player) {
        player.awardRecipesByKey(GRANTS);
    }

    static void grantElectricalRecipes(ServerPlayer player) {
        player.awardRecipesByKey(ELECTRICAL_GRANTS);
    }

    private static void syncRecipeBook(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (WorkshopProgress.get(player.serverLevel()).stage(player.getUUID()).includes(Stage.MECHANICAL_WORKING)) {
            grantRecipes(player);
        } else {
            // A P2 player may already have discovered the press by picking up iron.
            var recipes = player.serverLevel().getRecipeManager();
            player.resetRecipes(GRANTS.stream().flatMap(id -> recipes.byKey(id).stream()).toList());
        }
        if (WorkshopProgress.get(player.serverLevel()).stage(player.getUUID()).includes(Stage.ELECTRICAL_FUNDAMENTALS))
            grantElectricalRecipes(player);
    }
}
