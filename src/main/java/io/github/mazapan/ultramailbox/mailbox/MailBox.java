package io.github.mazapan.ultramailbox.mailbox;

import io.github.mazapan.ultramailbox.mailbox.messages.MailMsg;
import io.github.mazapan.ultramailbox.mailbox.options.MailOptions;
import io.github.mazapan.ultramailbox.mailbox.stand.MailStand;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MailBox {

    private final UUID mailUUID;

    private MailOptions mailOptions;

    private final List<MailStand> mailStands;
    private final List<MailMsg> mailMsg;

    public MailBox(UUID mailUUID) {
        this.mailStands = new ArrayList<>();
        this.mailMsg = new ArrayList<>();
        this.mailUUID = mailUUID;
        this.mailOptions = new MailOptions();
    }

    public List<MailStand> getMailStands() {
        return mailStands;
    }

    public UUID getMailUUID() {
        return mailUUID;
    }

    public List<MailMsg> getMailMsg() {
        return mailMsg;
    }

    public MailOptions getMailOptions() {
        return mailOptions;
    }

    public void setMailOptions(MailOptions mailOptions) {
        this.mailOptions = mailOptions;
    }
}
