package io.github.mazapan.ultramailbox.utils;

import de.tr7zw.changeme.nbtapi.NBT;
import de.tr7zw.changeme.nbtapi.NBTEntity;
import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.utils.libs.ItemBuilder;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class MailUtils {

    public static String coloredPAPI(String message, Player player) {
        return Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null ? colored(PlaceholderAPI.setPlaceholders(player, message)) : colored(message);
    }

    public static String colored(String message) {
        Pattern pattern = Pattern.compile("#[a-fA-F0-9]{6}");
        Matcher matcher = pattern.matcher(message);

        while (matcher.find()) {
            String hexCode = message.substring(matcher.start(), matcher.end());
            String replaceSharp = hexCode.replace('#', 'x');

            char[] ch = replaceSharp.toCharArray();
            StringBuilder builder = new StringBuilder("");
            for (char c : ch) {
                builder.append("&" + c);
            }
            message = message.replace(hexCode, builder.toString());
            matcher = pattern.matcher(message);
        }
        return ChatColor.translateAlternateColorCodes('&', message);
    }


    public static void removeItemHand(Player player, ItemStack itemStack) {
        if (player.getInventory().getItemInMainHand().isSimilar(itemStack)) {
            player.getInventory().setItemInMainHand(null);

        } else if (player.getInventory().getItemInOffHand().isSimilar(itemStack)) {
            player.getInventory().setItemInOffHand(null);
        }
    }


    /**
     * Play sound at player location, and get sound in the config.
     *v
     * @param plugin Plugin Main
     * @param player Player
     * @param path   String config path
     */
    public static void playSound(UltraMailBox plugin, Player player, String path) {
        FileConfiguration config = plugin.getConfig();
        String[] s = config.getString("config.sounds." + path).split(";");

        if (s[0].equalsIgnoreCase("none")) return;

        player.playSound(player.getLocation(), Sound.valueOf(s[0]), Float.parseFloat(s[1]), Float.parseFloat(s[2]));
    }

    public static ItemStack getItem(String path, UltraMailBox plugin) {
        FileConfiguration config = plugin.getConfig();

        ItemBuilder itemBuilder = new ItemBuilder(Material.valueOf(config.getString("mailbox." + path + ".id")));

        if (config.isSet("mailbox." + path + ".texture")) {
            itemBuilder.setSkullBase64(config.getString("mailbox." + path + ".texture"));
        }

        if (config.isSet("mailbox." + path + ".lore")) {
            itemBuilder.setLore(config.getStringList("mailbox." + path + ".lore"));
        }
        if (config.isSet("mailbox." + path + ".display_name")) {
            itemBuilder.setName(config.getString("mailbox." + path + ".display_name"));
        }
        if (config.isSet("mailbox." + path + ".model-data")) {
            itemBuilder.setModelData(config.getInt("mailbox." + path + ".model-data"));
        }

        NBT.modify(itemBuilder.toItemStack(), nbt -> {
            nbt.setString("mailbox-item", "item");
        });

        return itemBuilder.toItemStack();
    }


    public static ItemStack getItemPlaceholders(String path, UltraMailBox plugin, OfflinePlayer player) {
        FileConfiguration config = plugin.getConfig();

        ItemBuilder itemBuilder = new ItemBuilder(Material.valueOf(config.getString("mailbox." + path + ".id")));

        if (config.isSet("mailbox." + path + ".texture")) {
            itemBuilder.setSkullBase64(config.getString("mailbox." + path + ".texture"));
        }
        if (config.isSet("mailbox." + path + ".owner")) {
            if (player != null) {
                itemBuilder.setSkullOwner(config.getString("mailbox." + path + ".owner").replaceAll("%player%", player.getName()));

            } else {
                itemBuilder.setSkullOwner(config.getString("mailbox." + path + ".owner"));
            }
        }
        if (config.isSet("mailbox." + path + ".lore")) {
            itemBuilder.setLore(config.getStringList("mailbox." + path + ".lore"));
        }
        if (config.isSet("mailbox." + path + ".display_name")) {
            if (player != null) {
                itemBuilder.setName(config.getString("mailbox." + path + ".display_name").replaceAll("%player%", player.getName()));

            } else {
                itemBuilder.setName(config.getString("mailbox." + path + ".display_name"));
            }
        }
        if (config.isSet("mailbox." + path + ".model-data")) {
            itemBuilder.setModelData(config.getInt("mailbox." + path + ".model-data"));
        }

        NBT.modify(itemBuilder.toItemStack(), nbt -> {
            nbt.setString("mailbox-head", player.getUniqueId().toString());
        });
        return itemBuilder.toItemStack();
    }

    public static boolean isBook(ItemStack itemStack) {
        if (itemStack != null) {
            return itemStack.getType() == Material.WRITTEN_BOOK;
        }
        return false;
    }

    public static int limitPermission(Player player, String permission) {
        if (player.isOp()) return 100;
        for (int i = 1; i < 100; i++) {
            if (player.hasPermission(permission + "." + i)) {
                return i;
            }
        }
        return 2;
    }

    public static byte[] toListBytes(List<String> list)  {

        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            oos.writeObject(list);
            return bos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public static List<String> bytesToList(byte[] bytes)  {

        try {
            ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
            ObjectInputStream ois = new ObjectInputStream(bis);
            return (List<String>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    /*
    public static List<ArmorStand> getMailStand(UUID mailStandUUID, Location location) {
        List<ArmorStand> standList = new ArrayList<>();

        if (!location.getChunk().isLoaded()) {
            location.getWorld().loadChunk(location.getChunk());
        }

        List<ArmorStand> chunkEntities = Arrays.stream(location.getChunk().getEntities())
                .filter(entity -> entity.getType() == EntityType.ARMOR_STAND)
                .map(entity -> (ArmorStand) entity).collect(Collectors.toList());

        for (ArmorStand armorStand : chunkEntities) {
            NBTEntity nbtEntity = new NBTEntity(armorStand);

            if (nbtEntity.getPersistentDataContainer().hasTag("mailbox-uuid") && nbtEntity.getPersistentDataContainer().getUUID("mailbox-uuid").equals(mailStandUUID)) {
                standList.add(armorStand);
            }
        }
        return standList.isEmpty() ? null : standList;
    }

    public static void removeNearby(Location location, int distance) {
        List<ArmorStand> nearbyList = location.getWorld().getNearbyEntities(location, distance, distance, distance).stream()
                .filter(entity -> entity.getType() == EntityType.ARMOR_STAND)
                .map(entity -> (ArmorStand) entity).collect(Collectors.toList());

        for (ArmorStand armorStand : nearbyList) {
            NBTEntity nbtEntity = new NBTEntity(armorStand);

            if (nbtEntity.getPersistentDataContainer().hasTag("mailbox-uuid")) {
                armorStand.remove();
            }
        }
    }

    public static void removeMailBoxStands() {
        for (MailBox mailBox : UltraMailBox.getInstance().getMailBoxMap().values()) {
            for (MailStand mailStand : mailBox.getMailStands()) {
                removeNearby(mailStand.getLocation(), 3);
            }
        }
    }
     */

    public static List<ArmorStand> getNearbyMail(Location location, UUID mailStandUUID, int distance) {
        List<ArmorStand> nearbyList = location.getWorld().getNearbyEntities(location, distance, distance, distance).stream()
                .filter(entity -> entity.getType() == EntityType.ARMOR_STAND)
                .map(entity -> (ArmorStand) entity).collect(Collectors.toList());

        List<ArmorStand> standList = new ArrayList<>();

        for (ArmorStand armorStand : nearbyList) {
            NBTEntity nbt = new NBTEntity(armorStand);

            if (nbt.getPersistentDataContainer().hasTag("mailbox-uuid") && nbt.getPersistentDataContainer().getUUID("mailbox-uuid").equals(mailStandUUID)) {
                standList.add(armorStand);
            }
        }
        return standList.isEmpty() ? null : standList;
    }
}
