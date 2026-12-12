package io.github.mazapan.ultramailbox.api.hooks.build.worldguard;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class WorldGuardUtil {

    private final WorldGuardPlugin worldGuard;

    public WorldGuardUtil(Plugin worldGuard) {
        this.worldGuard = (WorldGuardPlugin) worldGuard;
    }

    public boolean canPlace(Player player, Location location) {
        LocalPlayer localPlayer = worldGuard.wrapPlayer(player);

        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();

        if (WorldGuard.getInstance().getPlatform().getSessionManager().hasBypass(localPlayer, BukkitAdapter.adapt(location.getWorld()))) {
            return true;
        }

        if (!query.testState(BukkitAdapter.adapt(location), localPlayer, MailBoxFlags.MAILBOX_PLACE)) {
            return false;
        }

        return query.testBuild(BukkitAdapter.adapt(location), localPlayer, Flags.BLOCK_PLACE);
    }

    public boolean canBreak(Player player, Location location) {
        LocalPlayer localPlayer = worldGuard.wrapPlayer(player);

        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();

        if (WorldGuard.getInstance().getPlatform().getSessionManager().hasBypass(localPlayer, BukkitAdapter.adapt(location.getWorld()))) {
            return true;
        }

        if (!query.testState(BukkitAdapter.adapt(location), localPlayer, MailBoxFlags.MAILBOX_BREAK)) {
            return false;
        }

        return query.testBuild(BukkitAdapter.adapt(location), localPlayer, Flags.BLOCK_BREAK);
    }

    public boolean canInteract(Player player, Location location) {
        LocalPlayer localPlayer = worldGuard.wrapPlayer(player);

        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();

        if (WorldGuard.getInstance().getPlatform().getSessionManager().hasBypass(localPlayer, BukkitAdapter.adapt(location.getWorld()))) {
            return true;
        }

        if (!query.testState(BukkitAdapter.adapt(location), localPlayer, MailBoxFlags.MAILBOX_USE)) {
            return false;
        }

        return query.testBuild(BukkitAdapter.adapt(location), localPlayer, Flags.INTERACT);
    }
}
