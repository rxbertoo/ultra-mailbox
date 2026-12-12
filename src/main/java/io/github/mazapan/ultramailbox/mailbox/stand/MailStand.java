package io.github.mazapan.ultramailbox.mailbox.stand;

import de.tr7zw.changeme.nbtapi.NBTEntity;
import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import io.github.mazapan.ultramailbox.utils.libs.ItemBuilder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MailStand {

    private final UltraMailBox plugin;

    private final UUID mailStandUUID;
    private final UUID ownerUUID;
    private final Location location;

    private final List<ArmorStand> armorStands;

    private final String name;
    private String permission;

    public MailStand(UltraMailBox plugin, String name, UUID mailStandUUID, UUID ownerUUID, Location location) {
        this.mailStandUUID = mailStandUUID;
        this.ownerUUID = ownerUUID;
        this.armorStands = new ArrayList<>();
        this.location = location;
        this.plugin = plugin;
        this.name = name;
    }

    public void create() {
        FileConfiguration config = plugin.getConfig();

        if (config.isSet("mailbox.armor-stand." + name)) {
            if (config.isSet("mailbox.armor-stand." + name + ".permission")) {
                permission = config.getString("mailbox.armor-stand." + name + ".permission");
            }
            this.createArmorStands();
        }
    }

    public void setPermission() {
        FileConfiguration config = plugin.getConfig();

        if (config.isSet("mailbox.armor-stand." + name)) {
            if (config.isSet("mailbox.armor-stand." + name + ".permission")) {
                permission = config.getString("mailbox.armor-stand." + name + ".permission");
            }
        }
    }

    private void createArmorStands() {
        FileConfiguration config = plugin.getConfig();
        double posY = location.getY();

        for (String key : config.getConfigurationSection("mailbox.armor-stand." + name + ".mailbox-stand").getKeys(false)) {
            ItemBuilder itemBuilder = null;

            if (config.isSet("mailbox.armor-stand." + name + ".mailbox-stand." + key + ".stand-head")) {
                itemBuilder = new ItemBuilder(Material.valueOf(config.getString("mailbox.armor-stand." + name + ".mailbox-stand." + key + ".stand-head")));

                if (config.isSet("mailbox.armor-stand." + name + ".mailbox-stand." + key + ".texture")) {
                    itemBuilder.setSkullBase64(config.getString("mailbox.armor-stand." + name + ".mailbox-stand." + key + ".texture"));
                }
            }

            if (config.isSet("mailbox.armor-stand." + name + ".mailbox-stand." + key + ".y-distance")) {
                location.add(0, config.getDouble("mailbox.armor-stand." + name + ".mailbox-stand." + key + ".y-distance"), 0);
            }

            ArmorStand armorStand = location.getWorld().spawn(location, ArmorStand.class, stand -> {
                stand.setGravity(false);
                stand.setInvisible(true);
                stand.setMarker(true);

                stand.setSmall(true);
                stand.setBasePlate(false);
                stand.setSilent(true);
                stand.setPersistent(true);
            });

            if (config.isSet("mailbox.armor-stand." + name + ".mailbox-stand." + key + ".hologram")) {
                armorStand.setCustomNameVisible(true);
                armorStand.setCustomName(MailUtils.colored(config.getString("mailbox.armor-stand." + name + ".mailbox-stand." + key + ".hologram")));
            }

            if (config.isSet("mailbox.armor-stand." + name + ".mailbox-stand." + key + ".clickable")) {
                armorStand.setMarker(!config.getBoolean("mailbox.armor-stand." + name + ".mailbox-stand." + key + ".clickable"));
            }

            if (config.isSet("mailbox.armor-stand." + name + ".mailbox-stand." + key + ".small")) {
                armorStand.setSmall(config.getBoolean("mailbox.armor-stand." + name + ".mailbox-stand." + key + ".small"));
            }

            if (itemBuilder != null) {
                armorStand.setHelmet(itemBuilder.toItemStack());
            }

            NBTEntity nbt = new NBTEntity(armorStand);
            nbt.getPersistentDataContainer().setUUID("mailbox-uuid", mailStandUUID);
            nbt.getPersistentDataContainer().setUUID("mailbox-owner-uuid", ownerUUID);

            armorStands.add(armorStand);
            location.setY(posY);
        }
    }

    @Nullable
    public String getPermission() {
        return permission;
    }

    public String getName() {
        return name;
    }


    public Location getLocation() {
        return location;
    }

    public UUID getOwner() {
        return ownerUUID;
    }

    /**
     * Get uuid of mail-stand.
     *
     * @return MailStand UUID
     */
    public UUID getMailStandUUID() {
        return mailStandUUID;
    }

    /**
     * Get all mailbox armor stands.
     *
     * @return List ArmorStands
     */
    public List<ArmorStand> getArmorStands() {
        return armorStands;
    }

    /**
     * Remove all mailbox armor stand.
     */
    public void remove() {
        armorStands.forEach(Entity::remove);
    }

    public String toString() {
        String loc = location.getWorld().getName() + "," + location.getX() + "," + location.getY() + "," + location.getZ() + "," + location.getYaw() + "," + location.getPitch();
        return loc + ":" + name + ":" + mailStandUUID.toString();
    }
}
