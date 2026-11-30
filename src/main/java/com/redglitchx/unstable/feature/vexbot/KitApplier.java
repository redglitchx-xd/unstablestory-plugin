package com.redglitchx.unstable.feature.vexbot;

import java.util.Map;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Repairable;

/**
 * Applies a {@link Kit} to a Bukkit player using vanilla items. This is the bridge between the
 * pure kit data model and the server. Potion/trim/banner components are not yet applied (partial).
 */
public final class KitApplier {

    private KitApplier() {
    }

    /** Build a vanilla ItemStack from a kit item. Throws if the material id is unknown. */
    public static ItemStack toItemStack(KitItem item) {
        Material material = Material.matchMaterial(item.id());
        if (material == null || material.isAir()) {
            throw new IllegalArgumentException("unknown material: " + item.id());
        }
        ItemStack stack = new ItemStack(material, item.count());
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            for (Map.Entry<String, Integer> entry : item.enchantments().entrySet()) {
                Enchantment enchantment = enchantment(entry.getKey());
                if (enchantment != null) {
                    meta.addEnchant(enchantment, entry.getValue(), true);
                }
            }
            if (item.damage() != null && meta instanceof Damageable damageable) {
                damageable.setDamage(item.damage());
            }
            if (item.repairCost() != null && meta instanceof Repairable repairable) {
                repairable.setRepairCost(item.repairCost());
            }
            if (item.customName() != null) {
                meta.setDisplayName(item.customName());
            }
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private static Enchantment enchantment(String id) {
        NamespacedKey key = NamespacedKey.fromString(id);
        if (key == null) {
            return null;
        }
        return Enchantment.getByKey(key);
    }

    /**
     * Apply a kit to a player's inventory and ender chest. Slot mapping: 0–35 storage,
     * 36 boots, 37 leggings, 38 chestplate, 39 helmet, 40 offhand.
     */
    public static void apply(Player player, Kit kit) {
        PlayerInventory inventory = player.getInventory();
        for (Map.Entry<Integer, KitItem> entry : kit.slots().entrySet()) {
            ItemStack stack = toItemStack(entry.getValue());
            switch (entry.getKey()) {
                case 36 -> inventory.setBoots(stack);
                case 37 -> inventory.setLeggings(stack);
                case 38 -> inventory.setChestplate(stack);
                case 39 -> inventory.setHelmet(stack);
                case 40 -> inventory.setItemInOffHand(stack);
                default -> inventory.setItem(entry.getKey(), stack);
            }
        }
        if (!kit.ender().isEmpty()) {
            for (Map.Entry<Integer, KitItem> entry : kit.ender().entrySet()) {
                player.getEnderChest().setItem(entry.getKey(), toItemStack(entry.getValue()));
            }
        }
    }
}
