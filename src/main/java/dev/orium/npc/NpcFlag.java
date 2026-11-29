package dev.orium.npc;

import org.bukkit.Material;

import java.util.Locale;

/** Permissões/comportamentos controláveis por NPC (todas editáveis pelo menu). */
public enum NpcFlag {
    FROZEN("Congelado", Material.PACKED_ICE, "Não consegue se mover (pode girar a câmera).", false),
    PVP("PvP", Material.IRON_SWORD, "Causa e recebe dano de outros jogadores.", false),
    VOICE("Voice chat", Material.NOTE_BLOCK, "Microfone liberado (Simple Voice Chat).", true),
    INVULNERABLE("Invulnerável", Material.TOTEM_OF_UNDYING, "Não recebe nenhum tipo de dano.", true),
    INVISIBLE("Invisível", Material.GLASS, "Invisibilidade infinita.", false),
    CLICKABLE("Clicável", Material.STONE_BUTTON, "Outros jogadores podem interagir com ele.", false),
    BREAK("Quebrar blocos", Material.IRON_PICKAXE, "Pode quebrar blocos.", false),
    PLACE("Colocar blocos", Material.GRASS_BLOCK, "Pode colocar blocos.", false),
    INTERACT("Usar blocos", Material.CHEST, "Pode abrir baús, portas, botões, etc.", true),
    DROP("Dropar itens", Material.DROPPER, "Pode jogar itens no chão.", false),
    PICKUP("Pegar itens", Material.HOPPER, "Pode pegar itens do chão.", false),
    CHAT("Falar no chat", Material.WRITABLE_BOOK, "Pode enviar mensagens no chat.", true),
    COMMANDS("Usar comandos", Material.COMMAND_BLOCK, "Pode executar comandos.", true),
    HUNGER("Perder fome", Material.COOKED_BEEF, "A barra de fome diminui.", false),
    MOB_TARGET("Alvo de mobs", Material.ZOMBIE_HEAD, "Monstros podem persegui-lo.", false);

    private final String label;
    private final Material icon;
    private final String desc;
    private final boolean def;

    NpcFlag(String label, Material icon, String desc, boolean def) {
        this.label = label; this.icon = icon; this.desc = desc; this.def = def;
    }

    public String label() { return label; }
    public Material icon() { return icon; }
    public String desc() { return desc; }
    public boolean def() { return def; }
    public String key() { return name().toLowerCase(Locale.ROOT); }

    public static NpcFlag of(String key) {
        for (NpcFlag f : values()) if (f.key().equalsIgnoreCase(key)) return f;
        return null;
    }
}
