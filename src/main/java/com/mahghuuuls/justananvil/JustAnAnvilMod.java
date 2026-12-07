package com.mahghuuuls.justananvil;

import com.mahghuuuls.justananvil.config.AnvilPolicy;
import com.mahghuuuls.justananvil.naming.ItemNamingRecipe;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.io.File;
import com.mahghuuuls.justananvil.interaction.RepairWindows;
import com.mahghuuuls.justananvil.network.RepairPress;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.apache.logging.log4j.Logger;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public final class JustAnAnvilMod {
    private File configFile;
    private Logger logger;
    @Mod.Instance(Tags.MOD_ID)
    public static JustAnAnvilMod instance;
    @net.minecraftforge.fml.common.SidedProxy(clientSide="com.mahghuuuls.justananvil.client.ClientWindows",
            serverSide="com.mahghuuuls.justananvil.interaction.RepairWindows")
    public static RepairWindows windows;

    @SubscribeEvent
    public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        event.getRegistry().register(new ItemNamingRecipe().setRegistryName(Tags.MOD_ID, "item_naming"));
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        net.minecraftforge.fml.common.network.NetworkRegistry.INSTANCE.registerGuiHandler(this, windows);
        RepairPress.register();
        com.mahghuuuls.justananvil.network.TagMessages.register();
        configFile = event.getSuggestedConfigurationFile();
        logger = event.getModLog();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerAboutToStartEvent event) {
        Configuration config = new Configuration(configFile);
        String mode = config.get("general", "anvilMode", "Repair All",
                "Select Decorative or Repair All. Restart the server after changing this setting.").getString();
        String[] exclusions = config.get("general", "repairBlacklist", new String[0],
                "Exact item registry IDs excluded from both repair actions, one per line.").getStringList();
        RepairWindows.policy = AnvilPolicy.parse(mode, exclusions, ForgeRegistries.ITEMS::containsKey, logger::warn);
        if (config.hasChanged()) {
            config.save();
        }
        logger.info("Anvil mode: {}; repair blacklist: {}", RepairWindows.policy.mode(), RepairWindows.policy.blacklist());
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        RepairWindows.policy = null;
        com.mahghuuuls.justananvil.interaction.TagEditors.clear();
    }
}
