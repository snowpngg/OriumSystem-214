package dev.orium.killkick;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Disparado quando o KillKick elimina um jogador — permite integração com outros plugins. */
public final class PlayerEliminatedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final String reason;
    private final Player killer;

    public PlayerEliminatedEvent(@NotNull Player player, @NotNull String reason, @Nullable Player killer) {
        this.player = player;
        this.reason = reason;
        this.killer = killer;
    }

    public @NotNull Player getPlayer() { return player; }
    public @NotNull String getReason() { return reason; }
    public @Nullable Player getKiller() { return killer; }

    @Override
    public @NotNull HandlerList getHandlers() { return HANDLERS; }

    public static @NotNull HandlerList getHandlerList() { return HANDLERS; }
}
