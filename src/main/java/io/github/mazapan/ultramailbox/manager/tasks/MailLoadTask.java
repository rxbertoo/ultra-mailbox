package io.github.mazapan.ultramailbox.manager.tasks;

import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.methods.MailMethod;
import org.bukkit.scheduler.BukkitRunnable;

public class MailLoadTask extends BukkitRunnable {

    private final MailMethod mailMethod;

    public MailLoadTask(UltraMailBox plugin) {
        this.mailMethod = new MailMethod(plugin);
    }

    @Override
    public void run() {
        mailMethod.loadNearbyMailboxes();
    }
}
