package dev.dandelion.coins;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;

public enum Coin {
    COAL("coal", "Угольная монета", 100, Material.COAL, NamedTextColor.DARK_GRAY),
    COPPER("copper", "Медная монета", 200, Material.COPPER_INGOT, TextColor.color(0xE07A54)),
    IRON("iron", "Железная монета", 300, Material.IRON_INGOT, NamedTextColor.GRAY),
    LAPIS("lapis", "Лазуритовая монета", 350, Material.LAPIS_LAZULI, NamedTextColor.BLUE),
    REDSTONE("redstone", "Редстоуновая монета", 400, Material.REDSTONE, NamedTextColor.RED),
    GOLD("coin", "Монета", 500, Material.GOLD_INGOT, NamedTextColor.GOLD),
    QUARTZ("quartz", "Кварцевая монета", 600, Material.QUARTZ, NamedTextColor.WHITE),
    EMERALD("emerald", "Изумрудная монета", 750, Material.EMERALD, NamedTextColor.GREEN),
    DIAMOND("diamond", "Алмазная монета", 900, Material.DIAMOND, NamedTextColor.AQUA),
    NETHERITE("netherite", "Незеритовая монета", 1000, Material.NETHERITE_INGOT, TextColor.color(0x7A6B72));

    public final String id;
    public final String displayName;
    public final int value;
    public final Material ingredient;
    public final TextColor color;

    Coin(String id, String displayName, int value, Material ingredient, TextColor color) {
        this.id = id;
        this.displayName = displayName;
        this.value = value;
        this.ingredient = ingredient;
        this.color = color;
    }

    public static Coin byId(String id) {
        for (Coin c : values()) {
            if (c.id.equalsIgnoreCase(id)) {
                return c;
            }
        }
        return null;
    }
}
