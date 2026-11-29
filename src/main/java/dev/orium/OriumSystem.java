package dev.orium;

import dev.orium.announce.Announcer;
import dev.orium.chat.AccessListener;
import dev.orium.chat.ChatListener;
import dev.orium.command.OriumCommand;
import dev.orium.config.ConfigManager;
import dev.orium.data.DataStore;
import dev.orium.gui.MenuListener;
import dev.orium.gui.Menus;
import dev.orium.hook.OriumExpansion;
import dev.orium.killkick.KillKickListener;
import dev.orium.killkick.KillKickManager;
import dev.orium.npc.NpcListener;
import dev.orium.npc.NpcManager;
import dev.orium.util.Msg;
import dev.orium.voice.VoiceBridge;
import dev.orium.world.WorldListener;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class OriumSystem extends JavaPlugin {

    private ConfigManager configs;
    private Msg msg;
    private DataStore data;
    private NpcManager npcs;
    private KillKickManager killKick;
    private Announcer announcer;
    private Menus menus;
    private final Set<UUID> frozen = ConcurrentHashMap.newKeySet();

    @Override
    public void onEnable() {
        configs = new ConfigManager(this);
        configs.loadAll();
        msg = new Msg(this);
        data = new DataStore(this);
        data.load();
        npcs = new NpcManager(this);
        killKick = new KillKickManager(this);
        announcer = new Announcer(this);
        menus = new Menus(this);

        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new MenuListener(), this);
        pm.registerEvents(new NpcListener(this), this);
        pm.registerEvents(new KillKickListener(this), this);
        pm.registerEvents(new WorldListener(this), this);
        pm.registerEvents(new ChatListener(this), this);
        pm.registerEvents(new AccessListener(this), this);

        OriumCommand cmd = new OriumCommand(this);
        PluginCommand pc = getCommand("orium");
        if (pc != null) { pc.setExecutor(cmd); pc.setTabCompleter(cmd); }

        if (pm.isPluginEnabled("PlaceholderAPI")) {
            new OriumExpansion(this).register();
            getLogger().info("PlaceholderAPI detectado: expansão %orium_...% registrada.");
        }
        VoiceBridge.tryRegister(this);
        npcs.refreshOnline();
        announcer.restart();

        getServer().getConsoleSender().sendMessage(msg.parse(
                "<prefix><#67E8F9>OriumSystem <white>v" + getPluginMeta().getVersion() + "</white> ativado ❄"));
    }

    @Override
    public void onDisable() {
        if (announcer != null) announcer.stop();
        if (data != null) data.saveNow();
    }

    public ConfigManager configs() { return configs; }
    public Msg msg() { return msg; }
    public DataStore data() { return data; }
    public NpcManager npcs() { return npcs; }
    public KillKickManager killKick() { return killKick; }
    public Announcer announcer() { return announcer; }
    public Menus menus() { return menus; }
    /** Jogadores congelados temporariamente pelo menu (não persiste). */
    public Set<UUID> frozen() { return frozen; }
}
