package dev.orium.killkick;

import dev.orium.OriumSystem;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public final class KillKickListener implements Listener {

    private final OriumSystem plugin;

    public KillKickListener(OriumSystem plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent e) {
        plugin.killKick().handleDeath(e);
    }
}
