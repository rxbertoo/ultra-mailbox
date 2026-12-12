package io.github.mazapan.ultramailbox;

import io.github.mazapan.ultramailbox.api.hooks.build.worldguard.MailBoxFlags;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.manager.loader.LoaderManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class UltraMailBox extends JavaPlugin {

    private static UltraMailBox instance;

    private Map<UUID, MailBox> mailBoxMap;
    private LoaderManager loader;

    @Override
    public void onEnable() {
        instance = this;
        loader = new LoaderManager(this);
        mailBoxMap = new HashMap<>();
        loader.load();
    }

    @Override
    public void onLoad() {
        this.registerFlags();
    }

    @Override
    public void onDisable() {
        loader.disable();
    }

    public String getPrefix() {
        return getConfig().getString("config.prefix");
    }

    public LoaderManager getLoader() {
        return loader;
    }

    public Map<UUID, MailBox> getMailBoxMap() {
        return mailBoxMap;
    }

    public static UltraMailBox getInstance() {
        return instance;
    }

    /**
     * Register custom flags at WorldGuard plugin.
     */
    private void registerFlags() {
        if (Bukkit.getPluginManager().getPlugin("WorldGuard") != null) {
            MailBoxFlags mailBoxFlags = new MailBoxFlags();
            mailBoxFlags.registerFlags();
        }
    }
}
