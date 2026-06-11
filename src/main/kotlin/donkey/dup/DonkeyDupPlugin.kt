package donkey.dup

import org.bukkit.plugin.java.JavaPlugin

class DonkeyDupPlugin : JavaPlugin() {

    override fun onEnable() {
        logger.info("DonkeyDupPlugin loaded. Ready to dupe.")
        server.pluginManager.registerEvents(DonkeyPortalListener(this), this)
    }

    override fun onDisable() {
        logger.info("DonkeyDupPlugin unloaded.")
    }
}
