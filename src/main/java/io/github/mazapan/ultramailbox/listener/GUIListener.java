package io.github.mazapan.ultramailbox.listener;

import de.tr7zw.changeme.nbtapi.NBT;
import de.tr7zw.changeme.nbtapi.iface.ReadableNBT;
import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.gui.GUI;
import io.github.mazapan.ultramailbox.mailbox.gui.all.ConfirmLetterGUI;
import io.github.mazapan.ultramailbox.mailbox.gui.methods.GUIMethods;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryHolder;

public class GUIListener implements Listener {

    private final UltraMailBox plugin;

    public GUIListener(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    /**
     * Check player is click in inventy and
     * execute all actions.
     *
     * @param e Click in mailbox inventory.
     */

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        GUIMethods guiMethods = new GUIMethods(plugin);
        Player player = (Player) e.getWhoClicked();
        InventoryHolder holder = e.getInventory().getHolder();

  /*
        if(holder instanceof ConfirmLetterGUI){
            ConfirmLetterGUI gui  = (ConfirmLetterGUI) holder;
            gui.handlerMenu(e);
        }
   */
        if (holder instanceof GUI) {
            if (e.getClick() == ClickType.NUMBER_KEY) {
                e.setCancelled(true);
                return;
            }

            if (e.getCurrentItem() != null && e.getCurrentItem().getType() != Material.AIR) {
                ReadableNBT nbt = NBT.readNbt(e.getCurrentItem());

                GUI gui = (GUI) holder;
                gui.handlerMenu(e);

                if (nbt.hasTag("mailbox-inventory-item")) e.setCancelled(true);
                if (nbt.hasTag("mailbox-actions")) {
                    guiMethods.executeActions(nbt, player);
                }
            }
        }
    }


    /**
     * Check player is close inventory, and remove
     * player if is in the list.
     *
     * @param e Player close custom inventory
     */
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent e) {
        InventoryHolder holder = e.getInventory().getHolder();
        GUIMethods methods = new GUIMethods(plugin);
        Player player = (Player) e.getPlayer();

        if (holder instanceof ConfirmLetterGUI) {
            ConfirmLetterGUI confirmLetterGUI = (ConfirmLetterGUI) holder;
            confirmLetterGUI.getMailBoxTargetMap().remove(player.getUniqueId());

            // Backup items in confirm letter gui.
            methods.backupItems(e.getInventory(), player);
        }
    }
}

