package io.github.mazapan.ultramailbox.mailbox.gui.all;

import de.tr7zw.changeme.nbtapi.NBT;
import de.tr7zw.changeme.nbtapi.iface.ReadableNBT;
import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.mailbox.gui.GUI;
import io.github.mazapan.ultramailbox.mailbox.messages.MailMsg;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;


public class MailBoxGUI extends GUI {

    private final Player player;
    private final UltraMailBox plugin;

    public MailBoxGUI(Player player, UltraMailBox plugin) {
        super("mailbox-gui", plugin);
        this.player = player;
        this.plugin = plugin;
    }

    @Override
    public int getSlots() {
        return plugin.getConfig().getInt(this.getPath() + ".size");
    }

    @Override
    public void handlerMenu(InventoryClickEvent e) {
        ReadableNBT nbt = NBT.readNbt(e.getCurrentItem());
        e.setCancelled(true);

        if (nbt.hasTag("letter-index")) {
            if (e.getClick() == ClickType.LEFT) {
                openLetter(player, nbt);
                return;
            }
            if (e.getClick() == ClickType.RIGHT) {
                deleteLetter(player, nbt, false);
            }
        }

        if (nbt.hasTag("mailbox-actions")) {
            List<String> list = MailUtils.bytesToList(nbt.getByteArray("mailbox-actions"));
            e.setCancelled(true);

            list.forEach(a -> {
                String[] s = a.split(" ");

                if (s[0].equalsIgnoreCase("[CLEAN_MAILBOX]")) {
                    deleteLetter(player, nbt, true);
                }
            });
        }
    }

    @Override
    public void init() {
        this.create();
        if (plugin.getMailBoxMap().containsKey(player.getUniqueId())) {
            MailBox mailBox = plugin.getMailBoxMap().get(player.getUniqueId());

            for (int i = 0; i < mailBox.getMailMsg().size(); i++) {
                getInventory().addItem(this.createItem(mailBox.getMailMsg().get(i), i));

                if (i > 26) {
                    break;
                }
            }
        }
        player.openInventory(getInventory());
        MailUtils.playSound(plugin, player, "open-mailbox");
    }

    private ItemStack createItem(MailMsg mailMsg, int index) {
        ItemStack mailItem;

        if (mailMsg.isBook()) {
            mailItem = MailUtils.getItem("inventorys.mailbox-gui.letter-book", plugin);

        } else {
            mailItem = MailUtils.getItem("inventorys.mailbox-gui.letter-item", plugin);
            mailItem.setType(mailMsg.getItemStack().getType());
            mailItem.setAmount(mailMsg.getItemStack().getAmount());

            ItemMeta meta = mailItem.getItemMeta();

            if (mailMsg.getItemStack().getItemMeta().hasCustomModelData()) {
                meta.setCustomModelData(mailMsg.getItemStack().getItemMeta().getCustomModelData());
            }
            mailItem.setItemMeta(meta);
        }

        ItemMeta mailMeta = mailItem.getItemMeta();

        if (mailItem != null) {
            mailMeta.setDisplayName(mailMeta.getDisplayName()
                    .replaceAll("%player%", mailMsg.getAuthor())
                    .replaceAll("%date%", mailMsg.getDate())
                    .replaceAll("%read%", readString(mailMsg.isRead())));

            if (mailMeta.getLore() != null) {
                List<String> lore = new ArrayList<>();

                for (String s : mailMeta.getLore()) {
                    lore.add(MailUtils.colored(s)
                            .replaceAll("%player%", mailMsg.getAuthor())
                            .replaceAll("%date%", mailMsg.getDate())
                            .replaceAll("%read%", readString(mailMsg.isRead())));
                }
                mailMeta.setLore(lore);
            }
            mailItem.setItemMeta(mailMeta);

            NBT.modify(mailItem, nbt -> {
                nbt.setInteger("letter-index", index);
            });
        }
        return mailItem;
    }

    private void deleteLetter(Player player, ReadableNBT nbt, boolean deleteAll) {
        MailBox mailBox = plugin.getMailBoxMap().get(player.getUniqueId());
        FileConfiguration config = plugin.getConfig();

        if (deleteAll) {
            if (mailBox.getMailMsg().size() > 0) {
                mailBox.getMailMsg().clear();
                MailUtils.playSound(plugin, player, "delete-letter");
                init();
            }
        } else {
            if (!config.getBoolean("config.delete-letter")) return;
            MailMsg mailMsg = mailBox.getMailMsg().get(nbt.getInteger("letter-index"));
            mailBox.getMailMsg().remove(mailMsg);
            MailUtils.playSound(plugin, player, "delete-letter");
            init();
        }
    }

    private void openLetter(Player player, ReadableNBT nbt) {
        MailBox mailBox = plugin.getMailBoxMap().get(player.getUniqueId());
        MailMsg mailMsg = mailBox.getMailMsg().get(nbt.getInteger("letter-index"));

        mailMsg.setRead(true);
        player.closeInventory();

        if (mailMsg.isBook()) {
            player.openBook(mailMsg.getItemStack());

        } else {
            if (player.getInventory().firstEmpty() != -1) {
                player.getInventory().addItem(mailMsg.getItemStack());

            } else {
                player.getLocation().getWorld().dropItem(player.getLocation(), mailMsg.getItemStack());
            }
            player.playSound(player.getLocation(), Sound.ENTITY_CHICKEN_EGG, 1, 2);
            mailBox.getMailMsg().remove(mailMsg);
        }

        MailUtils.playSound(plugin, player, "select-player");
    }


    private String readString(boolean read) {
        FileConfiguration config = plugin.getConfig();
        return read ? MailUtils.colored(config.getString("config.mail-letter-read.read")) : MailUtils.colored(config.getString("config.mail-letter-read.unread"));
    }
}
