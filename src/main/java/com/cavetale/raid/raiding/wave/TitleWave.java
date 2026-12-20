package com.cavetale.raid.raiding.wave;

import com.cavetale.core.playercache.PlayerCache;
import com.cavetale.raid.config.WaveType;
import com.cavetale.raid.config.wave.TitleWaveConfig;
import com.cavetale.raid.raiding.Raid;
import com.cavetale.raid.raiding.Raider;
import com.winthier.creative.BuildWorld;
import com.winthier.creative.Trust;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.join;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.format.NamedTextColor.*;

/** Show the raid's display name and its owners in a title. */
public final class TitleWave extends TimedWave {
    private final Raid raid;
    private final TitleWaveConfig config;

    public TitleWave(final Raid raid, final TitleWaveConfig config) {
        super(WaveType.TITLE);
        this.raid = raid;
        this.config = config;
    }

    @Override
    public void enable() { }

    @Override
    public void activate() {
        final Title.Times times = config.getTitleTimes();
        startTimer(times.fadeIn().plus(times.stay()).plus(times.fadeOut()));
        final Title title = Title.title(raid.getConfig().getDisplayNameComponent(), getOwnersComponent(), times);
        for (final Raider raider : raid.getRaiders()) {
            final Player player = raider.getPlayer();
            if (player != null && player.isOnline()) player.showTitle(title);
        }
    }

    private Component getOwnersComponent() {
        final List<String> names = getOwnerNames();
        if (names.isEmpty()) return empty();
        final JoinConfiguration joinConfig = JoinConfiguration.builder()
            .separator(text(", ", GRAY))
            .lastSeparator(text(" and ", GRAY))
            .build();
        return textOfChildren(
            text("by ", GRAY),
            join(joinConfig, names.stream().map(name -> text(name, AQUA)).toList())
        );
    }

    private List<String> getOwnerNames() {
        final Set<UUID> owners = new LinkedHashSet<>();
        for (final BuildWorld world : raid.getWorlds().getBuildWorlds()) {
            if (world.getOwner() != null) owners.add(world.getOwner());
            owners.addAll(world.listTrusted(Trust.OWNER));
        }
        final List<String> names = new ArrayList<>();
        for (final UUID uuid : owners) {
            final String name = PlayerCache.nameForUuid(uuid);
            if (name != null) names.add(name);
        }
        return names;
    }

    @Override
    public void tick() {
        if (isFinished()) return;
        if (getRemainingDuration().isZero()) setFinished(true);
    }
}
