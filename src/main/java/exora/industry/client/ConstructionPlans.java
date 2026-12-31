package exora.industry.client;

import static exora.industry.FurnacePlan.*;
import static exora.industry.FurnacePlan.Fault.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

import exora.core.Exora;
import exora.core.client.MachinePanel;
import exora.equipment.ConstructionSetter;
import exora.equipment.ElectricalEquipment;
import exora.industry.FoundryEntity;
import exora.industry.FoundryKind;
import exora.industry.Hearth;
import exora.industry.FurnacePlan;
import exora.industry.SetterActions;
import java.util.UUID;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Local inspection only. A drawing does not reserve stock or keep a chunk or work loop alive. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class ConstructionPlans {
    private static final KeyMapping KEY = new KeyMapping("key.exora.plans", GLFW.GLFW_KEY_K, "key.categories.exora");
    private static Player viewer;
    private static net.minecraft.client.multiplayer.ClientLevel world;
    private static UUID nonce;
    private static boolean stopped;
    private static int slot = -1;
    static Drawing pinned;

    static Component label(String key, Object... args) { return Component.translatable("plan.exora." + key, args); }

    static final class Drawing {
        final FurnacePlan plan;
        final int view;
        final Fault[] faults = new Fault[SIZE+1];
        int next;
        boolean unknown;

        Drawing(FurnacePlan plan, int view) {
            this.plan = plan;
            this.view = view;
            refresh();
        }

        int layerFilter() { return view == 1 || view == 2 ? view : 0; }
        boolean visible(int id) {
            return includes(layerFilter(), id) && (view != 3 || id <= 6 || layer(id) == 1 || next == id)
                    && (view != 4 || faults[id] != READY);
        }

        void refresh() {
            var level = Minecraft.getInstance().level;
            int conflicts = plan.conflicts(level);
            next = 0;
            unknown = false;
            for (int id : ORDER) {
                faults[id] = (conflicts & (1 << id)) != 0 ? CONFLICT : plan.inspect(level, id);
                if (faults[id] == UNKNOWN) unknown = true;
                if (next == 0 && includes(layerFilter(), id) && faults[id] != READY) next = id;
            }
        }

        Component heading() {
            return label("heading", label(plan.slag() ? "slag" : "basic"), label(plan.front().getName()), label("view" + view));
        }
    }

    @SubscribeEvent public static void key(RegisterKeyMappingsEvent event) { event.register(KEY); }

    @SubscribeEvent public static void layerRegister(RegisterGuiLayersEvent event) {
        event.registerAbove(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "plan"), ConstructionPlans::receipt);
    }

    @SubscribeEvent public static void controls(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof InventoryScreen screen) {
            event.addListener(Button.builder(label("plans"), b -> open(false))
                    .bounds(screen.getGuiLeft()+112, Math.max(0, screen.getGuiTop()-19), 64, 18).build());
        } else if (event.getScreen() instanceof FoundryScreen screen && screen.kind() == FoundryKind.FURNACE) {
            event.addListener(Button.builder(label("plans"), b -> open(true))
                    .bounds(screen.getGuiLeft()+130, Math.max(0, screen.getGuiTop()-18), 64, 18).build());
        }
    }

    static FurnacePlan target() {
        var mc = Minecraft.getInstance();
        var front = mc.player.getDirection().getOpposite();
        BlockPos anchor = mc.player.blockPosition().relative(front.getOpposite(), 3);
        if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            var pos = hit.getBlockPos();
            var state = mc.level.getBlockState(pos);
            if (state.is(Part.CONTROL.block())) {
                var basic = new FurnacePlan(pos, state.getValue(HORIZONTAL_FACING), false);
                var top = loaded(mc.level, basic.pos(SLAG));
                boolean bound = mc.level.getBlockEntity(pos) instanceof FoundryEntity controller
                        && (controller.hearth() & Hearth.BOUND) != 0;
                return new FurnacePlan(pos, basic.front(), bound || top != null && top.is(Part.PORT.block()));
            }
            anchor = pos.relative(hit.getDirection());
        }
        return new FurnacePlan(anchor, front, false);
    }

    public static void open(boolean retarget) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        // The operator can have opened any fitting and may no longer be aiming at the wall.
        var site = mc.screen instanceof FoundryScreen panel ? panel.installation() : null;
        var drawing = site != null ? new Drawing(site, 0) : pinned == null || retarget ? new Drawing(target(), 0) : pinned;
        if (mc.player.containerMenu != mc.player.inventoryMenu) mc.player.closeContainer();
        mc.setScreen(new PlanScreen(drawing));
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level != world || mc.player != viewer || viewer == null || !viewer.isAlive()) {
            world = mc.level;
            viewer = mc.player;
            pinned = null;
            nonce = null;
            stopped = true;
        }
        var grant = SetterActions.takeGrant();
        if (grant != null) {
            nonce = grant.nonce();
            if (grant.stop()) stopped = true;
        }
        while (KEY.consumeClick()) if (mc.screen == null) open(false);
        if (viewer == null) return;
        if (!mc.options.keyUse.isDown()) {
            stopped = false;
            slot = -1;
        } else if (mc.screen != null || !mc.isWindowActive() || (slot >= 0 && slot != viewer.getInventory().selected)) {
            stopped = true;
        }
        if (pinned != null && mc.level != null && mc.screen == null && mc.level.getGameTime() % 3 == 0) pinned.refresh();
    }

    /** Vanilla Use repeats while held. Only a fresh grant can advance a cell. */
    @SubscribeEvent public static void use(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND || viewer == null
                || !viewer.getMainHandItem().is(ElectricalEquipment.SETTER.get())) return;
        event.setCanceled(true);
        event.setSwingHand(false);
        if (stopped || slot >= 0 && slot != viewer.getInventory().selected) return;
        if (pinned == null) {
            open(false);
            return;
        }
        slot = viewer.getInventory().selected;
        stroke(viewer.isShiftKeyDown());
    }

    static void stroke(boolean align) {
        if (pinned == null || nonce == null || viewer == null || !viewer.isAlive()
                || viewer.getCooldowns().isOnCooldown(ElectricalEquipment.SETTER.get())) return;
        pinned.refresh();
        var plan = pinned.plan;
        if (pinned.next == 0 || pinned.unknown) {
            viewer.displayClientMessage(SetterActions.explain(pinned.unknown ? UNKNOWN : COMPLETE), true);
            stopped = true;
            return;
        }
        PacketDistributor.sendToServer(new SetterActions.Step(nonce, REVISION, viewer.level().dimension().location(),
                plan.anchor(), plan.front().get2DDataValue(), plan.slag(), pinned.layerFilter(), pinned.next, align,
                ConstructionSetter.charge(viewer.getMainHandItem())));
        nonce = null;
    }

    private static void receipt(GuiGraphics g, DeltaTracker time) {
        var mc = Minecraft.getInstance();
        if (pinned == null || viewer == null || mc.options.hideGui || mc.screen != null || mc.getDebugOverlay().showDebugScreen()) return;
        int id = pinned.next;
        var tool = viewer.getMainHandItem();
        boolean setting = tool.is(ElectricalEquipment.SETTER.get());
        int fe = ConstructionSetter.charge(tool);
        var fault = pinned.unknown ? UNKNOWN : id == 0 ? COMPLETE : pinned.faults[id];
        int color = PlanScreen.color(fault);
        g.fill(6,6,193,setting ? 60 : 48,0xe817252a);
        g.fill(6,6,193,19,0xff30504c);
        g.fill(6,6,9,setting ? 60 : 48,color);
        MachinePanel.reading(g, mc.font, pinned.heading(), 101,9,174,MachinePanel.CREAM);
        if (id > 0) {
            var part = pinned.plan.part(id);
            g.renderItem(part.item(),12,23);
            MachinePanel.reading(g, mc.font, label("next",id,layer(id),part.item().getHoverName(),part.inventory(viewer)),
                    109,22,155,0xffeeeeee);
        } else MachinePanel.reading(g, mc.font, label("reopen", KEY.getTranslatedKeyMessage()),101,22,175,MachinePanel.CREAM);
        MachinePanel.reading(g,mc.font,SetterActions.explain(fault),106,35,162,color);
        if (setting) MachinePanel.reading(g,mc.font,label("work",fe,fe/ConstructionSetter.PLACE,viewer.isShiftKeyDown()
                ? label("align",ConstructionSetter.ALIGN) : label("fit",ConstructionSetter.PLACE)),101,48,176,0xffecc58a);
    }

    private ConstructionPlans() {}
}
