package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Spawns bot entities that hold a gun (a custom named trident-like item,
 * rendered as a bow) and wander around the world, shooting at nearby players.
 */
public final class BotManager {

    private final JavaPlugin plugin;
    private final Random random = new Random();
    private final Map<UUID, BotData> bots = new HashMap<>();
    private BukkitTask task;

    private static final double GUN_RANGE = 20.0;
    private static final double DAMAGE = 3.0;

    private static final class BotData {
        Mob entity;
        int wanderCooldown = 0;
        int shootCooldown = 0;
        BotData(Mob entity) {
            this.entity = entity;
        }
    }

    public BotManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L, 5L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        removeAll();
    }

    public BotData spawn(Location loc) {
        Zombie zombie = (Zombie) loc.getWorld().spawnEntity(loc, EntityType.ZOMBIE);
        zombie.setCustomNameVisible(true);
        zombie.customName(Component.text("Gun Bot").color(NamedTextColor.RED));
        zombie.setRemoveWhenFarAway(false);
        zombie.setAI(false);

        AttributeInstance health = zombie.getAttribute(Attribute.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(30.0);
            zombie.setHealth(30.0);
        }

        ItemStack gun = GunItems.createGun(new NamespacedKey(plugin, "gunbot_gun"));
        zombie.getEquipment().setItemInMainHand(gun);

        BotData data = new BotData(zombie);
        bots.put(zombie.getUniqueId(), data);
        return data;
    }

    public int removeAll() {
        int count = 0;
        for (BotData data : bots.values()) {
            if (data.entity != null && data.entity.isValid()) {
                data.entity.remove();
                count++;
            }
        }
        bots.clear();
        return count;
    }

    public int count() {
        return bots.size();
    }

    private void tick() {
        bots.values().removeIf(data -> {
            if (data.entity == null || !data.entity.isValid() || data.entity.isDead()) {
                return true;
            }
            wander(data);
            tryShoot(data);
            return false;
        });
    }

    private void wander(BotData data) {
        Mob entity = data.entity;
        if (--data.wanderCooldown > 0) {
            return;
        }
        data.wanderCooldown = 20 + random.nextInt(40);
        Location loc = entity.getLocation();
        double dx = (random.nextDouble() - 0.5) * 8.0;
        double dz = (random.nextDouble() - 0.5) * 8.0;
        Location target = loc.clone().add(dx, 0, dz);
        Vector dir = target.toVector().subtract(loc.toVector());
        if (dir.lengthSquared() > 0.01) {
            dir.normalize().multiply(0.25);
            entity.setVelocity(dir.setY(0.1));
            entity.teleport(loc.setDirection(new Vector(dir.getX(), 0, dir.getZ())));
        }
    }

    private void tryShoot(BotData data) {
        Mob entity = data.entity;
        if (--data.shootCooldown > 0) {
            return;
        }
        Location eye = entity.getEyeLocation();
        Player target = null;
        double best = GUN_RANGE * GUN_RANGE;
        Collection<Player> viewers = eye.getWorld().getPlayers();
        for (Player p : viewers) {
            if (p.isDead() || p.getGameMode() == org.bukkit.GameMode.CREATIVE
                    || p.getGameMode() == org.bukkit.GameMode.SPECTATOR) {
                continue;
            }
            double dist = p.getLocation().distanceSquared(eye);
            if (dist < best) {
                best = dist;
                target = p;
            }
        }
        if (target == null) {
            return;
        }
        data.shootCooldown = 30 + random.nextInt(20);
        Vector dir = target.getEyeLocation().toVector().subtract(eye.toVector()).normalize();
        entity.teleport(entity.getLocation().setDirection(dir));
        entity.getWorld().playSound(entity.getLocation(), org.bukkit.Sound.ENTITY_ARROW_SHOOT, 1.0f, 0.6f);
        // Simple hitscan: only fire when the bot has a clear line of sight.
        if (hasLineOfSight(entity, target)) {
            double distance = Math.sqrt(best);
            if (distance <= GUN_RANGE) {
                target.damage(DAMAGE, entity);
            }
        }
    }

    private boolean hasLineOfSight(LivingEntity from, Player target) {
        return from.hasLineOfSight(target);
    }
}
