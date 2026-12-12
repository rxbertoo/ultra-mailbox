package io.github.mazapan.ultramailbox.mailbox.gui.all;

import de.tr7zw.changeme.nbtapi.NBT;
import de.tr7zw.changeme.nbtapi.iface.ReadableNBT;
import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.mailbox.gui.GUI;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class MailOptionsGUI extends GUI {

    private final UltraMailBox plugin;
    private final Player player;

    public MailOptionsGUI(Player player, UltraMailBox plugin) {
        super("mailbox-options", plugin);
        this.player = player;
        this.plugin = plugin;
    }

    @Override
    public void handlerMenu(InventoryClickEvent e) {
        ReadableNBT nbt = NBT.readNbt(e.getCurrentItem());
        Player player = (Player) e.getWhoClicked();

        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();
        MailBox mailBox = plugin.getMailBoxMap().get(player.getUniqueId());

        e.setCancelled(true);

        if (nbt.hasTag("mailbox-actions")) {
            List<String> list = MailUtils.bytesToList(nbt.getByteArray("mailbox-actions"));

            list.stream().filter(s -> s.startsWith("[OPTIONS]")).forEach(a -> {
                String[] s = a.split(" ");

                switch (s[1].toUpperCase()) {
                    case "DISABLE_MAILBOX":
                        mailBox.getMailOptions().setDisabled(!mailBox.getMailOptions().isDisabled());
                        player.sendMessage(MailUtils.colored(plugin.getPrefix() +
                                                                     messages.getString("mailbox-disabled-status").replaceAll("%status-mailbox-disabled%", getStatusHolder(mailBox.getMailOptions().isDisabled()))));
                        init();
                        break;

                    case "DISABLE_PARTICLES":
                        mailBox.getMailOptions().setParticles(!mailBox.getMailOptions().isParticles());
                        player.sendMessage(MailUtils.colored(plugin.getPrefix() +
                                                                     messages.getString("disable-particles").replaceAll("%status-particles-disabled%", getStatusHolder(mailBox.getMailOptions().isParticles()))));
                        init();
                        break;

                    case "DISABLE_MESSAGES":
                        mailBox.getMailOptions().setEnableMessages(!mailBox.getMailOptions().isEnableMessages());
                        player.sendMessage(MailUtils.colored(plugin.getPrefix() +
                                                                     messages.getString("disable-messages").replaceAll("%status-message-disabled%", getStatusHolder(mailBox.getMailOptions().isEnableMessages()))));
                        init();
                        break;

                    default:
                }
            });
        }
    }

    @Override
    public int getSlots() {
        return plugin.getConfig().getInt(getPath() + ".size");
    }

    @Override
    public void init() {
        this.create();
        this.applyPlaceHolder();
        player.openInventory(getInventory());
    }

    private void applyPlaceHolder() {
        MailBox mailBox = plugin.getMailBoxMap().get(player.getUniqueId());

        Arrays.stream(getInventory().getContents()).filter(itemStack -> {
            if (itemStack == null || itemStack.getType() == Material.AIR) return false;
            ReadableNBT nbt = NBT.readNbt(itemStack);

            return nbt.hasTag("mailbox-actions");

        }).forEach(itemStack -> {
            ReadableNBT nbt = NBT.readNbt(itemStack);
            List<String> list = MailUtils.bytesToList(nbt.getByteArray("mailbox-actions"));

            if (list.stream().anyMatch(e -> e.startsWith("[OPTIONS]")) && itemStack.getItemMeta() != null) {
                ItemMeta meta = itemStack.getItemMeta();

                meta.setDisplayName(meta.getDisplayName()
                                            .replaceAll("%status-disable%", getStatusHolder(mailBox.getMailOptions().isDisabled()))
                                            .replaceAll("%status-message-disabled%", getStatusHolder(mailBox.getMailOptions().isEnableMessages()))
                                            .replaceAll("%status-particles-disabled%", getStatusHolder(mailBox.getMailOptions().isParticles())));

                if (meta.getLore() != null) {
                    List<String> lore = meta.getLore();
                    lore.replaceAll(e ->
                                            e.replaceAll("%status-disable%", getStatusHolder(mailBox.getMailOptions().isDisabled()))
                                                    .replaceAll("%status-message-disabled%", getStatusHolder(mailBox.getMailOptions().isEnableMessages()))
                                                    .replaceAll("%status-particles-disabled%", getStatusHolder(mailBox.getMailOptions().isParticles())));

                    meta.setLore(lore);
                }
                itemStack.setItemMeta(meta);
            }
        });
    }

    private String getStatusHolder(boolean status) {
        FileConfiguration config = plugin.getConfig();
        return status ? MailUtils.colored(config.getString("mailbox.inventorys.mailbox-options.mailbox-status.enable")) : MailUtils.colored(config.getString("mailbox.inventorys.mailbox-options.mailbox-status.disable"));
    }
}
