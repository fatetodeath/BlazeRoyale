package lol.blazezroyale.animation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.cosmetic.ArmorUpgrade;
import lol.blazezroyale.cosmetic.ItemAbility;
import lol.blazezroyale.cosmetic.SwordUpgrade;
import lol.blazezroyale.match.Effects;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchPlayer;
import lol.blazezroyale.party.ThemeColors;
import lol.blazezroyale.party.TitleTiming;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Egg;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LargeFireball;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.AbstractArrow.PickupStatus;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.Event.Result;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerEggThrowEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ItemAbilityListener implements Listener {
   private final RoyalePlugin plugin;
   private final Map<UUID, Long> padCooldown = new HashMap<>();

   public ItemAbilityListener(RoyalePlugin var1) {
      this.plugin = var1;
   }

   private Match m8(Player var1) {
      Match var2 = this.plugin.game().match();
      if (var2 != null && !var2.ended()) {
         if (var2.launched()) {
            if (var1.getWorld().equals(var2.world())) {
               MatchPlayer var3 = var2.player(var1.getUniqueId());
               if (var3 != null) {
                  if (var3.alive()) {
                     if (!var2.riding(var1)) {
                        return var2;
                     }
                  }
               }

               return null;
            }
         }
      }

      return null;
   }

   private ConfigurationSection m5(ItemAbility var1) {
      return this.plugin.customItems().section(var1);
   }

   private boolean m78(Player var1, Material var2) {
      return var1.getCooldown(var2) > 0;
   }

   private void cooldown(Player var1, ItemAbility var2) {
      int var3 = this.plugin.customItems().cooldownTicks(var2);
      if (var3 > 0) {
         var1.setCooldown(this.plugin.customItems().material(var2), var3);
      }
   }

   private void m6(Player var1, EquipmentSlot var2) {
      PlayerInventory var3 = var1.getInventory();
      ItemStack var4 = var2 == EquipmentSlot.OFF_HAND ? var3.getItemInOffHand() : var3.getItemInMainHand();
      if (var4.getAmount() <= 1) {
         if (var2 == EquipmentSlot.OFF_HAND) {
            var3.setItemInOffHand(null);
         } else {
            var3.setItemInMainHand(null);
         }
      } else {
         int var5 = var4.getAmount();
         var4.setAmount((var5 & -2) - (~var5 & 1));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onUse(PlayerInteractEvent var1) {
      Player var2 = var1.getPlayer();
      if (var1.getAction() == Action.PHYSICAL) {
         this.m182(var1);
      } else if (var1.getAction() == Action.RIGHT_CLICK_AIR || var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
         ItemStack var3 = var1.getItem();
         ItemAbility var4 = this.plugin.customItems().type(var3);
         if (var4 != null && var1.getHand() != null) {
            if (var4 != ItemAbility.LAUNCH_PAD || var1.getAction() != Action.RIGHT_CLICK_BLOCK) {
               if (var4 != ItemAbility.REBOOT_CARD) {
                  var1.setCancelled(true);
                  Match var5 = this.m8(var2);
                  if (var5 != null && this.plugin.customItems().enabled(var4)) {
                     EquipmentSlot var6 = var1.getHand();
                     if (!this.m78(var2, var3.getType())) {
                        switch (var4) {
                           case FEATHER_BOOST:
                              this.m235(var2, var5, var6);
                              break;
                           case SWITCHER_EGG:
                              this.m135(var2, var6, var4, Egg.class, "switcher", 1.6);
                              break;
                           case PORTAFORT:
                              this.portafort(var2, var5, var6);
                              break;
                           case ARMOR_UPGRADE:
                              this.m317(var2, var5, var6);
                              break;
                           case SHARPNESS_BOOK:
                              this.m321(var2, var6);
                              break;
                           case PROTECTION_BOOK:
                              this.m328(var2, var6);
                              break;
                           case SPEED_BOOST:
                              this.speed(var2, var6, var3);
                              break;
                           case GRAVITY_GRENADE:
                              this.m135(var2, var6, var4, Snowball.class, "grenade", 1.4);
                              break;
                           case HOTBAR_SCRAMBLER:
                              this.scrambler(var2, var6);
                              break;
                           case FIREBALL:
                              this.fireball(var2, var6);
                              break;
                           case HEAD:
                              this.head(var2, var6, var3);
                        }
                     }
                  }
               }
            }
         } else {
            this.m189(var1, var2);
         }
      }
   }

   private void m189(PlayerInteractEvent var1, Player var2) {
      ItemStack var3 = var1.getItem();
      if (var3 != null && var3.getType() == Material.ENDER_PEARL) {
         Match var4 = this.plugin.game().match();
         MatchPlayer var5 = var4 == null ? null : var4.player(var2.getUniqueId());
         long var6 = System.currentTimeMillis();
         if (var5 != null) {
            if (var5.pearlsBlocked(var6)) {
               var1.setCancelled(true);
               this.plugin
                  .messages()
                  .send(var2, "pearls-blocked", "{seconds}", String.valueOf(Math.max(1, (int)Math.ceil((double)(var5.pearlsBlockedUntil() - var6) / 1000.0))));
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onHeldSword(@NotNull PlayerItemHeldEvent var1) {
      this.plugin.loadout().rememberSword(var1.getPlayer(), var1.getNewSlot());
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onToolCooldown(@NotNull PlayerInteractEvent var1) {
      ItemStack var2 = var1.getItem();
      if (var2 != null && var1.useItemInHand() != Result.DENY && var1.getAction() != Action.PHYSICAL) {
         if (var1.getAction() != Action.LEFT_CLICK_AIR) {
            if (var1.getAction() != Action.LEFT_CLICK_BLOCK) {
               this.m95(var1.getPlayer(), var2.getType());
               return;
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onConsumeCooldown(@NotNull PlayerItemConsumeEvent var1) {
      this.m95(var1.getPlayer(), var1.getItem().getType());
   }

   private void m95(@NotNull Player var1, @NotNull Material var2) {
      if (this.m8(var1) != null && !var1.hasCooldown(var2)) {
         int var3 = this.plugin.config().getInt("item-cooldowns." + var2.name(), 0);
         if (var3 > 0) {
            var1.setCooldown(var2, var3 * 20);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onPearlLaunch(ProjectileLaunchEvent var1) {
      if (!(var1.getEntity() instanceof EnderPearl var2) || !(var2.getShooter() instanceof Player var3)) {
         return;
      }

      if (this.m8(var3) != null) {
         int var6 = this.plugin.config().getInt("ender-pearl-cooldown", 0);
         if (var6 > 0) {
            var3.setCooldown(Material.ENDER_PEARL, var6 * 20);
         }
      }
   }

   private void m235(Player var1, Match var2, EquipmentSlot var3) {
      ConfigurationSection var4 = this.m5(ItemAbility.FEATHER_BOOST);
      Vector var5 = var1.getLocation().getDirection().normalize().multiply(var4.getDouble("power", 1.7));
      var5.setY(Math.max(var5.getY(), 0.0) + var4.getDouble("lift", 0.45));
      var1.setVelocity(var5);
      MatchPlayer var6 = var2.player(var1.getUniqueId());
      var6.protectFall(System.currentTimeMillis() + (long)(var4.getDouble("fall-protection", 5.0) * 1000.0));
      this.m6(var1, var3);
      this.cooldown(var1, ItemAbility.FEATHER_BOOST);
      Effects.sound(var1.getLocation(), "minecraft:entity.breeze.wind_burst", 1.0F, 1.2F);
      Effects.particle(var1.getWorld(), "CLOUD", var1.getLocation(), 12, 0.3, 0.05);
   }

   private <T extends Projectile> void m135(Player var1, EquipmentSlot var2, ItemAbility var3, Class<T> var4, String var5, double var6) {
      ItemStack var8 = var2 == EquipmentSlot.OFF_HAND ? var1.getInventory().getItemInOffHand() : var1.getInventory().getItemInMainHand();
      ItemStack var9 = var8.clone();
      var9.setAmount(1);
      Projectile var10 = var1.launchProjectile(var4, var1.getLocation().getDirection().multiply(var6));
      var10.getPersistentDataContainer().set(this.plugin.keys().entity(), PersistentDataType.STRING, var5);
      if (var10 instanceof Snowball var11) {
         try {
            var11.setItem(var9);
         } catch (Throwable var14) {
         }
      }

      if (var10 instanceof Egg var15) {
         try {
            var15.setItem(var9);
         } catch (Throwable var13) {
         }
      }

      this.m6(var1, var2);
      this.cooldown(var1, var3);
      Effects.sound(var1.getLocation(), "minecraft:entity.snowball.throw", 0.8F, 0.8F);
   }

   private void fireball(Player var1, EquipmentSlot var2) {
      ConfigurationSection var3 = this.m5(ItemAbility.FIREBALL);
      Vector var4 = var1.getLocation().getDirection().normalize();
      LargeFireball var5 = (LargeFireball)var1.launchProjectile(LargeFireball.class, var4.clone().multiply(var3.getDouble("speed", 1.2)));
      var5.setDirection(var4.clone().multiply(0.1));
      var5.setYield((float)Math.max(0.5, var3.getDouble("power", 2.0)));
      var5.setIsIncendiary(var3.getBoolean("fire", false));
      var5.getPersistentDataContainer().set(this.plugin.keys().entity(), PersistentDataType.STRING, "fireball");
      this.m6(var1, var2);
      this.cooldown(var1, ItemAbility.FIREBALL);
      Effects.sound(var1.getLocation(), "minecraft:entity.ghast.shoot", 1.0F, 1.0F);
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onFireballExplode(@NotNull EntityExplodeEvent var1) {
      Entity var2 = var1.getEntity();
      if ("fireball".equals(var2.getPersistentDataContainer().get(this.plugin.keys().entity(), PersistentDataType.STRING))) {
         Match var3 = this.plugin.game().match();
         if (var3 != null && var2.getWorld().equals(var3.world())) {
            if (!this.m5(ItemAbility.FIREBALL).getBoolean("break-blocks", true)) {
               var1.blockList().clear();
            }
         }
      }
   }

   private void m190(@NotNull Match var1, @NotNull ConfigurationSection var2, @NotNull Location var3, @Nullable Player var4) {
      double var5 = Math.max(1.0, var2.getDouble("radius", 6.0));
      double var7 = Math.max(0.0, var2.getDouble("knockback", 2.2));
      double var9 = Math.max(0.0, var2.getDouble("lift", 1.5));
      double var11 = Math.max(0.0, var2.getDouble("damage", 8.0));

      for (Player var14 : var1.alivePlayers()) {
         if (var14.getWorld().equals(var3.getWorld())) {
            double var15 = var14.getLocation().distance(var3);
            if (!(var15 > var5)) {
               double var17 = 1.0 - var15 / var5;
               Vector var19 = var14.getLocation().toVector().subtract(var3.toVector()).setY(0);
               if (var19.lengthSquared() < 0.01) {
                  var19 = new Vector(0, 0, 0);
               } else {
                  var19.normalize().multiply(var7 * var17);
               }

               if (var4 == null || !var4.equals(var14) && !var1.teammates(var14, var4)) {
                  boolean var21 = false;
               } else {
                  boolean var10000 = true;
               }

               if (!var14.isDead()) {
                  var14.setVelocity(var19.setY(Math.max(0.6, var9 * var17 + 0.4)));
               }
            }
         }
      }
   }

   private void portafort(Player var1, Match var2, EquipmentSlot var3) {
      ConfigurationSection var4 = this.m5(ItemAbility.PORTAFORT);
      Material var5 = ItemFactory.block(var4.getString("block", "OBSIDIAN"), Material.OBSIDIAN);
      Location var6 = this.m264(var1);
      Location var7 = var6.getBlock().getLocation().add(0.5, 0.0, 0.5);
      var7.setYaw(var1.getLocation().getYaw());
      var7.setPitch(var1.getLocation().getPitch());
      var1.teleport(var7);
      var1.setFallDistance(0.0F);
      int var8 = var2.items().buildFort(var6, var5, Math.max(1, var4.getInt("duration", 12)), this.m226(var4));
      if (var8 > 0) {
         this.m6(var1, var3);
         this.cooldown(var1, ItemAbility.PORTAFORT);
         Effects.sound(var1.getLocation(), "minecraft:block.anvil.place", 0.8F, 0.7F);
      }
   }

   @NotNull
   private Location m264(@NotNull Player var1) {
      Location var2 = var1.getLocation();
      Block var3 = var2.getBlock();
      if (!var3.isPassable()) {
         var3 = var3.getRelative(0, 1, 0);
      }

      if (var1.isOnGround()) {
         return var3.getLocation();
      } else {
         for (int var4 = 1; var4 <= 4; var4++) {
            Block var5 = var3.getRelative(0, -var4, 0);
            if (!var5.isPassable()) {
               return var5.getRelative(0, 1, 0).getLocation();
            }
         }

         return var3.getLocation();
      }
   }

   @NotNull
   private List<int[]> m226(@NotNull ConfigurationSection var1) {
      ArrayList var2 = new ArrayList();

      for (String var4 : var1.getStringList("shape")) {
         String[] var5 = var4.split(",");
         if (var5.length == 3) {
            var2.add(new int[]{ItemFactory.parseInt(var5[0].trim(), 0), ItemFactory.parseInt(var5[1].trim(), 0), ItemFactory.parseInt(var5[2].trim(), 0)});
         }
      }

      return (List<int[]>)(!var2.isEmpty()
         ? var2
         : List.of(new int[]{0, -1, 0}, new int[]{1, 0, 0}, new int[]{-1, 0, 0}, new int[]{0, 0, 1}, new int[]{0, 0, -1}, new int[]{0, 2, 0}));
   }

   private void m317(Player var1, Match var2, EquipmentSlot var3) {
      if (this.m83(var1, var2, true)) {
         this.m6(var1, var3);
      }
   }

   private boolean m83(@NotNull Player var1, @NotNull Match var2, boolean var3) {
      MatchPlayer var4 = var2.player(var1.getUniqueId());
      ArmorUpgrade var5 = this.plugin.loadout().upgrade(var1, var4);
      if (var5 == null) {
         this.plugin.messages().send(var1, "armor-maxed");
         return false;
      } else {
         this.plugin.messages().send(var1, "armor-upgraded", "{piece}", var5.piece(), "{tier}", var5.tier());
         Effects.sound(var1, "minecraft:block.smithing_table.use", 1.0F, 1.2F);
         return true;
      }
   }

   private boolean m56(@Nullable ItemStack var1) {
      return this.plugin.customItems().is(var1, ItemAbility.SHARPNESS_BOOK)
         || this.plugin.customItems().is(var1, ItemAbility.PROTECTION_BOOK)
         || this.plugin.customItems().is(var1, ItemAbility.ARMOR_UPGRADE)
         || this.plugin.customItems().is(var1, ItemAbility.TOTEM_BUNDLE);
   }

   private boolean m42(@NotNull Player var1, @NotNull Match var2, @NotNull ItemStack var3, boolean var4) {
      if (this.plugin.customItems().is(var3, ItemAbility.SHARPNESS_BOOK)) {
         return this.m114(var1, var4);
      } else if (this.plugin.customItems().is(var3, ItemAbility.PROTECTION_BOOK)) {
         return this.m139(var1, var4);
      } else {
         return this.plugin.customItems().is(var3, ItemAbility.TOTEM_BUNDLE) ? this.m267(var1) : this.m83(var1, var2, var4);
      }
   }

   private boolean m267(@NotNull Player var1) {
      ConfigurationSection var2 = this.m5(ItemAbility.TOTEM_BUNDLE);
      int var3 = Math.max(1, TextFormat.roll(TextFormat.range(var2.getString("amount", "3-5"), 3)));
      HashMap var4 = var1.getInventory().addItem(new ItemStack[]{new ItemStack(Material.TOTEM_OF_UNDYING, var3)});

      for (ItemStack var6 : (java.util.Collection<ItemStack>) (var4.values())) {
         for (int var7 = 0; var7 < var6.getAmount(); var7++) {
            var1.getWorld().dropItemNaturally(var1.getLocation(), new ItemStack(Material.TOTEM_OF_UNDYING));
         }
      }

      this.plugin.messages().send(var1, "totem-bundle-opened", "{amount}", String.valueOf(var3));
      Effects.sound(var1, "minecraft:item.bundle.drop_contents", 1.0F, 1.0F);
      return true;
   }

   private void m321(Player var1, EquipmentSlot var2) {
      if (this.m114(var1, true)) {
         this.m6(var1, var2);
      }
   }

   private void m328(Player var1, EquipmentSlot var2) {
      if (this.m139(var1, true)) {
         this.m6(var1, var2);
      }
   }

   private boolean m139(@NotNull Player var1, boolean var2) {
      SwordUpgrade var3 = this.plugin.loadout().protect(var1);
      if (!var3.applied()) {
         this.plugin.messages().send(var1, var3.noSword() ? "no-armor" : "protection-maxed", "{level}", TextFormat.roman(var3.level()));
         return false;
      } else {
         this.plugin.messages().send(var1, "protection-applied", "{level}", TextFormat.roman(var3.level()));
         Effects.sound(var1, "minecraft:block.enchantment_table.use", 1.0F, 1.2F);
         return true;
      }
   }

   private boolean m114(@NotNull Player var1, boolean var2) {
      SwordUpgrade var3 = this.plugin.loadout().sharpen(var1);
      if (var3.noSword()) {
         this.plugin.messages().send(var1, "no-sword");
         return false;
      } else if (!var3.applied()) {
         this.plugin.messages().send(var1, "sharpness-maxed", "{level}", TextFormat.roman(var3.level()));
         return false;
      } else {
         this.plugin.messages().send(var1, "sharpness-applied", "{level}", TextFormat.roman(var3.level()));
         Effects.sound(var1, "minecraft:block.enchantment_table.use", 1.0F, 1.2F);
         return true;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onTakeAutoItem(@NotNull InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         Inventory var7 = var1.getClickedInventory();
         ItemStack var4 = var1.getCurrentItem();
         if (var7 != null && !var7.equals(var2.getInventory()) && var4 != null && this.m56(var4)) {
            Match var5 = this.m8(var2);
            if (var5 != null) {
               var1.setCancelled(true);
               if (this.m42(var2, var5, var4, true)) {
                  int var6 = var4.getAmount();
                  var4.setAmount(var6 + -2 + 1);
                  var7.setItem(var1.getSlot(), var4.getAmount() <= 0 ? null : var4);
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onDropAutoItem(@NotNull PlayerDropItemEvent var1) {
      Item var2 = var1.getItemDrop();
      ItemStack var3 = var2.getItemStack();
      Player var4 = var1.getPlayer();
      Match var5 = this.m8(var4);
      if (this.m56(var3) && var5 != null) {
         if (this.m42(var4, var5, var3, false)) {
            if (var3.getAmount() <= 1) {
               var2.remove();
            } else {
               int var6 = var3.getAmount();
               var3.setAmount((var6 & -2) - (~var6 & 1));
               var2.setItemStack(var3);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onPickupAutoItem(@NotNull PlayerAttemptPickupItemEvent var1) {
      Player var2 = var1.getPlayer();
      Item var3 = var1.getItem();
      ItemStack var4 = var3.getItemStack();
      Match var5 = this.m8(var2);
      if (this.m56(var4) && var5 != null) {
         if (this.m42(var2, var5, var4, false)) {
            var1.setCancelled(true);
            if (var4.getAmount() <= 1) {
               var3.remove();
            } else {
               int var6 = var4.getAmount();
               var4.setAmount(var6 + -2 + 1);
               var3.setItemStack(var4);
            }
         }
      }
   }

   private void speed(Player var1, EquipmentSlot var2, ItemStack var3) {
      ConfigurationSection var4 = this.m5(ItemAbility.SPEED_BOOST);
      PotionEffectType var5 = ItemFactory.effect("speed");
      if (var5 != null) {
         var1.addPotionEffect(
            new PotionEffect(var5, Math.max(1, var4.getInt("duration", 10)) * 20, Math.max(0, var4.getInt("amplifier", 3)), false, true, true)
         );
      }

      if (this.plugin.customItems().consumeUse(var3, ItemAbility.SPEED_BOOST)) {
         this.m6(var1, var2);
      } else if (var2 == EquipmentSlot.OFF_HAND) {
         var1.getInventory().setItemInOffHand(var3);
      } else {
         var1.getInventory().setItemInMainHand(var3);
      }

      this.cooldown(var1, ItemAbility.SPEED_BOOST);
      Effects.sound(var1, "minecraft:entity.player.burp", 1.0F, 1.6F);
   }

   private void scrambler(@NotNull Player var1, @NotNull EquipmentSlot var2) {
      ConfigurationSection var3 = this.m5(ItemAbility.HOTBAR_SCRAMBLER);
      Arrow var4 = (Arrow)var1.launchProjectile(Arrow.class, var1.getLocation().getDirection().multiply(var3.getDouble("speed", 3.2)));
      var4.setPickupStatus(PickupStatus.DISALLOWED);
      var4.setDamage(0.1);
      var4.setGlowing(true);
      var4.getPersistentDataContainer().set(this.plugin.keys().entity(), PersistentDataType.STRING, "scrambler");
      this.m6(var1, var2);
      this.cooldown(var1, ItemAbility.HOTBAR_SCRAMBLER);
      Effects.sound(var1.getLocation(), "minecraft:item.crossbow.shoot", 1.0F, 1.0F);
   }

   private void head(Player var1, EquipmentSlot var2, ItemStack var3) {
      String var4 = this.plugin.customItems().ownerName(var3);

      for (String var6 : this.plugin.config().getStringList("heads.effects")) {
         PotionEffect var7 = ItemFactory.parseEffect(var6);
         if (var7 != null) {
            var1.addPotionEffect(var7);
         }
      }

      this.m6(var1, var2);

      for (String var11 : this.plugin.config().getStringList("heads.items")) {
         ItemStack var12 = ItemFactory.parseItem(var11);
         if (var12 != null) {
            for (ItemStack var9 : var1.getInventory().addItem(new ItemStack[]{var12}).values()) {
               var1.getWorld().dropItemNaturally(var1.getLocation(), var9);
            }
         }
      }

      this.plugin.messages().send(var1, "head-consumed", "{player}", var4 == null ? "?" : var4);
      Effects.sound(var1, "minecraft:entity.generic.eat", 1.0F, 1.0F);
   }

   private void m182(PlayerInteractEvent var1) {
      Block var2 = var1.getClickedBlock();
      Player var3 = var1.getPlayer();
      if (var2 != null) {
         Match var4 = this.m8(var3);
         if (var4 != null && var4.items().isPad(var2)) {
            long var5 = System.currentTimeMillis();
            Long var7 = this.padCooldown.get(var3.getUniqueId());
            if (var7 == null || var5 - var7 >= 1500L) {
               this.padCooldown.put(var3.getUniqueId(), var5);
               ConfigurationSection var8 = this.m5(ItemAbility.LAUNCH_PAD);
               Vector var9 = var3.getLocation().getDirection().setY(0);
               if (var9.lengthSquared() < 0.01) {
                  var9 = new Vector(0, 0, 0);
               } else {
                  var9.normalize().multiply(var8.getDouble("forward", 2.4));
               }

               var3.setVelocity(var9.setY(var8.getDouble("power", 2.4)));
               MatchPlayer var10 = var4.player(var3.getUniqueId());
               var10.airborne(true);
               Effects.sound(var2.getLocation(), "minecraft:entity.breeze.jump", 1.2F, 1.0F);
               Effects.particle(var3.getWorld(), "CLOUD", var2.getLocation().add(0.5, 0.2, 0.5), 20, 0.4, 0.08);
               if (var8.getBoolean("glide", true)) {
                  Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
                     if (var3.isOnline() && var4.isAlive(var3) && !var3.isOnGround()) {
                        this.plugin.glide().start(var3, 600);
                     }
                  }, 12L);
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onPlace(BlockPlaceEvent var1) {
      ItemStack var2 = var1.getItemInHand();
      ItemAbility var3 = this.plugin.customItems().type(var2);
      if (var3 != null) {
         if (var3 != ItemAbility.LAUNCH_PAD) {
            var1.setCancelled(true);
         } else {
            Match var4 = this.m8(var1.getPlayer());
            if (var4 == null) {
               var1.setCancelled(true);
            } else {
               var4.items().addPad(var1.getBlockPlaced());
               Effects.sound(var1.getBlockPlaced().getLocation(), "minecraft:block.piston.extend", 1.0F, 1.4F);
            }
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onLaunch(ProjectileLaunchEvent var1) {
      if (var1.getEntity() instanceof EnderPearl var2 && var2.getShooter() instanceof Player var3) {
         Match var7 = this.plugin.game().match();
         MatchPlayer var5 = var7 == null ? null : var7.player(var3.getUniqueId());
         if (var5 != null && var5.pearlsBlocked(System.currentTimeMillis())) {
            var1.setCancelled(true);
         }

         return;
      }
   }

   @EventHandler
   public void onEgg(PlayerEggThrowEvent var1) {
      if ("switcher".equals(var1.getEgg().getPersistentDataContainer().get(this.plugin.keys().entity(), PersistentDataType.STRING))) {
         var1.setHatching(false);
      }
   }

   @EventHandler
   public void onProjectileHit(ProjectileHitEvent var1) {
      Projectile var2 = var1.getEntity();
      String var3 = (String)var2.getPersistentDataContainer().get(this.plugin.keys().entity(), PersistentDataType.STRING);
      if (var3 != null) {
         if (var2.getShooter() instanceof Player var4) {
            Match var20 = this.plugin.game().match();
            if (var20 != null) {
               if (!var20.ended()) {
                  if (var2.getWorld().equals(var20.world())) {
                     Entity var6 = var1.getHitEntity();
                     byte var8 = -1;
                     switch (var3.hashCode()) {
                        case -563351243:
                           if (var3.equals("fireball")) {
                              var8 = 1;
                           }
                           break;
                        case -85276959:
                           if (var3.equals("switcher")) {
                              var8 = 0;
                           }
                           break;
                        case 283970894:
                           if (var3.equals("grenade")) {
                              var8 = 2;
                           }
                     }

                     switch (var8) {
                        case 0:
                           if (var6 instanceof Player var22 && var20.isAlive(var22) && var20.isAlive(var4) && !var20.teammates(var4, var22)) {
                              Location var24 = var4.getLocation();
                              Location var25 = var22.getLocation();
                              Location var12 = var25.clone();
                              var12.setYaw(var24.getYaw());
                              var12.setPitch(var24.getPitch());
                              Location var26 = var24.clone();
                              var26.setYaw(var25.getYaw());
                              var26.setPitch(var25.getPitch());
                              var4.teleport(var12);
                              var22.teleport(var26);
                              this.plugin.messages().send(var4, "switched", "{player}", var22.getName());
                              this.plugin.messages().send(var22, "switched", "{player}", var4.getName());
                              Effects.sound(var12, "minecraft:entity.enderman.teleport", 1.0F, 1.2F);
                              Effects.sound(var26, "minecraft:entity.enderman.teleport", 1.0F, 1.2F);
                              Effects.particle(var20.world(), "PORTAL", var12.clone().add(0.0, 1.0, 0.0), 30, 0.4, 0.2);
                              Effects.particle(var20.world(), "PORTAL", var26.clone().add(0.0, 1.0, 0.0), 30, 0.4, 0.2);
                           }
                           break;
                        case 1:
                           ConfigurationSection var21 = this.m5(ItemAbility.FIREBALL);
                           Location var23 = var2.getLocation();
                           Bukkit.getScheduler().runTask(this.plugin, () -> this.m190(var20, var21, var23, var4));
                           break;
                        case 2:
                           Location var9 = var2.getLocation();
                           ConfigurationSection var10 = this.m5(ItemAbility.GRAVITY_GRENADE);
                           double var11 = var10.getDouble("radius", 5.0);
                           double var13 = var10.getDouble("power", 1.6);
                           boolean var15 = var10.getBoolean("affect-team", false);

                           for (Player var17 : var20.alivePlayers()) {
                              if (!(var17.getLocation().distanceSquared(var9) > var11 * var11)) {
                                 boolean var18 = var17.equals(var4);
                                 Vector var19 = var17.getLocation().toVector().subtract(var9.toVector()).setY(0);
                                 if (var19.lengthSquared() > 0.01) {
                                    var19.normalize().multiply(0.4);
                                 }

                                 var17.setVelocity(var19.setY(var13));
                              }
                           }

                           Effects.particle(var20.world(), "EXPLOSION", var9, 2, 0.5, 0.0);
                           Effects.particle(var20.world(), "REVERSE_PORTAL", var9, 60, var11 / 2.0, 0.2);
                           Effects.sound(var9, "minecraft:entity.breeze.wind_burst", 1.5F, 0.6F);
                     }

                     return;
                  }
               }
            }

            return;
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onHit(EntityDamageByEntityEvent var1) {
      if (var1.getEntity() instanceof Player var2) {
         Match var11 = this.plugin.game().match();
         if (var11 != null && var2.getWorld().equals(var11.world())) {
            Entity var4 = var1.getDamager();
            String var5 = (String)var4.getPersistentDataContainer().get(this.plugin.keys().entity(), PersistentDataType.STRING);
            if ("scrambler".equals(var5) && var4 instanceof Projectile var6 && var6.getShooter() instanceof Player var13) {
               var1.setDamage(1.0);
               if (var11.isAlive(var2) && !var11.teammates(var2, var13)) {
                  this.m306(var2);
                  this.plugin.messages().send(var13, "scramble-hit", "{player}", var2.getName());
                  this.plugin.messages().send(var2, "scrambled", "{player}", var13.getName());
                  ThemeColors.show(
                     var2,
                     TextFormat.mini(this.plugin.titles().getString("titles.scrambled")),
                     TextFormat.mini(this.plugin.titles().getString("titles.scrambled-subtitle")),
                     new TitleTiming(0, 30, 10)
                  );
                  Effects.sound(var2, "minecraft:entity.item.break", 1.0F, 0.8F);
               }

               return;
            }

            if (var4 instanceof Player var12) {
               ItemStack var7 = var12.getInventory().getItemInMainHand();
               if (this.plugin.customItems().is(var7, ItemAbility.ANTI_PEARL_STICK)) {
                  if (var11.isAlive(var12) && var11.isAlive(var2) && !var11.teammates(var12, var2) && !this.m78(var12, var7.getType())) {
                     ConfigurationSection var14 = this.m5(ItemAbility.ANTI_PEARL_STICK);
                     int var9 = Math.max(1, var14.getInt("duration", 5));
                     MatchPlayer var10 = var11.player(var2.getUniqueId());
                     var10.blockPearls(System.currentTimeMillis() + (long)var9 * 1000L);
                     var2.setCooldown(Material.ENDER_PEARL, Math.max(var2.getCooldown(Material.ENDER_PEARL), var9 * 20));
                     this.plugin.messages().send(var12, "pearl-stick-hit", "{player}", var2.getName());
                     this.plugin.messages().send(var2, "pearls-blocked", "{seconds}", String.valueOf(var9));
                     Effects.sound(var2, "minecraft:block.respawn_anchor.deplete", 1.0F, 1.4F);
                     if (this.plugin.customItems().consumeUse(var7, ItemAbility.ANTI_PEARL_STICK)) {
                        var12.getInventory().setItemInMainHand(null);
                     } else {
                        var12.getInventory().setItemInMainHand(var7);
                     }

                     this.cooldown(var12, ItemAbility.ANTI_PEARL_STICK);
                  }
               }
            }
         }
      }
   }

   private void m306(Player var1) {
      PlayerInventory var2 = var1.getInventory();
      ArrayList var3 = new ArrayList();

      for (int var4 = 0; var4 < 9; var4++) {
         var3.add(var2.getItem(var4));
      }

      Collections.shuffle(var3);

      for (int var5 = 0; var5 < 9; var5++) {
         var2.setItem(var5, (ItemStack)var3.get(var5));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onBookOnSword(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         ItemStack var8 = var1.getCursor();
         ItemStack var4 = var1.getCurrentItem();
         if (this.plugin.customItems().is(var8, ItemAbility.SHARPNESS_BOOK) && var4 != null && ItemFactory.isSword(var4.getType())) {
            Match var5 = this.m8(var2);
            if (var5 != null) {
               var1.setCancelled(true);
               int var6 = var4.getEnchantmentLevel(Enchantment.SHARPNESS);
               if (var6 >= this.plugin.loadout().maxSharpness()) {
                  this.plugin.messages().send(var2, "sharpness-maxed", "{level}", TextFormat.roman(var6));
               } else {
                  var4.addUnsafeEnchantment(Enchantment.SHARPNESS, (var6 | 1) + (var6 & 1));
                  var1.setCurrentItem(var4);
                  if (var8.getAmount() <= 1) {
                     var2.setItemOnCursor(null);
                  } else {
                     int var7 = var8.getAmount();
                     var8.setAmount(var7 + -2 + 1);
                     var2.setItemOnCursor(var8);
                  }

                  this.plugin.messages().send(var2, "sharpness-applied", "{level}", TextFormat.roman((var6 | 1) + (var6 & 1)));
                  Effects.sound(var2, "minecraft:block.enchantment_table.use", 1.0F, 1.2F);
               }
            }
         }
      }
   }
}
