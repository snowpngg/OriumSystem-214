package dev.orium.hook;

import dev.orium.OriumSystem;
import dev.orium.npc.NpcData;
import dev.orium.npc.NpcFlag;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.UUID;

/** Expansão PlaceholderAPI: %orium_...% */
public final class OriumExpansion extends PlaceholderExpansion {

    private final OriumSystem plugin;

    public OriumExpansion(OriumSystem plugin) {
        this.plugin = plugin;
    }

    @Override public @NotNull String getIdentifier() { return "orium"; }
    @Override public @NotNull String getAuthor() { return "Orium"; }
    @Override public @NotNull String getVersion() { return plugin.getPluginMeta().getVersion(); }
    @Override public boolean persist() { return true; }

    private String t(String key) {
        return plugin.configs().messages().getString("placeholders." + key, key);
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        UUID id = player == null ? null : player.getUniqueId();
        NpcData npc = id == null ? null : plugin.npcs().get(id);

        String key = params.toLowerCase(Locale.ROOT);
        if (key.startsWith("rule_")) {   // %orium_rule_break% ...
            dev.orium.world.WorldRule r = java.util.Arrays.stream(dev.orium.world.WorldRule.values())
                    .filter(w -> w.name().equalsIgnoreCase(key.substring(5))).findFirst().orElse(null);
            return r == null ? null : (plugin.data().flag(r.key(), true) ? t("on") : t("off"));
        }
        if (key.startsWith("npcflag_")) { // %orium_npcflag_break% (do jogador, se NPC)
            NpcFlag f = NpcFlag.of(key.substring(8));
            return f == null ? null : (npc == null ? t("na") : (npc.get(f) ? t("on") : t("off")));
        }
        return switch (key) {
            // NPC
            case "npc_status" -> id == null ? t("na") : (npc != null ? t("npc") : t("player"));
            case "npc_count" -> String.valueOf(plugin.npcs().count());

            // KillKick
            case "killkick_status" -> plugin.killKick().enabled() ? t("active") : t("inactive");
            case "killkick_eliminated" -> String.valueOf(plugin.data().eliminationTotal());

            // Controle administrativo (só faz sentido para NPCs)
            case "player_frozen" -> npc == null ? t("no") : (npc.frozen() ? t("yes") : t("no"));
            case "player_pvp" -> npc == null ? t("na") : (npc.pvp() ? t("on") : t("off"));
            case "player_voicechat" -> npc == null ? t("na") : (npc.voice() ? t("on") : t("off"));

            // Sistemas
            case "maintenance" -> plugin.data().flag("maintenance", false) ? t("active") : t("inactive");
            case "chat_locked" -> String.valueOf(plugin.data().flag("chat.locked", false));
            case "chat_slow" -> plugin.data().num("chat.slow", 0) + "s";
            case "frozen_count" -> String.valueOf(plugin.frozen().size());
            default -> null;
        };
    }
}
