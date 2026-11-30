package com.redglitchx.unstable.gui;

import java.util.ArrayList;
import java.util.List;

import com.redglitchx.unstable.UnstablePlugin;
import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureRegistry;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * Hub menu listing each feature and its honest status. Clicking a feature opens its action menu.
 * Vanilla icons only — no resource pack.
 */
public final class MainMenu extends Menu {

    private final UnstablePlugin plugin;

    public MainMenu(UnstablePlugin plugin, String title, int rows) {
        super(rows, title);
        this.plugin = plugin;

        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, "§r");
        for (int slot : MenuLayout.borderSlots(rows)) {
            setItem(slot, filler, null);
        }

        FeatureRegistry registry = plugin.featureRegistry();
        List<Integer> inner = MenuLayout.innerSlots(rows);
        List<FeatureModule> modules = registry.all();
        for (int i = 0; i < modules.size() && i < inner.size(); i++) {
            FeatureModule module = modules.get(i);
            setItem(inner.get(i), featureIcon(module), event -> {
                if (event.getWhoClicked() instanceof Player player) {
                    openFeature(module.id(), player);
                }
            });
        }
    }

    private void openFeature(String id, Player player) {
        ActionMenu menu = switch (id) {
            case "vexbot" -> FeatureMenus.vexbot(plugin);
            case "story" -> FeatureMenus.story(plugin);
            case "orbital" -> FeatureMenus.orbital(plugin);
            case "generation" -> FeatureMenus.generation(plugin);
            default -> null;
        };
        if (menu != null) {
            Bukkit.getScheduler().runTask(plugin, () -> menu.open(player));
        } else {
            player.sendMessage("§7Unknown feature: " + id);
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
            lore.add("§8Click to open");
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
