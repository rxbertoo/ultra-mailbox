package io.github.mazapan.ultramailbox.manager.files;

import io.github.mazapan.ultramailbox.UltraMailBox;

public class FilesManager {

    private FileCreator messagesFile;
    private final UltraMailBox plugin;

    public FilesManager(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    public void create() {
        this.plugin.saveDefaultConfig();
        this.messagesFile = new FileCreator("messages.yml", plugin.getDataFolder(), plugin);
    }

    public FileCreator getMessagesFile() {
        return messagesFile;
    }
}
