package io.github.mazapan.ultramailbox.mailbox.gui.all;

import de.tr7zw.changeme.nbtapi.NBT;
import de.tr7zw.changeme.nbtapi.iface.ReadableNBT;
import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.mailbox.gui.GUI;
import io.github.mazapan.ultramailbox.mailbox.gui.paginated.PlayerPage;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.*;

public class SelectPlayerGUI extends GUI {

    private final UltraMailBox plugin;
    private final Player player;

    private final Map<UUID, PlayerPage> playerPageMap = new HashMap<>();

    public SelectPlayerGUI(Player player, UltraMailBox plugin) {
        super("select-player-gui", plugin);
        this.player = player;
        this.plugin = plugin;
    }

    @Override
    public int getSlots() {
        return 54;
    }

    /**
     * Check player is click in the inventory.
     *
     * @param e Inventory Click Event
     */
    @Override
    public void handlerMenu(InventoryClickEvent e) {
        FileConfiguration config = plugin.getConfig();

        ReadableNBT nbt = NBT.readNbt(e.getCurrentItem());
        e.setCancelled(true);

        if (playerPageMap.containsKey(player.getUniqueId())) {
            if (nbt.hasTag("mailbox-actions")) {
                List<String> actionsList = MailUtils.bytesToList(nbt.getByteArray("mailbox-actions"));
                PlayerPage page = playerPageMap.get(player.getUniqueId());

                actionsList.forEach(actions -> {
                    if (actions.equalsIgnoreCase("[NEXT_PAGE]")) {
                        if (page.getPage() < getMaxPages()) {
                            page.setPage(page.getPage() + 1);
                            init();
                        }
                        return;
                    }

                    if (actions.equalsIgnoreCase("[OLD_PAGE]")) {
                        if (page.getPage() > 1) {
                            page.setPage(page.getPage() - 1);
                            init();
                        }
                        return;
                    }

                    if (actions.equalsIgnoreCase("[SEARCH_PLAYER]")) {
                        this.searchPlayer();
                    }
                });

            } else if (nbt.hasTag("mailbox-head")) {
                UUID uuid = UUID.fromString(nbt.getString("mailbox-head"));

                if (!config.getBoolean("config.send-yourself")) {
                    if (player.getUniqueId().equals(uuid)) {
                        return;
                    }
                }

                if (plugin.getMailBoxMap().containsKey(uuid)) {
                    MailBox mailBox = plugin.getMailBoxMap().get(uuid);

                    ConfirmLetterGUI gui = new ConfirmLetterGUI(player, plugin, uuid, false);
                    gui.getMailBoxTargetMap().put(player.getUniqueId(), mailBox);
                    gui.init();

                    MailUtils.playSound(plugin, player, "select-player");
                }
            }
        }
    }

    /**
     * Create new Inventory paginated
     **/
    @Override
    public void init() {
        this.create();

        PlayerPage page = playerPageMap.get(player.getUniqueId());
        List<UUID> uuids = new ArrayList<>(plugin.getMailBoxMap().keySet());

        int a = 10;

        for (int i = 28 * (page.getPage() - 1); i < uuids.size(); i++) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuids.get(i));

            if(offlinePlayer.getName() == null){
                continue;
            }

            getInventory().addItem(MailUtils.getItemPlaceholders("inventorys.select-player-gui.select-head", plugin, offlinePlayer));
            a++;
            if (a > 44) {
                break;
            }
        }
        player.openInventory(this.getInventory());
    }

    private void searchPlayer() {
        FileConfiguration messages = plugin.getLoader().getFilesManager().getMessagesFile();
        String[] title = MailUtils.colored(messages.getString("titles.search-player")).split(";");

        player.closeInventory();
        player.sendTitle(title[0], title[1], 8, 200, 0);
        player.sendMessage(MailUtils.colored(plugin.getPrefix() + messages.getString("search-player")));

        player.setMetadata("search-player", new FixedMetadataValue(plugin, "a"));
    }

    public int getMaxPages() {
        List<UUID> uuids = new ArrayList<>(plugin.getMailBoxMap().keySet());

        if (uuids.size() % 28 == 0) {
            return uuids.size() / 28;
        }
        return (uuids.size() / 28) + 1;
    }

    public Map<UUID, PlayerPage> getPlayerPageMap() {
        return playerPageMap;
    }
}


