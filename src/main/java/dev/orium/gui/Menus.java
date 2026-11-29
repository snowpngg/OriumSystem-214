package dev.orium.gui;

import dev.orium.OriumSystem;
import dev.orium.npc.NpcData;
import dev.orium.npc.NpcFlag;
import dev.orium.util.Msg;
import dev.orium.world.WorldRule;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Todos os menus do Orium (painel administrativo). */
public final class Menus {

    private static final String A = "<" + Menu.C1 + ">", B = "<" + Menu.C2 + ">";
    private static final int[] SLOW = {0, 3, 5, 10, 30, 60};
    private static final int[] ANN = {30, 60, 120, 300, 600, 900};

    private final OriumSystem pl;

    public Menus(OriumSystem pl) { this.pl = pl; }

    private void flagToggle(Menu m, int slot, Material icon, String name, String desc, String key, boolean def, Runnable reopen) {
        boolean on = pl.data().flag(key, def);
        m.set(slot, Menu.toggle(icon, name, desc, on), (p, t) -> { pl.data().put(key, !on); reopen.run(); });
    }

    private static int cycle(int[] values, int current, boolean forward) {
        int idx = 0;
        for (int i = 0; i < values.length; i++) if (values[i] <= current) idx = i;
        idx = Math.floorMod(idx + (forward ? 1 : -1), values.length);
        return values[idx];
    }

    // ═══ principal ══════════════════════════════════════════════════════
    public void main(Player v) {
        Menu m = new Menu("ORIUM — Painel", 5);
        long npcOnline = Bukkit.getOnlinePlayers().stream().filter(o -> pl.npcs().isNpc(o.getUniqueId())).count();
        m.set(4, Menu.item(Material.NETHER_STAR, true, A + "<bold>OriumSystem <white>v" + pl.getPluginMeta().getVersion(), "",
                "<gray>Online: <white>" + Bukkit.getOnlinePlayers().size(),
                "<gray>NPCs: <white>" + pl.npcs().count() + " <dark_gray>(" + npcOnline + " online)",
                "<gray>Manutenção: " + (pl.data().flag("maintenance", false) ? "<red>ligada" : "<green>desligada")), null);

        m.set(10, Menu.item(Material.ARMOR_STAND, A + "<bold>NPCs", "<gray>Controle total de cada NPC:", "<gray>quebrar, colocar, PvP, chat, voz...", "",
                "<gray>Cadastrados: <white>" + pl.npcs().count(), "", B + "▸ Abrir"), (p, t) -> npcs(p));
        m.set(12, Menu.item(Material.PLAYER_HEAD, A + "<bold>Jogadores", "<gray>Teleportar, curar, congelar,", "<gray>expulsar e mais.", "", B + "▸ Abrir"), (p, t) -> players(p, false));
        m.set(14, Menu.item(Material.SKELETON_SKULL, A + "<bold>KillKick", "<gray>Eliminação automática ao morrer.", "",
                "<gray>Estado: " + (pl.killKick().enabled() ? "<green>ativo" : "<red>inativo"), "", B + "▸ Abrir"), (p, t) -> killkick(p));
        m.set(16, Menu.item(Material.GRASS_BLOCK, A + "<bold>Regras do Mundo", "<gray>Quebrar/colocar blocos, PvP,", "<gray>fome, mobs, fogo, clima...", "", B + "▸ Abrir"), (p, t) -> world(p));
        m.set(20, Menu.item(Material.OAK_SIGN, A + "<bold>Chat", "<gray>Travar, modo lento e limpar.", "", B + "▸ Abrir"), (p, t) -> chat(p));
        m.set(22, Menu.item(Material.BELL, A + "<bold>Anúncios", "<gray>Mensagens automáticas.", "",
                "<gray>Estado: " + (pl.announcer().enabled() ? "<green>ativo" : "<red>inativo"), "", B + "▸ Abrir"), (p, t) -> announcer(p));
        boolean maint = pl.data().flag("maintenance", false);
        m.set(24, Menu.toggle(Material.IRON_DOOR, "Modo Manutenção", "Só quem tem orium.maintenance.bypass entra.", maint), (p, t) -> {
            pl.data().put("maintenance", !maint);
            if (!maint) {
                Component kick = pl.msg().parse(String.join("\n", pl.configs().main().getStringList("maintenance.kick-message")));
                for (Player o : Bukkit.getOnlinePlayers()) if (!o.hasPermission("orium.maintenance.bypass")) o.kick(kick);
            }
            main(p);
        });
        m.set(30, Menu.toggle(Material.NAME_TAG, "Msgs de Entrada/Saída", "Mensagens personalizadas (NPCs ficam silenciosos).", pl.data().flag("messages.enabled", true)),
                (p, t) -> { pl.data().put("messages.enabled", !pl.data().flag("messages.enabled", true)); main(p); });
        m.set(32, Menu.item(Material.CLOCK, A + "<bold>Recarregar configs", "<gray>Relê config.yml, messages.yml,", "<gray>npc.yml e killkick.yml.", "", B + "▸ Clique"), (p, t) -> {
            pl.configs().loadAll();
            pl.announcer().restart();
            pl.msg().info(p, "✔ Configurações recarregadas.");
            main(p);
        });
        m.nav(null, v).open(v);
    }

    // ═══ NPCs ═══════════════════════════════════════════════════════════
    public void npcs(Player v) {
        List<Map.Entry<UUID, NpcData>> list = new ArrayList<>(pl.npcs().all().entrySet());
        list.sort((x, y) -> x.getValue().name().compareToIgnoreCase(y.getValue().name()));
        int shown = Math.min(list.size(), 21);
        Menu m = new Menu("NPCs", 6);
        for (int i = 0; i < shown; i++) {
            UUID id = list.get(i).getKey();
            NpcData d = list.get(i).getValue();
            OfflinePlayer op = Bukkit.getOfflinePlayer(id);
            long on = d.raw().values().stream().filter(b -> b).count();
            m.set(Menu.BODY[i], Menu.head(op, A + "<bold>" + d.name(), "", "<gray>Status: " + (op.isOnline() ? "<green>online" : "<red>offline"),
                    "<gray>Permissões ativas: <white>" + on + "/" + NpcFlag.values().length, "", B + "▸ Clique para configurar"), (p, t) -> npcDetail(p, id));
        }
        if (list.isEmpty()) m.set(22, Menu.item(Material.PAPER, "<gray>Nenhum NPC cadastrado.", "<gray>Use o botão abaixo para adicionar."), null);
        m.set(m.size() - 4, Menu.item(Material.EMERALD, true, "<green><bold>+ Adicionar NPC", "<gray>Escolha um jogador online."), (p, t) -> players(p, true));
        m.nav(() -> main(v), v).open(v);
    }

    public void npcDetail(Player v, UUID id) {
        NpcData d = pl.npcs().get(id);
        if (d == null) { npcs(v); return; }
        OfflinePlayer op = Bukkit.getOfflinePlayer(id);
        Menu m = new Menu("NPC — " + d.name(), 6);
        m.set(4, Menu.head(op, A + "<bold>" + d.name(), "", "<gray>Status: " + (op.isOnline() ? "<green>online" : "<red>offline"),
                "<gray>Clique nos itens para", "<gray>liberar ou bloquear."), null);
        NpcFlag[] flags = NpcFlag.values();
        for (int i = 0; i < flags.length && i < Menu.BODY.length; i++) {
            NpcFlag f = flags[i];
            m.set(Menu.BODY[i], Menu.toggle(f.icon(), f.label(), f.desc(), d.get(f)), (p, t) -> {
                pl.npcs().setFlag(id, f, !d.get(f));
                npcDetail(p, id);
            });
        }
        m.set(m.size() - 4, Menu.item(Material.TNT, "<red><bold>Remover NPC", "<gray>Volta a ser jogador comum.", "", "<red>▸ Shift + clique para confirmar"), (p, t) -> {
            if (!t.isShiftClick()) { pl.msg().err(p, "Use <white>Shift + clique</white> para confirmar."); return; }
            pl.npcs().remove(id);
            pl.msg().info(p, "✔ <white><player></white> deixou de ser NPC.", Msg.p("player", d.name()));
            npcs(p);
        });
        m.nav(() -> npcs(v), v).open(v);
    }

    // ═══ jogadores ══════════════════════════════════════════════════════
    public void players(Player v, boolean selectNpc) {
        List<Player> list = new ArrayList<>(Bukkit.getOnlinePlayers());
        if (selectNpc) list.removeIf(p -> pl.npcs().isNpc(p.getUniqueId()));
        list.sort(Comparator.comparing(Player::getName, String.CASE_INSENSITIVE_ORDER));
        int shown = Math.min(list.size(), Menu.BODY.length);
        Menu m = new Menu(selectNpc ? "Escolha o novo NPC" : "Jogadores", Menu.rowsFor(shown));
        for (int i = 0; i < shown; i++) {
            Player t = list.get(i);
            boolean npc = pl.npcs().isNpc(t.getUniqueId());
            m.set(Menu.BODY[i], Menu.head(t, A + "<bold>" + t.getName(), "", "<gray>Tipo: " + (npc ? B + "NPC" : "<white>Jogador"),
                    "<gray>Mundo: <white>" + t.getWorld().getName(), "", B + (selectNpc ? "▸ Clique para tornar NPC" : "▸ Clique para gerenciar")), (p, c) -> {
                if (selectNpc) { pl.npcs().add(t.getUniqueId(), t.getName()); npcDetail(p, t.getUniqueId()); }
                else playerActions(p, t.getUniqueId());
            });
        }
        m.nav(() -> { if (selectNpc) npcs(v); else main(v); }, v).open(v);
    }

    public void playerActions(Player v, UUID id) {
        Player t = Bukkit.getPlayer(id);
        if (t == null) { pl.msg().err(v, "Jogador não está online."); players(v, false); return; }
        Menu m = new Menu("Gerenciar — " + t.getName(), 4);
        m.set(4, Menu.head(t, A + "<bold>" + t.getName(), "", "<gray>Vida: <white>" + (int) t.getHealth() + "/20", "<gray>Modo: <white>" + t.getGameMode().name().toLowerCase()), null);
        m.set(10, Menu.item(Material.ENDER_PEARL, A + "<bold>Ir até", "<gray>Teleporta você até ele."), (p, c) -> { p.teleportAsync(t.getLocation()); pl.msg().info(p, "Teleportado até <white><player></white>.", Msg.p("player", t.getName())); });
        m.set(11, Menu.item(Material.LEAD, A + "<bold>Trazer", "<gray>Teleporta ele até você."), (p, c) -> { t.teleportAsync(p.getLocation()); pl.msg().info(p, "<white><player></white> foi trazido.", Msg.p("player", t.getName())); });
        m.set(12, Menu.item(Material.GOLDEN_APPLE, A + "<bold>Curar", "<gray>Vida e fome no máximo."), (p, c) -> {
            t.setHealth(t.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue());
            t.setFoodLevel(20); t.setSaturation(20f);
            pl.msg().info(p, "<white><player></white> foi curado.", Msg.p("player", t.getName()));
        });
        boolean fz = pl.frozen().contains(id);
        m.set(13, Menu.toggle(Material.PACKED_ICE, "Congelar", "Impede de se mover.", fz), (p, c) -> {
            if (fz) pl.frozen().remove(id); else pl.frozen().add(id);
            playerActions(p, id);
        });
        m.set(14, Menu.item(Material.ARMOR_STAND, A + "<bold>NPC", "<gray>Estado: " + (pl.npcs().isNpc(id) ? "<green>é NPC" : "<red>jogador comum"), "", B + "▸ Clique para configurar"), (p, c) -> {
            if (!pl.npcs().isNpc(id)) pl.npcs().add(id, t.getName());
            npcDetail(p, id);
        });
        m.set(15, Menu.item(Material.OAK_DOOR, "<red><bold>Expulsar", "<gray>Kick imediato.", "", "<red>▸ Shift + clique para confirmar"), (p, c) -> {
            if (!c.isShiftClick()) { pl.msg().err(p, "Use <white>Shift + clique</white> para confirmar."); return; }
            t.kick(pl.msg().parse("<" + Menu.C1 + ">Você foi expulso por um administrador."));
            players(p, false);
        });
        m.set(16, Menu.item(Material.LAVA_BUCKET, "<red><bold>Limpar inventário", "<gray>Apaga todos os itens.", "", "<red>▸ Shift + clique para confirmar"), (p, c) -> {
            if (!c.isShiftClick()) { pl.msg().err(p, "Use <white>Shift + clique</white> para confirmar."); return; }
            t.getInventory().clear();
            pl.msg().info(p, "Inventário de <white><player></white> limpo.", Msg.p("player", t.getName()));
        });
        m.nav(() -> players(v, false), v).open(v);
    }

    // ═══ KillKick ═══════════════════════════════════════════════════════
    public void killkick(Player v) {
        Menu m = new Menu("KillKick", 4);
        var kk = pl.killKick();
        m.set(11, Menu.toggle(Material.SKELETON_SKULL, "KillKick", "Quem morre é expulso do servidor.", kk.enabled()), (p, c) -> { kk.setEnabled(!kk.enabled()); killkick(p); });
        m.set(12, Menu.toggle(Material.BELL, "Anunciar eliminações", "Avisa no chat quando alguém é eliminado.", kk.broadcast()), (p, c) -> { pl.data().put("killkick.broadcast", !kk.broadcast()); killkick(p); });
        m.set(14, Menu.item(Material.CLOCK, A + "<bold>Atraso do kick", "", "<gray>Atual: <white>" + kk.delay() + "s", "", B + "▸ Esquerdo: +1s  Direito: -1s", B + "▸ Shift: ±5s"), (p, c) -> {
            int step = c.isShiftClick() ? 5 : 1;
            pl.data().put("killkick.delay", Math.max(1, Math.min(60, kk.delay() + (c.isRightClick() ? -step : step))));
            killkick(p);
        });
        List<String> log = pl.data().eliminationLog();
        List<String> lore = new ArrayList<>(List.of("", "<gray>Total: <white>" + pl.data().eliminationTotal(), ""));
        for (int i = Math.max(0, log.size() - 5); i < log.size(); i++) {
            String[] parts = log.get(i).split("\\|", 3);
            lore.add("<dark_gray>• <gray>" + parts[0] + " <white>" + (parts.length > 1 ? Msg.esc(parts[1]) : "?"));
        }
        if (log.isEmpty()) lore.add("<gray>Nenhuma eliminação.");
        m.set(16, Menu.item(Material.BOOK, A + "<bold>Últimas eliminações", lore.toArray(new String[0])), null);
        m.nav(() -> main(v), v).open(v);
    }

    // ═══ mundo ══════════════════════════════════════════════════════════
    public void world(Player v) {
        Menu m = new Menu("Regras do Mundo", 6);
        WorldRule[] rules = WorldRule.values();
        for (int i = 0; i < rules.length; i++) {
            WorldRule r = rules[i];
            flagToggle(m, Menu.BODY[i], r.icon(), r.label(), r.desc(), r.key(), true, () -> world(v));
        }
        flagToggle(m, Menu.BODY[rules.length], Material.ICE, "Congelar todos", "Ninguém (sem orium.bypass) consegue se mover.", "world.freeze", false, () -> world(v));
        m.set(4, Menu.item(Material.BARRIER, A + "<bold>Regras globais", "", "<gray>Verde = permitido.", "<gray>Quem tem <white>orium.bypass</white> ignora."), null);
        m.set(m.size() - 4, Menu.item(Material.SPONGE, B + "<bold>Restaurar padrões", "<gray>Libera tudo e descongela."), (p, c) -> {
            for (WorldRule r : rules) pl.data().put(r.key(), true);
            pl.data().put("world.freeze", false);
            world(p);
        });
        m.nav(() -> main(v), v).open(v);
    }

    // ═══ chat ═══════════════════════════════════════════════════════════
    public void chat(Player v) {
        Menu m = new Menu("Chat", 4);
        flagToggle(m, 11, Material.OAK_SIGN, "Travar chat", "Só quem tem orium.chat.bypass fala.", "chat.locked", false, () -> chat(v));
        int slow = pl.data().num("chat.slow", 0);
        m.set(13, Menu.item(Material.CLOCK, slow > 0, A + "<bold>Modo lento", "", "<gray>Intervalo: <white>" + (slow == 0 ? "desligado" : slow + "s"), "", B + "▸ Esquerdo: próximo  Direito: anterior"), (p, c) -> {
            pl.data().put("chat.slow", cycle(SLOW, slow, !c.isRightClick()));
            chat(p);
        });
        m.set(15, Menu.item(Material.PAPER, A + "<bold>Limpar chat", "<gray>Apaga o chat de todos."), (p, c) -> {
            for (int i = 0; i < 100; i++) Bukkit.broadcast(Component.empty());
            Bukkit.broadcast(pl.msg().parse("<prefix><" + Menu.C1 + ">Chat limpo por um administrador."));
        });
        m.nav(() -> main(v), v).open(v);
    }

    // ═══ anúncios ═══════════════════════════════════════════════════════
    public void announcer(Player v) {
        Menu m = new Menu("Anúncios", 4);
        var an = pl.announcer();
        m.set(11, Menu.toggle(Material.BELL, "Anúncios automáticos", "Edite as mensagens em config.yml.", an.enabled()), (p, c) -> {
            pl.data().put("announcer.enabled", !an.enabled());
            an.restart();
            announcer(p);
        });
        m.set(13, Menu.item(Material.CLOCK, A + "<bold>Intervalo", "", "<gray>Atual: <white>" + an.interval() + "s", "", B + "▸ Esquerdo: próximo  Direito: anterior"), (p, c) -> {
            pl.data().put("announcer.interval", cycle(ANN, an.interval(), !c.isRightClick()));
            an.restart();
            announcer(p);
        });
        m.set(15, Menu.item(Material.NOTE_BLOCK, A + "<bold>Enviar agora", "<gray>Dispara o próximo anúncio."), (p, c) -> an.sendNow());
        m.nav(() -> main(v), v).open(v);
    }
}
