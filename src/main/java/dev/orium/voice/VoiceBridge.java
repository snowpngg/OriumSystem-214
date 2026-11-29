package dev.orium.voice;

import dev.orium.OriumSystem;
import org.bukkit.Bukkit;

/** Liga o OriumSystem ao Simple Voice Chat, só se o plugin estiver instalado (sem simular bloqueio). */
public final class VoiceBridge {

    private static volatile boolean active;

    private VoiceBridge() {
    }

    public static boolean isActive() {
        return active;
    }

    public static void tryRegister(OriumSystem plugin) {
        if (!Bukkit.getPluginManager().isPluginEnabled("voicechat")) {
            plugin.getLogger().info("Simple Voice Chat não encontrado — controle de voz dos NPCs inativo.");
            return;
        }
        try {
            OriumVoicechatPlugin.register(plugin);
            active = true;
            plugin.getLogger().info("Simple Voice Chat detectado: controle de voz dos NPCs ativo.");
        } catch (Throwable t) {
            active = false;
            plugin.getLogger().warning("Falha ao integrar com o Simple Voice Chat: " + t);
        }
    }
}
