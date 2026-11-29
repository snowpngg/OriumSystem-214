package dev.orium.announce;

import dev.orium.OriumSystem;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;

/** Anúncios automáticos no chat (mensagens em config.yml, liga/desliga e intervalo pelo menu). */
public final class Announcer {

    private final OriumSystem plugin;
    private BukkitTask task;
    private int index;

    public Announcer(OriumSystem plugin) { this.plugin = plugin; }

    public boolean enabled() { return plugin.data().flag("announcer.enabled", plugin.configs().main().getBoolean("announcer.enabled", false)); }
    public int interval() { return Math.max(10, plugin.data().num("announcer.interval", plugin.configs().main().getInt("announcer.interval-seconds", 120))); }

    public void restart() {
        if (task != null) task.cancel();
        task = null;
        if (!enabled()) return;
        long ticks = interval() * 20L;
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::sendNow, ticks, ticks);
    }

    /** Envia o próximo anúncio da lista agora. */
    public void sendNow() {
        List<String> list = plugin.configs().main().getStringList("announcer.messages");
        if (list.isEmpty() || plugin.getServer().getOnlinePlayers().isEmpty()) return;
        String raw = list.get(index++ % list.size());
        plugin.getServer().broadcast(plugin.msg().parse(plugin.configs().main().getString("announcer.format", "<prefix>") + raw));
    }

    public void stop() { if (task != null) task.cancel(); }
}
