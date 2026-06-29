package com.coasterfan5.SignItem;

import java.io.File;
import java.net.http.WebSocket.Listener;
import java.util.ArrayList;
import java.util.List;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class SignItem extends JavaPlugin implements Listener {

    final NamespacedKey signKey = new NamespacedKey(this, "itemSign_signer");
    private String loreString = "";

    @Override
    public void onEnable() {
        if (!new File(getDataFolder(), "config.yml").exists()) {
            saveDefaultConfig();
        }
        loreString = getConfig().getString("lore");
        getLogger().info("Sign Item Enabled");
    }

    @Override
    public boolean onCommand(
        CommandSender sender,
        Command command,
        String label,
        String[] args
    ) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            ItemStack heldItem = player.getInventory().getItemInMainHand();
            if (heldItem == null) {
                sender.sendMessage(
                    ChatColor.RED + "You are not holding an item."
                );
                return true;
            }
            ItemMeta meta = heldItem.getItemMeta();
            PersistentDataContainer data = meta.getPersistentDataContainer();

            if (data.has(signKey)) {
                sender.sendMessage(ChatColor.RED + "Item is already signed.");
                return true;
            }

            data.set(
                signKey,
                PersistentDataType.STRING,
                player.getUniqueId().toString()
            );
            List<String> lore = meta.getLore();

            if (lore == null) {
                lore = new ArrayList<>();
            }

            String s = PlaceholderAPI.setPlaceholders(player, loreString);
            s = ChatColor.translateAlternateColorCodes('&', s);
            lore.add(s);
            meta.setLore(lore);
            heldItem.setItemMeta(meta);

            sender.sendMessage(ChatColor.GREEN + "Item signed!");
        } else {
            sender.sendMessage(ChatColor.RED + "This command is for players!");
        }
        return true;
    }
}
