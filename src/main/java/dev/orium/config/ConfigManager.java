package dev.orium.config;

import dev.orium.OriumSystem;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Carrega os YAMLs de configuração, usando os arquivos do .jar como valores padrão. */
public final class ConfigManager {

    private static final List<String> FILES = List.of(
            "config.yml", "messages.yml", "npc.yml", "killkick.yml");

    private final OriumSystem plugin;
    private volatile Map<String, YamlConfiguration> loaded = new HashMap<>();

    public ConfigManager(OriumSystem plugin) {
        this.plugin = plugin;
    }

    public void loadAll() {
        plugin.getDataFolder().mkdirs();
        Map<String, YamlConfiguration> fresh = new HashMap<>();
        for (String name : FILES) {
            fresh.put(name, load(name));
        }
        loaded = fresh;
    }

    private YamlConfiguration load(String name) {
        File file = new File(plugin.getDataFolder(), name);
        if (!file.exists()) plugin.saveResource(name, false);
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);
        try (InputStream in = plugin.getResource(name)) {
            if (in != null) {
                yml.setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8)));
            }
        } catch (IOException ex) {
            plugin.getLogger().warning("Não foi possível ler os padrões de " + name + ": " + ex.getMessage());
        }
        return yml;
    }

    public FileConfiguration main() { return loaded.get("config.yml"); }
    public FileConfiguration messages() { return loaded.get("messages.yml"); }
    public FileConfiguration npc() { return loaded.get("npc.yml"); }
    public FileConfiguration killkick() { return loaded.get("killkick.yml"); }
}
