package dev.orium.data;

import dev.orium.OriumSystem;
import dev.orium.npc.NpcData;
import dev.orium.npc.NpcFlag;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Persistência em data.yml. A serialização acontece na thread principal (rápida) e a escrita em disco
 * é assíncrona e atômica (arquivo temporário + move). No desligamento a escrita é síncrona.
 */
public final class DataStore {

    private final OriumSystem plugin;
    private final Path file;
    private final Map<UUID, NpcData> npcs = new ConcurrentHashMap<>();
    private final ConcurrentLinkedDeque<String> eliminations = new ConcurrentLinkedDeque<>();
    private final Map<String, Object> settings = new ConcurrentHashMap<>();
    private final AtomicInteger eliminationTotal = new AtomicInteger();
    private final AtomicBoolean dirty = new AtomicBoolean();

    public DataStore(OriumSystem plugin) {
        this.plugin = plugin;
        this.file = plugin.getDataFolder().toPath().resolve("data.yml");
    }

    // ---------- carregar ----------
    public void load() {
        if (!Files.exists(file)) return;
        YamlConfiguration y = YamlConfiguration.loadConfiguration(file.toFile());
        ConfigurationSection s = y.getConfigurationSection("npcs");
        if (s != null) {
            for (String key : s.getKeys(false)) {
                try {
                    UUID id = UUID.fromString(key);
                    ConfigurationSection n = s.getConfigurationSection(key);
                    if (n == null) continue;
                    NpcData nd = new NpcData(n.getString("name", "?"));
                    for (NpcFlag f : NpcFlag.values()) {
                        if (n.contains("flags." + f.key())) nd.set(f, n.getBoolean("flags." + f.key()));
                        else if (n.contains(f.key())) nd.set(f, n.getBoolean(f.key())); // formato antigo (frozen/pvp/voice)
                    }
                    npcs.put(id, nd);
                } catch (IllegalArgumentException ex) {
                    plugin.getLogger().warning("UUID inválido em data.yml (npcs): " + key);
                }
            }
        }
        eliminationTotal.set(y.getInt("killkick.total"));
        eliminations.addAll(y.getStringList("killkick.log"));
        ConfigurationSection st = y.getConfigurationSection("settings");
        if (st != null) for (String k : st.getKeys(true)) if (!st.isConfigurationSection(k)) settings.put(k, st.get(k));
    }

    // ---------- acesso ----------
    public Map<UUID, NpcData> npcs() { return npcs; }

    // configurações alteradas pelo menu (sobrepõem o config.yml)
    public boolean flag(String key, boolean def) { return settings.get(key) instanceof Boolean b ? b : def; }
    public int num(String key, int def) { return settings.get(key) instanceof Number n ? n.intValue() : def; }
    public boolean has(String key) { return settings.containsKey(key); }
    public void put(String key, Object value) { settings.put(key, value); markDirty(); }

    public int eliminationTotal() { return eliminationTotal.get(); }

    public void addElimination(String entry, int maxEntries) {
        eliminationTotal.incrementAndGet();
        eliminations.addLast(entry);
        while (eliminations.size() > Math.max(1, maxEntries)) eliminations.pollFirst();
        markDirty();
    }

    public List<String> eliminationLog() { return new ArrayList<>(eliminations); }

    // ---------- salvar ----------
    public void markDirty() {
        if (!plugin.isEnabled()) {
            saveNow();
            return;
        }
        if (dirty.compareAndSet(false, true)) {
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                dirty.set(false);
                String snapshot = serialize();
                plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> write(snapshot));
            }, 20L);
        }
    }

    public void saveNow() {
        write(serialize());
    }

    private String serialize() {
        YamlConfiguration y = new YamlConfiguration();
        for (Map.Entry<UUID, NpcData> e : npcs.entrySet()) {
            String base = "npcs." + e.getKey() + ".";
            NpcData d = e.getValue();
            y.set(base + "name", d.name());
            for (var fe : d.raw().entrySet()) y.set(base + "flags." + fe.getKey().key(), fe.getValue());
        }
        y.set("killkick.total", eliminationTotal.get());
        y.set("killkick.log", new ArrayList<>(eliminations));
        for (var se : settings.entrySet()) y.set("settings." + se.getKey(), se.getValue());
        return y.saveToString();
    }

    private synchronized void write(String content) {
        try {
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling("data.yml.tmp");
            Files.writeString(tmp, content, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            plugin.getLogger().severe("Falha ao salvar data.yml: " + ex.getMessage());
        }
    }
}
