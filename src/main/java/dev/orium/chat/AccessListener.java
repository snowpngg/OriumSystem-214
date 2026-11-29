package dev.orium.chat;

import dev.orium.OriumSystem;
import dev.orium.util.Msg;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/** Modo manutenção e mensagens personalizadas de entrada/saída. */
public final class AccessListener implements Listener {

    private final OriumSystem plugin;

    public AccessListener(OriumSystem plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLogin(PlayerLoginEvent e) {
        if (plugin.data().flag("maintenance", false) && !e.getPlayer().hasPermission("orium.maintenance.bypass"))
            e.disallow(PlayerLoginEvent.Result.KICK_OTHER, plugin.msg().parse(String.join("\n", plugin.configs().main().getStringList("maintenance.kick-message"))));
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent e) {
        if (!plugin.data().flag("messages.enabled", true)) return;
        if (plugin.npcs().isNpc(e.getPlayer().getUniqueId())) { e.joinMessage(null); return; }
        e.joinMessage(plugin.msg().parse(plugin.configs().main().getString("messages.join", ""), Msg.p("player", e.getPlayer().getName())));
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onQuit(PlayerQuitEvent e) {
        plugin.frozen().remove(e.getPlayer().getUniqueId());
        if (!plugin.data().flag("messages.enabled", true)) return;
        if (plugin.npcs().isNpc(e.getPlayer().getUniqueId())) { e.quitMessage(null); return; }
        e.quitMessage(plugin.msg().parse(plugin.configs().main().getString("messages.quit", ""), Msg.p("player", e.getPlayer().getName())));
    }
}
