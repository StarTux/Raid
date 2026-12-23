package com.cavetale.raid.edit;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.Data;

/**
 * The persisted part of all editor sessions, so selections survive
 * plugin reloads and server restarts.
 */
@Data
public final class EditorSessions {
    private Map<UUID, Session> sessions = new HashMap<>();

    @Data
    public static final class Session {
        private String raidName;
        private String wavesName;
        private int waveIndex;

        public static Session of(final Editor editor) {
            final Session session = new Session();
            session.raidName = editor.getCurrentRaidName();
            session.wavesName = editor.getCurrentWavesName();
            session.waveIndex = editor.getCurrentWaveIndex();
            return session;
        }

        public void applyTo(final Editor editor) {
            editor.setCurrentRaidName(raidName);
            editor.setCurrentWavesName(wavesName);
            editor.setCurrentWaveIndex(waveIndex);
        }
    }
}
