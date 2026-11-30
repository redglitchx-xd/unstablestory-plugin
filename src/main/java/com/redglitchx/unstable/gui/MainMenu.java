package com.redglitchx.unstable.gui;

import java.util.ArrayList;
import java.util.List;

import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureRegistry;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * The main port-status menu. It honestly lists each feature and its status. Clicking a feature
 * that is not implemented sends a clear chat message — it never pretends to run gameplay.
 */
public final class MainMenu extends Menu {

    public MainMenu(FeatureRegistry registry, String title, int rows) {
        super(rows, title);

        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, "§r");
        for (int slot : MenuLayout.borderSlots(rows)) {
            setItem(slot, filler, null);
        }

        List<Integer> inner = MenuLayout.innerSlots(rows);
        List<FeatureModule> modules = registry.all();
        for (int i = 0; i < modules.size() && i < inner.size(); i++) {
            FeatureModule module = modules.get(i);
            setItem(inner.get(i), featureIcon(module), event -> {
                if (event.getWhoClicked() instanceof Player player) {
                    player.sendMessage("§6" + module.displayName() + " §7— " + module.status().coloredLabel());
                    player.sendMessage("§7" + module.summary());
                    if (!module.status().isUsable()) {
                        player.sendMessage("§7This feature is not playable yet. See PORTING_STATUS.md.");
                    }
                }
            });
        }
    }

    private ItemStack featureIcon(FeatureModule module) {
        ItemStack item = new ItemStack(FeatureIcons.iconFor(module.status()));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§e" + module.displayName());
            List<String> lore = new ArrayList<>();
            lore.add("§7Status: " + module.status().coloredLabel());
            lore.add("§7" + module.summary());
            lore.add("§8Click for details");
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack named(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }
}
