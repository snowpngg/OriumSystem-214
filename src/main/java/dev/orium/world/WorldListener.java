package dev.orium.world;

import dev.orium.OriumSystem;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.weather.WeatherChangeEvent;

/** Aplica as regras globais do mundo (quem tem orium.bypass ignora). */
public final class WorldListener implements Listener {

    private final OriumSystem plugin;

    public WorldListener(OriumSystem plugin) { this.plugin = plugin; }

    private boolean off(WorldRule r) { return !plugin.data().flag(r.key(), true); }
    private boolean blocked(Player p, WorldRule r) { return off(r) && !p.hasPermission("orium.bypass"); }

    @EventHandler(ignoreCancelled = true) public void onBreak(BlockBreakEvent e) { if (blocked(e.getPlayer(), WorldRule.BREAK)) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void onPlace(BlockPlaceEvent e) { if (blocked(e.getPlayer(), WorldRule.PLACE)) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void onDrop(PlayerDropItemEvent e) { if (blocked(e.getPlayer(), WorldRule.DROP)) e.setCancelled(true); }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent e) { if (e.getEntity() instanceof Player p && blocked(p, WorldRule.PICKUP)) e.setCancelled(true); }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPvp(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player v) || !off(WorldRule.PVP)) return;
        Entity d = e.getDamager();
        Player a = d instanceof Player p ? p : (d instanceof org.bukkit.entity.Projectile pr && pr.getShooter() instanceof Player p2 ? p2 : null);
        if (a != null && !a.equals(v) && !a.hasPermission("orium.bypass")) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFall(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player p && e.getCause() == EntityDamageEvent.DamageCause.FALL && blocked(p, WorldRule.FALL)) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onHunger(FoodLevelChangeEvent e) {
        if (e.getEntity() instanceof Player p && blocked(p, WorldRule.HUNGER) && e.getFoodLevel() < p.getFoodLevel()) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent e) {
        if (off(WorldRule.MOBS) && e.getSpawnReason() == CreatureSpawnEvent.SpawnReason.NATURAL) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true) public void onExplode(EntityExplodeEvent e) { if (off(WorldRule.EXPLOSIONS)) e.blockList().clear(); }
    @EventHandler(ignoreCancelled = true) public void onBlockExplode(BlockExplodeEvent e) { if (off(WorldRule.EXPLOSIONS)) e.blockList().clear(); }
    @EventHandler(ignoreCancelled = true) public void onBurn(BlockBurnEvent e) { if (off(WorldRule.FIRE)) e.setCancelled(true); }

    @EventHandler(ignoreCancelled = true)
    public void onIgnite(BlockIgniteEvent e) {
        if (off(WorldRule.FIRE) && e.getCause() != BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onWeather(WeatherChangeEvent e) { if (e.toWeatherState() && off(WorldRule.WEATHER)) e.setCancelled(true); }
}
