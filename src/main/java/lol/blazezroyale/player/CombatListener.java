package lol.blazezroyale.player;

import com.destroystokyo.paper.event.player.PlayerStartSpectatingEntityEvent;
import com.destroystokyo.paper.event.player.PlayerStopSpectatingEntityEvent;
import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.BedrockCheck;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.cosmetic.ItemAbility;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchPlayer;
import lol.blazezroyale.npc.VanProtection;
import lol.blazezroyale.party.DragonCheck;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.EnderDragon.Phase;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.Event.Result;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.entity.EnderDragonChangePhaseEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityPlaceEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.InventoryType.SlotType;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.projectiles.ProjectileSource;
import org.jetbrains.annotations.NotNull;

public final class CombatListener implements Listener {
   private final RoyalePlugin plugin;
   private final Map<UUID, Location> deathSpots = new HashMap<>();
   private final Map<UUID, UUID> crystalBreakers = new ConcurrentHashMap<>();
   private final List<Placement> anchorUses = new CopyOnWriteArrayList<>();

   public CombatListener(RoyalePlugin var1) {
      this.plugin = var1;
   }

   private Match m2(Entity var1) {
      Match var2 = this.plugin.game().match();
      return var2 != null && var1.getWorld().equals(var2.world()) ? var2 : null;
   }

   private boolean m110(Entity var1, String var2) {
      String var3 = (String)var1.getPersistentDataContainer().get(this.plugin.keys().entity(), PersistentDataType.STRING);
      return var2.equals(var3);
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onDamage(EntityDamageEvent var1) {
      Entity var2 = var1.getEntity();
      Match var3 = this.m2(var2);
      if (var3 != null) {
         if (!(var2 instanceof Player var4)) {
            if (var2 instanceof Item && var1.getCause() != DamageCause.VOID) {
               var1.setCancelled(true);
            } else {
               if (var2.getPersistentDataContainer().has(this.plugin.keys().entity(), PersistentDataType.STRING)) {
                  var1.setCancelled(true);
               }
            }
         } else {
            MatchPlayer var5 = var3.player(var4.getUniqueId());
            if (var5 != null && var5.alive() && !var3.ended() && var3.launched() && !var3.riding(var4)) {
               DamageCause var6 = var1.getCause();
               if ((var6 == DamageCause.FALL || var6 == DamageCause.FLY_INTO_WALL)
                  && (var5.airborne() || var5.fallProtected(System.currentTimeMillis()) || this.plugin.glide().gliding(var4.getUniqueId()))) {
                  var1.setCancelled(true);
                  if (var6 == DamageCause.FALL) {
                     var5.airborne(false);
                  }
               }
            } else {
               var1.setCancelled(true);
            }
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onItemCombust(@NotNull EntityCombustEvent var1) {
      if (var1.getEntity() instanceof Item) {
         if (this.m2(var1.getEntity()) != null) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onEntityPushedByEntityAttack(@NotNull EntityPushedByEntityAttackEvent var1) {
      if (var1.getEntity() instanceof Player && DragonCheck.isDragon(var1.getPushedBy()) && this.m2(var1.getEntity()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onHit(EntityDamageByEntityEvent var1) {
      Match var2 = this.m2(var1.getEntity());
      if (var2 != null) {
         Entity var3 = var1.getDamager();
         if (DragonCheck.isDragon(var3)) {
            var1.setCancelled(true);
         } else {
            if (var3 instanceof Firework var4 && "cosmetic".equals(var4.getPersistentDataContainer().get(this.plugin.keys().item(), PersistentDataType.STRING))
               )
             {
               var1.setCancelled(true);
               return;
            }

            if (var1.getEntity() instanceof Player var8) {
               Player var9 = this.m105(var1);
               if (var9 == null && var3 instanceof EnderCrystal var6) {
                  UUID var7 = this.crystalBreakers.get(var6.getUniqueId());
                  var9 = var7 == null ? null : Bukkit.getPlayer(var7);
               }

               if (var9 != null && !var9.equals(var8)) {
                  MatchPlayer var10 = var2.player(var9.getUniqueId());
                  if (var10 != null && var10.alive() && var2.pvp()) {
                     if (var2.teammates(var9, var8) && !this.plugin.config().getBoolean("settings.friendly-fire", false)) {
                        var1.setCancelled(true);
                     } else {
                        var2.attacked(var8, var9);
                     }
                  } else {
                     var1.setCancelled(true);
                  }
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onCrystalDamaged(EntityDamageByEntityEvent var1) {
      if (var1.getEntity() instanceof EnderCrystal var2 && this.m2(var2) != null) {
         Player var4 = this.m105(var1);
         if (var4 == null) {
            return;
         }

         if (this.crystalBreakers.size() > 256) {
            this.crystalBreakers.clear();
         }

         this.crystalBreakers.put(var2.getUniqueId(), var4.getUniqueId());
         return;
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onAnchorUse(PlayerInteractEvent var1) {
      Block var2 = var1.getClickedBlock();
      if (var1.getAction() == Action.RIGHT_CLICK_BLOCK && var2 != null && var2.getType() == Material.RESPAWN_ANCHOR && this.m2(var1.getPlayer()) != null) {
         this.anchorUses.add(new Placement(var2.getLocation().add(0.5, 0.5, 0.5), var1.getPlayer().getUniqueId(), Bukkit.getCurrentTick()));
         this.anchorUses.removeIf(var0 -> {
            int var10000 = Bukkit.getCurrentTick();
            int var2x = var0.tick();
            int var1x = var10000;
            return var1x + ~var2x + 1 > 10;
         });
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onAnchorBlast(EntityDamageEvent var1) {
      if (var1.getCause() == DamageCause.BLOCK_EXPLOSION
         && var1.getEntity() instanceof Player var2
         && this.m2(var2) != null
         && !this.plugin.config().getBoolean("settings.friendly-fire", false)) {
         Match var9 = this.m2(var2);

         for (Placement var5 : this.anchorUses) {
            int var10000 = Bukkit.getCurrentTick();
            int var8 = var5.tick();
            int var7 = var10000;
            if (var7 + ~var8 + 1 <= 2 && var5.location().getWorld().equals(var2.getWorld()) && !(var5.location().distanceSquared(var2.getLocation()) > 100.0)) {
               Player var6 = Bukkit.getPlayer(var5.user());
               if (var6 != null && !var6.equals(var2) && var9.teammates(var6, var2)) {
                  var1.setCancelled(true);
                  return;
               }
            }
         }
      }
   }

   private Player m105(EntityDamageByEntityEvent var1) {
      Entity var2 = var1.getDamager();
      if (var2 instanceof Player) {
         return (Player)var2;
      } else {
         if (var2 instanceof Projectile var3) {
            ProjectileSource var5 = var3.getShooter();
            if (var5 instanceof Player) {
               return (Player)var5;
            }
         }

         try {
            Entity var7 = var1.getDamageSource().getCausingEntity();
            if (var7 instanceof Player) {
               return (Player)var7;
            }
         } catch (Throwable var6) {
         }

         return var2 instanceof EnderCrystal ? null : null;
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onDamaged(EntityDamageEvent var1) {
      if (var1.getEntity() instanceof Player var2) {
         Match var4 = this.m2(var2);
         if (var4 != null) {
            var4.reboots().interrupt(var2);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onResurrect(EntityResurrectEvent var1) {
      if (var1.getEntity() instanceof Player var2) {
         Match var5 = this.m2(var2);
         MatchPlayer var4 = var5 == null ? null : var5.player(var2.getUniqueId());
         if (var4 != null) {
            var4.addPop();
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onDeath(PlayerDeathEvent var1) {
      Player var2 = var1.getEntity();
      Match var3 = this.m2(var2);
      if (var3 != null) {
         var1.deathMessage(null);
         var1.setKeepInventory(false);
         var1.setKeepLevel(this.plugin.config().getBoolean("levels.show-as-xp-level", true));
         var1.setDroppedExp(0);
         MatchPlayer var4 = var3.player(var2.getUniqueId());
         if (this.plugin.config().getBoolean("settings.drop-items-on-death", true) && var3.event().dropItems()) {
            boolean var8 = true;
         } else {
            boolean var10000 = false;
         }

         Iterator var6 = var1.getDrops().iterator();

         while (var6.hasNext()) {
            ItemStack var7 = (ItemStack)var6.next();
            if (!this.plugin.loadout().soulbound(var7)) {
               if (ItemFactory.tag(var7, this.plugin.keys().lobby()) == null) {
                  if (!this.plugin.cosmeticService().isHat(var7)) {
                     continue;
                  }
               }
            }

            var6.remove();
         }

         this.deathSpots.put(var2.getUniqueId(), var2.getLocation());
         if (var4 != null && var4.alive()) {
            var3.eliminate(var2, var2.getKiller(), false);
         }

         Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            if (var2.isOnline() && var2.isDead()) {
               var2.spigot().respawn();
            }
         }, 2L);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onRespawn(PlayerRespawnEvent var1) {
      Player var2 = var1.getPlayer();
      Match var3 = this.plugin.game().match();
      Location var4 = this.deathSpots.remove(var2.getUniqueId());
      if (var3 != null && var4 != null && var4.getWorld() != null && var4.getWorld().equals(var3.world())) {
         if (var4.getY() < (double)var3.world().getMinHeight()) {
            int var5 = var3.world().getMaxHeight();
            var4 = new Location(var3.world(), var3.zone().x(), (double)(var5 - 40), var3.zone().z());
         }

         var1.setRespawnLocation(var4);
         Bukkit.getScheduler().runTask(this.plugin, () -> {
            if (var2.isOnline() && this.plugin.game().match() == var3) {
               MatchPlayer var3x = var3.player(var2.getUniqueId());
               if (var3x == null || !var3x.alive()) {
                  this.plugin.game().resetPlayer(var2);
                  var2.setGameMode(GameMode.SPECTATOR);
                  Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
                     if (var2.isOnline() && var2.getGameMode() == GameMode.SPECTATOR && this.plugin.game().match() == var3) {
                        var3.spectateTeammate(var2);
                     }
                  }, 40L);
               }
            }
         });
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onStartSpectating(@NotNull PlayerStartSpectatingEntityEvent var1) {
      Match var2 = this.m2(var1.getPlayer());
      if (var2 != null && !var2.canWatch(var1.getPlayer(), var1.getNewSpectatorTarget())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onStopSpectating(@NotNull PlayerStopSpectatingEntityEvent var1) {
      Match var2 = this.m2(var1.getPlayer());
      if (var2 != null && var2.restrictedSpectator(var1.getPlayer())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onSpectatorTeleport(@NotNull PlayerTeleportEvent var1) {
      if (var1.getCause() == TeleportCause.SPECTATE) {
         Match var2 = this.m2(var1.getPlayer());
         if (var2 != null && var2.restrictedSpectator(var1.getPlayer())) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onBedrockJump(PlayerInteractEvent var1) {
      Player var2 = var1.getPlayer();
      Match var3 = this.m2(var2);
      if (var3 != null && var1.getAction() != Action.PHYSICAL && var3.riding(var2) && BedrockCheck.bedrock(var2)) {
         if (var3.bus() != null && var3.bus().canJump() && var3.launched()) {
            Bukkit.getScheduler().runTask(this.plugin, () -> {
               if (this.plugin.game().match() == var3) {
                  var3.drop(var2);
               }
            });
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onDismount(EntityDismountEvent var1) {
      if (var1.getEntity() instanceof Player var2) {
         Match var4 = this.m2(var2);
         if (var4 != null && var4.riding(var2)) {
            if (var4.bus() != null && var4.bus().canJump() && var4.launched()) {
               Bukkit.getScheduler().runTask(this.plugin, () -> {
                  if (this.plugin.game().match() == var4) {
                     var4.drop(var2);
                  }
               });
            } else {
               var1.setCancelled(true);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onFrozenMove(PlayerMoveEvent var1) {
      Match var2 = this.m2(var1.getPlayer());
      if (var2 != null && var2.frozen() && var2.isAlive(var1.getPlayer())) {
         Location var3 = var1.getFrom();
         Location var4 = var1.getTo();
         if (var3.getX() != var4.getX() || var3.getZ() != var4.getZ() || var4.getY() > var3.getY()) {
            Location var5 = var3.clone();
            var5.setYaw(var4.getYaw());
            var5.setPitch(var4.getPitch());
            var1.setTo(var5);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onFrozenUse(PlayerInteractEvent var1) {
      Match var2 = this.m2(var1.getPlayer());
      if (var2 != null && var2.frozen() && var2.isAlive(var1.getPlayer())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onRideInteract(PlayerInteractEvent var1) {
      Match var2 = this.m2(var1.getPlayer());
      if (var2 != null && var2.riding(var1.getPlayer())) {
         var1.setCancelled(true);
         var1.setUseItemInHand(Result.DENY);
         var1.setUseInteractedBlock(Result.DENY);
      }
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onThank(PlayerSwapHandItemsEvent var1) {
      Player var2 = var1.getPlayer();
      Match var3 = this.m2(var2);
      if (var3 != null && var3.riding(var2)) {
         var1.setCancelled(true);
         var3.thank(var2);
      }
   }

   @EventHandler
   public void onWorldChange(PlayerChangedWorldEvent var1) {
      Player var2 = var1.getPlayer();
      Match var3 = this.plugin.game().match();
      if (var3 != null && var1.getFrom().equals(var3.world())) {
         if (var3.isAlive(var2)) {
            var3.eliminate(var2, null, true);
         }
      }

      if (var3 != null && var2.getWorld().equals(var3.world())) {
         var3.reboots().hideCardsFrom(var2);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onCommand(PlayerCommandPreprocessEvent var1) {
      Player var2 = var1.getPlayer();
      Match var3 = this.m2(var2);
      if (var3 != null && var3.isAlive(var2) && !var2.hasPermission("royale.bypass")) {
         String var4 = var1.getMessage().substring(1).split(" ")[0].toLowerCase(Locale.ROOT);
         int var5 = var4.indexOf(58);
         if (var5 >= 0) {
            var4 = var4.substring((var5 | 1) + (var5 & 1));
         }

         List var6 = this.plugin.config().getStringList("settings.allowed-commands-in-match");
         if (!var6.contains(var4)) {
            var1.setCancelled(true);
            this.plugin.messages().send(var2, "command-blocked");
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onOpen(InventoryOpenEvent var1) {
      Match var2 = this.m2(var1.getPlayer());
      if (var2 != null) {
         if (var1.getPlayer() instanceof Player var3 && var2.isAlive(var3)) {
            var2.chests().opened(var1.getInventory());
            return;
         }

         if (!(var1.getInventory().getHolder() instanceof Menu)) {
            if (var1.getPlayer() instanceof Player var6 && var6.getGameMode() == GameMode.SPECTATOR) {
               var1.setCancelled(true);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onLootGenerate(@NotNull LootGenerateEvent var1) {
      if (var1.getInventoryHolder() instanceof BlockState var2) {
         Match var4 = this.plugin.game().match();
         if (var4 != null && var2.getWorld().equals(var4.world())) {
            if (var4.chests().adopt(var2.getBlock())) {
               var1.setCancelled(true);
            }
         }
      }
   }

   @EventHandler
   public void onClose(InventoryCloseEvent var1) {
      Match var2 = this.m2(var1.getPlayer());
      if (var2 != null) {
         var2.chests().closed(var1.getInventory());
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onBreak(BlockBreakEvent var1) {
      Player var2 = var1.getPlayer();
      Match var3 = this.m2(var2);
      if (var3 != null) {
         Block var4 = var1.getBlock();
         if (!var3.isAlive(var2) || var3.chests().isLootChest(var4) || VanProtection.protectedByVan(var3, var4)) {
            var1.setCancelled(true);
         } else if (var3.items().isPad(var4)) {
            var1.setDropItems(false);
            var3.items().removePad(var4);
         } else {
            var1.setDropItems(false);
            var1.setExpToDrop(0);
            var3.items().broken(var4);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onPlace(BlockPlaceEvent var1) {
      Player var2 = var1.getPlayer();
      Match var3 = this.m2(var2);
      if (var3 != null && (!var3.isAlive(var2) || var3.riding(var2))) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onPlaced(@NotNull BlockPlaceEvent var1) {
      Match var2 = this.m2(var1.getPlayer());
      if (var2 != null) {
         var2.items().placed(var1.getBlockPlaced());
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onCrystalPlaced(@NotNull EntityPlaceEvent var1) {
      if (var1.getEntity() instanceof EnderCrystal var2) {
         Match var4 = this.m2(var2);
         if (var4 != null) {
            var4.items().crystalPlaced(var2);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onLeavesDecay(@NotNull LeavesDecayEvent var1) {
      Match var2 = this.plugin.game().match();
      if (var2 != null && var1.getBlock().getWorld().equals(var2.world())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onExplode(EntityExplodeEvent var1) {
      Match var2 = this.m2(var1.getEntity());
      if (var2 != null) {
         if (!(var1.getEntity() instanceof EnderDragon) && !this.m110(var1.getEntity(), "bus")) {
            var1.blockList().removeIf(var1x -> var2.chests().isLootChest(var1x) || var2.items().isPad(var1x) || VanProtection.protectedByVan(var2, var1x));
            var1.setYield(0.0F);
            var1.blockList().forEach(var1x -> var2.items().broken(var1x));
         } else {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onBlockExplode(BlockExplodeEvent var1) {
      Match var2 = this.plugin.game().match();
      if (var2 != null && var1.getBlock().getWorld().equals(var2.world())) {
         var1.blockList().removeIf(var1x -> var2.chests().isLootChest(var1x) || var2.items().isPad(var1x) || VanProtection.protectedByVan(var2, var1x));
         var1.setYield(0.0F);
         var1.blockList().forEach(var1x -> var2.items().broken(var1x));
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onChangeBlock(EntityChangeBlockEvent var1) {
      if (var1.getEntity() instanceof EnderDragon && this.m2(var1.getEntity()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPhase(EnderDragonChangePhaseEvent var1) {
      if (this.m110(var1.getEntity(), "bus") && var1.getNewPhase() != Phase.CIRCLING) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onFood(FoodLevelChangeEvent var1) {
      if (var1.getEntity() instanceof Player var2
         && this.m2(var2) != null
         && !this.plugin.config().getBoolean("settings.hunger", true)
         && var1.getFoodLevel() < var2.getFoodLevel()) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onDrop(PlayerDropItemEvent var1) {
      Match var2 = this.m2(var1.getPlayer());
      if (var2 != null) {
         ItemStack var3 = var1.getItemDrop().getItemStack();
         if (this.plugin.loadout().soulbound(var3) || this.plugin.cosmeticService().isHat(var3)) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onInventoryClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         Match var11 = this.m2(var2);
         if (var11 != null && var11.isAlive(var2)) {
            if (var1.getSlotType() == SlotType.ARMOR && this.plugin.cosmeticService().isHat(var1.getCurrentItem())) {
               var1.setCancelled(true);
            } else {
               Inventory var4 = var1.getInventory();
               if (var4.getType() != InventoryType.CRAFTING && var4.getType() != InventoryType.PLAYER) {
                  ItemStack var5 = var1.getCurrentItem();
                  ItemStack var6 = var1.getCursor();
                  if (var1.getClickedInventory() != null && var1.getClickedInventory().equals(var4)) {
                     boolean var13 = true;
                  } else {
                     boolean var10000 = false;
                  }

                  boolean var14;
                  if (!this.m132(var6)) {
                     if (!var1.isShiftClick()) {
                        ;
                     }

                     var14 = false;
                  } else {
                     var14 = true;
                  }

                  boolean var8 = var14;
                  if (var1.getClick().isKeyboardClick() && var1.getHotbarButton() >= 0) {
                     boolean var10 = this.m132(var2.getInventory().getItem(var1.getHotbarButton()));
                     var8 |= var10;
                  }

                  var1.setCancelled(true);
               }
            }
         }
      }
   }

   private boolean m132(ItemStack var1) {
      if (var1 != null) {
         if (!var1.getType().isAir()) {
            if (this.plugin.loadout().soulbound(var1) || this.plugin.cosmeticService().isHat(var1)) {
               return true;
            }
         }
      }

      return false;
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPickup(EntityPickupItemEvent var1) {
      if (var1.getEntity() instanceof Player var2) {
         Match var5 = this.m2(var2);
         if (var5 != null) {
            ItemStack var4 = var1.getItem().getItemStack();
            if (!var5.isAlive(var2)) {
               var1.setCancelled(true);
            } else {
               if (this.plugin.customItems().is(var4, ItemAbility.REBOOT_CARD)) {
                  var1.setCancelled(true);
               }
            }
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onCollectCard(@NotNull PlayerAttemptPickupItemEvent var1) {
      Item var2 = var1.getItem();
      if (this.plugin.customItems().is(var2.getItemStack(), ItemAbility.REBOOT_CARD)) {
         Player var3 = var1.getPlayer();
         Match var4 = this.m2(var3);
         if (var4 != null) {
            var1.setCancelled(true);
            if (var4.isAlive(var3)) {
               var4.reboots().collect(var3, var2);
            }
         }
      }
   }
}
