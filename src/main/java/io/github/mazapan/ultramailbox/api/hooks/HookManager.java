package io.github.mazapan.ultramailbox.api.hooks;

import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.api.hooks.metrics.Metrics;
import io.github.mazapan.ultramailbox.api.hooks.placeholderapi.MailBoxExpansion;
import io.github.mazapan.ultramailbox.api.hooks.vault.VaultHook;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;

public class HookManager {

    private final UltraMailBox plugin;

    public HookManager(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    /**
     * Load all custom hooks.
     */
    public void loadHooks() {
        FileConfiguration config = plugin.getConfig();

        // Setup bstats info.
        Metrics metrics = new Metrics(plugin, 15367);

        // Load custom placeholders
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            try {
                new MailBoxExpansion(plugin).register();
                plugin.getLogger().info("Success load custom placeholders.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Load custom worldguard flags.
        if (Bukkit.getPluginManager().getPlugin("WorldGuard") != null) {
            plugin.getLogger().info("WorldGuard integration enabled.");
        }

        // Load custom vault economy.
        if (config.getBoolean("config.hooks.vault-economy.enable")) {
            if (Bukkit.getPluginManager().getPlugin("Vault") != null) {
                VaultHook vaultHook = new VaultHook(plugin);

                if (vaultHook.setupEconomy()) {
                    plugin.getLogger().info("Success load Vault economy.");
                } else {
                    plugin.getLogger().info("Failed load Vault economy.");
                }
            }
        }

        // Check the plugin is updated.
        if (config.getBoolean("config.plugin-updates")) {
            new UpdateChecker(plugin, 102379).getVersion(version -> {
                if (plugin.getDescription().getVersion().equals(version)) {
                    plugin.getLogger().info("There is not a new update available.");

                } else {
                    plugin.getLogger().info("There is a new update available https://www.spigotmc.org/resources/101831/");
                }
            });
        }
    }
}
