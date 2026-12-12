package io.github.mazapan.ultramailbox.api.hooks.discord;

import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.messages.MailMsg;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.awt.*;
import java.io.IOException;
import java.util.List;

public class DiscordManager {

    private final UltraMailBox plugin;

    public DiscordManager(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    /**
     * Create discord webhook with
     * custom configuration at config.
     *
     * @param mailMsg Mail Letter
     * @param target  Target Player
     */
    public void createEmbed(MailMsg mailMsg, String target) {
        FileConfiguration config = plugin.getConfig();
        String url = config.getString("config.hooks.discord-logs.webhook-url");

        // Create discord webhook
        DiscordWebhook discord = new DiscordWebhook(url);
        DiscordWebhook.EmbedObject embed = new DiscordWebhook.EmbedObject();

        embed.setTitle(config.getString("config.hooks.discord-logs.embed-config.title"));
        embed.setDescription(config.getString("config.hooks.discord-logs.embed-config.description"));

        // Obtain the book pages and create list.
        if (mailMsg.isBook()) {
            BookMeta bookMeta = (BookMeta) mailMsg.getItemStack().getItemMeta();
            List<String> pages = bookMeta.getPages();

            for (String a : config.getStringList("config.hooks.discord-logs.embed-config.fields")) {
                String[] split = a.replaceAll("%author%", mailMsg.getAuthor())
                        .replaceAll("%target%", target)
                        .replaceAll("%message%", String.join(",", pages)).split("::");

                embed.addField(split[0], split[1], Boolean.parseBoolean(split[2].replaceAll(" ", "")));
            }
        } else {
            for (String a : config.getStringList("config.hooks.discord-logs.embed-config.fields")) {
                ItemStack itemStack = mailMsg.getItemStack();

                String[] split = a.replaceAll("%author%", mailMsg.getAuthor())
                        .replaceAll("%target%", target)
                        .replaceAll("%message%", itemStack.getType() + "x" + itemStack.getAmount()).split("::");

                embed.addField(split[0], split[1], Boolean.parseBoolean(split[2].replaceAll(" ", "")));
            }
        }

        embed.setThumbnail(config.getString("config.hooks.discord-logs.embed-config.thumbnail").replaceAll("%author%", mailMsg.getAuthor()));
        embed.setFooter(config.getString("config.hooks.discord-logs.embed-config.footer").replaceAll("%date%", mailMsg.getDate()), "");
        embed.setColor(Color.decode(config.getString("config.hooks.discord-logs.embed-config.color")));
        discord.addEmbed(embed);

        // Send discord webhook at channel.
        try {
            discord.execute();

        } catch (IOException e) {
            plugin.getLogger().warning("Han occurred error, creating a discord embed.");
            e.printStackTrace();
        }
    }
}
