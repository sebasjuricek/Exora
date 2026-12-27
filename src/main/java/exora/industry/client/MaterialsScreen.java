package exora.industry.client;

import static exora.materials.FoundryMaterials.*;
import static exora.materials.WorkshopMaterials.*;

import exora.core.Exora;
import exora.core.client.MachinePanel;
import exora.equipment.ElectricalEquipment;
import exora.industry.FieldWorks;
import exora.industry.FoundryMachines;
import exora.industry.MaterialOrders;
import exora.industry.MaterialOrders.Bill;
import exora.industry.ProductionRecipe.Part;
import exora.logistics.Handling;
import exora.materials.ElectricalMaterials;
import exora.materials.IndustrialBlocks;
import exora.materials.OreMaterials;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.lwjgl.glfw.GLFW;

/** Client-only reference. Nothing in this screen can select, reserve or move a real order. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class MaterialsScreen extends Screen {
    private static final KeyMapping KEY = new KeyMapping("key.exora.materials", GLFW.GLFW_KEY_J, "key.categories.exora");
    private static final int INK = 0xff101d22, PANEL = 0xff23363b, RIM = 0xff496268, PAPER = 0xfff6eed9,
            MUTED = 0xffbdd1cf, OCHRE = 0xffffbf64, GREEN = 0xff9ae3c5, TEAL = 0xff33635d;
    private static Component text(String key, Object... args) {
        return Component.translatable("materials.exora." + key, args);
    }

    @SubscribeEvent public static void register(RegisterKeyMappingsEvent event) { event.register(KEY); }

    @SubscribeEvent public static void controls(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof InventoryScreen screen) {
            event.addListener(Button.builder(text("short"), b -> open(screen))
                    .bounds(screen.getGuiLeft(), Math.max(0, screen.getGuiTop()-19), 96, 18)
                    .tooltip(Tooltip.create(text("hint", KEY.getTranslatedKeyMessage()))).build());
        }
    }

    @SubscribeEvent public static void key(ClientTickEvent.Post event) {
        while (KEY.consumeClick()) if (Minecraft.getInstance().screen == null) open(null);
    }

    @SubscribeEvent public static void hint(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        if (stack.isEmpty() || !Exora.MOD_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace())) return;
        if (isStock(stack)) {
            event.getToolTip().add(role(stack).copy().withStyle(ChatFormatting.GRAY));
            event.getToolTip().add(text("hint", KEY.getTranslatedKeyMessage()).copy().withStyle(ChatFormatting.GOLD));
        }
    }

    private static Component role(ItemStack stack) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!id.getNamespace().equals(Exora.MOD_ID)) return text("inspect");
        String key = "materials.exora.role." + id.getPath();
        return net.minecraft.client.resources.language.I18n.exists(key) ? Component.translatable(key) : text("inspect");
    }

    private static void open(Screen parent) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.player.containerMenu != mc.player.inventoryMenu) return;
        mc.setScreen(new MaterialsScreen(parent, mc.player.getMainHandItem()));
    }

    private static List<ItemStack> shelves() {
        List<ItemLike> items = List.of(STEEL_INGOT, FURNACE_SLAG, STEEL_ROD, DRIVEN_AXLE,
                STEEL_FRAME, LINEAR_ACTUATOR, CONTROL_ASSEMBLY, DRIVETRAIN_ASSEMBLY,
                IRON_METAL_BLANK, IRON_PRESSED_PLATE, COPPER_METAL_BLANK, COPPER_PRESSED_PLATE,
                WORKSHOP_SHAFT_ASSEMBLY, ElectricalMaterials.FORMED_CASE, IndustrialBlocks.IRON_CASING, IndustrialBlocks.METAL_GRATING,
                ElectricalMaterials.COPPER_WIRE, ElectricalMaterials.WOUND_COIL, ElectricalMaterials.ELECTRIC_MOTOR,
                ElectricalMaterials.BASIC_CIRCUIT, ElectricalMaterials.CONTROL_RELAY, ElectricalMaterials.INSULATED_CABLE,
                ElectricalMaterials.CONTACT_STRIP, ElectricalMaterials.ELECTRICAL_CONTACT,
                FoundryMachines.REFRACTORY_CASING, FoundryMachines.FUEL_HATCH, FoundryMachines.ITEM_PORT,
                FoundryMachines.FURNACE_CONTROLLER, FoundryMachines.POWER_LATHE, FoundryMachines.ASSEMBLY_BENCH,
                OreMaterials.AGGREGATE, IndustrialBlocks.INDUSTRIAL_FLOORING,
                Handling.BELT_CONVEYOR, Handling.FILTER_GATE, Handling.BUFFER_CRATE, Handling.INDUSTRIAL_CONTROLLER,
                FieldWorks.BEARING, FieldWorks.LINED, FieldWorks.CAN, ElectricalEquipment.PACK_II);
        return items.stream().map(ItemStack::new).toList();
    }

    private record Page(ItemStack stock, int shelf, boolean uses, int index) {}
    private final List<ItemStack> shelves = shelves();
    private final Screen parent;
    private final Deque<Page> history = new ArrayDeque<>();
    private java.util.Collection<RecipeHolder<?>> source;
    private List<Bill> catalog, uses, makes;
    private ItemStack stock;
    private int shelf, index, x, y;
    private boolean consumers;
    private Component shortage;

    private MaterialsScreen(Screen parent, ItemStack held) {
        super(text("title"));
        this.parent = parent;
        stock = held.isEmpty() ? shelves.getFirst() : held.copyWithCount(1);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { minecraft.setScreen(parent); }

    private List<Bill> orders() { return consumers ? uses : makes; }
    private Bill current() { return orders().isEmpty() ? null : orders().get(index); }

    private void refresh() {
        var recipes = minecraft.level.getRecipeManager().getRecipes();
        if (source != recipes) {
            source = recipes;
            catalog = MaterialOrders.catalog(minecraft.level);
            if (makes == null && shelves.stream().noneMatch(s -> s.is(stock.getItem()))
                    && catalog.stream().noneMatch(b -> b.uses(stock) || b.makes(stock))) stock = shelves.getFirst();
            index = 0;
            history.clear();
        }
        uses = catalog.stream().filter(b -> b.uses(stock)).toList();
        makes = catalog.stream().filter(b -> b.makes(stock)).toList();
        if (makes.isEmpty() && !uses.isEmpty()) consumers = true;
        else if (uses.isEmpty() && !makes.isEmpty()) consumers = false;
        index = Math.min(index, Math.max(0, orders().size()-1));
        checkBag();
    }

    private void checkBag() {
        var bill = current();
        var missing = bill == null ? null : bill.shortage(minecraft.player.getInventory().items);
        shortage = missing == null ? null : text("need", missing.missing(),
                sample(bill.parts().get(missing.slot()), false).getHoverName());
    }

    private void inspect(ItemStack stack) {
        if (stack.isEmpty() || ItemStack.isSameItemSameComponents(stack, stock)) return;
        if (history.size() == 32) history.removeLast();
        history.push(new Page(stock, shelf, consumers, index));
        stock = stack.copyWithCount(1);
        consumers = false;
        index = 0;
        for (int i = 0; i < shelves.size(); i++) if (shelves.get(i).is(stock.getItem())) shelf = i/8;
        rebuildWidgets();
    }

    private void back() {
        if (history.isEmpty()) { onClose(); return; }
        var last = history.pop();
        stock = last.stock;
        shelf = last.shelf;
        consumers = last.uses;
        index = last.index;
        rebuildWidgets();
    }

    @Override protected void init() {
        x = (width-312)/2;
        y = (height-230)/2;
        boolean first = makes == null;
        refresh();
        if (first) for (int i = 0; i < shelves.size(); i++) if (shelves.get(i).is(stock.getItem())) shelf = i/8;
        button(212, 5, 49, text("back"), this::back).active = !history.isEmpty();
        button(263, 5, 43, text("close"), this::onClose);
        button(7, 34, 22, Component.literal("<"), () -> group(-1));
        button(283, 34, 22, Component.literal(">"), () -> group(1));
        for (int i = 0; i < 8; i++) {
            var item = shelves.get(shelf*8+i);
            icon(33+31*i, 30, 28, item, item.getHoverName(), item.is(stock.getItem()), false, false);
        }
        button(8, 101, 90, text("make", makes.size()), () -> tab(false)).active = !makes.isEmpty();
        button(100, 101, 90, text("uses", uses.size()), () -> tab(true)).active = !uses.isEmpty();
        button(211, 101, 22, Component.literal("<"), () -> turn(-1)).active = orders().size() > 1;
        button(282, 101, 22, Component.literal(">"), () -> turn(1)).active = orders().size() > 1;
        Bill bill = current();
        if (bill == null) return;
        int cols = bill.columns();
        int rows = Math.ceilDiv(bill.parts().size(), cols);
        for (int i = 0; i < bill.parts().size(); i++) {
            var part = bill.parts().get(i);
            if (part.ingredient().isEmpty()) continue;
            var sample = sample(part, consumers);
            var hint = Component.empty().append(text("amount", part.count(), sample.getHoverName()));
            var alternatives = part.ingredient().getItems();
            if (!part.ingredient().isSimple()) hint.append("\n").append(text(
                    sample.is(ElectricalEquipment.PACK_II) ? "emptyPack" : "components"));
            if (alternatives.length > 1) {
                hint.append("\n").append(text("fits", alternatives.length));
                for (int j = 0; j < Math.min(6, alternatives.length); j++)
                    hint.append("\n").append(alternatives[j].getHoverName());
            } else if (alternatives.length == 1) hint.append("\n").append(text("single"));
            if (bill.station().is(FoundryMachines.FURNACE_CONTROLLER.asItem()))
                hint.append("\n").append(text("heat"+i));
            icon(57-cols*10+i%cols*20, 172-rows*10+i/cols*20, 20, sample, hint, false, true, alternatives.length > 1);
        }
        icon(118, 159, 26, bill.result(), bill.result().getHoverName(), true, true, false);
        if (!bill.secondary().isEmpty()) icon(146, 159, 26, bill.secondary(), bill.secondary().getHoverName(), false, true, false);
    }

    private ItemStack sample(Part part, boolean showSelected) {
        var ingredient = part.ingredient();
        if (showSelected && ingredient.test(stock)) return stock.copyWithCount(part.count());
        // Prefer a variant the player can actually supply, including split stacks in the hotbar.
        var candidates = MaterialOrders.matchingStacks(minecraft.player.getInventory().items, ingredient);
        var best = candidates.stream().max(java.util.Comparator.comparingInt(ItemStack::getCount));
        if (best.isPresent()) return best.get().copyWithCount(part.count());
        var examples = ingredient.getItems();
        return examples.length == 0 ? ItemStack.EMPTY : examples[0].copyWithCount(part.count());
    }

    private Button button(int u, int v, int w, Component label, Runnable action) {
        return addRenderableWidget(new Button(x+u, y+v, w, 17, label, b -> action.run(), narration -> narration.get()) {
            @Override protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
                int left = getX(), top = getY();
                boolean hot = active && isHoveredOrFocused();
                g.fill(left, top, left+w, top+17, !active ? INK : hot ? PAPER : RIM);
                g.fill(left+1, top+1, left+w-1, top+16, hot ? TEAL : INK);
                MachinePanel.reading(g, font, label, left+w/2, top+5, w-4, active ? PAPER : MUTED);
            }
        });
    }

    private void icon(int u, int v, int size, ItemStack item, Component hint, boolean selected, boolean count, boolean alternatives) {
        Button slot = new Button(x+u, y+v, size, size, item.getHoverName(), b -> inspect(item), narration -> narration.get()) {
            @Override protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
                int left = getX(), top = getY(), pad = (size-16)/2;
                g.fill(left, top, left+size, top+size, isHoveredOrFocused() ? PAPER : selected ? OCHRE : RIM);
                g.fill(left+1, top+1, left+size-1, top+size-1, selected ? 0xff705438 : INK);
                if (alternatives) {
                    g.fill(left, top, left+5, top+2, OCHRE);
                    g.fill(left, top+2, left+2, top+5, OCHRE);
                }
                if (item.isEmpty()) g.drawString(font, "?", left+pad+5, top+pad+4, OCHRE);
                else {
                    g.renderFakeItem(item, left+pad, top+pad);
                    if (count) g.renderItemDecorations(font, item, left+pad, top+pad);
                }
            }
        };
        slot.setTooltip(Tooltip.create(hint));
        addRenderableWidget(slot);
    }

    private void group(int direction) {
        int next = Math.floorMod(shelf+direction, shelves.size()/8);
        inspect(shelves.get(8*next));
    }

    private void tab(boolean usedBy) {
        consumers = usedBy;
        index = 0;
        rebuildWidgets();
    }

    private void turn(int delta) {
        if (orders().size() < 2) return;
        index = Math.floorMod(index+delta, orders().size());
        rebuildWidgets();
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT) {
            turn(key == GLFW.GLFW_KEY_LEFT ? -1 : 1);
            return true;
        }
        if (KEY.matches(key, scan)) { onClose(); return true; }
        if (key == GLFW.GLFW_KEY_BACKSPACE) { back(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override public void tick() {
        if (minecraft.level == null || minecraft.player == null) { minecraft.setScreen(null); return; }
        if (source != minecraft.level.getRecipeManager().getRecipes()) rebuildWidgets();
        else if (current() != null && minecraft.level.getGameTime() % 10 == 0)
            checkBag();
    }

    private void line(GuiGraphics g, Component c, int center, int v, int span, int color) {
        MachinePanel.reading(g, font, c, x+center, y+v, span, color);
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {}

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        super.renderBackground(g, mx, my, partial);
        g.fill(x, y, x+312, y+230, INK);
        g.fill(x+1, y+1, x+311, y+229, RIM);
        g.fill(x+2, y+2, x+310, y+228, PANEL);
        g.fill(x+4, y+4, x+208, y+23, TEAL);
        g.fill(x+4, y+4, x+8, y+23, OCHRE);
        line(g, title, 57, 10, 93, PAPER);
        line(g, text("shelf"+shelf), 155, 10, 97, GREEN);
        g.fill(x+8, y+62, x+304, y+97, INK);
        g.pose().pushPose();
        g.pose().translate(x+12, y+63, 0);
        g.pose().scale(2, 2, 1);
        g.renderFakeItem(stock, 0, 0);
        g.pose().popPose();
        g.drawString(font, font.substrByWidth(stock.getHoverName(), 249).getString(), x+50, y+69, PAPER, false);
        var description = role(stock);
        line(g, description, 50 + Math.min(font.width(description), 249)/2, 83, 249, MUTED);
        int u = consumers ? 100 : 8;
        g.fill(x+u, y+118, x+u+90, y+120, OCHRE);
        line(g, Component.literal((orders().isEmpty() ? 0 : index+1)+" / "+orders().size()), 257, 106, 44, PAPER);
        g.fill(x+8, y+124, x+304, y+205, INK);
        var bill = current();
        if (bill == null) line(g, text("none"), 156, 155, 282, PAPER);
        else {
            g.fill(x+8, y+124, x+304, y+141, TEAL);
            g.renderFakeItem(bill.station(), x+10, y+124);
            line(g, bill.station().getHoverName(), 99, 129, 140, PAPER);
            var cost = bill.energy() != 0 ? Component.literal(MachinePanel.number(bill.energy())+" FE")
                    : bill.strokes() > 0 ? text("strokes", bill.strokes()) : text("batch");
            line(g, cost, 239, 129, 113, GREEN);
            if (bill.fluid() != null && bill.parts().isEmpty()) {
                line(g, Component.translatable("fluid_type.exora."+bill.fluid().id), 56, 160, 88, MUTED);
                line(g, Component.literal(bill.millibuckets()+" mB"), 56, 174, 85, PAPER);
            }
            line(g, Component.literal("→"), 106, 168, 13, OCHRE);
            line(g, text("amount", bill.result().getCount(), bill.result().getHoverName()), 238, 158, 122, PAPER);
            boolean furnace = bill.station().is(FoundryMachines.FURNACE_CONTROLLER.asItem());
            var note = furnace && !bill.secondary().isEmpty() ? text("port")
                    : !bill.secondary().isEmpty() ? bill.secondary().getHoverName()
                    : bill.fluid()!=null && !bill.parts().isEmpty() ? Component.literal("+ "+bill.millibuckets()+" mB ")
                            .append(Component.translatable("fluid_type.exora."+bill.fluid().id))
                    : bill.parts().stream().anyMatch(p -> p.ingredient().getItems().length > 1) ? text("choices")
                    : text("trace");
            line(g, note, 238, 176, 122, MUTED);
            var message = shortage == null ? text(bill.fluid() == null ? "ready" : "tank")
                    : shortage;
            g.fill(x+8, y+208, x+304, y+224, shortage == null ? TEAL : 0xff583c2d);
            line(g, message, 156, 212, 286, shortage == null ? GREEN : OCHRE);
        }
        super.render(g, mx, my, partial);
    }
}
