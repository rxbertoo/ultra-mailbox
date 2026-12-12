package io.github.mazapan.ultramailbox.listener;

import de.tr7zw.changeme.nbtapi.NBT;
import de.tr7zw.changeme.nbtapi.NBTEntity;
import de.tr7zw.changeme.nbtapi.iface.ReadableNBT;
import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.api.hooks.build.BuildHook;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.mailbox.gui.all.ConfirmLetterGUI;
import io.github.mazapan.ultramailbox.mailbox.gui.all.MailBoxGUI;
import io.github.mazapan.ultramailbox.mailbox.methods.MailMethod;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import io.github.mazapan.ultramailbox.utils.libs.KatsuUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.meta.BookMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerListener implements Listener {

    private final UltraMailBox plugin;

    public PlayerListener(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    /**
     * Check player is interacted at a mailbox
     * and open mailbox menu.
     *
     * @param e Player open MailBox Menu
     */
    @EventHandler
    public void onMailBoxInteract(PlayerInteractAtEntityEvent e) {
        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();

        Player player = e.getPlayer();

        if (e.getRightClicked().getType() == EntityType.ARMOR_STAND) {
            NBTEntity nbt = new NBTEntity(e.getRightClicked());

            if (nbt.getPersistentDataContainer().hasTag("mailbox-uuid")) {
                UUID ownerUUID = nbt.getPersistentDataContainer().getUUID("mailbox-owner-uuid");

                e.setCancelled(true);

                // Check the player have mailbox.
                if (!plugin.getMailBoxMap().containsKey(player.getUniqueId())) {
                    player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("no-mailbox")));
                    return;
                }

                // Check mailbox is clicked, and check the mailbox owner is at player.
                if (!player.getUniqueId().equals(ownerUUID)) {
                    player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("unowned-mailbox")
                            .replaceAll("%player%", Bukkit.getOfflinePlayer(ownerUUID).getName())));
                    return;
                }
                // Open Mailbox main menu.
                new MailBoxGUI(player, plugin).init();
            }
        }
    }

    /**
     * Check player is place mailbox item
     * and generate mailbox-stand.
     *
     * @param e Place MailBox Event
     */
    @EventHandler(priority = EventPriority.LOW)
    public void onPlaceBlock(BlockPlaceEvent e) {
        Player player = e.getPlayer();

        if (!e.isCancelled() && e.getItemInHand().getType() != Material.AIR) {
            ReadableNBT nbt = NBT.readNbt(e.getItemInHand());
            Location location = e.getBlock().getLocation();

            MailMethod method = new MailMethod(plugin);
            BuildHook buildHook = new BuildHook(plugin);

            FileConfiguration messages = plugin.getLoader()
                    .getFilesManager()
                    .getMessagesFile();

            if (nbt.hasTag("mailbox-item")) {
                if (!buildHook.canPlace(player, location)) {
                    player.sendMessage(KatsuUtils.coloredHex(plugin.getPrefix() + messages.getString("hooks-deny")));
                    e.setCancelled(true);
                    return;
                }

                // Create a new mail-stand at block location.
                method.createMailStand(player,
                        e.getItemInHand(),
                        e.getBlock().getLocation().add(0.5, 0, 0.5));

                e.setCancelled(true);
            }
        }
    }

    /**
     * Check the player is join, and if the player have
     * unread letters send notify message.
     *
     * @param e Check player is join at server
     */
    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();
        FileConfiguration config = plugin.getConfig();

        MailMethod method = new MailMethod(plugin);
        Player player = e.getPlayer();

        if (!plugin.getMailBoxMap().containsKey(player.getUniqueId())) {
            if (config.getBoolean("config.join-mail-data")) {
                // Create a new mailbox data
                MailBox mailBox = new MailBox(UUID.randomUUID());
                plugin.getMailBoxMap().put(player.getUniqueId(), mailBox);
            }
            return;
        }

        if (!config.getBoolean("config.join-message.enable")) return;
        MailBox mailBox = plugin.getMailBoxMap().get(player.getUniqueId());
        int delay = config.getInt("config.join-message.delay-on-join");

        // Check the player is have unread letters.
        if (method.getUnreadLetters(mailBox) > 0) {

            // Create delay on player is join at server.
            String message = MailUtils.coloredPAPI(plugin.getPrefix() + messages.getString("notify-enter-player"), player).replaceAll("%amount%", String.valueOf(method.getUnreadLetters(mailBox)));
            Bukkit.getScheduler().scheduleSyncDelayedTask(plugin, () -> player.sendMessage(message), delay * 20L);
        }
    }

    /**
     * Cancel event if the player don't have permission.
     *
     * @param e Check item craft is a mailbox block
     */
    @EventHandler
    public void onItemCraft(CraftItemEvent e) {
        FileConfiguration config = plugin.getConfig();
        Player player = (Player) e.getWhoClicked();

        if (e.getRecipe().getResult().getType() != Material.AIR) {
            ReadableNBT nbt = NBT.readNbt(e.getRecipe().getResult());

            if (nbt.hasTag("mailbox-item")) {
                // Check if is craft permission is an enabled.
                if (!config.getBoolean("mailbox.crafting-recipe.mailbox-permission.enable")) {
                    return;
                }

                // Check the player have permission.
                if (!player.hasPermission(config.getString("mailbox.crafting-recipe.mailbox-permission.permission"))) {
                    e.setCancelled(true);
                }
            }
        }
    }

    /**
     * Cancel damage at mailbox stand
     *
     * @param e Damage at MailBox Stand
     */
    @EventHandler
    public void onDamageMail(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player && e.getEntity() instanceof ArmorStand) {
            MailMethod method = new MailMethod(plugin);
            Player player = (Player) e.getDamager();

            NBTEntity nbt = new NBTEntity(e.getEntity());

            if (nbt.getPersistentDataContainer().hasKey("mailbox-uuid")) {
                e.setCancelled(true);

                UUID ownerUUID = nbt.getPersistentDataContainer().getUUID("mailbox-owner-uuid");
                FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();
                FileConfiguration config = plugin.getConfig();

                if (player.getUniqueId().equals(ownerUUID) || player.isOp()) {
                    if (config.getBoolean("config.sneak-remove-mailbox") && !player.isSneaking()) {
                        player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("sneak-remove")));
                        return;
                    }

                    method.removeMailStand(player, (ArmorStand) e.getEntity());
                }
            }
        }
    }

    /**
     * Check player is edit book and
     * apply custom configs.
     *
     * @param e Player Edit Book
     */
    @EventHandler
    public void onSignBook(PlayerEditBookEvent e) {
        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();
        FileConfiguration config = plugin.getConfig();
        Player player = e.getPlayer();

        // Check if the book is excess the max-pages.
        if (config.getBoolean("config.books-config.max-pages.enable")) {
            int max = config.getInt("config.books-config.max-pages.pages");

            if (e.getNewBookMeta().getPageCount() > max) {
                e.setCancelled(true);
                player.sendMessage(MailUtils.colored(messages.getString("max-pages").replaceAll("%max%", String.valueOf(max))));
            }
        }

        // Check if enable and colored book pages.
        if (config.getBoolean("config.books-config.colored-books")) {
            if (!e.isSigning()) return;

            BookMeta bookMeta = e.getNewBookMeta();
            List<String> pages = new ArrayList<>();

            for (String page : bookMeta.getPages()) {
                pages.add(MailUtils.coloredPAPI(page, player));
            }
            bookMeta.setPages(pages);
            e.setNewBookMeta(bookMeta);
        }
    }

    /**
     * Check mailbox is hit by projectile
     * cancel event.
     *
     * @param event ProjectileHitEvent
     */
    @EventHandler
    public void onHitProjectile(ProjectileHitEvent event) {
        if (event.getHitEntity() instanceof ArmorStand) {
            NBTEntity nbtEntity = new NBTEntity(event.getHitEntity());

            if (nbtEntity.getPersistentDataContainer().hasTag("mailbox-uuid")) {
                event.setCancelled(true);
            }
        }
    }

    /**
     * Easy search player with write name on chat.
     *
     * @param e PlayerChatEvent
     */

    @EventHandler
    public void onChatEvent(AsyncPlayerChatEvent e) {
        String message = e.getMessage();
        Player player = e.getPlayer();

        if (player.hasMetadata("search-player")) {
            e.setCancelled(true);

            if (message.toLowerCase().startsWith("exit")) {
                player.removeMetadata("search-player", plugin);
                return;
            }
            OfflinePlayer target = Bukkit.getOfflinePlayer(message);

            if (!plugin.getMailBoxMap().containsKey(target.getUniqueId())) {
                player.sendMessage(MailUtils.colored(plugin.getPrefix() + "&cThe player has never used a mailbox"));
                player.removeMetadata("search-player", plugin);
                player.sendTitle(" ", " ");
                return;
            }

            player.sendTitle(" ", " ");
            player.removeMetadata("search-player", plugin);

            ConfirmLetterGUI gui = new ConfirmLetterGUI(player, plugin, target.getUniqueId(), false);
            MailBox mailBox = plugin.getMailBoxMap().get(target.getUniqueId());

            gui.getMailBoxTargetMap().put(player.getUniqueId(), mailBox);
            Bukkit.getScheduler().runTask(plugin, gui::init);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player player = e.getPlayer();

        if (player.hasMetadata("search-player")) {
            player.removeMetadata("search-player", plugin);
        }
    }
}
