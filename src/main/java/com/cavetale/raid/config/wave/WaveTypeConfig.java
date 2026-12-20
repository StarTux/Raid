package com.cavetale.raid.config.wave;

import com.cavetale.raid.config.validate.ConfigValidation;
import java.io.Serializable;
import java.util.List;
import net.kyori.adventure.text.Component;
import static net.kyori.adventure.text.Component.empty;

public interface WaveTypeConfig extends Serializable, ConfigValidation {
    /**
     * Return all editable scalar fields of this configuration.
     * Implementations must include inherited fields when overriding this method.
     */
    default List<WaveEditField<?>> getEditFields() {
        return List.of();
    }

    /**
     * Return all editable lists of this configuration.
     * Implementations must include inherited lists when overriding this method.
     */
    default List<WaveEditList<?>> getEditLists() {
        return List.of();
    }

    /** Return a brief summary for wave lists, such as a duration or mob count. */
    default Component getShortInfo() {
        return empty();
    }
}
