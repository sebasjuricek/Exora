package exora.security;

import static exora.computing.FactoryTest.place;
import static exora.core.StationBlock.Kind.*;
import exora.core.*;
import exora.robotics.Scout;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class OutpostTest {
    @GameTest(template="empty")
    public static void privateGateAndPatrolRecall(GameTestHelper h) {
        var world = h.getLevel();
        var pos = h.absolutePos(new BlockPos(3,2,3));
        var p = h.makeMockPlayer(GameType.SURVIVAL);
        var stranger = h.makeMockPlayer(GameType.SURVIVAL);
        p.setPos(pos.getCenter());
        stranger.setPos(pos.getCenter());
        var gate = (Outpost) place(p,pos,SECURITY_GATE);
        gate.use(stranger,ItemStack.EMPTY);
        h.assertFalse(gate.getBlockState().getValue(StationBlock.LIT),"Stranger entered");
        gate.use(p,ItemStack.EMPTY);
        h.assertTrue(gate.getBlockState().getValue(StationBlock.LIT),"Owner locked out");
        for (int i=0; i<6; i++) gate.pulse(world);
        h.assertFalse(gate.getBlockState().getValue(StationBlock.LIT),"Gate held open");
        var dock = (Outpost) place(p,pos.east(),PATROL_DOCK);
        dock.power.restore(500);
        dock.use(p,ItemStack.EMPTY);
        var n = dock.saveWithoutMetadata(world.registryAccess());
        h.assertTrue(n.hasUUID("Scout") && dock.power.getEnergyStored()==260,"Launch bill");
        var scout = (Scout) world.getEntity(n.getUUID("Scout"));
        dock.loadWithComponents(n,world.registryAccess());
        dock.use(p,ItemStack.EMPTY);
        var saved = scout.saveWithoutId(new CompoundTag());
        h.assertTrue(dock.assigned(scout.getUUID()) && saved.getBoolean("Recall") && saved.getInt("Charge")==240,"Recall lost");
        dock.returned(scout.getUUID(),234,null);
        dock.returned(scout.getUUID(),234,null);
        h.assertTrue(dock.power.getEnergyStored()==494,"Duplicate return credit");
        scout.discard();
        h.succeed();
    }

    @GameTest(template="steam_works_rig",batch="sentry_policy")
    public static void watchAlarmAndDoubleConsent(GameTestHelper h) {
        var l = h.getLevel();
        var pos = h.absolutePos(new BlockPos(3,2,3));
        var p = h.makeMockPlayer(GameType.SURVIVAL);
        p.setPos(pos.getCenter());
        var unit = (Outpost)place(p,pos,PULSE_SENTRY);
        var alarm = (Outpost)place(p,pos.west(),WATCH_POST);
        var command = (Outpost)place(p,pos.east(),COMMAND_POST);
        for (var s : new Outpost[]{unit,alarm,command}) s.power.restore(500);
        var rule = l.getGameRules().getRule(DefensePolicy.DEFENSE);
        boolean prior = rule.get();
        var z = new Zombie(l);
        z.setPos(pos.south(3).getCenter());
        z.setNoAi(true);
        l.addFreshEntity(z);
        try {
            rule.set(false,l.getServer());
            var stock = new ItemStack(Stations.PULSE.get(),3);
            unit.use(p,stock);
            unit.monitor(l,p);
            h.assertTrue(stock.getCount()==3 && unit.power.getEnergyStored()==500,"Peaceful debit");
            alarm.monitor(l,p);
            h.assertTrue(alarm.getBlockState().getValue(StationBlock.LIT),"Missing alarm");
            rule.set(true,l.getServer());
            unit.use(p,stock);
            p.setShiftKeyDown(true);
            unit.use(p,ItemStack.EMPTY);
            unit.monitor(l,p);
            unit.monitor(l,p);
            h.assertTrue(z.getHealth()==20 && unit.power.getEnergyStored()==500,"Ignored adjacent redstone inhibit");
            alarm.light(false);
            unit.monitor(l,p);
            h.assertTrue(z.getHealth()==20,"Skipped tracking cycle");
            java.util.function.Consumer<net.neoforged.neoforge.event.entity.player.AttackEntityEvent> deny =
                    e -> { if (e.getTarget()==z) e.setCanceled(true); };
            var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
            bus.addListener(deny);
            try {
                unit.monitor(l,p);
                h.assertTrue(z.getHealth()==20 && unit.power.getEnergyStored()==500, "Ignored attack veto");
            } finally { bus.unregister(deny); }
            unit.monitor(l,p);
            unit.monitor(l,p);
            var n = unit.saveWithoutMetadata(l.registryAccess());
            h.assertTrue(z.getHealth()==15 && n.getInt("Ammo")==2 && unit.power.getEnergyStored()==380,"Pulse accounting " + z.getHealth() + " / " + n + " / " + l.getDifficulty());
            unit.loadWithComponents(n,l.registryAccess());
            command.use(p,ItemStack.EMPTY);
            h.assertFalse(unit.saveWithoutMetadata(l.registryAccess()).getBoolean("Armed"),"Stop ignored");
            z.setCustomName(net.minecraft.network.chat.Component.literal("Protected"));
            h.assertFalse(DefensePolicy.candidate(p,z,true),"Named entity targeted");
        } finally {
            rule.set(prior,l.getServer());
            z.discard();
        }
        h.succeed();
    }
}
