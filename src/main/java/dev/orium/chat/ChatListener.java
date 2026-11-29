package dev.orium.chat;

import dev.orium.OriumSystem;
import dev.orium.util.Msg;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Chat travado e modo lento (controlados pelo menu). Bypass: orium.chat.bypass. */
public final class ChatListener implements Listener {

    private final OriumSystem plugin;
    private final Map<UUID, Long> last = new ConcurrentHashMap<>();

    public ChatListener(OriumSystem plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent e) {
        Player p = e.getPlayer();
        if (p.hasPermission("orium.chat.bypass")) return;
        if (plugin.data().flag("chat.locked", false)) {
            e.setCancelled(true);
            plugin.msg().send(p, "chat.locked");
            return;
        }
        int slow = plugin.data().num("chat.slow", 0);
        if (slow > 0) {
            long now = System.currentTimeMillis();
            Long l = last.get(p.getUniqueId());
            if (l != null && now - l < slow * 1000L) {
                e.setCancelled(true);
                plugin.msg().send(p, "chat.slow", Msg.p("time", (slow * 1000L - (now - l) + 999) / 1000));
                return;
            }
            last.put(p.getUniqueId(), now);
        }
    }

    @EventHandler public void onQuit(PlayerQuitEvent e) { last.remove(e.getPlayer().getUniqueId()); }
}
