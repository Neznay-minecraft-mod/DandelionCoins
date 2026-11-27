package dev.dandelion.coins;

import java.util.ArrayList;
import java.util.List;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class DandelionCoins extends JavaPlugin implements Listener {
    private NamespacedKey coinKey;
    private final List<NamespacedKey> recipeKeys = new ArrayList<>();

    @Override
    public void onEnable() {
        coinKey = new NamespacedKey(this, "coin_type");

        for (Coin coin : Coin.values()) {
            NamespacedKey key = new NamespacedKey(this, "craft_" + coin.id);
            ShapelessRecipe recipe = new ShapelessRecipe(key, createCoin(coin, 1));
            recipe.addIngredient(coin.ingredient);
            // Только обычный одуванчик (без данных), чтобы монеты не шли в крафт как одуванчики
            recipe.addIngredient(new RecipeChoice.ExactChoice(new ItemStack(Material.DANDELION)));
            Bukkit.addRecipe(recipe);
            recipeKeys.add(key);
        }

        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        for (NamespacedKey key : recipeKeys) {
            Bukkit.removeRecipe(key);
        }
    }

    public ItemStack createCoin(Coin coin, int amount) {
        ItemStack item = new ItemStack(Material.DANDELION, amount);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text(coin.displayName, coin.color)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Ценность: ", NamedTextColor.GRAY)
                        .append(Component.text(coin.value + " / 1000", NamedTextColor.GOLD))
                        .decoration(TextDecoration.ITALIC, false)));

        CustomModelDataComponent cmd = meta.getCustomModelDataComponent();
        cmd.setStrings(List.of(coin.id));
        meta.setCustomModelDataComponent(cmd);

        meta.getPersistentDataContainer().set(coinKey, PersistentDataType.STRING, coin.id);
        item.setItemMeta(meta);
        return item;
    }

    private boolean isCoin(ItemStack stack) {
        if (stack == null || stack.getType() != Material.DANDELION || !stack.hasItemMeta()) {
            return false;
        }
        return stack.getItemMeta().getPersistentDataContainer().has(coinKey, PersistentDataType.STRING);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        event.getPlayer().discoverRecipes(recipeKeys);
    }

    /** Монету нельзя посадить как цветок. */
    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (isCoin(event.getItemInHand())) {
            event.setCancelled(true);
        }
    }

    /** Монеты не должны участвовать в чужих рецептах (например, в тушёнке). */
    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        Recipe recipe = event.getRecipe();
        if (recipe instanceof Keyed keyed && recipeKeys.contains(keyed.getKey())) {
            return;
        }
        for (ItemStack stack : event.getInventory().getMatrix()) {
            if (isCoin(stack)) {
                event.getInventory().setResult(null);
                return;
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков.");
            return true;
        }
        if (args.length < 1) {
            player.sendMessage(Component.text("Использование: /coin <тип> [количество]", NamedTextColor.RED));
            player.sendMessage(Component.text("Типы: coal, copper, iron, lapis, redstone, coin, quartz, emerald, diamond, netherite", NamedTextColor.GRAY));
            return true;
        }
        Coin coin = Coin.byId(args[0]);
        if (coin == null) {
            player.sendMessage(Component.text("Неизвестный тип монеты.", NamedTextColor.RED));
            return true;
        }
        int amount = 1;
        if (args.length > 1) {
            try {
                amount = Math.max(1, Math.min(64, Integer.parseInt(args[1])));
            } catch (NumberFormatException ignored) {
                // оставляем 1
            }
        }
        player.getInventory().addItem(createCoin(coin, amount));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            for (Coin c : Coin.values()) {
                if (c.id.startsWith(args[0].toLowerCase())) {
                    out.add(c.id);
                }
            }
        }
        return out;
    }
}
