package io.github.mazapan.ultramailbox.commands;


import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.mailbox.gui.all.ConfirmLetterGUI;
import io.github.mazapan.ultramailbox.mailbox.gui.all.MailBoxGUI;
import io.github.mazapan.ultramailbox.mailbox.stand.MailStand;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Particle;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

public class MailBoxCommand implements CommandExecutor, TabCompleter {

    private final UltraMailBox plugin;

    public MailBoxCommand(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        FileConfiguration config = plugin.getConfig();

        if (args.length > 0) {
            switch (args[0].toLowerCase()) {

                /*
                See all plugin commands, and information about a plugin
                - Command: /mailbox help
                */
                case "help":
                    if (sender.hasPermission(config.getString("config.permissions.help-command"))) {
                        List<String> list = new ArrayList<>();

                        list.add("");
                        list.add("          &e&lUltraMailBox &fby Maazapan &bv" + plugin.getDescription().getVersion());
                        list.add(" ");
                        list.add(" &8| &f/mailbox help &8- &aSee all plugin commands.  ");
                        list.add(" &8| &f/mailbox give &7<player> &8- &aGive mailbox block.");
                        list.add(" &8| &f/mailbox reload &8- &aReload config file.");
                        list.add(" &8| &f/mailbox open &8- &aOpen mailbox menu.");
                        list.add(" &8| &f/mailbox remove &7<player>&8- &aRemove all mailbox at player.");
                        list.add(" &8| &f/mailbox list &8- &aSee infomation about yours mailbox placed.");
                        list.add(" &8| &f/mailbox everyone &8- &aSend package to all online players.");
                        list.add(" &8| &f/mailbox send &7<player> &8- &aSend letter a specific player.");
                        list.add(" ");

                        list.forEach(s -> sender.sendMessage(MailUtils.colored(s)));

                    } else {
                        noPermission(sender);
                    }
                    break;

                case "open":
                    if (sender.hasPermission(config.getString("config.permissions.open-mailbox-command"))) {
                        if (sender instanceof Player) {
                            Player player = (Player) sender;

                            if (plugin.getMailBoxMap().containsKey(player.getUniqueId())) {
                                new MailBoxGUI(player, plugin).init();
                                return true;
                            }

                            plugin.getMailBoxMap().put(player.getUniqueId(), new MailBox(UUID.randomUUID()));
                            new MailBoxGUI(player, plugin).init();


                        } else {
                            sender.sendMessage("You only can use this command in game.");
                        }
                    } else {
                        noPermission(sender);
                    }
                    break;

                case "everyone":
                    if (sender.hasPermission(config.getString("config.permissions.everyone-command"))) {
                        if (!(sender instanceof Player)) {
                            plugin.getLogger().warning("You can use this command in game.");
                            return true;
                        }

                        Player player = (Player) sender;
                        new ConfirmLetterGUI(player, plugin, null, true).init();


                    } else {
                        noPermission(sender);
                    }
                    break;

                /*
                  Send mailbox block at player
                  - Command: /mailbox give <player>
                 */
                case "give":
                    if (sender.hasPermission(config.getString("config.permissions.give-command"))) {
                        if (!(args.length > 1)) {
                            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cPlease use &e/mailbox give <player>"));
                            return true;
                        }

                        if (Bukkit.getPlayer(args[1]) == null) {
                            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cThe player&e " + args[1] + " &cis not connected to the server."));
                            return true;
                        }

                        Player target = Bukkit.getPlayer(args[1]);
                        target.sendMessage(MailUtils.colored(plugin.getPrefix() + "&fYou have received a &amailbox"));
                        target.getInventory().addItem(MailUtils.getItem("mailbox-item", plugin));
                        sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&aSuccess send mailbox at &e" + target.getName()));

                    } else {
                        noPermission(sender);
                    }
                    break;
                /*
                   Reload all plugin files.
                   - Command: /mailbox reload
                 */
                case "reload":
                    if (sender.hasPermission(config.getString("config.permissions.reload-command"))) {
                        plugin.reloadConfig();
                        plugin.saveDefaultConfig();

                        plugin.getLoader().getFilesManager().getMessagesFile().reload();
                        plugin.getLoader().getFilesManager().getMessagesFile().save();

                        sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&fPlugin is success &a&lreloaded."));

                    } else {
                        noPermission(sender);
                    }
                    break;

                /*
                 Get list of all mailboxes
                 - Command: /mailbox list <player>
                 */
                case "list":
                    if (sender.hasPermission(config.getString("config.permissions.list-command"))) {
                        if (!(sender instanceof Player)) return true;
                        Player player = (Player) sender;

                        if (!(args.length > 1)) {
                            if (!plugin.getMailBoxMap().containsKey(player.getUniqueId())) {
                                sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cYou do not have any mailbox placed."));
                                return true;
                            }
                            this.showLocations(player);
                            return true;
                        }

                        if (Bukkit.getPlayer(args[1]) == null) {
                            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cThe player&e " + args[1] + " &cis not connected to the server."));
                            return true;
                        }
                        Player target = Bukkit.getPlayer(args[1]);

                        if (!plugin.getMailBoxMap().containsKey(target.getUniqueId())) {
                            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cThe player &e" + args[1] + " &chas never used a mailbox"));
                            return true;
                        }
                        this.showLocations(target);

                    } else {
                        noPermission(sender);
                    }
                    break;

                /*
                 Remove all mailboxes at player
                 - Command: /mailbox remove <player>
                 */
                case "remove":
                    if (sender.hasPermission(config.getString("config.permissions.remove-command"))) {
                        if (!(args.length > 1)) {
                            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cPlease use &e/mailbox remove <player>"));
                            return true;
                        }

                        if (Bukkit.getPlayer(args[1]) == null) {
                            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cThe player&e " + args[1] + " &cis not connected to the server."));
                            return true;
                        }
                        Player target = Bukkit.getPlayer(args[1]);

                        if (!plugin.getMailBoxMap().containsKey(target.getUniqueId())) {
                            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cThe player &e" + args[1] + " &chas never used a mailbox"));
                            return true;
                        }
                        MailBox mailBox = plugin.getMailBoxMap().get(target.getUniqueId());

                        if (mailBox.getMailStands().isEmpty()) {
                            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cThe player &e" + args[1] + " &chas never placed a mailbox"));
                            return true;
                        }

                        mailBox.getMailStands().forEach(MailStand::remove);
                        mailBox.getMailStands().clear();

                        sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&aYou have deleted all mailboxes of the &e" + args[1]));

                    } else {
                        noPermission(sender);
                    }
                    break;

                /*
                 Send a letter to a player
                 - Command: /mailbox send <player>
                 */
                case "send":
                    if (sender.hasPermission(config.getString("config.permissions.send-command"))) {
                        if (!(sender instanceof Player)) {
                            plugin.getLogger().warning("You can use this command in game.");
                            return true;
                        }

                        if (!(args.length > 1)) {
                            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cPlease use &e/mailbox send <player>"));
                            return true;
                        }
                        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(args[1]);

                        if (offlinePlayer.getName() == null) {
                            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cThe player&e " + args[1] + " &chas never connected to the server."));
                            return true;
                        }

                        if(!plugin.getMailBoxMap().containsKey(offlinePlayer.getUniqueId())){
                            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cThe player&e " + args[1] + " &chas never have a mailbox."));
                            return true;
                        }

                        Player player = (Player) sender;


                        new ConfirmLetterGUI(player, plugin, offlinePlayer.getUniqueId(), false).init();

                    } else {
                        noPermission(sender);
                    }
                    break;

                default:
                    sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&fCommand not found use &a/mailbox help &ffor more information."));
                    break;
            }
        } else {
            sender.sendMessage(MailUtils.colored(plugin.getPrefix() + "&fCommand not found use &a/mailbox help &ffor more information."));
        }
        return false;
    }

    private void noPermission(CommandSender player) {
        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();
        player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("no-permission")));
    }

    private void showLocations(Player player) {
        MailBox mailBox = plugin.getMailBoxMap().get(player.getUniqueId());
        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();
        List<String> formatLocation = new ArrayList<>();

        mailBox.getMailStands().forEach(mailStand -> formatLocation.add(
                mailStand.getLocation().getWorld().getName() +
                        ", " + mailStand.getLocation().getBlockX() +
                        ", " + mailStand.getLocation().getBlockY() +
                        ", " + mailStand.getLocation().getBlockZ()));

        player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("mailbox-list")));

        if (mailBox.getMailStands().isEmpty()) {
            player.sendMessage(MailUtils.colored(messages.getString("mailbox-empty")));
            return;
        }
        formatLocation.forEach(locations -> player.sendMessage(MailUtils.colored(" &8- &7" + locations)));
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender instanceof Player) {
            List<String> availableCommands = Arrays.asList("give", "reload", "help", "remove", "open", "list", "everyone", "send");
            List<String> players = Bukkit.getOnlinePlayers()
                    .stream().map(player -> (String) player.getName())
                    .collect(Collectors.toList());

            if (args.length > 0) {
                if (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("remove")) {
                    return players;
                }
                if (args.length == 1) {
                    return availableCommands;
                }
            }
        }
        return Collections.singletonList("");
    }
}
