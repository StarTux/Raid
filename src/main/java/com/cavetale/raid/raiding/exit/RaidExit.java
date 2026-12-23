package com.cavetale.raid.raiding.exit;

import com.cavetale.raid.raiding.Raider;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * Decides where players go when they leave the raid worlds.
 * Each server picks one implementation.
 */
public interface RaidExit {
    /** Called right before a player is brought into a raid from elsewhere. */
    void remember(Raider raider, Player player);

    /**
     * Find the exit without loading any world.
     * @return the exit, or null if a world must be loaded first
     */
    Location findLoadedExit(Raider raider);

    /** Find the exit, loading its world if necessary. */
    Location loadExit(Raider raider);

    /** Called once the player has been sent to the exit. */
    void forget(Raider raider);

    default void bringOut(final Raider raider, final Player player) {
        player.teleport(loadExit(raider));
        forget(raider);
    }

    static Location getDefaultExit() {
        return Bukkit.getWorlds().get(0).getSpawnLocation();
    }
}
