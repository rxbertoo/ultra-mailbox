package io.github.mazapan.ultramailbox.manager.loader;

import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.api.hooks.HookManager;
import io.github.mazapan.ultramailbox.commands.MailBoxCommand;
import io.github.mazapan.ultramailbox.commands.MailCommand;
import io.github.mazapan.ultramailbox.commands.SendToCommand;
import io.github.mazapan.ultramailbox.listener.GUIListener;
import io.github.mazapan.ultramailbox.listener.MailListener;
import io.github.mazapan.ultramailbox.listener.PlayerListener;
import io.github.mazapan.ultramailbox.mailbox.methods.MailMethod;
import io.github.mazapan.ultramailbox.manager.files.FilesManager;
import io.github.mazapan.ultramailbox.manager.sql.SQLManager;
import io.github.mazapan.ultramailbox.manager.tasks.MailLoadTask;
import io.github.mazapan.ultramailbox.manager.tasks.MailTask;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.Listener;

public class LoaderManager {

    private final UltraMailBox plugin;
    private FilesManager filesManager;

    private final SQLManager sqlManager;

    public LoaderManager(UltraMailBox plugin) {
        this.plugin = plugin;
        this.sqlManager = new SQLManager(plugin);
    }

    /**
     * This method is call on server is enabling.
     */

    public void load() {
        this.registerFiles();
        this.registerCommands();
        this.registerListeners(new PlayerListener(plugin), new GUIListener(plugin), new MailListener(plugin));
        this.registerHooks();
        this.registerRecipe();
        this.registerTasks();

        sqlManager.connect();
    }

    /**
     * This method is call on server is disabling.
     */
    public void disable() {
        sqlManager.disconnect();
    }

    private void registerCommands() {
        plugin.getCommand("mailbox").setExecutor(new MailBoxCommand(plugin));
        plugin.getCommand("mailbox").setTabCompleter(new MailBoxCommand(plugin));

        plugin.getCommand("mail").setExecutor(new MailCommand(plugin));
        plugin.getCommand("sendto").setExecutor(new SendToCommand(plugin));
    }

    private void registerListeners(Listener... listeners) {
        for (Listener listener : listeners) {
            Bukkit.getPluginManager().registerEvents(listener, plugin);
        }
    }

    private void registerFiles() {
        filesManager = new FilesManager(plugin);
        filesManager.create();
    }

    private void registerHooks() {
        HookManager manager = new HookManager(plugin);
        manager.loadHooks();
    }


    private void registerRecipe() {
        MailMethod mailMethod = new MailMethod(plugin);
        mailMethod.registerRecipeMailBox();
    }

    private void registerTasks() {
        FileConfiguration config = plugin.getConfig();

        if (config.getBoolean("mailbox.mailbox-particles.enable")) {
            new MailTask(plugin).runTaskTimer(plugin, 0L, 40L);
        }

        new MailLoadTask(plugin).runTaskTimer(plugin, 0L, 100L);
    }

    public FilesManager getFilesManager() {
        return filesManager;
    }
}
