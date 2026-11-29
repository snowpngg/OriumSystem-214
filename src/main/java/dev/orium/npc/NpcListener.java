package dev.orium.npc;

import dev.orium.OriumSystem;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.*;

/** Aplica as permissões (NpcFlag) de cada NPC + congelamento de qualquer jogador. */
public final class NpcListener implements Listener {

    private final OriumSystem plugin;

    public NpcListener(OriumSystem plugin) { this.plugin = plugin; }

    private boolean denied(Player p, NpcFlag f) {
        NpcData d = plugin.npcs().get(p.getUniqueId());
        return d != null && !d.get(f);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        NpcData d = plugin.npcs().get(e.getPlayer().getUniqueId());
        if (d != null) {
            d.setName(e.getPlayer().getName());
            plugin.npcs().applyVisuals(e.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onAnyDamage(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player v) {
            NpcData d = plugin.npcs().get(v.getUniqueId());
            if (d != null && d.get(NpcFlag.INVULNERABLE)) e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPvp(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player victim)) return;
        Player attacker = resolveAttacker(e.getDamager());
        if (attacker == null || attacker.equals(victim)) return;
        if (denied(attacker, NpcFlag.PVP) || denied(victim, NpcFlag.PVP)) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true) public void onInteract(PlayerInteractEntityEvent e) { clickGuard(e.getPlayer(), e.getRightClicked(), e); }
    @EventHandler(ignoreCancelled = true) public void onInteractAt(PlayerInteractAtEntityEvent e) { clickGuard(e.getPlayer(), e.getRightClicked(), e); }

    private void clickGuard(Player actor, Entity target, Cancellable event) {
        if (target instanceof Player t && denied(t, NpcFlag.CLICKABLE) && !actor.hasPermission("orium.admin")) event.setCancelled(true);
        else if (denied(actor, NpcFlag.INTERACT)) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockUse(PlayerInteractEvent e) {
        if (e.hasBlock() && (e.getAction() == Action.RIGHT_CLICK_BLOCK || e.getAction() == Action.PHYSICAL) && denied(e.getPlayer(), NpcFlag.INTERACT))
            e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true) public void onBreak(BlockBreakEvent e) { if (denied(e.getPlayer(), NpcFlag.BREAK)) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void onPlace(BlockPlaceEvent e) { if (denied(e.getPlayer(), NpcFlag.PLACE)) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void onDrop(PlayerDropItemEvent e) { if (denied(e.getPlayer(), NpcFlag.DROP)) e.setCancelled(true); }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent e) { if (e.getEntity() instanceof Player p && denied(p, NpcFlag.PICKUP)) e.setCancelled(true); }

    @EventHandler(ignoreCancelled = true)
    public void onChat(AsyncChatEvent e) { if (denied(e.getPlayer(), NpcFlag.CHAT)) e.setCancelled(true); }

    @EventHandler(ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent e) {
        if (denied(e.getPlayer(), NpcFlag.COMMANDS) && !e.getPlayer().hasPermission("orium.admin")) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onHunger(FoodLevelChangeEvent e) {
        if (e.getEntity() instanceof Player p && denied(p, NpcFlag.HUNGER) && e.getFoodLevel() < p.getFoodLevel()) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onTarget(EntityTargetLivingEntityEvent e) {
        if (e.getTarget() instanceof Player p && denied(p, NpcFlag.MOB_TARGET)) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        if (!e.hasChangedPosition()) return;
        Player p = e.getPlayer();
        NpcData d = plugin.npcs().get(p.getUniqueId());
        boolean frozen = (d != null && d.frozen()) || plugin.frozen().contains(p.getUniqueId())
                || (plugin.data().flag("world.freeze", false) && !p.hasPermission("orium.bypass"));
        if (!frozen) return;
        Location fixed = e.getFrom().clone();
        fixed.setYaw(e.getTo().getYaw());
        fixed.setPitch(e.getTo().getPitch());
        e.setTo(fixed);
    }

    private static Player resolveAttacker(Entity damager) {
        if (damager instanceof Player p) return p;
        if (damager instanceof Projectile proj && proj.getShooter() instanceof Player p) return p;
        return null;
    }
}
