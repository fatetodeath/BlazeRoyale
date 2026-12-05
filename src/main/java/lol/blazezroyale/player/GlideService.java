package lol.blazezroyale.player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.cosmetic.ItemRemove;
import lol.blazezroyale.mapart.DurabilityRestore;
import lol.blazezroyale.mapart.ItemInsert;
import lol.blazezroyale.match.ArmorEquipCheck;
import lol.blazezroyale.match.DamageRead;
import lol.blazezroyale.world.AvailabilityCheck;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

public final class GlideService {
   private final RoyalePlugin plugin;
   private final boolean component;
   private final Map<UUID, Invulnerability> gliders = new HashMap<>();

   public GlideService(RoyalePlugin var1) {
      this.plugin = var1;
      this.component = AvailabilityCheck.available();
   }

   public boolean gliding(UUID var1) {
      return this.gliders.containsKey(var1);
   }

   public void start(Player var1, int var2) {
      Invulnerability var3;
      label33: {
         this.stop(var1);
         var3 = new Invulnerability();
         var3.ticksLeft = Math.max(20, var2);
         var3.grace = 6;
         PlayerInventory var4 = var1.getInventory();
         ItemStack var5 = var4.getChestplate();
         if (this.component) {
            if (var5 != null) {
               if (!var5.getType().isAir() && ArmorEquipCheck.canEquipChest(var5)) {
                  var3.usesComponent = true;
                  var3.originalDamage = DamageRead.damage(var5);
                  ItemInsert.add(var5);
                  var4.setChestplate(var5);
                  break label33;
               }
            }
         }

         var3.original = var5 == null ? null : var5.clone();
         ItemStack var6 = new ItemStack(Material.ELYTRA);
         ItemMeta var7 = var6.getItemMeta();
         if (var7 != null) {
            var7.setUnbreakable(true);
            var6.setItemMeta(var7);
         }

         ItemFactory.tagged(var6, this.plugin.keys().soulbound(), "glider");
         var4.setChestplate(var6);
      }

      this.gliders.put(var1.getUniqueId(), var3);
      Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
         if (var1.isOnline()) {
            if (this.gliders.containsKey(var1.getUniqueId())) {
               if (!var1.isOnGround() && var1.getGameMode() != GameMode.SPECTATOR) {
                  var1.setGliding(true);
               }
            }
         }
      }, 2L);
   }

   public void stop(Player var1) {
      Invulnerability var2 = this.gliders.remove(var1.getUniqueId());
      if (var2 != null) {
         PlayerInventory var3 = var1.getInventory();
         if (var2.usesComponent) {
            ItemStack var4 = var3.getChestplate();
            if (var4 != null && !var4.getType().isAir()) {
               ItemRemove.remove(var4);
               if (var2.originalDamage >= 0) {
                  DurabilityRestore.restoreDamage(var4, var2.originalDamage);
               }

               var3.setChestplate(var4);
            }
         } else {
            ItemStack var5 = var3.getChestplate();
            if (var5 != null && "glider".equals(ItemFactory.tag(var5, this.plugin.keys().soulbound()))) {
               var3.setChestplate(var2.original);
            }
         }

         if (var1.isGliding()) {
            var1.setGliding(false);
         }
      }
   }

   public void replaceOriginal(Player var1, ItemStack var2) {
      Invulnerability var3 = this.gliders.get(var1.getUniqueId());
      if (var3 == null) {
         var1.getInventory().setChestplate(var2);
      } else {
         if (var3.usesComponent) {
            var3.originalDamage = DamageRead.damage(var2);
            ItemInsert.add(var2);
            var1.getInventory().setChestplate(var2);
         } else {
            var3.original = var2;
         }
      }
   }

   public ItemStack chestplate(Player var1) {
      Invulnerability var2 = this.gliders.get(var1.getUniqueId());
      return var2 != null && !var2.usesComponent ? var2.original : var1.getInventory().getChestplate();
   }

   public void tick() {
      ArrayList var1 = new ArrayList();
      Iterator var2 = this.gliders.entrySet().iterator();

      while (var2.hasNext()) {
         Entry var3 = (Entry)var2.next();
         Player var4 = Bukkit.getPlayer((UUID)var3.getKey());
         Invulnerability var5 = (Invulnerability)var3.getValue();
         if (var4 == null) {
            var2.remove();
         } else {
            int var7 = var5.ticksLeft;
            var5.ticksLeft = (var7 & -2) - (~var7 & 1);
            if (var5.grace > 0) {
               var7 = var5.grace;
               var5.grace = var7 + -2 + 1;
            } else {
               if (!var4.isOnGround()
                  && !var4.isInWater()
                  && !var4.isInLava()
                  && !var4.isDead()
                  && var4.getGameMode() != GameMode.SPECTATOR
                  && !var4.isInsideVehicle()) {
                  boolean var11 = false;
               } else {
                  boolean var10000 = true;
               }

               var1.add(var4);
            }
         }
      }

      for (Player var9 : (java.util.Collection<Player>) (var1)) {
         this.stop(var9);
      }
   }

   public boolean isGliderItem(ItemStack var1) {
      return "glider".equals(ItemFactory.tag(var1, this.plugin.keys().soulbound()));
   }

   public void clear() {
      for (UUID var4 : this.gliders.keySet().toArray(new UUID[0])) {
         Player var5 = Bukkit.getPlayer(var4);
         if (var5 != null) {
            this.stop(var5);
         }
      }

      this.gliders.clear();
   }
}
