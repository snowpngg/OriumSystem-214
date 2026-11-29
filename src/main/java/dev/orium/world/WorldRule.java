package dev.orium.world;

import org.bukkit.Material;

/** Regras globais do mundo — ligadas/desligadas pelo menu. true = permitido. */
public enum WorldRule {
    BREAK("Quebrar blocos", Material.DIAMOND_PICKAXE, "Jogadores podem quebrar blocos."),
    PLACE("Colocar blocos", Material.BRICKS, "Jogadores podem colocar blocos."),
    PVP("PvP", Material.DIAMOND_SWORD, "Jogadores podem se atacar."),
    DROP("Dropar itens", Material.DROPPER, "Jogadores podem jogar itens no chão."),
    PICKUP("Pegar itens", Material.HOPPER, "Jogadores podem pegar itens do chão."),
    HUNGER("Fome", Material.COOKED_BEEF, "A barra de fome diminui."),
    FALL("Dano de queda", Material.FEATHER, "Quedas causam dano."),
    MOBS("Spawn de mobs", Material.ZOMBIE_HEAD, "Mobs naturais podem nascer."),
    EXPLOSIONS("Explosões", Material.TNT, "Explosões destroem blocos."),
    FIRE("Fogo", Material.FLINT_AND_STEEL, "Fogo pode se espalhar e queimar blocos."),
    WEATHER("Chuva/tempestade", Material.WATER_BUCKET, "O clima pode mudar para chuva.");

    private final String label;
    private final Material icon;
    private final String desc;

    WorldRule(String label, Material icon, String desc) { this.label = label; this.icon = icon; this.desc = desc; }

    public String label() { return label; }
    public Material icon() { return icon; }
    public String desc() { return desc; }
    public String key() { return "world." + name().toLowerCase(java.util.Locale.ROOT); }
}
