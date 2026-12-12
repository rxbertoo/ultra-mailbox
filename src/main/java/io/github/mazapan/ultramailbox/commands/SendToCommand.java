package io.github.mazapan.ultramailbox.commands;

import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.gui.all.ConfirmLetterGUI;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class SendToCommand implements CommandExecutor {


    private final UltraMailBox plugin;

    public SendToCommand(UltraMailBox plugin) {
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

        if (!player.hasPermission(config.getString("config.permissions.send-command"))) {
            player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("no-permission")));
            return true;
        }

        if (!(args.length > 0)) {
            player.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cPlease use &e/sendto <player>"));
            return true;
        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(args[0]);

        if (offlinePlayer.getName() == null) {
            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cThe player&e " + args[0] + " &chas never connected to the server."));
            return true;
        }

        if(!plugin.getMailBoxMap().containsKey(offlinePlayer.getUniqueId())){
            player.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cThe player&e " + args[0] + " &chas never have a mailbox."));
            return true;
        }

        new ConfirmLetterGUI(player, plugin, offlinePlayer.getUniqueId(), false).init();
        return false;
    }
}
