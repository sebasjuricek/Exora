package exora.core;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;

@Mod(Exora.MOD_ID)
public final class Exora {
    public static final String MOD_ID = "exora";

    public Exora() {
        LogUtils.getLogger().info("Exora development scaffold loaded");
    }
}
