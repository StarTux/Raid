package com.cavetale.raid;

import com.cavetale.core.connect.NetworkServer;
import com.cavetale.raid.config.RaidConfigs;
import com.cavetale.raid.edit.Editing;
import com.cavetale.raid.lobby.Lobby;
import com.cavetale.raid.raiding.Raiding;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class RaidPlugin extends JavaPlugin {
    @Getter private static RaidPlugin instance;
    private Raiding raiding;
    private RaidConfigs configs;
    private Lobby lobby;
    private Editing editing;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        final boolean raid = NetworkServer.RAID.isThisServer();
        final boolean creative = NetworkServer.CREATIVE.isThisServer();
        final boolean beta = NetworkServer.BETA.isThisServer();
        final boolean hub = NetworkServer.HUB.isThisServer();
        if (raid || creative || beta || hub) {
            configs = new RaidConfigs(this);
            configs.enable();
        }
        if (raid) {
            lobby = new Lobby(this);
        }
        // Creative hosts raids for testing only.
        if (raid || creative || beta || hub) {
            raiding = new Raiding(this);
            raiding.enable();
        }
        if (creative || beta) {
            editing = new Editing(this);
            editing.enable();
        }
    }

    @Override
    public void onDisable() {
        if (raiding != null) raiding.disable();
        if (editing != null) editing.disable();
        if (configs != null) configs.disable();
    }
}
