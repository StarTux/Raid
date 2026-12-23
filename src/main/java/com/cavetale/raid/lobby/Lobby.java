package com.cavetale.raid.lobby;

import com.cavetale.raid.RaidPlugin;
import com.cavetale.raid.raiding.Raider;
import com.cavetale.raid.raiding.exit.RaidExit;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

/**
 * The lobby world of a dedicated raid server, where players always
 * go when they leave a raid.
 */
@RequiredArgsConstructor
public final class Lobby implements RaidExit {
    private final RaidPlugin plugin;

    public World getLobbyWorld() {
        final String name = plugin.getConfig().getString("LobbyWorld");
        final World world = name != null ? Bukkit.getWorld(name) : null;
        return world != null ? world : Bukkit.getWorlds().get(0);
    }

    @Override
    public void remember(final Raider raider, final Player player) { }

    @Override
    public Location findLoadedExit(final Raider raider) {
        return getLobbyWorld().getSpawnLocation();
    }

    @Override
    public Location loadExit(final Raider raider) {
        return findLoadedExit(raider);
    }

    @Override
    public void forget(final Raider raider) { }
}
