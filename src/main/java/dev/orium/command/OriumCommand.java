package dev.orium.command;

import dev.orium.OriumSystem;
import dev.orium.npc.NpcData;
import dev.orium.npc.NpcFlag;
import dev.orium.util.Msg;
import dev.orium.voice.VoiceBridge;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** /orium — sem argumentos abre o painel por menu; subcomandos servem para console e atalhos. */
public final class OriumCommand implements CommandExecutor, TabCompleter {

    private static final List<String> ROOT = List.of("menu", "help", "reload", "npc", "killkick", "maintenance", "chat");
    private static final List<String> NPC = List.of("add", "remove", "list", "set", "freeze", "unfreeze");
    private static final List<String> ONOFF = List.of("on", "off");

    private final OriumSystem plugin;
    private final Msg msg;

    public OriumCommand(OriumSystem plugin) {
        this.plugin = plugin;
        this.msg = plugin.msg();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender s, @NotNull Command c, @NotNull String label, @NotNull String[] a) {
        if (!s.hasPermission("orium.admin")) { msg.send(s, "no-permission"); return true; }
        if (a.length == 0) {
            if (s instanceof Player p) plugin.menus().main(p); else msg.sendList(s, "help");
            return true;
        }
        switch (a[0].toLowerCase(Locale.ROOT)) {
            case "menu" -> { if (s instanceof Player p) plugin.menus().main(p); else msg.err(s, "Apenas jogadores podem abrir o menu."); }
            case "help" -> msg.sendList(s, "help");
            case "reload" -> { plugin.configs().loadAll(); plugin.announcer().restart(); msg.send(s, "reload-done"); }
            case "npc" -> npc(s, a);
            case "killkick" -> killkick(s, a);
            case "maintenance" -> {
                if (a.length < 2 || !ONOFF.contains(a[1].toLowerCase(Locale.ROOT))) { msg.info(s, "Uso: <white>/orium maintenance on|off"); break; }
                boolean on = a[1].equalsIgnoreCase("on");
                plugin.data().put("maintenance", on);
                if (on) for (Player o : Bukkit.getOnlinePlayers()) if (!o.hasPermission("orium.maintenance.bypass"))
                    o.kick(msg.parse(String.join("\n", plugin.configs().main().getStringList("maintenance.kick-message"))));
                msg.info(s, "✔ Manutenção <white><state></white>.", Msg.p("state", on ? "ativada" : "desativada"));
            }
            case "chat" -> {
                String sub = a.length > 1 ? a[1].toLowerCase(Locale.ROOT) : "";
                switch (sub) {
                    case "lock" -> { plugin.data().put("chat.locked", true); msg.info(s, "✔ Chat travado."); }
                    case "unlock" -> { plugin.data().put("chat.locked", false); msg.info(s, "✔ Chat liberado."); }
                    case "clear" -> { for (int i = 0; i < 100; i++) Bukkit.broadcast(net.kyori.adventure.text.Component.empty()); }
                    default -> msg.info(s, "Uso: <white>/orium chat lock|unlock|clear");
                }
            }
            default -> msg.send(s, "unknown-subcommand");
        }
        return true;
    }

    // ---------------- NPC ----------------
    private void npc(CommandSender s, String[] a) {
        if (a.length < 2) { msg.info(s, "Uso: <white>/orium npc add|remove|list|set|freeze|unfreeze"); return; }
        String sub = a[1].toLowerCase(Locale.ROOT);
        if (sub.equals("list")) {
            if (plugin.npcs().count() == 0) { msg.info(s, "Nenhum NPC cadastrado."); return; }
            msg.info(s, "❄ NPCs cadastrados (<white><n></white>):", Msg.p("n", plugin.npcs().count()));
            plugin.npcs().all().values().forEach(d -> s.sendMessage(msg.parse(" <dark_gray>• <#67E8F9><name> <dark_gray>| <gray>congelado <f> · pvp <p> · voz <v>",
                    Msg.p("name", d.name()), Msg.p("f", d.frozen() ? "sim" : "não"), Msg.p("p", d.pvp() ? "on" : "off"), Msg.p("v", d.voice() ? "on" : "off"))));
            return;
        }
        if (a.length < 3) { msg.info(s, "Uso: <white>/orium npc <sub> <jogador> ..."); return; }
        OfflinePlayer t = Bukkit.getOfflinePlayerIfCached(a[2]);
        if (t == null) { msg.send(s, "player-not-found", Msg.p("player", a[2])); return; }
        String name = t.getName() != null ? t.getName() : a[2];
        var id = t.getUniqueId();
        NpcData d = plugin.npcs().get(id);
        switch (sub) {
            case "add" -> {
                if (d != null) { msg.err(s, "<white><player></white> já é NPC.", Msg.p("player", name)); return; }
                plugin.npcs().add(id, name);
                msg.info(s, "✔ <white><player></white> agora é um NPC.", Msg.p("player", name));
            }
            case "remove" -> {
                if (!plugin.npcs().remove(id)) { msg.err(s, "<white><player></white> não é NPC.", Msg.p("player", name)); return; }
                msg.info(s, "✔ <white><player></white> deixou de ser NPC.", Msg.p("player", name));
            }
            case "freeze", "unfreeze" -> setFlag(s, d, name, id, NpcFlag.FROZEN, sub.equals("freeze"));
            case "set" -> {
                NpcFlag f = a.length > 3 ? NpcFlag.of(a[3]) : null;
                if (f == null || a.length < 5 || !ONOFF.contains(a[4].toLowerCase(Locale.ROOT))) {
                    msg.info(s, "Uso: <white>/orium npc set <jogador> <permissão> on|off");
                    return;
                }
                setFlag(s, d, name, id, f, a[4].equalsIgnoreCase("on"));
            }
            default -> msg.info(s, "Uso: <white>/orium npc add|remove|list|set|freeze|unfreeze");
        }
    }

    private void setFlag(CommandSender s, NpcData d, String name, java.util.UUID id, NpcFlag f, boolean v) {
        if (d == null) { msg.err(s, "<white><player></white> não é NPC.", Msg.p("player", name)); return; }
        plugin.npcs().setFlag(id, f, v);
        msg.info(s, "✔ <white><flag></white> de <white><player></white>: <white><state></white>", Msg.p("flag", f.label()), Msg.p("player", name), Msg.p("state", v ? "ativado" : "desativado"));
        if (f == NpcFlag.VOICE && !VoiceBridge.isActive()) msg.send(s, "voice-no-integration");
    }

    // ---------------- KillKick ----------------
    private void killkick(CommandSender s, String[] a) {
        String sub = a.length > 1 ? a[1].toLowerCase(Locale.ROOT) : "status";
        switch (sub) {
            case "on" -> { plugin.killKick().setEnabled(true); msg.info(s, "✔ KillKick ativado."); }
            case "off" -> { plugin.killKick().setEnabled(false); msg.info(s, "✔ KillKick desativado."); }
            case "log" -> {
                var log = plugin.data().eliminationLog();
                if (log.isEmpty()) { msg.info(s, "Nenhuma eliminação registrada."); return; }
                msg.info(s, "☠ Últimas eliminações:");
                for (int i = Math.max(0, log.size() - 10); i < log.size(); i++) {
                    String[] p = log.get(i).split("\\|", 3);
                    s.sendMessage(msg.parse(" <dark_gray>• <gray><t> <white><n> <dark_gray>— <gray><r>", Msg.p("t", p[0]), Msg.p("n", p.length > 1 ? p[1] : "?"), Msg.p("r", p.length > 2 ? p[2] : "")));
                }
            }
            default -> msg.info(s, "☠ KillKick: <white><st></white> | eliminações: <white><n></white>",
                    Msg.p("st", plugin.killKick().enabled() ? "ativo" : "inativo"), Msg.p("n", plugin.data().eliminationTotal()));
        }
    }

    // ---------------- Tab ----------------
    @Override
    public List<String> onTabComplete(@NotNull CommandSender s, @NotNull Command c, @NotNull String label, @NotNull String[] a) {
        if (!s.hasPermission("orium.admin")) return List.of();
        List<String> out = new ArrayList<>();
        if (a.length == 1) out.addAll(ROOT);
        else if (a.length == 2) switch (a[0].toLowerCase(Locale.ROOT)) {
            case "npc" -> out.addAll(NPC);
            case "killkick" -> out.addAll(List.of("on", "off", "status", "log"));
            case "maintenance" -> out.addAll(ONOFF);
            case "chat" -> out.addAll(List.of("lock", "unlock", "clear"));
            default -> { }
        }
        else if (a.length == 3 && a[0].equalsIgnoreCase("npc") && !a[1].equalsIgnoreCase("list")) Bukkit.getOnlinePlayers().forEach(p -> out.add(p.getName()));
        else if (a.length == 4 && a[0].equalsIgnoreCase("npc") && a[1].equalsIgnoreCase("set")) for (NpcFlag f : NpcFlag.values()) out.add(f.key());
        else if (a.length == 5 && a[0].equalsIgnoreCase("npc") && a[1].equalsIgnoreCase("set")) out.addAll(ONOFF);
        String cur = a[a.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(o -> !o.toLowerCase(Locale.ROOT).startsWith(cur));
        return out;
    }
}
