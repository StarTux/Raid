package com.cavetale.raid.raiding;

import com.cavetale.raid.RaidPlugin;
import com.cavetale.raid.raiding.exit.RaidExit;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class RaidListener implements Listener {
    private final Set<UUID> pendingExitRespawn = new HashSet<>();

    @EventHandler
    private void onPlayerQuit(final PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        pendingExitRespawn.remove(player.getUniqueId());
        final Raider raider = Raider.of(player);
        final Raid raid = raider.getCurrentRaid();
        if (raid != null && raid.getWorlds().containsWorld(player.getWorld())) {
            raid.kickPlayer(raider);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onPlayerDeath(final PlayerDeathEvent event) {
        final Player player = event.getEntity();
        final Raider raider = Raider.of(player);
        final Raid raid = raider.getCurrentRaid();
        if (raid == null || !raid.getWorlds().containsWorld(player.getWorld())) return;
        raider.markFallen();
        pendingExitRespawn.add(player.getUniqueId());
    }

    /**
     * Respawn fallen raiders at the exit. If its world must be loaded
     * first, respawn at the default spawn and bring them out a tick
     * later, since loading a world during respawn is not safe.
     */
    @EventHandler(priority = EventPriority.HIGH)
    private void onPlayerRespawn(final PlayerRespawnEvent event) {
        final Player player = event.getPlayer();
        if (!pendingExitRespawn.remove(player.getUniqueId())) return;
        final Raider raider = Raider.of(player);
        final RaidExit exit = Raiding.getInstance().getExit();
        final Location location = exit.findLoadedExit(raider);
        if (location != null) {
            event.setRespawnLocation(location);
            exit.forget(raider);
            return;
        }
        event.setRespawnLocation(RaidExit.getDefaultExit());
        Bukkit.getScheduler().runTask(RaidPlugin.getInstance(), () -> {
                if (player.isOnline()) exit.bringOut(raider, player);
            });
    }
}
