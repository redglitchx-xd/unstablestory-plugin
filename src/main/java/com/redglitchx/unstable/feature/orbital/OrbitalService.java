package com.redglitchx.unstable.feature.orbital;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * Clean-room approximation of Orbital+'s orbital-strike system. The original Orbital+ mod is ARR;
 * this implements an original "call down a strike from orbit" ability (warning, then lightning +
 * damage + knockback) with a per-caller cooldown. It is not a 1:1 copy of the mod's mechanics.
 */
public final class OrbitalService {

    private final Plugin plugin;
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private long cooldownMillis = 10_000L;
    private double damage = 8.0;
    private int warningTicks = 40;

    public OrbitalService(Plugin plugin) {
        this.plugin = plugin;
    }

    public void setCooldownMillis(long cooldownMillis) {
        this.cooldownMillis = cooldownMillis;
    }

    public void setDamage(double damage) {
        this.damage = damage;
    }

    /** Remaining cooldown for a caller in seconds (0 if ready). */
    public long remainingCooldownSeconds(Player caller) {
        Long last = cooldowns.get(caller.getUniqueId());
        if (last == null) {
            return 0;
        }
        long elapsed = System.currentTimeMillis() - last;
        return Math.max(0, (cooldownMillis - elapsed) / 1000);
    }

    /**
     * Call an orbital strike on a target. Returns false if on cooldown. The strike lands after a
     * short warning so the target can react.
     */
    public boolean strike(Player caller, Player target) {
        if (remainingCooldownSeconds(caller) > 0) {
            return false;
        }
        cooldowns.put(caller.getUniqueId(), System.currentTimeMillis());
        Location loc = target.getLocation();
        target.sendMessage("§c§lORBITAL STRIKE INBOUND — move!");
        caller.sendMessage("§6Orbital strike locked on §e" + target.getName() + "§6.");
        loc.getWorld().playSound(loc, Sound.BLOCK_BEACON_ACTIVATE, 2f, 0.5f);
        loc.getWorld().spawnParticle(Particle.END_ROD, loc.clone().add(0, 2, 0), 40, 0.5, 1, 0.5, 0.02);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!target.isOnline()) {
                return;
            }
            Location now = target.getLocation();
            now.getWorld().strikeLightningEffect(now);
            now.getWorld().playSound(now, Sound.ENTITY_GENERIC_EXPLODE, 2f, 0.7f);
            target.damage(damage, caller);
            target.setVelocity(target.getVelocity().add(new org.bukkit.util.Vector(0, 0.6, 0)));
        }, warningTicks);
        return true;
    }
}
