package io.github.mazapan.ultramailbox.api.events;

import io.github.mazapan.ultramailbox.mailbox.messages.MailMsg;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class MailReceivedEvent extends Event {

    private final OfflinePlayer player;
    private final Player author;

    private final MailMsg mailMsg;

    private static final HandlerList handlerList = new HandlerList();

    public MailReceivedEvent(MailMsg mailMsg, OfflinePlayer player, Player author){
        this.player = player;
        this.author = author;
        this.mailMsg = mailMsg;
    }

    public OfflinePlayer getPlayer() {
        return player;
    }

    public Player getAuthor() {
        return author;
    }

    public MailMsg getMailMsg() {
        return mailMsg;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }
}
