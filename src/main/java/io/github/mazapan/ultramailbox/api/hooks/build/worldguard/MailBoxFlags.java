package io.github.mazapan.ultramailbox.api.hooks.build.worldguard;

import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;

public class MailBoxFlags {

    public static StateFlag MAILBOX_PLACE;
    public static StateFlag MAILBOX_BREAK;
    public static StateFlag MAILBOX_USE;

    public void registerFlags() {
        FlagRegistry registry = WorldGuard.getInstance().getFlagRegistry();

        try {
            StateFlag mailboxPlace = new StateFlag("mailbox-place", true);
            StateFlag mailboxBreak = new StateFlag("mailbox-break", true);
            StateFlag mailboxUse = new StateFlag("mailbox-use", true);

            registry.register(mailboxPlace);
            registry.register(mailboxBreak);
            registry.register(mailboxUse);

            MAILBOX_PLACE = mailboxPlace;
            MAILBOX_BREAK = mailboxBreak;
            MAILBOX_USE = mailboxUse;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
