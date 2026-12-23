package com.cavetale.raid.raiding.exit;

import com.cavetale.raid.raiding.Raider;
import com.winthier.creative.BuildWorld;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

/**
 * Return players to where they were before the raid, or to the
 * default spawn if that world is gone.
 */
@RequiredArgsConstructor
public final class ReturnExit implements RaidExit {
    /** On Creative, build worlds are unloaded when empty and can be loaded again. */
    private final boolean loadBuildWorlds;

    @Override
    public void remember(final Raider raider, final Player player) {
        raider.setReturnLocation(ReturnLocation.of(player.getLocation()));
    }

    @Override
    public Location findLoadedExit(final Raider raider) {
        final ReturnLocation returnLocation = raider.getReturnLocation();
        if (returnLocation == null) return RaidExit.getDefaultExit();
        final World world = Bukkit.getWorld(returnLocation.worldName());
        if (world != null) return returnLocation.toLocation(world);
        if (findBuildWorld(returnLocation) != null) return null;
        return RaidExit.getDefaultExit();
    }

    @Override
    public Location loadExit(final Raider raider) {
        final Location loaded = findLoadedExit(raider);
        if (loaded != null) return loaded;
        final ReturnLocation returnLocation = raider.getReturnLocation();
        final World world = findBuildWorld(returnLocation).loadWorld();
        return world != null ? returnLocation.toLocation(world) : RaidExit.getDefaultExit();
    }

    @Override
    public void forget(final Raider raider) {
        raider.setReturnLocation(null);
    }

    private BuildWorld findBuildWorld(final ReturnLocation returnLocation) {
        if (!loadBuildWorlds) return null;
        return BuildWorld.findWithPath(returnLocation.worldName());
    }
}
