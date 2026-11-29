package dev.orium.npc;

import dev.orium.OriumSystem;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Map;
import java.util.UUID;

public final class NpcManager {

    private final OriumSystem plugin;

    public NpcManager(OriumSystem plugin) { this.plugin = plugin; }

    private FileConfiguration cfg() { return plugin.configs().npc(); }

    public boolean isNpc(UUID id) { return plugin.data().npcs().containsKey(id); }
    public NpcData get(UUID id) { return plugin.data().npcs().get(id); }
    public Map<UUID, NpcData> all() { return plugin.data().npcs(); }
    public int count() { return plugin.data().npcs().size(); }

    /** true se o jogador é NPC e a permissão (flag) está liberada; jogadores comuns sempre retornam {@code def}. */
    public boolean allows(Player p, NpcFlag f, boolean def) {
        NpcData d = get(p.getUniqueId());
        return d == null ? def : d.get(f);
    }

    public NpcData add(UUID id, String name) {
        NpcData d = new NpcData(name);
        for (NpcFlag f : NpcFlag.values()) d.set(f, cfg().getBoolean("defaults." + f.key(), f.def()));
        plugin.data().npcs().put(id, d);
        plugin.data().markDirty();
        Player online = Bukkit.getPlayer(id);
        if (online != null) applyVisuals(online);
        return d;
    }

    public boolean remove(UUID id) {
        boolean removed = plugin.data().npcs().remove(id) != null;
        if (removed) {
            plugin.data().markDirty();
            Player online = Bukkit.getPlayer(id);
            if (online != null) online.removePotionEffect(PotionEffectType.INVISIBILITY);
        }
        return removed;
    }

    public void setFlag(UUID id, NpcFlag f, boolean v) {
        NpcData d = get(id);
        if (d == null) return;
        d.set(f, v);
        plugin.data().markDirty();
        Player online = Bukkit.getPlayer(id);
        if (online != null) applyVisuals(online);
    }

    public void applyVisuals(Player p) {
        NpcData d = get(p.getUniqueId());
        if (d == null) return;
        if (d.get(NpcFlag.INVISIBLE)) {
            p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, PotionEffect.INFINITE_DURATION, 0, false, false, false));
        } else {
            p.removePotionEffect(PotionEffectType.INVISIBILITY);
        }
    }

    public void refreshOnline() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            NpcData d = get(p.getUniqueId());
            if (d != null) { d.setName(p.getName()); applyVisuals(p); }
        }
    }
}
