package io.github.mazapan.ultramailbox.api.events;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class MailSendEvent extends Event implements Cancellable {

    private final Player player;

    private final OfflinePlayer targetPlayer;

    private static final HandlerList handlerList = new HandlerList();
    private boolean cancel;

    public MailSendEvent(Player player, OfflinePlayer targetPlayer) {
        this.targetPlayer = targetPlayer;
        this.player = player;
        this.cancel = false;
    }

    public Player getPlayer() {
        return player;
    }

    public OfflinePlayer getTargetPlayer() {
        return targetPlayer;
    }

    @Override
    public boolean isCancelled() {
        return cancel;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancel = cancel;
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
