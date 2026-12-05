package com.mahghuuuls.justananvil;

import com.mahghuuuls.justananvil.config.AnvilPolicy;
import java.io.File;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.apache.logging.log4j.Logger;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public final class JustAnAnvilMod {
    private File configFile;
    private Logger logger;
    private AnvilPolicy serverPolicy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        configFile = event.getSuggestedConfigurationFile();
        logger = event.getModLog();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerAboutToStartEvent event) {
        Configuration config = new Configuration(configFile);
        String mode = config.get("general", "anvilMode", "Decorative",
                "Select Decorative or Repair All. Restart the server after changing this setting.").getString();
        String[] exclusions = config.get("general", "repairBlacklist", new String[0],
                "Exact item registry IDs excluded from Repair All, one per line.").getStringList();
        serverPolicy = AnvilPolicy.parse(mode, exclusions, ForgeRegistries.ITEMS::containsKey, logger::warn);
        if (config.hasChanged()) {
            config.save();
        }
        logger.info("Anvil mode: {}; repair blacklist: {}", serverPolicy.mode(), serverPolicy.blacklist());
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        serverPolicy = null;
    }
}
