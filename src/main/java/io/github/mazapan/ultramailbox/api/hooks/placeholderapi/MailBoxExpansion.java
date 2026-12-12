package io.github.mazapan.ultramailbox.api.hooks.placeholderapi;

import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.mailbox.methods.MailMethod;
import io.github.mazapan.ultramailbox.mailbox.stand.MailStand;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class MailBoxExpansion extends PlaceholderExpansion {

    private final UltraMailBox plugin;

    public MailBoxExpansion(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "ultramailbox";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Maazapan";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        if (plugin.getMailBoxMap().containsKey(player.getUniqueId())) {

            MailBox mailBox = plugin.getMailBoxMap().get(player.getUniqueId());
            MailMethod mailMethod = new MailMethod(plugin);

            if (params.equalsIgnoreCase("letters")) {
                return String.valueOf(mailBox.getMailMsg().size());
            }

            if (params.equalsIgnoreCase("unread_letters")) {
                return String.valueOf(mailMethod.getUnreadLetters(mailBox));
            }

            if (params.equalsIgnoreCase("unread_items")) {
                return String.valueOf(mailMethod.getUnReadItems(mailBox));
            }

            if (params.equalsIgnoreCase("read_letters")) {
                return String.valueOf(mailMethod.getReadLetters(mailBox));
            }

            if (params.equalsIgnoreCase("mailboxes")) {
                return String.valueOf(mailBox.getMailStands().size());
            }

            if (params.equalsIgnoreCase("disabled")) {
                return String.valueOf(mailBox.getMailOptions().isDisabled());
            }

            if (params.equalsIgnoreCase("enable_messages")) {
                return String.valueOf(mailBox.getMailOptions().isEnableMessages());
            }

            if (params.equalsIgnoreCase("particles")) {
                return String.valueOf(mailBox.getMailOptions().isParticles());
            }

            if (params.equalsIgnoreCase("mailbox_skin")) {
                Optional<MailStand> mailStand = mailBox.getMailStands().stream().findAny();

                if (mailStand.isPresent()) {
                    return mailStand.get().getName();
                }
            }

        }
        return "N/A";
    }
}
