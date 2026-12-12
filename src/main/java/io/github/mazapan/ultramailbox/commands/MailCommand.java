package io.github.mazapan.ultramailbox.commands;

import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.mailbox.gui.all.MailBoxGUI;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class MailCommand implements CommandExecutor {


    private final UltraMailBox plugin;

    public MailCommand(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            plugin.getLogger().warning("Only players can use this command.");
            return true;
        }

        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();
        FileConfiguration config = plugin.getConfig();

        Player player = (Player) sender;

        if (!player.hasPermission(config.getString("config.permissions.open-mailbox-command"))) {
            player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("no-permission")));
            return true;
        }

        if (plugin.getMailBoxMap().containsKey(player.getUniqueId())) {
            new MailBoxGUI(player, plugin).init();
            return true;
        }

        plugin.getMailBoxMap().put(player.getUniqueId(), new MailBox(UUID.randomUUID()));
        new MailBoxGUI(player, plugin).init();
        return false;
    }
}
