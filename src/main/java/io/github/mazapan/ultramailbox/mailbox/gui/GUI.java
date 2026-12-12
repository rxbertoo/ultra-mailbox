package io.github.mazapan.ultramailbox.mailbox.gui;

import de.tr7zw.changeme.nbtapi.NBT;
import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import io.github.mazapan.ultramailbox.utils.libs.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public abstract class GUI implements InventoryHolder {

    private final UltraMailBox plugin;

    private final String path;
    private Inventory inventory;

    public GUI(String path, UltraMailBox plugin) {
        this.plugin = plugin;
        this.path = "mailbox.inventorys." + path;
    }

    public GUI create() {
        FileConfiguration config = plugin.getConfig();
        inventory = Bukkit.createInventory(this, this.getSlots(), MailUtils.colored(config.getString(path + ".title")));

        try {
            for (String key : config.getConfigurationSection(path + ".items").getKeys(false)) {
                ItemBuilder itemBuilder = new ItemBuilder(Material.valueOf(config.getString(path + ".items." + key + ".id")));

                if (config.isSet(path + ".items." + key + ".texture")) {
                    itemBuilder.setSkullBase64(config.getString(path + ".items." + key + ".texture"));
                }

                if (config.isSet(path + ".items." + key + ".owner")) {
                    itemBuilder.setSkullOwner(config.getString(path + ".items." + key + ".owner"));
                }

                if (config.isSet(path + ".items." + key + ".display_name")) {
                    itemBuilder.setName(config.getString(path + ".items." + key + ".display_name"));
                }

                if (config.isSet(path + ".items." + key + ".lore")) {
                    itemBuilder.setLore(config.getStringList(path + ".items." + key + ".lore"));
                }

                if (config.isSet(path + ".items." + key + ".model-data")) {
                    itemBuilder.setModelData(config.getInt(path + ".items." + key + ".model-data"));
                }


                if (config.isSet(path + ".items." + key + ".actions")) {

                    NBT.modify(itemBuilder.toItemStack(), nbt -> {
                        nbt.setByteArray("mailbox-actions", MailUtils.toListBytes(config.getStringList(path + ".items." + key + ".actions")));
                    });

                } else {
                    NBT.modify(itemBuilder.toItemStack(), nbt -> {
                        nbt.setString("mailbox-inventory-item", "mailbox");
                    });
                }

                if (config.isSet(path + ".items." + key + ".slots")) {
                    for (Integer slots : config.getIntegerList(path + ".items." + key + ".slots")) {
                        inventory.setItem(slots, itemBuilder.toItemStack());
                    }
                } else {
                    inventory.setItem(config.getInt(path + ".items." + key + ".slot"), itemBuilder.toItemStack());
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Has occurred error on create menu");
            e.printStackTrace();
        }
        return this;
    }

    public abstract void handlerMenu(InventoryClickEvent e);

    public abstract int getSlots();

    public abstract void init();


    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public String getPath() {
        return path;
    }
}
