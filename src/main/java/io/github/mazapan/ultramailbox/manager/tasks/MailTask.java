package io.github.mazapan.ultramailbox.manager.tasks;

import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.methods.MailMethod;
import org.bukkit.scheduler.BukkitRunnable;

public class MailTask extends BukkitRunnable {

    private final MailMethod mailMethod;

    public MailTask(UltraMailBox plugin){
        this.mailMethod = new MailMethod(plugin);
    }

    @Override
    public void run() {
        mailMethod.spawnParticles();
    }
}
