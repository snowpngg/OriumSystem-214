package dev.orium.killkick;

import dev.orium.OriumSystem;
import dev.orium.util.Msg;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class KillKickManager {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss");

    private final OriumSystem plugin;
    private final Set<UUID> pending = ConcurrentHashMap.newKeySet();

    public KillKickManager(OriumSystem plugin) {
        this.plugin = plugin;
    }

    private FileConfiguration cfg() { return plugin.configs().killkick(); }

    public boolean enabled() {
        return plugin.data().flag("killkick.enabled", cfg().getBoolean("enabled", true));
    }

    public void setEnabled(boolean value) { plugin.data().put("killkick.enabled", value); }

    public int delay() { return plugin.data().num("killkick.delay", (int) cfg().getLong("kick-delay-seconds", 3L)); }
    public boolean broadcast() { return plugin.data().flag("killkick.broadcast", cfg().getBoolean("broadcast", false)); }


    public void handleDeath(PlayerDeathEvent e) {
        if (!enabled()) return;
        Player p = e.getPlayer();
        UUID id = p.getUniqueId();
        FileConfiguration c = cfg();

        if (c.getBoolean("ignore-npcs", true) && plugin.npcs().isNpc(id)) return;
        if (c.getStringList("ignored-worlds").contains(p.getWorld().getName())) return;
        String bypass = c.getString("bypass-permission", "orium.killkick.bypass");
        if (bypass != null && !bypass.isBlank() && p.hasPermission(bypass)) return;
        if (!pending.add(id)) return; // já eliminado, aguardando o kick

        Player killer = p.getKiller();
        String reason;
        if (killer != null) {
            reason = c.getString("reasons.player", "PvP (<killer>)").replace("<killer>", killer.getName());
        } else {
            EntityDamageEvent last = p.getLastDamageCause();
            String cause = last == null ? "DESCONHECIDO" : last.getCause().name();
            reason = c.getString("reasons.environment", "Ambiente (<cause>)").replace("<cause>", cause);
        }

        if (c.getBoolean("log-eliminations", true)) {
            plugin.data().addElimination(TIME.format(LocalDateTime.now()) + "|" + p.getName() + "|" + reason,
                    c.getInt("max-log-entries", 200));
            plugin.getLogger().info("[KillKick] " + p.getName() + " eliminado — " + reason);
        }

        Bukkit.getPluginManager().callEvent(new PlayerEliminatedEvent(p, reason, killer));

        if (broadcast()) {
            plugin.getServer().broadcast(plugin.msg().get("killkick.broadcast",
                    Msg.p("player", p.getName()), Msg.p("opponent", reason)));
        }

        Component screen = plugin.msg().parse(String.join("\n", c.getStringList("kick-message")),
                Msg.p("reason", reason));
        long delay = Math.max(1L, delay() * 20L);
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            pending.remove(id);
            Player online = Bukkit.getPlayer(id);
            if (online != null) online.kick(screen);
        }, delay);
    }
}
