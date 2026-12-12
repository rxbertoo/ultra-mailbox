package io.github.mazapan.ultramailbox.mailbox.gui.all;

import de.tr7zw.changeme.nbtapi.NBT;
import de.tr7zw.changeme.nbtapi.iface.ReadableNBT;
import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.api.events.MailSendEvent;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.mailbox.gui.GUI;
import io.github.mazapan.ultramailbox.mailbox.methods.MailMethod;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ConfirmLetterGUI extends GUI {

    private final UltraMailBox plugin;
    private final Player player;

    private final UUID targetUUID;
    private ItemStack itemStack;

    private final boolean everyone;

    private final Map<UUID, MailBox> mailBoxTargetMap = new HashMap<>();

    public ConfirmLetterGUI(Player player, UltraMailBox plugin, UUID targetUUID, boolean everyone) {
        super("confirm-letter-gui", plugin);
        this.targetUUID = targetUUID;
        this.everyone = everyone;
        this.player = player;
        this.plugin = plugin;
    }

    @Override
    public int getSlots() {
        return plugin.getConfig().getInt(getPath() + ".size");
    }

    @Override
    public void handlerMenu(InventoryClickEvent e) {
        FileConfiguration config = plugin.getConfig();

        ReadableNBT nbt = NBT.readNbt(e.getCurrentItem());

        int letterSlot = config.getInt("mailbox.inventorys.confirm-letter-gui.letter-slot");

        if (nbt.hasTag("mailbox-actions")) {
            List<String> stringList = MailUtils.bytesToList(nbt.getByteArray("mailbox-actions"));

            for (String list : stringList) {
                String[] s = list.split(" ");

                if (s[0].equalsIgnoreCase("[DECLINE]")) {
                    player.closeInventory();
                    e.setCancelled(true);
                    return;
                }

                if (s[0].equalsIgnoreCase("[ACCEPT]")) {
                    e.setCancelled(true);
                    sendTargetLetter(player, e.getInventory(), letterSlot);
                    return;
                }
            }
        }

        if (nbt.hasTag("mailbox-letter-slot-item")) {
            e.setCancelled(true);

            if (e.getCursor() != null && e.getCursor().getType() != Material.AIR) {
                ItemStack current = e.getCursor();

                player.setItemOnCursor(new ItemStack(Material.AIR));
                e.getInventory().setItem(letterSlot, current);
            }
            return;
        }

        if (e.getClickedInventory() != null && e.getSlot() == letterSlot) {
            if (e.getClickedInventory().getHolder() instanceof ConfirmLetterGUI) {
                ItemStack book = e.getCurrentItem();

                player.setItemOnCursor(book);
                e.getInventory().setItem(letterSlot, itemStack);

                e.setCancelled(true);
            }
        }
    }

    @Override
    public void init() {
        create();
        addInventoryItems();
        player.openInventory(getInventory());
    }

    private void addInventoryItems() {
        FileConfiguration config = plugin.getConfig();

        itemStack = MailUtils.getItem("inventorys.confirm-letter-gui.letter-slot-item", plugin);
        NBT.modify(itemStack, nbt ->  {
            nbt.setString("mailbox-letter-slot-item", "item-stack");
        });

        getInventory().setItem(config.getInt("mailbox.inventorys.confirm-letter-gui.letter-slot"), itemStack);
    }


    private void sendTargetLetter(Player player, Inventory inventory, int slot) {
        if (inventory.getItem(slot) == null) {
            MailUtils.playSound(plugin, player, "error-letter-mailbox");
            return;
        }

        MailMethod method = new MailMethod(plugin);
        ItemStack book = inventory.getItem(slot);

        FileConfiguration config = plugin.getConfig();
        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();

        if (config.getStringList("config.black-list-items").stream().anyMatch(s -> s.equalsIgnoreCase(book.getType().toString()))) {
            MailUtils.playSound(plugin, player, "error-letter-mailbox");
            return;
        }
        if (!config.getBoolean("config.send-items-mailbox")) {
            MailUtils.playSound(plugin, player, "error-letter-mailbox");
            return;
        }

        if (book.getType() == Material.WRITABLE_BOOK || book.getType() == Material.BOOK) {
            MailUtils.playSound(plugin, player, "error-letter-mailbox");
            player.sendMessage(MailUtils.coloredPAPI(plugin.getPrefix() + config.getString("writable-book"), player));
            return;
        }

        if (MailUtils.isBook(book) && book.getAmount() > 2) {
            MailUtils.playSound(plugin, player, "error-letter-mailbox");
            return;
        }

        Material slotMaterial = Material.valueOf(config.getString("mailbox.inventorys.confirm-letter-gui.letter-slot-item.id"));

        if (book.getType() == slotMaterial) {
            MailUtils.playSound(plugin, player, "error-letter-mailbox");
            return;
        }

        // Call custom event.
        if (targetUUID != null) {
            MailSendEvent mailSendEvent = new MailSendEvent(player, Bukkit.getOfflinePlayer(targetUUID));
            Bukkit.getPluginManager().callEvent(mailSendEvent);

            // Check event MailSendEvent is cancel.
            if (mailSendEvent.isCancelled()) {
                return;
            }
        }

        // Check the book is not empty.
        if (MailUtils.isBook(book) && book.getItemMeta() != null) {
            BookMeta meta = (BookMeta) book.getItemMeta();
            if (meta.getPages().isEmpty()) {
                return;
            }
        }
        inventory.remove(book);

        if (everyone) {
            for (UUID uuid : plugin.getMailBoxMap().keySet()) {
                method.sendLetter(uuid, player, book);
            }
            return;
        }
        method.sendLetter(targetUUID, player, book);
    }

    public Map<UUID, MailBox> getMailBoxTargetMap() {
        return mailBoxTargetMap;
    }

    public UUID getTargetUUID() {
        return targetUUID;
    }
}
