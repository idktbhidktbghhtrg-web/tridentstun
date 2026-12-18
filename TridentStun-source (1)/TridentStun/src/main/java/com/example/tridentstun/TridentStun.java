package com.example.tridentstun;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class TridentStun extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        if (!victim.isBlocking()) return;

        Entity damager = event.getDamager();
        boolean isTrident = false;

        if (damager instanceof Trident && getConfig().getBoolean("thrown", true)) {
            isTrident = true;
        } else if (damager instanceof Player attacker && getConfig().getBoolean("melee", true)) {
            ItemStack hand = attacker.getInventory().getItemInMainHand();
            isTrident = hand.getType() == Material.TRIDENT;
        }
        if (!isTrident) return;

        int ticks = getConfig().getInt("stun-ticks", 100);
        victim.setCooldown(Material.SHIELD, ticks);
        victim.clearActiveItem(); // lowers the shield immediately (Paper API)
        victim.getWorld().playSound(victim.getLocation(), Sound.ITEM_SHIELD_BREAK, 1f, 1f);
    }
}
