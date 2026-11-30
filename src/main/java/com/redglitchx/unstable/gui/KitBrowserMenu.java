package com.redglitchx.unstable.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.redglitchx.unstable.feature.vexbot.Kit;
import com.redglitchx.unstable.feature.vexbot.KitItem;
import com.redglitchx.unstable.feature.vexbot.KitRepository;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

/**
 * Paginated vanilla-inventory browser for VexBot kits. Clicking a kit prints its contents to chat
 * (read-only). Applying a kit is done via the admin command, not by clicking. No resource pack.
 */
public final class KitBrowserMenu extends Menu {

    private static final int PAGE_SIZE = 45;
    private static final int PREV_SLOT = 45;
    private static final int INFO_SLOT = 49;
    private static final int NEXT_SLOT = 53;

    private final Plugin plugin;
    private final KitRepository kits;
    private final String title;
    private final int page;

    public KitBrowserMenu(Plugin plugin, KitRepository kits, String title, int page) {
        super(6, title);
        this.plugin = plugin;
        this.kits = kits;
        this.title = title;
        this.page = Math.max(0, page);
        build();
    }

    private void build() {
        List<String> names = kits.names();
        int pages = Math.max(1, (names.size() + PAGE_SIZE - 1) / PAGE_SIZE);

        if (names.isEmpty()) {
            setItem(INFO_SLOT, icon(Material.BARRIER, "§cNo kits loaded",
                    List.of("§7Drop the pack's vexbot_kits/*.json into", "§7plugins/UnstableStory/vexbot_kits/")), null);
            return;
        }

        int start = page * PAGE_SIZE;
        for (int i = 0; i < PAGE_SIZE; i++) {
            int index = start + i;
            if (index >= names.size()) {
                break;
            }
            Kit kit = kits.byName(names.get(index)).orElseThrow();
            setItem(i, icon(Material.CHEST, "§e" + kit.name(),
                    List.of("§7" + kit.itemCount() + " items", "§8Click to list contents")), event -> {
                if (event.getWhoClicked() instanceof Player player) {
                    printKit(player, kit);
                }
            });
        }

        if (page > 0) {
            setItem(PREV_SLOT, icon(Material.ARROW, "§ePrevious page", List.of()),
                    event -> navigate(event.getWhoClicked(), page - 1));
        }
        setItem(INFO_SLOT, icon(Material.BOOK, "§ePage " + (page + 1) + "/" + pages,
                List.of("§7" + names.size() + " kits total")), null);
        if (page < pages - 1) {
            setItem(NEXT_SLOT, icon(Material.ARROW, "§eNext page", List.of()),
                    event -> navigate(event.getWhoClicked(), page + 1));
        }
    }

    private void navigate(org.bukkit.entity.HumanEntity who, int newPage) {
        if (who instanceof Player player) {
            Bukkit.getScheduler().runTask(plugin, () -> new KitBrowserMenu(plugin, kits, title, newPage).open(player));
        }
    }

    private void printKit(Player player, Kit kit) {
        player.sendMessage("§6Kit §e" + kit.name() + " §7— " + kit.itemCount() + " items:");
        int shown = 0;
        for (Map.Entry<Integer, KitItem> entry : kit.slots().entrySet()) {
            if (shown++ >= 12) {
                player.sendMessage("§7… and " + (kit.slots().size() - 12) + " more slots.");
                break;
            }
            KitItem item = entry.getValue();
            player.sendMessage("§7 [" + entry.getKey() + "] " + item.id() + " x" + item.count()
                    + (item.enchantments().isEmpty() ? "" : " §8(" + item.enchantments().size() + " enchants)"));
        }
        player.sendMessage("§7Apply with: §e/unstable vexbot give " + kit.name());
    }

    private ItemStack icon(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(new ArrayList<>(lore));
            item.setItemMeta(meta);
        }
        return item;
    }
}
