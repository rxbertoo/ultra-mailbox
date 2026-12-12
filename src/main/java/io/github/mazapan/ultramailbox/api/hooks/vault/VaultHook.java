package io.github.mazapan.ultramailbox.api.hooks.vault;

import io.github.mazapan.ultramailbox.UltraMailBox;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;

public class VaultHook {

    private final UltraMailBox plugin;
    private static Economy econ = null;

    public VaultHook(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    /**
     * Setup vault economy.
     */
    public boolean setupEconomy() {
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        // create matrix

        if (rsp == null) {
            return false;
        }
        econ = rsp.getProvider();
        return econ != null;
    }

    public static Economy getEconomy() {
        return econ;
    }
}
