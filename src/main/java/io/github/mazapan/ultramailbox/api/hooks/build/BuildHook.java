package io.github.mazapan.ultramailbox.api.hooks.build;

import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.api.hooks.build.plotsquared.PlotSquaredUtil;
import io.github.mazapan.ultramailbox.api.hooks.build.worldguard.WorldGuardUtil;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

public class BuildHook {

    private final UltraMailBox plugin;

    public BuildHook(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    public boolean canPlace(Player player, Location location) {
        PluginManager manager = plugin.getServer().getPluginManager();

        if (manager.getPlugin("PlotSquared") != null) {
            PlotSquaredUtil plotSquaredUtil = new PlotSquaredUtil();
            if (!plotSquaredUtil.canPlace(player, location)) return false;
        }

        if(manager.getPlugin("WorldGuard") != null){
            WorldGuardUtil worldGuardUtil = new WorldGuardUtil(manager.getPlugin("WorldGuard"));
            return worldGuardUtil.canPlace(player, location);
        }
        return true;
    }
}
