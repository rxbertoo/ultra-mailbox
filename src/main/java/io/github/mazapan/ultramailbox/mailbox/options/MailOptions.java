package io.github.mazapan.ultramailbox.mailbox.options;

public class MailOptions {

    private boolean disabled;
    private boolean enableMessages;

    private boolean particles;

    public MailOptions() {
        this.enableMessages = true;
        this.disabled = false;
        this.particles = true;
    }

    public void setDisabled(boolean disabled) {
        this.disabled = disabled;
    }

    public void setEnableMessages(boolean enableMessages) {
        this.enableMessages = enableMessages;
    }

    public void setParticles(boolean particles) {
        this.particles = particles;
    }

    public boolean isParticles() {
        return particles;
    }

    public boolean isEnableMessages() {
        return enableMessages;
    }

    public boolean isDisabled() {
        return disabled;
    }
}
