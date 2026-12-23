package com.cavetale.raid.raiding;

import com.cavetale.raid.RaidPlugin;
import com.cavetale.raid.config.RaidConfig;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public final class Raids {
    /** Active raids in the order they were started. */
    private final Map<String, Raid> nameRaidMap = new LinkedHashMap<>();
    private int nextRaidSuffix = 1;

    public void enable() {
        Bukkit.getScheduler().runTaskTimer(RaidPlugin.getInstance(), this::tick, 1L, 1L);
    }

    public void disable() {
        nameRaidMap.values().forEach(Raid::disable);
        nameRaidMap.clear();
    }

    public Raid getRaid(String raidName) {
        return nameRaidMap.get(raidName);
    }

    /** All raids which are not over yet, including those still loading. */
    public List<String> getRaidNames() {
        return nameRaidMap.values().stream()
            .filter(raid -> !raid.isDisabled())
            .map(Raid::getName)
            .sorted()
            .toList();
    }

    public boolean isRaidWorld(final World world) {
        for (final Raid raid : nameRaidMap.values()) {
            if (raid.getWorlds().containsWorld(world)) return true;
        }
        return false;
    }

    public List<String> getActiveRaidNames() {
        return nameRaidMap.values().stream()
            .filter(raid -> raid.isEnabled() && !raid.isDisabled())
            .map(Raid::getName)
            .sorted()
            .toList();
    }

    public Raid startRaid(RaidConfig raidConfig) {
        final String name = raidConfig.getName() + "_" + String.format("%03d", nextRaidSuffix++);
        final Raid raid = new Raid(name, raidConfig);
        raid.enable();
        if (raid.isDisabled()) {
            return null;
        }
        nameRaidMap.put(name, raid);
        return raid;
    }

    /**
     * Add a player to the oldest raid of the given configuration
     * which is still loading or accepting players, or else start a
     * new one for them.
     * @return the raid, or null if a new raid could not be started
     */
    public Raid joinOrStartRaid(final Player player, final RaidConfig raidConfig) {
        Raid raid = findAcceptingRaid(raidConfig);
        if (raid == null) raid = startRaid(raidConfig);
        if (raid == null) return null;
        raid.addRaider(player);
        return raid;
    }

    private Raid findAcceptingRaid(final RaidConfig raidConfig) {
        for (final Raid raid : nameRaidMap.values()) {
            if (raid.getConfig().getName().equals(raidConfig.getName()) && raid.isAcceptingPlayers()) return raid;
        }
        return null;
    }

    private void tick() {
        nameRaidMap.values().forEach(Raid::tick);
        nameRaidMap.values().removeIf(Raid::isDisabled);
    }
}
