package dev.orium.util;

import dev.orium.OriumSystem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;

/** Mensagens MiniMessage lidas do messages.yml. */
public final class Msg {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final OriumSystem plugin;

    public Msg(OriumSystem plugin) {
        this.plugin = plugin;
    }

    /** Placeholder seguro (texto puro, não interpreta tags). */
    public static TagResolver p(String name, Object value) {
        return Placeholder.unparsed(name, String.valueOf(value));
    }

    public Component parse(String raw, TagResolver... extra) {
        TagResolver prefix = Placeholder.parsed("prefix", plugin.configs().messages().getString("prefix", ""));
        return MM.deserialize(raw, TagResolver.builder().resolver(prefix).resolvers(extra).build());
    }

    public Component get(String key, TagResolver... extra) {
        String raw = plugin.configs().messages().getString(key);
        if (raw == null) raw = "<prefix><red>Mensagem ausente: " + key;
        return parse(raw, extra);
    }

    public void send(CommandSender to, String key, TagResolver... extra) {
        to.sendMessage(get(key, extra));
    }

    public void sendList(CommandSender to, String key, TagResolver... extra) {
        for (String line : plugin.configs().messages().getStringList(key)) {
            to.sendMessage(parse(line, extra));
        }
    }

    /** Mensagem rápida com prefixo (texto em MiniMessage; valores externos via {@link #p}). */
    public void info(CommandSender to, String mm, TagResolver... extra) { to.sendMessage(parse("<prefix><#67E8F9>" + mm, extra)); }

    public void err(CommandSender to, String mm, TagResolver... extra) { to.sendMessage(parse("<prefix><#F87171>✖ " + mm, extra)); }
}
