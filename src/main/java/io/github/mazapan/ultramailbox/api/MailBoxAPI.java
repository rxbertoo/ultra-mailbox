package io.github.mazapan.ultramailbox.api;

import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.mailbox.methods.MailMethod;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class MailBoxAPI {

    public static void sendLetter(@Nullable UUID owner, UUID target, ItemStack letter) {
        if (UltraMailBox.getInstance().getMailBoxMap().containsKey(target)) {
            MailMethod mailMethod = new MailMethod(UltraMailBox.getInstance());

            if (Bukkit.getPlayer(owner) != null) {
                mailMethod.sendLetter(target, Bukkit.getPlayer(owner), letter);
            }
        }
    }

    public static boolean isHaveMailBox(UUID owner) {
        return UltraMailBox.getInstance().getMailBoxMap().containsKey(owner);
    }

    @Nullable
    public MailBox getMailBox(UUID owner) {
        return UltraMailBox.getInstance().getMailBoxMap().get(owner);
    }
}
