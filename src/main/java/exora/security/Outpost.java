package exora.security;

import static exora.core.StationBlock.Kind.*;
import exora.core.*;
import exora.robotics.Scout;
import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockState;

public final class Outpost extends Station {
    private boolean team, armed, broad;
    private int ammo, cooldown, open;
    private UUID scout, tracking;
    private BlockPos lastContact;

    public Outpost(BlockPos pos, BlockState state) { super(Stations.SECURITY.get(), pos, state); }

    public boolean authorized(Player p) {
        if (owns(p) || p.hasPermissions(2)) return true;
        if (kind != SECURITY_GATE || !team || owner == null) return false;
        Player manager = level.getServer().getPlayerList().getPlayer(owner);
        return manager != null && manager.isAlliedTo(p);
    }

    @Override public void use(Player p, ItemStack hand) {
        if (!accessible(p) || !authorized(p)) { tell(p, "locked"); return; }
        var world = (ServerLevel) level;
        boolean command = p.isShiftKeyDown() && hand.isEmpty() && (owns(p) || p.hasPermissions(2));
        switch (kind) {
            case SECURITY_GATE -> {
                if (command) {
                    team = !team;
                    tell(p, team ? "team" : "private");
                } else {
                    open = 6;
                    light(true);
                    sound(SoundEvents.IRON_DOOR_OPEN);
                }
            }
            case WATCH_POST -> {
                if (command) broad = !broad;
                report(p);
            }
            case PULSE_SENTRY -> {
                if (!DefensePolicy.enabled(world)) { tell(p, "peace"); return; }
                if (hand.is(Stations.PULSE.get())) {
                    int n = Math.min(64-ammo, hand.getCount());
                    ammo += n;
                    hand.shrink(n);
                } else if (hand.is(Items.REDSTONE)) broad = !broad;
                else if (command) armed = !armed;
                report(p);
            }
            case COMMAND_POST -> coordinate(world, p, command);
            case PATROL_DOCK -> {
                if (scout == null) {
                    scout = Scout.launch(this, p);
                } else if (world.getEntity(scout) instanceof Scout unit) {
                    unit.recall();
                    tell(p, "recall");
                } else tell(p, "away");
            }
            default -> {}
        }
        setChanged();
    }

    private void report(Player p) {
        p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("station.exora.report",
                getBlockState().getBlock().getName(), power.getEnergyStored(), ammo,
                net.minecraft.network.chat.Component.translatable("station.exora." + (armed ? "armed" : "safe")),
                broad ? "Z+S" : "Z", lastContact == null ? "—" : lastContact.toShortString()));
    }

    private void coordinate(ServerLevel world, Player p, boolean standDown) {
        if (power.getEnergyStored() < 4) { tell(p, "offline"); return; }
        for (var dir : Direction.values()) {
            var pos = worldPosition.relative(dir);
            if (!permitted(world, pos, p) || !(world.getBlockEntity(pos) instanceof Outpost peer)
                    || owner == null || !owner.equals(peer.owner) || !peer.authorized(p)) continue;
            if (standDown) {
                peer.armed = false;
                peer.tracking = null;
                if (peer.scout != null && world.getEntity(peer.scout) instanceof Scout rover) rover.recall();
                peer.setChanged();
            }
            peer.report(p);
        }
        power.spend(4);
        tell(p, standDown ? "standdown" : "reported");
    }

    @Override public void pulse(ServerLevel world) {
        if (kind == SECURITY_GATE) {
            if (open > 0) { open--; setChanged(); }
            light(open > 0);
            return;
        }
        if (kind == PATROL_DOCK || kind == COMMAND_POST) { light(power.getEnergyStored() >= 4); return; }
        monitor(world, owner == null ? null : world.getServer().getPlayerList().getPlayer(owner));
    }

    void monitor(ServerLevel world, Player manager) {
        boolean sentry = kind == PULSE_SENTRY;
        if (sentry && !DefensePolicy.enabled(world)) {
            if (armed) { armed = false; setChanged(); }
            tracking = null;
            light(false);
            return;
        }
        if (cooldown > 0) { cooldown--; setChanged(); light(false); return; }
        if (manager == null || !owns(manager) || !permitted(world, worldPosition, manager)
                || power.getEnergyStored() < (sentry ? 120 : 2) || sentry && (!armed || ammo == 0
                || LoadedBlocks.hasNeighborSignal(world, worldPosition))) {
            tracking = null;
            light(false);
            return;
        }
        var mob = DefensePolicy.detect(world, manager, worldPosition, broad, sentry ? 7 : 10);
        if (!sentry) power.spend(2);
        if (mob == null) {
            tracking = null;
            light(false);
            return;
        }
        lastContact = mob.blockPosition();
        setChanged();
        if (!sentry) {
            if (!getBlockState().getValue(StationBlock.LIT)) sound(SoundEvents.NOTE_BLOCK_BELL.value());
        } else if (mob.getUUID().equals(tracking)) {
            if (DefensePolicy.pulse(world, worldPosition, manager, mob)) {
                ammo--;
                power.spend(120);
                cooldown = 3;
                sound(SoundEvents.AMETHYST_CLUSTER_BREAK);
            }
            tracking = null;
        } else tracking = mob.getUUID();
        light(true);
    }

    @Override protected int reservedRoom() { return scout == null ? 0 : 240; }

    public boolean assigned(UUID id) { return id.equals(scout); }

    public void returned(UUID id, int remaining, BlockPos contact) {
        if (!assigned(id)) return;
        scout = null;
        power.addGenerated(remaining);
        lastContact = contact;
        setChanged();
        sound(SoundEvents.IRON_TRAPDOOR_CLOSE);
    }

    private void sound(SoundEvent event) { level.playSound(null, worldPosition, event, SoundSource.BLOCKS, .65f, .92f); }

    @Override public void dismantle() {
        if (ammo > 0) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                new ItemStack(Stations.PULSE.get(), ammo));
        ammo = 0;
    }

    @Override protected void saveAdditional(CompoundTag n, HolderLookup.Provider lookup) {
        super.saveAdditional(n, lookup);
        n.putBoolean("Team", team);
        n.putBoolean("Armed", armed);
        n.putBoolean("Broad", broad);
        n.putInt("Ammo", ammo);
        n.putInt("Cool", cooldown);
        if (scout != null) n.putUUID("Scout", scout);
        if (lastContact != null) n.putLong("Contact", lastContact.asLong());
    }

    @Override protected void loadAdditional(CompoundTag n, HolderLookup.Provider lookup) {
        super.loadAdditional(n, lookup);
        team = n.getBoolean("Team");
        armed = n.getBoolean("Armed");
        broad = n.getBoolean("Broad");
        ammo = Math.clamp(n.getInt("Ammo"), 0, 64);
        cooldown = Math.clamp(n.getInt("Cool"), 0, 3);
        scout = n.hasUUID("Scout") ? n.getUUID("Scout") : null;
        lastContact = n.contains("Contact") ? BlockPos.of(n.getLong("Contact")) : null;
        open = 0;
        tracking = null;
    }
}
