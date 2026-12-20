package com.cavetale.raid.config.wave;

import lombok.Data;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import static net.kyori.adventure.text.Component.text;

@Data
public final class TitleWaveConfig implements WaveTypeConfig {
    /** The standard title timing, which also determines the wave duration. */
    public Title.Times getTitleTimes() {
        return Title.DEFAULT_TIMES;
    }

    @Override
    public Component getShortInfo() {
        final Title.Times times = getTitleTimes();
        final long millis = times.fadeIn().plus(times.stay()).plus(times.fadeOut()).toMillis();
        return text((millis / 1000L) + "s");
    }
}
