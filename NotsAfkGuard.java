package com.nots.afkguard;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.UUID;

public final class NotsAfkGuard extends JavaPlugin implements Listener {
    private UUID guardId;
    private BukkitTask brainTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        String saved = getConfig().getString("guard-uuid", "");
        if (saved != null && !saved.isBlank()) {
            try {
                guardId = UUID.fromString(saved);
            } catch (IllegalArgumentException ignored) {
                getLogger().warning("Saved guard UUID is invalid; use /notsguard spawn.");
            }
        }

        Bukkit.getPluginManager().registerEvents(this, this);
        startBrain();
        getLogger().info("NOTS AFK GUARD enabled. Use /notsguard spawn.");
    }

    @Override
    public void onDisable() {
        if (brainTask != null) brainTask.cancel();
        saveConfig();
    }

    private Entity findGuard() {
        if (guardId == null) return null;
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity.getUniqueId().equals(guardId)) return entity;
            }
        }
        return null;
    }

    private void startBrain() {
        brainTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            Entity entity = findGuard();
            if (!(entity instanceof Zombie guard) || !guard.isValid()) return;

            // The guard only chooses hostile Monster entities, never players.
            Monster nearest = null;
            double bestDistance = 16.0 * 16.0;

            for (Entity nearby : guard.getNearbyEntities(16, 8, 16)) {
                if (!(nearby instanceof Monster monster)) continue;
                if (!monster.isValid() || monster.isDead()) continue;
                double distance = guard.getLocation().distanceSquared(monster.getLocation());
                if (distance < bestDistance) {
                    bestDistance = distance;
                    nearest = monster;
                }
            }

            LivingEntity currentTarget = guard.getTarget();
            if (nearest != null) {
                if (currentTarget == null || !currentTarget.getUniqueId().equals(nearest.getUniqueId())) {
                    guard.setTarget(nearest);
                }
            } else if (currentTarget instanceof Player || currentTarget instanceof Monster) {
                guard.setTarget(null);
            }

            // Keep the guard healthy; invulnerability is also enabled at spawn.
            if (guard.getHealth() < guard.getMaxHealth()) {
                guard.setHealth(guard.getMaxHealth());
            }
        }, 20L, 20L);
    }

    @EventHandler
    public void onGuardTargetsPlayer(EntityTargetLivingEntityEvent event) {
        if (guardId == null || !event.getEntity().getUniqueId().equals(guardId)) return;
        if (event.getTarget() instanceof Player) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onGuardDamage(EntityDamageByEntityEvent event) {
        // Prevent the guard from damaging any player, even if another plugin
        // or unusual mob AI changes its target.
        if (guardId != null && event.getDamager().getUniqueId().equals(guardId)
                && event.getEntity() instanceof Player) {
            event.setCancelled(true);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("notsguard")) return false;

        if (!sender.hasPermission("notsguard.admin")) {
            sender.sendMessage(ChatColor.RED + "You need permission: notsguard.admin");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + "NOTS AFK GUARD: /notsguard <spawn|remove|status>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "spawn" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Only a player can choose the spawn location.");
                    return true;
                }
                Entity old = findGuard();
                if (old != null) old.remove();

                Location location = player.getLocation();
                Zombie guard = location.getWorld().spawn(location, Zombie.class, zombie -> {
                    zombie.setCustomName(ChatColor.AQUA + "ChiragStaff1");
                    zombie.setCustomNameVisible(true);
                    zombie.setPersistent(true);
                    zombie.setRemoveWhenFarAway(false);
                    zombie.setCanPickupItems(false);
                    zombie.setInvulnerable(true);
                    zombie.getEquipment().setItemInMainHand(new ItemStack(Material.IRON_SWORD));
                    zombie.getEquipment().setItemInMainHandDropChance(0.0f);
                });

                guardId = guard.getUniqueId();
                getConfig().set("guard-uuid", guardId.toString());
                saveConfig();
                sender.sendMessage(ChatColor.GREEN + "NOTS AFK GUARD spawned! It targets hostile mobs only.");
            }
            case "remove" -> {
                Entity guard = findGuard();
                if (guard != null) guard.remove();
                guardId = null;
                getConfig().set("guard-uuid", "");
                saveConfig();
                sender.sendMessage(ChatColor.YELLOW + "NOTS AFK GUARD removed.");
            }
            case "status" -> {
                Entity guard = findGuard();
                sender.sendMessage(guard != null && guard.isValid()
                        ? ChatColor.GREEN + "NOTS AFK GUARD is active."
                        : ChatColor.RED + "Guard is not spawned. Use /notsguard spawn.");
            }
            default -> sender.sendMessage(ChatColor.GOLD + "Use: /notsguard <spawn|remove|status>");
        }
        return true;
    }
}
