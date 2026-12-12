package io.github.mazapan.ultramailbox.listener;

import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.api.events.MailReceivedEvent;
import io.github.mazapan.ultramailbox.api.events.MailSendEvent;
import io.github.mazapan.ultramailbox.api.hooks.discord.DiscordManager;
import io.github.mazapan.ultramailbox.api.hooks.vault.VaultHook;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class MailListener implements Listener {

    private final UltraMailBox plugin;

    public MailListener(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    /**
     * Check player is send letter, and create discord webhook.
     *
     * @param e Mail Send Event
     */
    @EventHandler
    public void onReceiveLetter(MailReceivedEvent e) {
        FileConfiguration config = plugin.getConfig();
        DiscordManager manager = new DiscordManager(plugin);

        if (config.getBoolean("config.hooks.discord-logs.enable")) {
            manager.createEmbed(e.getMailMsg(), e.getPlayer().getName());
        }
    }

    @EventHandler
    public void onSendLetter(MailSendEvent e) {
        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();
        FileConfiguration config = plugin.getConfig();
        Player player = e.getPlayer();

        MailBox mailBox = plugin.getMailBoxMap().get(e.getTargetPlayer().getUniqueId());
        if (e.isCancelled()) return;

        //Check mailbox is full.
        if (mailBox.getMailMsg().size() >= 26) {
            player.sendMessage(MailUtils.colored(plugin.getPrefix() +
                    messages.getString("mailbox-full").replaceAll("%player%", e.getTargetPlayer().getName())));
            e.setCancelled(true);
            return;
        }

        // Check the player is disabled and cancel action.
        if (mailBox.getMailOptions().isDisabled()) {
            player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("mailbox-disabled")));
            e.setCancelled(true);
            return;
        }

        // Setup vault economy.
        if (VaultHook.getEconomy() != null) {
            int cost = config.getInt("config.hooks.vault-economy.cost");

            if (!VaultHook.getEconomy().has(player, cost)) {
                player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("no-money").replaceAll("%cost%", String.valueOf(cost))));
                player.closeInventory();
                e.setCancelled(true);
                return;
            }
            VaultHook.getEconomy().withdrawPlayer(player, cost);
        }
    }
}
