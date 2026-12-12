package io.github.mazapan.ultramailbox.mailbox.methods;

import de.tr7zw.changeme.nbtapi.NBTEntity;
import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.api.events.MailReceivedEvent;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.mailbox.messages.MailMsg;
import io.github.mazapan.ultramailbox.mailbox.stand.MailStand;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class MailMethod {

    private final UltraMailBox plugin;

    public MailMethod(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    /**
     * Remove MailStand and remove at Player mailbox.
     *
     * @param player     Player
     * @param armorStand Clicked ArmorStand
     */
    public void removeMailStand(Player player, ArmorStand armorStand) {
        NBTEntity nbt = new NBTEntity(armorStand);

        if (nbt.getPersistentDataContainer().hasKey("mailbox-uuid")) {

            // Get uuid at mail-stand nbt.
            UUID ownerUUID = nbt.getPersistentDataContainer().getUUID("mailbox-owner-uuid");
            UUID mailUUID = nbt.getPersistentDataContainer().getUUID("mailbox-uuid");

            // Get mail-stand and mailbox at uuids.
            MailStand mailStand = getMailStandAtUUID(ownerUUID, mailUUID);
            MailBox mailBox = plugin.getMailBoxMap().get(ownerUUID);

            // Drop mailbox item at mail-stand location.
            mailStand.getLocation().getWorld().dropItem(mailStand.getLocation(), MailUtils.getItem("mailbox-item", plugin));
            MailUtils.playSound(plugin, player, "remove-mailbox");

            mailStand.remove();

            mailBox.getMailStands().remove(mailStand);

            if (mailBox.getMailStands().size() < 1) plugin.getMailBoxMap().remove(ownerUUID);
        }
    }

    /**
     * Create mailbox stand and remove mailbox item.
     *
     * @param player Player owner of MailBox
     */
    public void createMailStand(Player player, ItemStack itemHand, Location blockLocation) {
        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();
        FileConfiguration config = plugin.getConfig();

        // Check player world, if the player world is disabled cancel create mailbox.
        if (config.getBoolean("config.disable-worlds.enable")) {
            List<String> worlds = config.getStringList("config.disable-worlds.worlds");
            if (worlds.stream().anyMatch(s -> s.equalsIgnoreCase(player.getWorld().getName()))) {
                return;
            }
        }

        // Set mailbox direction at player direction.
        blockLocation.setDirection(player.getLocation().getDirection());

        // Creating new mail-stand at player location.
        MailStand mailStand = new MailStand(plugin, "mailbox-default",
                UUID.randomUUID(),
                player.getUniqueId(),
                blockLocation);

        MailBox mailBox;

        /*
         - Check the player is really have mailbox.
         */
        if (plugin.getMailBoxMap().containsKey(player.getUniqueId())) {
            mailBox = plugin.getMailBoxMap().get(player.getUniqueId());

            if (mailBox.getMailStands().size() + 1 > MailUtils.limitPermission(player, "ultramailbox.limit")) {
                player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("error-max-mailbox")));
                return;
            }

            mailStand.create();
            mailBox.getMailStands().add(mailStand);

        } else {
            /*
              - Create new mailbox if the player is not have mailbox.
             */
            mailStand.create();

            mailBox = new MailBox(UUID.randomUUID());
            mailBox.getMailStands().add(mailStand);

            plugin.getMailBoxMap().put(player.getUniqueId(), mailBox);
        }
        if (itemHand.getAmount() > 1) {
            itemHand.setAmount(itemHand.getAmount() - 1);

        } else {
            MailUtils.removeItemHand(player, itemHand);
        }
        MailUtils.playSound(plugin, player, "place-mailbox");
    }


    public void sendLetter(UUID targetUUID, Player player, ItemStack itemStack) {
        MailBox mailBox = plugin.getMailBoxMap().get(targetUUID);
        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();
        FileConfiguration config = plugin.getConfig();

        if (mailBox.getMailOptions().isEnableMessages() && Bukkit.getPlayer(targetUUID) != null) {
            Player target = Bukkit.getPlayer(targetUUID);

            MailUtils.playSound(plugin, target, "letter-receive");

            if (MailUtils.isBook(itemStack)) {
                target.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("target-send-letter")));
                String[] s = messages.getString("titles.received-letter").split(";");
                target.sendTitle(MailUtils.coloredPAPI(s[0], target), MailUtils.coloredPAPI(s[1], target));

            } else {
                target.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("target-send-item")));

                String[] s = messages.getString("titles.received-item").split(";");
                target.sendTitle(MailUtils.coloredPAPI(s[0], target), MailUtils.coloredPAPI(s[1], target));
            }
        }

        // Creating a new letter.
        MailMsg mailMsg = new MailMsg(itemStack);

        if (!MailUtils.isBook(itemStack)) {
            mailMsg.setBook(false);
        }

        mailMsg.setAuthor(player.getName());
        Date date = new Date();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(config.getString("config.date-format"));

        mailMsg.setDate(simpleDateFormat.format(date));
        mailBox.getMailMsg().add(mailMsg);

        // Call custom event MailReceiveEvent.
        MailReceivedEvent mailReceivedEvent = new MailReceivedEvent(mailMsg, Bukkit.getOfflinePlayer(targetUUID), player);
        Bukkit.getPluginManager().callEvent(mailReceivedEvent);

        if (mailMsg.isBook()) {
            player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("success-send-letter")));
        } else {
            player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("success-send-item")));
        }

        MailUtils.playSound(plugin, player, "success-send-letter");
        player.closeInventory();
    }

    public int getUnreadLetters(MailBox mailBox) {
        int read = 0;

        for (MailMsg mailMsg : mailBox.getMailMsg()) {
            if (!mailMsg.isRead()) read++;
        }
        return read;
    }

    public int getReadLetters(MailBox mailBox) {
        int read = 0;

        for (MailMsg mailMsg : mailBox.getMailMsg()) {
            if (mailMsg.isRead()) read++;
        }
        return read;
    }

    public int getUnReadItems(MailBox mailBox) {
        int item = 0;

        for (MailMsg mailMsg : mailBox.getMailMsg()) {
            if (!mailMsg.isRead() && !mailMsg.isBook()) item++;
        }
        return item;
    }


    /**
     * Create a custom mailbox block recipe.
     */
    public void registerRecipeMailBox() {
        FileConfiguration config = plugin.getConfig();

        // Check the recipe is enabled in config.
        if (!config.getBoolean("mailbox.crafting-recipe.enable")) {
            return;
        }

        try {
            // Creating new mailbox recipe.
            NamespacedKey key = new NamespacedKey(plugin, "mailbox_block");
            ShapedRecipe recipe = new ShapedRecipe(key, MailUtils.getItem("mailbox-item", plugin));

            List<String> pattern = config.getStringList("mailbox.crafting-recipe.pattern");
            pattern.replaceAll(s -> s.replaceAll(" ", ""));

            recipe.shape(pattern.get(0), pattern.get(1), pattern.get(2));

            for (String path : config.getConfigurationSection("mailbox.crafting-recipe.recipe").getKeys(false)) {
                recipe.setIngredient(path.charAt(0), Material.valueOf(config.getString("mailbox.crafting-recipe.recipe." + path)));
            }
            Bukkit.addRecipe(recipe);

        } catch (Exception e) {
            plugin.getLogger().warning("Han error occurred on register custom recipe.");
            e.printStackTrace();
        }
    }

    /**
     * Get MailStand with custom mail-stand uuid
     *
     * @param ownerUUID MailBox owner UUID
     * @param mailUUID  Mailbox Custom UUID
     * @return MailStand
     */
    public MailStand getMailStandAtUUID(UUID ownerUUID, UUID mailUUID) {
        if (plugin.getMailBoxMap().containsKey(ownerUUID)) {
            for (MailStand mailStand : plugin.getMailBoxMap().get(ownerUUID).getMailStands()) {
                if (mailStand.getMailStandUUID().equals(mailUUID)) {
                    return mailStand;
                }
            }
        }
        return null;
    }


    /**
     * Spawn Particles in mailbox stand location.
     */
    public void spawnParticles() {
        FileConfiguration config = plugin.getConfig();

        plugin.getMailBoxMap().values().stream().filter(mailBox -> mailBox.getMailOptions().isParticles() && getUnreadLetters(mailBox) > 0).forEach(mailBox -> {
            for (MailStand mailStand : mailBox.getMailStands()) {

                Particle particle = Particle.valueOf(config.getString("mailbox.mailbox-particles.particle"));
                int y = config.getInt("mailbox.mailbox-particles.y-distance");
                int amount = config.getInt("mailbox.mailbox-particles.amount");

                mailStand.getLocation().getWorld().spawnParticle(particle, mailStand.getLocation().clone().add(0, y, 0), amount, 0, 0, 0, 0);
            }
        });
    }


    /**
     * Load all nearby mailboxes at player location.
     * every 5 seconds.
     */
    public void loadNearbyMailboxes() {
        MailMethod mailMethod = new MailMethod(plugin);

        for (Player player : plugin.getServer().getOnlinePlayers()) {
            List<ArmorStand> armorStandsList = player.getNearbyEntities(20, 20, 20).stream()
                    .filter(entity -> new NBTEntity(entity).getPersistentDataContainer().hasTag("mailbox-uuid"))
                    .map(entity -> (ArmorStand) entity).collect(Collectors.toList());

            for (ArmorStand armorStand : armorStandsList) {
                NBTEntity nbt = new NBTEntity(armorStand);

                UUID mailStandUUID = nbt.getPersistentDataContainer().getUUID("mailbox-uuid");
                UUID ownerUUID = nbt.getPersistentDataContainer().getUUID("mailbox-owner-uuid");

                MailStand mailStand = mailMethod.getMailStandAtUUID(ownerUUID, mailStandUUID);
                List<ArmorStand> nearbyStands = MailUtils.getNearbyMail(armorStand.getLocation(), mailStandUUID, 10);

                if (nearbyStands != null) {
                    if (mailStand == null) {
                        nearbyStands.forEach(ArmorStand::remove);
                        continue;
                    }

                    if (mailStand.getArmorStands().isEmpty()) {
                        mailStand.getArmorStands().addAll(nearbyStands);
                    }
                }
            }
        }
    }
}
