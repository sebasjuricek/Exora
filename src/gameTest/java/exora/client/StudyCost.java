package exora.client;

import com.sun.management.ThreadMXBean;
import exora.core.Exora;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Render-thread frame intervals include submission, scheduling, audio and display wait. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class StudyCost {
    private static final List<SoundInstance> loops = new ArrayList<>();
    private static final int[] COUNTS = {0, 1, 1, 16, 16, 64, 64, 64};
    private static final long[] samples = new long[180];
    private static final StringBuilder csv = new StringBuilder(
            "instances,mode,loops,p50_ms,p95_ms,render_thread_bytes_per_frame,server_rolling_ms\n");
    private static final ThreadMXBean bean = ManagementFactory.getPlatformMXBean(ThreadMXBean.class);
    static boolean done;
    private static int stage = -1, frame;
    private static long last, startBytes;

    static void sound(String id, double x, double z, boolean loop) {
        var mc = Minecraft.getInstance();
        var sound = new SimpleSoundInstance(ResourceLocation.fromNamespaceAndPath("exora_study", id),
                SoundSource.BLOCKS, loop ? .11f : .32f, 1, SoundInstance.createUnseededRandom(), loop,
                0, SoundInstance.Attenuation.LINEAR, x, 100.5, z, false);
        mc.getSoundManager().play(sound);
        if (loop) loops.add(sound);
    }

    static void quiet() {
        for (var loop : loops) Minecraft.getInstance().getSoundManager().stop(loop);
        loops.clear();
    }

    static void advance() throws IOException {
        quiet();
        var mc = Minecraft.getInstance();
        if (++stage == COUNTS.length) {
            stage = -1;
            done = true;
            Files.writeString(FoundationStudy.OUTPUT.resolve("cost.csv"), csv);
            System.out.print(csv);
            return;
        }
        frame = -60;
        int n = COUNTS[stage];
        StudyModels.count = n;
        StudyModels.scene = n > 0 ? StudyModels.Scene.ROW : null;
        StudyModels.running = stage > 0 && stage % 2 == 0;
        mc.options.screenEffectScale().set(stage == 7 ? 0.0 : 1.0);
        if (StudyModels.running) {
            int side = (int) Math.sqrt(n);
            // Audition the nearest row with a four-voice cap.
            for (int i=0; i<Math.min(4, side); i++) sound("spindle", i - (Math.min(side, 4)-1)*.5, (side-1)*.5, true);
        }
    }

    @SubscribeEvent
    public static void frame(RenderFrameEvent.Post e) throws IOException {
        if (stage < 0) return;
        long now = System.nanoTime();
        if (frame == 0) startBytes = bean.getCurrentThreadAllocatedBytes();
        if (frame >= 0) samples[frame] = now - last;
        last = now;
        if (++frame != samples.length) return;
        long bytes = (bean.getCurrentThreadAllocatedBytes() - startBytes)/samples.length;
        var mc = Minecraft.getInstance();
        Arrays.sort(samples);
        csv.append(String.format(Locale.ROOT, "%d,%s,%d,%.3f,%.3f,%d,%.3f%n", COUNTS[stage],
                stage == 7 ? "effects-off" : StudyModels.running ? "live" : "static",
                loops.stream().filter(mc.getSoundManager()::isActive).count(),
                samples[89]/1e6, samples[170]/1e6, bytes, mc.getSingleplayerServer().getAverageTickTimeNanos()/1e6));
        advance();
    }
}
