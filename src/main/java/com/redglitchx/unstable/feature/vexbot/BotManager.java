package com.redglitchx.unstable.feature.vexbot;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/**
 * Spawns and tracks VexBot combat bots.
 *
 * <p>Approximation: bots are server-side mob entities (zombies) equipped from a kit and named like
 * players, using vanilla melee AI. The original mod's player-skin NPCs and advanced PvP techniques
 * (mace swaps, pearl catches, crystal PvP, etc.) are NOT replicated — those need client-side support
 * or a dedicated NPC library. This is a functional combat-bot baseline, not 1:1.</p>
 */
public final class BotManager implements Listener {

    /** A tracked bot. */
    public record Bot(UUID entityId, String name, String kitName) {
    }

    private final Plugin plugin;
    private final Map<UUID, Bot> bots = new LinkedHashMap<>();

    public BotManager(Plugin plugin) {
        this.plugin = plugin;
    }

    /** Spawn a bot at a location, optionally equipped from a kit. */
    public Bot spawn(Location location, String name, Kit kit) {
        World world = location.getWorld();
        if (world == null) {
            throw new IllegalArgumentException("location has no world");
        }
        Zombie zombie = world.spawn(location, Zombie.class);
        zombie.setCustomName(name);
        zombie.setCustomNameVisible(true);
        zombie.setRemoveWhenFarAway(false);
        zombie.setPersistent(false);
        zombie.setAI(true);

        EntityEquipment equipment = zombie.getEquipment();
        if (equipment != null && kit != null) {
            equipment.setHelmet(stack(kit, 39));
            equipment.setChestplate(stack(kit, 38));
            equipment.setLeggings(stack(kit, 37));
            equipment.setBoots(stack(kit, 36));
            equipment.setItemInMainHand(stack(kit, 0));
            equipment.setItemInOffHand(stack(kit, 40));
            equipment.setHelmetDropChance(0f);
            equipment.setChestplateDropChance(0f);
            equipment.setLeggingsDropChance(0f);
            equipment.setBootsDropChance(0f);
            equipment.setItemInMainHandDropChance(0f);
            equipment.setItemInOffHandDropChance(0f);
        }

        Player nearest = nearestPlayer(location, 32);
        if (nearest != null) {
            zombie.setTarget(nearest);
        }

        Bot bot = new Bot(zombie.getUniqueId(), name, kit == null ? "" : kit.name());
        bots.put(zombie.getUniqueId(), bot);
        return bot;
    }

    private ItemStack stack(Kit kit, int slot) {
        KitItem item = kit.slots().get(slot);
        return item == null ? null : KitApplier.toItemStack(item);
    }

    private Player nearestPlayer(Location location, double radius) {
        Player best = null;
        double bestDist = radius * radius;
        for (Player player : location.getWorld().getPlayers()) {
            if (player.getGameMode() == org.bukkit.GameMode.CREATIVE
                    || player.getGameMode() == org.bukkit.GameMode.SPECTATOR) {
                continue;
            }
            double dist = player.getLocation().distanceSquared(location);
            if (dist < bestDist) {
                bestDist = dist;
                best = player;
            }
        }
        return best;
    }

    /** Remove all bots. Returns how many were removed. */
    public int clear() {
        int count = 0;
        for (UUID id : new ArrayList<>(bots.keySet())) {
            Entity entity = plugin.getServer().getEntity(id);
            if (entity != null) {
                entity.remove();
            }
            bots.remove(id);
            count++;
        }
        return count;
    }

    /** Remove the first bot with the given name. */
    public boolean removeByName(String name) {
        for (Map.Entry<UUID, Bot> entry : bots.entrySet()) {
            if (entry.getValue().name().equalsIgnoreCase(name)) {
                Entity entity = plugin.getServer().getEntity(entry.getKey());
                if (entity != null) {
                    entity.remove();
                }
                bots.remove(entry.getKey());
                return true;
            }
        }
        return false;
    }

    public Collection<Bot> bots() {
        return List.copyOf(bots.values());
    }

    public int count() {
        return bots.size();
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        Bot removed = bots.remove(event.getEntity().getUniqueId());
        if (removed != null) {
            event.getDrops().clear();
            event.setDroppedExp(0);
        }
    }
}
