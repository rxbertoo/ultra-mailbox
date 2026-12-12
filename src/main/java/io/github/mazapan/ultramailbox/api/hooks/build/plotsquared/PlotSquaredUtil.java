package io.github.mazapan.ultramailbox.api.hooks.build.plotsquared;

import com.plotsquared.core.plot.Plot;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PlotSquaredUtil  {

    public boolean canPlace(Player player, Location location) {
        com.plotsquared.core.location.Location plotLocation = com.plotsquared.core.location.Location.at(location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());

        if (plotLocation.getPlot() != null) {
            Plot plot = plotLocation.getPlot();
            UUID uuid = player.getUniqueId();

            if (plot.getOwners().contains(uuid) || plot.getMembers().contains(uuid)) {
                return true;
            }
        }
        return !plotLocation.isUnownedPlotArea();
    }
}
