package dev.vonrommel.org.mod;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import dev.vonrommel.org.mod.config.FisProxyConfig;

@Mod(modid = FisProxyMod.MODID, name = FisProxyMod.NAME, version = FisProxyMod.VERSION, clientSideOnly = true)
public class FisProxyMod {
    public static final String MODID = "fisproxygui";
    public static final String NAME = "FisProxy In-Game GUI";
    public static final String VERSION = "1.0.0";

    @Mod.Instance(MODID)
    public static FisProxyMod instance;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        FisProxyConfig.getInstance().load();
    }
}
