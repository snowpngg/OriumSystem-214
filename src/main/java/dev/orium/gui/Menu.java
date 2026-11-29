package dev.orium.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Menu no tema Orium (azul-claro). Textos em MiniMessage; esquerdo/direito/shift recebem ClickType. */
public final class Menu implements InventoryHolder {

    @FunctionalInterface public interface Action { void click(Player p, ClickType type); }

    private static final MiniMessage MM = MiniMessage.miniMessage();
    public static final String C1 = "#67E8F9", C2 = "#38BDF8", C3 = "#818CF8";
    public static final int[] BODY = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};

    private final Inventory inv;
    private final int size;
    private final Map<Integer, Action> actions = new HashMap<>();

    public Menu(String title, int rows) {
        size = Math.max(3, Math.min(6, rows)) * 9;
        inv = Bukkit.createInventory(this, size, MM.deserialize("<gradient:" + C1 + ":" + C3 + "><bold>" + title + "</bold></gradient>"));
        ItemStack fill = item(Material.GRAY_STAINED_GLASS_PANE, " ");
        ItemStack a = item(Material.CYAN_STAINED_GLASS_PANE, " "), b = item(Material.LIGHT_BLUE_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < size; i++) {
            boolean edge = i < 9 || i >= size - 9 || i % 9 == 0 || i % 9 == 8;
            inv.setItem(i, edge ? (i % 2 == 0 ? a : b) : fill);
        }
    }

    public static int rowsFor(int count) { return Math.min(6, 2 + Math.max(1, (int) Math.ceil(count / 7.0))); }

    public Menu set(int slot, ItemStack item, Action action) {
        if (slot < 0 || slot >= size) return this;
        inv.setItem(slot, item);
        if (action != null) actions.put(slot, action); else actions.remove(slot);
        return this;
    }

    public int size() { return size; }
    public void open(Player p) { p.openInventory(inv); }

    public void click(InventoryClickEvent e) {
        e.setCancelled(true);
        if (e.getClickedInventory() == null || !e.getClickedInventory().equals(inv) || !(e.getWhoClicked() instanceof Player p)) return;
        Action act = actions.get(e.getSlot());
        if (act != null) {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.4f);
            act.click(p, e.getClick());
        }
    }

    /** Botões padrão da última linha: voltar (esq.) e fechar (centro). */
    public Menu nav(Runnable back, Player viewer) {
        if (back != null) set(size - 6, item(Material.ARROW, "<" + C2 + "><bold>« Voltar", "<gray>Retorna ao menu anterior."), (p, t) -> back.run());
        set(size - 5, item(Material.BARRIER, "<red><bold>Fechar"), (p, t) -> p.closeInventory());
        return this;
    }

    @Override public Inventory getInventory() { return inv; }

    // ── itens ───────────────────────────────────────────────────────────
    public static ItemStack item(Material m, String name, String... lore) { return item(m, false, name, lore); }

    public static ItemStack item(Material m, boolean glow, String name, String... lore) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        meta.displayName(plain(name));
        if (lore.length > 0) {
            List<Component> l = new ArrayList<>();
            for (String line : lore) l.add(plain(line));
            meta.lore(l);
        }
        if (glow) meta.setEnchantmentGlintOverride(true);
        it.setItemMeta(meta);
        return it;
    }

    public static ItemStack head(OfflinePlayer owner, String name, String... lore) {
        ItemStack it = item(Material.PLAYER_HEAD, name, lore);
        SkullMeta meta = (SkullMeta) it.getItemMeta();
        meta.setOwningPlayer(owner);
        it.setItemMeta(meta);
        return it;
    }

    /** Botão liga/desliga padrão. */
    public static ItemStack toggle(Material icon, String name, String desc, boolean on) {
        return item(icon, on, "<" + C1 + "><bold>" + name, "<gray>" + desc, "",
                on ? "<green>● ATIVADO" : "<red>● DESATIVADO", "", "<" + C2 + ">▸ Clique para alternar");
    }

    private static Component plain(String mm) { return MM.deserialize(mm).decoration(TextDecoration.ITALIC, false); }
}
