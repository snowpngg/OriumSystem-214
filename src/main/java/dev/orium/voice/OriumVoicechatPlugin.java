package dev.orium.voice;

import de.maxhenkel.voicechat.api.BukkitVoicechatService;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import dev.orium.OriumSystem;
import dev.orium.npc.NpcData;
import org.bukkit.entity.Player;

/** Cancela os pacotes de microfone de NPCs com voz desativada. Só é carregada se o voicechat existir. */
public final class OriumVoicechatPlugin implements VoicechatPlugin {

    private final OriumSystem plugin;

    private OriumVoicechatPlugin(OriumSystem plugin) {
        this.plugin = plugin;
    }

    public static void register(OriumSystem plugin) {
        BukkitVoicechatService service = plugin.getServer().getServicesManager().load(BukkitVoicechatService.class);
        if (service == null) throw new IllegalStateException("BukkitVoicechatService indisponível");
        service.registerPlugin(new OriumVoicechatPlugin(plugin));
    }

    @Override
    public String getPluginId() {
        return "orium_system";
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, this::onMicrophone);
    }

    // Executa na thread do voice chat: só lê mapas concorrentes e campos voláteis.
    private void onMicrophone(MicrophonePacketEvent event) {
        VoicechatConnection connection = event.getSenderConnection();
        if (connection == null) return;
        if (connection.getPlayer().getPlayer() instanceof Player player) {
            NpcData data = plugin.npcs().get(player.getUniqueId());
            if (data != null && !data.voice()) event.cancel();
        }
    }
}
