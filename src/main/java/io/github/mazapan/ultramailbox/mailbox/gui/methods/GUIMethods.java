package io.github.mazapan.ultramailbox.mailbox.gui.methods;

import de.tr7zw.changeme.nbtapi.NBT;
import de.tr7zw.changeme.nbtapi.iface.ReadableNBT;
import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.gui.all.MailBoxGUI;
import io.github.mazapan.ultramailbox.mailbox.gui.all.MailCustomizeGUI;
import io.github.mazapan.ultramailbox.mailbox.gui.all.MailOptionsGUI;
import io.github.mazapan.ultramailbox.mailbox.gui.all.SelectPlayerGUI;
import io.github.mazapan.ultramailbox.mailbox.gui.paginated.PlayerPage;
import io.github.mazapan.ultramailbox.utils.MailUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class GUIMethods {

    private final UltraMailBox plugin;

    public GUIMethods(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    public void backupItems(Inventory inventory, Player player) {
        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack = inventory.getItem(i);

            if (itemStack != null && itemStack.getType() != Material.AIR) {
                ReadableNBT nbt = NBT.readNbt(itemStack);

                if (nbt.getKeys().stream().noneMatch(s -> s.startsWith("mailbox"))) {
                    player.getInventory().addItem(itemStack);
                }
            }
        }
    }

    public void selectMenu(String name, Player player) {

        switch (name.toUpperCase()) {
            case "SELECT_PLAYER":
                SelectPlayerGUI selectPlayerGUI = new SelectPlayerGUI(player, plugin);
                selectPlayerGUI.getPlayerPageMap().put(player.getUniqueId(), new PlayerPage(player.getUniqueId(), 1));
                selectPlayerGUI.init();
                break;

            case "MAILBOX":
                new MailBoxGUI(player, plugin).init();
                break;

            case "MAILBOX_OPTIONS":
                new MailOptionsGUI(player, plugin).init();
                break;

            case "MAILBOX_CUSTOMIZE":
                new MailCustomizeGUI(player, plugin).init();
                break;

            default:
                plugin.getLogger().warning("Error menu " + name + "not found.");
                break;
        }
    }

    public void executeActions(ReadableNBT nbt, Player player) {
        List<String> stringList = MailUtils.bytesToList(nbt.getByteArray("mailbox-actions"));

        for (String list : stringList) {
            String[] a = list.split(" ");

            switch (a[0].toUpperCase()) {

                case "[SOUND]":
                    String[] b = a[1].split(";");
                    player.playSound(player.getLocation(), Sound.valueOf(b[0]), Float.parseFloat(b[1]), Float.parseFloat(b[2]));
                    break;

                case "[CLOSE]":
                    player.closeInventory();
                    break;

                case "[MENU]":
                    this.selectMenu(a[1], player);
                    break;

                case "[CONSOLE]": {
                    StringBuilder command = new StringBuilder();

                    for (int i = 1; i < a.length; i++) {
                        command.append(a[i]).append(" ");
                    }
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), MailUtils.coloredPAPI(command.toString().replace("%player%", player.getName()), player));
                }
                break;

                case "[PLAYER]": {
                    StringBuilder command = new StringBuilder();

                    for (int i = 1; i < a.length; i++) {
                        command.append(a[i]).append(" ");
                    }
                    player.performCommand(MailUtils.coloredPAPI(command.toString().replace("%player%", player.getName()), player));
                }
                break;

                case "[SEARCH_PLAYER]":
                case "[CLEAN_MAILBOX]":
                case "[ACCEPT]":
                case "[DECLINE]":
                case "[NEXT_PAGE]":
                case "[OLD_PAGE]":
                case "[OPTIONS]":
                case "[MAILBOX-STAND]":
                    break;

                default:
                    plugin.getLogger().warning("Error action " + a[0] + " not found pls fix.");
                    break;
            }
        }
    }
}
