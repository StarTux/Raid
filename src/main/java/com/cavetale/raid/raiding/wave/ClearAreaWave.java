package com.cavetale.raid.raiding.wave;

import com.cavetale.core.struct.Cuboid;
import com.cavetale.raid.config.RaidAreaConfig;
import com.cavetale.raid.config.WaveType;
import com.cavetale.raid.config.wave.ClearAreaWaveConfig;
import com.cavetale.raid.raiding.Raid;
import org.bukkit.Material;
import org.bukkit.World;

/** Turn every block of an area into air, for example to open up a blocked path. */
public final class ClearAreaWave extends AbstractWave {
    private final Raid raid;
    private final ClearAreaWaveConfig config;
    private World world;
    private Cuboid area;

    public ClearAreaWave(final Raid raid, final ClearAreaWaveConfig config) {
        super(WaveType.CLEAR_AREA);
        this.raid = raid;
        this.config = config;
    }

    @Override
    public void enable() {
        final RaidAreaConfig areaConfig = raid.getConfig().getAreas().get(config.getArea());
        if (areaConfig == null) throw new IllegalStateException("Unknown raid area: " + config.getArea());
        world = raid.getWorlds().findWorld(areaConfig.getWorldName());
        area = areaConfig.getBoundingBox();
    }

    @Override
    public void activate() {
        for (int y = area.ay; y <= area.by; y += 1) {
            for (int z = area.az; z <= area.bz; z += 1) {
                for (int x = area.ax; x <= area.bx; x += 1) {
                    world.getBlockAt(x, y, z).setType(Material.AIR, false);
                }
            }
        }
        setFinished(true);
    }

    @Override
    public void tick() { }

    @Override
    public boolean isBlocking() {
        return false;
    }
}
