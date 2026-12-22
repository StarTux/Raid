package com.cavetale.raid.raiding.wave;

import com.cavetale.raid.config.WaveType;
import com.cavetale.raid.config.wave.GoalWaveConfig;
import com.cavetale.raid.raiding.Raid;
import com.cavetale.raid.raiding.Raider;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class GoalWave extends TimedWave {
    private static final Particle.DustOptions RED_DUST = new Particle.DustOptions(Color.RED, 1.0f);
    private static final List<DyeColor> BANNER_COLORS = List.of(
        DyeColor.RED,
        DyeColor.YELLOW,
        DyeColor.ORANGE,
        DyeColor.LIGHT_BLUE
    );
    private static final int BANNER_COLOR_TICKS = 10;
    /** How long everybody must stay inside the goal to finish early. */
    private static final Duration GOAL_HOLD_DURATION = Duration.ofSeconds(3);
    private final Raid raid;
    private final GoalWaveConfig config;
    private Location goal;
    private ItemDisplay banner;
    private double angle;
    private int bannerTicks;
    private Instant everyoneInsideSince;

    public GoalWave(final Raid raid, final GoalWaveConfig config) {
        super(WaveType.GOAL);
        this.raid = raid;
        this.config = config;
    }

    @Override
    public void enable() {
        goal = raid.getWorlds().getLocation(config.getGoal());
    }

    @Override
    public void activate() {
        startTimer(config.getDuration());
        angle = 0.0;
        bannerTicks = 0;
        everyoneInsideSince = null;
        banner = goal.getWorld().spawn(goal.clone().add(0.0, 1.0, 0.0), ItemDisplay.class, display -> {
                display.setGlowing(true);
                applyBannerColor(display, BANNER_COLORS.get(0));
                display.setPersistent(false);
                display.setTeleportDuration(1);
            });
    }

    @Override
    public void tick() {
        if (isFinished()) return;
        final boolean expired = getRemainingDuration().isZero();
        boolean someoneInside = false;
        boolean everyoneInside = true;
        for (final Raider raider : raid.getRaiders()) {
            if (raider.isFallen()) continue;
            final Player player = raider.getPlayer();
            if (player != null && player.isOnline() && isInsideGoal(player.getLocation())) {
                someoneInside = true;
            } else {
                everyoneInside = false;
                if (!expired) break;
                raid.kickPlayer(raider);
            }
        }
        if (expired) {
            setFinished(true);
            return;
        }
        if (someoneInside && everyoneInside) {
            final Instant now = Instant.now();
            if (everyoneInsideSince == null) everyoneInsideSince = now;
            if (Duration.between(everyoneInsideSince, now).compareTo(GOAL_HOLD_DURATION) >= 0) {
                setFinished(true);
                return;
            }
        } else {
            everyoneInsideSince = null;
        }
        showCountdown(raid);
        final int radius = config.getRange();
        banner.setRotation((float) Math.toDegrees(angle), 0f);
        bannerTicks += 1;
        if (bannerTicks % BANNER_COLOR_TICKS == 0) {
            final int index = (bannerTicks / BANNER_COLOR_TICKS) % BANNER_COLORS.size();
            applyBannerColor(banner, BANNER_COLORS.get(index));
        }
        goal.getWorld().spawnParticle(
            Particle.DUST,
            goal.getX() + radius * Math.cos(angle), goal.getY() + 0.1,
            goal.getZ() + radius * Math.sin(angle), 1, 0, 0, 0, 0, RED_DUST
        );
        angle = (angle + 0.2) % (2 * Math.PI);
    }

    private static void applyBannerColor(final ItemDisplay display, final DyeColor dyeColor) {
        display.setItemStack(new ItemStack(Material.valueOf(dyeColor.name() + "_BANNER")));
        display.setGlowColorOverride(dyeColor.getColor());
    }

    private boolean isInsideGoal(final Location location) {
        if (!goal.getWorld().equals(location.getWorld())) return false;
        final double dx = location.getX() - goal.getX();
        final double dz = location.getZ() - goal.getZ();
        final double radius = config.getRange();
        return dx * dx + dz * dz <= radius * radius;
    }

    @Override
    public void deactivate() {
        banner.remove();
        banner = null;
    }
}
