package io.github.mazapan.ultramailbox.mailbox.gui.all;

import de.tr7zw.changeme.nbtapi.NBT;
import de.tr7zw.changeme.nbtapi.iface.ReadableNBT;
import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.mailbox.gui.GUI;
import io.github.mazapan.ultramailbox.mailbox.stand.MailStand;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MailCustomizeGUI extends GUI {

    private final UltraMailBox plugin;
    private final Player player;

    public MailCustomizeGUI(Player player, UltraMailBox plugin) {
        super("mailbox-customize", plugin);
        this.player = player;
        this.plugin = plugin;
    }

    @Override
    public void handlerMenu(InventoryClickEvent e) {
        ReadableNBT nbt = NBT.readNbt(e.getCurrentItem());

        e.setCancelled(true);

        if (nbt.hasTag("mailbox-actions")) {
            List<String> list = MailUtils.bytesToList(nbt.getByteArray("mailbox-actions"));

            list.stream().filter(s -> s.startsWith("[MAILBOX-STAND]")).forEach(s -> {
                String[] a = s.split(" ");

                if (a.length > 0) {
                    customizeMailBox(a[1]);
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
        player.openInventory(getInventory());
    }

    private void customizeMailBox(String name) {
        MailBox mailBox = plugin.getMailBoxMap().get(player.getUniqueId());

        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();
        FileConfiguration config = plugin.getConfig();

        if (mailBox.getMailStands().isEmpty()) {
            player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("no-found-mailstand")));
            return;
        }

        // Check the Mail-Stand is created in the config.
        if (!config.isSet("mailbox.armor-stand." + name)) {
            plugin.getLogger().warning("Error Mail-Stand " + name + " not found in config.");
            return;
        }

        String permission = config.getString("mailbox.armor-stand." + name + ".permission");

        // If the mail-stand have permission, check the player is has permission.
        if (permission != null && !player.hasPermission(permission)) {
            player.closeInventory();
            player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("no-permission-customize")));
            return;
        }

        List<Location> locationList = new ArrayList<>();

        mailBox.getMailStands().forEach(mailStand -> {
            locationList.add(mailStand.getLocation());
            mailStand.remove();
        });

        mailBox.getMailStands().clear();

        locationList.forEach(location -> {
            MailStand mailStands = new MailStand(plugin, name, UUID.randomUUID(), player.getUniqueId(), location);

            mailStands.create();
            mailBox.getMailStands().add(mailStands);
        });

        MailUtils.playSound(plugin, player, "sucess-customize");
        player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("mailbox-customize").replaceAll("%name%", name)));
    }
}
