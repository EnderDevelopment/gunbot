package com.enderdevelopment.plugin;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

/**
 * Builds the "gun" item held by bots, and lets players recognise one.
 */
public final class GunItems {

    private static final String GUN_TAG = "gunbot_gun";

    private GunItems() {
    }

    public static ItemStack createGun(NamespacedKey key) {
        ItemStack item = new ItemStack(Material.WOODEN_HOE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("Gun").color(NamedTextColor.DARK_RED));
            meta.setUnbreakable(true);
            meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static boolean isGun(ItemStack item, NamespacedKey key) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        Byte tag = meta.getPersistentDataContainer().get(key, PersistentDataType.BYTE);
        return tag != null && tag == 1;
    }

    public static boolean isGun(ItemStack item, org.bukkit.plugin.Plugin plugin) {
        return isGun(item, new NamespacedKey(plugin, GUN_TAG));
    }
}
