package exora.equipment;

import exora.energy.ElectricalSound;
import exora.worlds.Reserves;
import exora.worlds.Reserves.Site;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionResult;

public final class ScannerItem extends Item {
    public static final int CAPACITY = 4000;
    public static final int SCAN = 40;
    public static final int SAMPLE = 160;
    private static final String[] COMPASS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

    ScannerItem() { super(new Item.Properties().stacksTo(1).component(ElectricalEquipment.CHARGE.get(), 0)); }

    public static CompoundTag data(ItemStack s) {
        return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }
    public static int charge(ItemStack s) { return Math.clamp(s.getOrDefault(ElectricalEquipment.CHARGE.get(), 0), 0, CAPACITY); }
    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }
    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(charge(stack) * 13f / CAPACITY);
    }
    @Override
    public int getBarColor(ItemStack stack) {
        return charge(stack) < SCAN ? 0xd3563a : charge(stack) < SAMPLE ? 0xf2b950 : 0x62d8af;
    }

    private static int selected(CompoundTag data) {
        int mode = data.getInt("mode");
        return mode >= 0 && mode < 5 ? mode : 0;
    }

    // Ready time changes after every sample. Compare only the stable discovery fields.
    static Site resolve(Reserves reserves, CompoundTag data) {
        var tag = data.getCompound("pin");
        if (!tag.contains("x") || !tag.contains("z")) return null;
        var pin = Site.read(tag);
        var site = reserves.known(pin.key());
        return site != null && site.x() == pin.x() && site.z() == pin.z()
                && site.revision() == pin.revision() && site.grade() == pin.grade()
                && site.fallback() == pin.fallback() ? site : null;
    }

    private static Component mode(int m) { return Component.translatable("survey.exora.mode." + m); }
    private static Component grade(int g) { return Component.translatable("survey.exora.grade." + g); }
    public static int bearing(BlockPos from, Site site) {
        return Math.floorMod(
                (int) Math.round(4 * Math.atan2(site.x() - from.getX(), from.getZ() - site.z()) / Math.PI), 8);
    }
    public static Component pin(Site s) {
        return Component.translatable("survey.exora.pin", s.key().id(), s.x(), s.z(), grade(s.grade()));
    }
    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        var n = data(s);
        lines.add(Component.translatable("survey.exora.charge", charge(s), mode(selected(n)))
                .withStyle(charge(s) < SCAN ? ChatFormatting.YELLOW : ChatFormatting.GOLD));
        if (n.contains("reading"))
            lines.add(Component.translatable("survey.exora.last", n.getString("band"), grade(n.getInt("grade")))
                    .withStyle(ChatFormatting.GRAY));
        if (n.contains("pin")) {
            Site retained = Site.read(n.getCompound("pin"));
            lines.add(Component.translatable("survey.exora.saved", pin(retained)).withStyle(ChatFormatting.AQUA));
            if (retained.key().mineral())
                lines.add(Component.translatable("survey.exora.sample").withStyle(ChatFormatting.GRAY));
        }
        lines.add(Component.translatable("survey.exora.help").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (world instanceof ServerLevel level && !player.isSpectator() && stack.is(this) && stack.getCount() == 1) {
            var n = data(stack);
            int m = selected(n);
            if (player.isShiftKeyDown()) {
                m = (m + 1) % 5;
                n.putInt("mode", m);
                stack.set(DataComponents.CUSTOM_DATA, CustomData.of(n));
                player.displayClientMessage(mode(m), true);
            } else if (!player.getCooldowns().isOnCooldown(this)) {
                scan(level, player, stack, n, m);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, world.isClientSide);
    }

    private void scan(ServerLevel level, Player player, ItemStack stack, CompoundTag n, int mode) {
        var data = Reserves.of(level);
        var pos = player.blockPosition();
        if (!data.enabled(level, mode >= 3) || charge(stack) < SCAN) {
            player.displayClientMessage(Component.translatable(charge(stack) < SCAN
                    ? "survey.exora.low" : "survey.exora.offline"), true);
            return;
        }
        var choices = data.survey(level, pos, mode >= 3);
        int index = 0;
        if (mode == 2) {
            var saved = resolve(data, n);
            if (saved == null || saved.key().mineral()) {
                player.displayClientMessage(Component.translatable("survey.exora.need_oil"), true);
                return;
            }
            choices.removeIf(s -> !s.key().equals(saved.key().pair()));
        } else if (mode == 1 || mode == 4) {
            index = 1;
            for (int i = 0; i < choices.size(); i++)
                if (choices.get(i).key().id().equals(n.getString("last"))) index = (i + 1) % choices.size();
        }
        player.getCooldowns().addCooldown(this, 20);
        if (index >= choices.size()) {
            player.displayClientMessage(Component.translatable("survey.exora.none"), true);
            return;
        }
        Site s = choices.get(index);
        int distance = (int) Math.ceil(s.distance(pos));
        int bearing = bearing(pos, s);
        String band = COMPASS[bearing] + " "
                + (distance <= 48                 ? "0–48"
                                : distance <= 128 ? "49–128"
                                : distance <= 256 ? "129–256"
                                : distance <= 400 ? "257–400"
                                                  : "401–608");
        if (distance == 0) band = "0";
        boolean pinned = distance <= 48;
        if (pinned) n.put("pin", data.remember(s).tag());
        n.putString("last", s.key().id());
        n.putInt("previous", n.getInt("reading"));
        n.putLong("scanned", level.getGameTime());
        n.putInt("reading", bearing);
        n.putInt("grade", s.grade());
        n.putString("band", band);
        n.putBoolean("sight", pinned);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(n));
        stack.set(ElectricalEquipment.CHARGE.get(), charge(stack) - SCAN);
        if (pinned) player.displayClientMessage(pin(s), false);
        level.playSound(null, pos, (pinned ? ElectricalSound.LOCK : ElectricalSound.SWEEP).get(),
                SoundSource.PLAYERS, .45f, 1);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (player.isShiftKeyDown() && data(context.getItemInHand()).getCompound("pin").getBoolean("mineral")) {
            if (context.getLevel() instanceof ServerLevel level)
                sample(level, player, context.getItemInHand(), context.getClickedPos());
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        return use(context.getLevel(), player, context.getHand()).getResult();
    }

    static boolean sample(ServerLevel level, Player player, ItemStack scanner, BlockPos target) {
        if (player.level() != level || player.isSpectator() || !player.mayBuild() || !scanner.is(SurveyKit.SCANNER.get())
                || scanner.getCount() != 1 || scanner != player.getMainHandItem() && scanner != player.getOffhandItem()
                || !level.isInWorldBounds(target) || !level.getWorldBorder().isWithinBounds(target)
                || !level.hasChunkAt(target) || !player.canInteractWithBlock(target, 0)
                || !level.mayInteract(player, target)) return false;

        var reserves = Reserves.of(level);
        var site = resolve(reserves, data(scanner));
        if (!reserves.enabled(level, true)) return reject(player, "offline");
        if (site == null || !site.key().mineral()) return reject(player, "rescan");
        if (site.distance(target) != 0) return reject(player, "column", site.x(), site.z());
        if (charge(scanner) < SAMPLE) return reject(player, "power", SAMPLE - charge(scanner));
        var inventory = player.getInventory();
        int slot = inventory.findSlotMatchingItem(new ItemStack(SurveyKit.CANISTER.get()));
        if (slot < 0 || inventory.getItem(slot).getCount() != 1) return reject(player, "canister");
        ItemStack hammer = ItemStack.EMPTY;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var held = inventory.getItem(i);
            if (held.is(WorkshopEquipment.WORKSHOP_HAMMER.get()) && held.getCount() == 1) {
                hammer = held;
                break;
            }
        }
        if (hammer.isEmpty()) return reject(player, "hammer");
        long now = level.getGameTime();
        if (!reserves.sample(site, now)) return reject(player, "recover", Math.max(1, site.ready() - now));
        inventory.setItem(slot, new ItemStack(SurveyKit.SAMPLE.get()));
        if (hammer.isDamageableItem()) {
            if (hammer.getDamageValue() + 1 >= hammer.getMaxDamage()) hammer.shrink(1);
            else hammer.setDamageValue(hammer.getDamageValue() + 1);
        }
        scanner.set(ElectricalEquipment.CHARGE.get(), charge(scanner) - SAMPLE);
        player.displayClientMessage(Component.translatable("survey.exora.sealed", charge(scanner)), true);
        level.playSound(null, target, ElectricalSound.SAMPLE.get(), SoundSource.PLAYERS, .5f, 1);
        return true;
    }

    private static boolean reject(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("survey.exora." + key, args).withStyle(ChatFormatting.YELLOW), true);
        return false;
    }
}
