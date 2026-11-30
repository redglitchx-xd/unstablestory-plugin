package com.redglitchx.unstable.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * A generic vanilla-inventory menu of action buttons. No resource pack. Each action is a vanilla
 * item icon with a click handler.
 */
public final class ActionMenu extends Menu {

    /** One clickable action. */
    public record Action(Material icon, String name, List<String> lore, Consumer<Player> handler) {
    }

    public ActionMenu(String title, int rows, List<Action> actions) {
        super(rows, title);

        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        if (fillerMeta != null) {
            fillerMeta.setDisplayName("§r");
            filler.setItemMeta(fillerMeta);
        }
        for (int slot : MenuLayout.borderSlots(rows)) {
            setItem(slot, filler, null);
        }

        List<Integer> inner = MenuLayout.innerSlots(rows);
        for (int i = 0; i < actions.size() && i < inner.size(); i++) {
            Action action = actions.get(i);
            ItemStack icon = new ItemStack(action.icon());
            ItemMeta meta = icon.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(action.name());
                meta.setLore(new ArrayList<>(action.lore()));
                icon.setItemMeta(meta);
            }
            setItem(inner.get(i), icon, event -> {
                if (event.getWhoClicked() instanceof Player player) {
                    action.handler().accept(player);
                }
            });
        }
    }
}
