package com.cavetale.raid.edit;

import com.cavetale.core.util.Json;
import com.cavetale.raid.RaidPlugin;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;

@RequiredArgsConstructor
public final class Editors {
    private final Map<UUID, Editor> uuidMap = new HashMap<>();

    public static Editors getInstance() {
        return Editing.getInstance().getEditors();
    }

    public void enable() {
        loadSessions();
        Bukkit.getScheduler().runTaskTimer(RaidPlugin.getInstance(), this::tick, 1L, 1L);
    }

    public void disable() {
        saveSessions();
        for (Editor editor : uuidMap.values()) {
            editor.disable();
        }
        uuidMap.clear();
    }

    private static File getSessionsFile() {
        return new File(RaidPlugin.getInstance().getDataFolder(), "editors.json");
    }

    /** Restore editor selections, which would otherwise be lost on reload. */
    private void loadSessions() {
        final EditorSessions sessions = Json.load(getSessionsFile(), EditorSessions.class, EditorSessions::new);
        sessions.getSessions().forEach((uuid, session) -> session.applyTo(getEditor(uuid)));
    }

    private void saveSessions() {
        final EditorSessions sessions = new EditorSessions();
        for (final Editor editor : uuidMap.values()) {
            if (editor.getCurrentRaidName() == null) continue;
            sessions.getSessions().put(editor.getUuid(), EditorSessions.Session.of(editor));
        }
        Json.save(getSessionsFile(), sessions, true);
    }

    public void tick() {
        for (Editor editor : uuidMap.values()) {
            editor.tick();
        }
    }

    public Editor getEditor(UUID uuid) {
        return uuidMap.computeIfAbsent(uuid, this::create);
    }

    private Editor create(UUID uuid) {
        Editor editor = new Editor(uuid);
        editor.enable();
        return editor;
    }
}
