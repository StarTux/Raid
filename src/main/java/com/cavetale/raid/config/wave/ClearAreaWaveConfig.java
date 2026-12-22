package com.cavetale.raid.config.wave;

import com.cavetale.raid.config.validate.ValidationContext;
import java.util.List;
import lombok.Data;
import net.kyori.adventure.text.Component;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;

@Data
public final class ClearAreaWaveConfig implements WaveTypeConfig {
    /** The name of the raid area to clear. */
    private String area;

    @Override
    public List<WaveEditField<?>> getEditFields() {
        return List.of(new WaveEditField<>("area", String.class, this::getArea, this::setArea));
    }

    @Override
    public Component getShortInfo() {
        return area != null ? text(area) : empty();
    }

    @Override
    public void validate(final ValidationContext context) {
        context.child("area").validateAreaName(area);
    }
}
