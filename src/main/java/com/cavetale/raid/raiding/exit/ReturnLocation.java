package com.cavetale.raid.raiding.exit;

import org.bukkit.Location;
import org.bukkit.World;

/**
 * A location stored by world name, so it survives the world being
 * unloaded.
 */
public record ReturnLocation(String worldName, double x, double y, double z, float yaw, float pitch) {
    public static ReturnLocation of(final Location location) {
        return new ReturnLocation(
            location.getWorld().getName(),
            location.getX(),
            location.getY(),
            location.getZ(),
            location.getYaw(),
            location.getPitch()
        );
    }

    public Location toLocation(final World world) {
        return new Location(world, x, y, z, yaw, pitch);
    }
}
