package lol.blazezroyale.world;

import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.core.PartyMenu;
import lol.blazezroyale.game.MapCategoryMenu;
import lol.blazezroyale.game.PartyCommands;
import lol.blazezroyale.match.Effects;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchManager;
import lol.blazezroyale.match.MatchPhase;
import lol.blazezroyale.menu.EventMenu;
import lol.blazezroyale.party.ThemeColors;
import lol.blazezroyale.party.TitleTiming;
import lol.blazezroyale.player.PlayMenu;
import lol.blazezroyale.player.SlotMenu;
import lol.blazezroyale.server.TextFormat;
import lol.blazezroyale.van.CornerHudApi;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public final class LobbyListener implements Listener {
   private final RoyalePlugin plugin;
   private final Map<UUID, Long> launchCooldowns = new HashMap<>();
   private final Map<UUID, Long> inviteCooldowns = new HashMap<>();

   public LobbyListener(RoyalePlugin var1) {
      this.plugin = var1;
   }

   private boolean lobby(World var1) {
      Location var2 = this.plugin.lobby();
      return var2 != null && var2.getWorld() != null && var2.getWorld().equals(var1);
   }

   private boolean m18(Player var1) {
      return this.lobby(var1.getWorld()) && (!var1.hasPermission("royale.bypass") || var1.getGameMode() != GameMode.CREATIVE);
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onJoin(PlayerJoinEvent var1) {
      Player var2 = var1.getPlayer();
      this.plugin.data().load(var2);
      Bukkit.getScheduler()
         .runTask(
            this.plugin,
            () -> {
               if (var2.isOnline()) {
                  MatchManager var2x = this.plugin.game();
                  if (this.plugin.getMinigameService().enabled()) {
                     this.plugin.getMinigameService().recover(var2);
                     Match var6 = var2x.match();
                     if (var6 != null) {
                        if (var6.reconnect(var2)) {
                           return;
                        }
                     }

                     this.plugin.hud().refresh(var2);
                  } else {
                     Match var3 = var2x.match();
                     if (var3 == null || !var3.reconnect(var2)) {
                        if (this.plugin.lobby() == null && !this.plugin.worlds().isMatchWorld(var2.getWorld())) {
                           this.plugin.hud().refresh(var2);
                        } else {
                           var2x.sendToLobby(var2);
                        }

                        if (var2x.state() == MatchPhase.RUNNING || var2x.state() == MatchPhase.PREPARING) {
                           this.plugin.messages().send(var2, "join-running");
                        }

                        String var4 = this.plugin.titles().getString("titles.welcome", "");
                        if (var4 != null && !var4.isEmpty() && this.lobby(var2.getWorld())) {
                           String var5 = this.plugin.getLobbyService().statusLine();
                           ThemeColors.show(
                              var2,
                              TextFormat.mini(var4, "{player}", var2.getName()),
                              TextFormat.mini(this.plugin.titles().getString("titles.welcome-subtitle", ""), "{player}", var2.getName(), "{status}", var5),
                              new TitleTiming(10, 60, 20)
                           );
                        }
                     }
                  }
               }
            }
         );
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onQuit(PlayerQuitEvent var1) {
      Player var2 = var1.getPlayer();
      this.plugin.game().quit(var2);
      this.plugin.getMinigameService().onQuit(var2);
      this.plugin.parties().quit(var2.getUniqueId());
      this.plugin.getDuelService().remove(var2.getUniqueId());
      this.plugin.glide().stop(var2);
      this.plugin.hud().remove(var2);
      this.plugin.data().unload(var2);
      this.launchCooldowns.remove(var2.getUniqueId());
      this.inviteCooldowns.remove(var2.getUniqueId());
      CornerHudApi.forget(var2.getUniqueId());
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onDamage(EntityDamageEvent var1) {
      if (var1.getEntity() instanceof Player var2 && this.lobby(var2.getWorld())) {
         var1.setCancelled(true);
         if (var1.getCause() == DamageCause.VOID) {
            var2.teleport(this.plugin.game().lobby());
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onFood(FoodLevelChangeEvent var1) {
      if (var1.getEntity() instanceof Player var2) {
         if (this.lobby(var2.getWorld())) {
            if (var1.getFoodLevel() < var2.getFoodLevel()) {
               var1.setCancelled(true);
            }
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onBreak(BlockBreakEvent var1) {
      if (this.m18(var1.getPlayer())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPlace(BlockPlaceEvent var1) {
      if (this.m18(var1.getPlayer())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onDrop(PlayerDropItemEvent var1) {
      if (ItemFactory.tag(var1.getItemDrop().getItemStack(), this.plugin.keys().lobby()) != null || this.m18(var1.getPlayer())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPickup(EntityPickupItemEvent var1) {
      if (var1.getEntity() instanceof Player var2 && this.m18(var2)) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onSwap(PlayerSwapHandItemsEvent var1) {
      if (ItemFactory.tag(var1.getMainHandItem(), this.plugin.keys().lobby()) != null
         || ItemFactory.tag(var1.getOffHandItem(), this.plugin.keys().lobby()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         ItemStack var8 = var1.getCurrentItem();
         ItemStack var4 = var1.getCursor();
         boolean var5 = ItemFactory.tag(var8, this.plugin.keys().lobby()) != null || ItemFactory.tag(var4, this.plugin.keys().lobby()) != null;
         if (var1.getClick().isKeyboardClick() && var1.getHotbarButton() >= 0) {
            boolean var7 = ItemFactory.tag(var2.getInventory().getItem(var1.getHotbarButton()), this.plugin.keys().lobby()) != null;
            var5 |= var7;
         }

         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onInteract(PlayerInteractEvent var1) {
      if (var1.getAction() != Action.RIGHT_CLICK_AIR) {
         if (var1.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
         }
      }

      if (var1.getHand() == EquipmentSlot.HAND) {
         Player var2 = var1.getPlayer();
         if (!this.plugin.picker().recent(var2.getUniqueId())) {
            String var3 = ItemFactory.tag(var1.getItem(), this.plugin.keys().lobby());
            if (var3 != null) {
               var1.setCancelled(true);
               byte var5 = -1;
               switch (var3.hashCode()) {
                  case -1109843021:
                     if (var3.equals("launch")) {
                        var5 = 6;
                     }
                     break;
                  case 3208616:
                     if (var3.equals("host")) {
                        var5 = 4;
                     }
                     break;
                  case 3273774:
                     if (var3.equals("jump")) {
                        var5 = 5;
                     }
                     break;
                  case 3529462:
                     if (var3.equals("shop")) {
                        var5 = 2;
                     }
                     break;
                  case 3555933:
                     if (var3.equals("team")) {
                        var5 = 0;
                     }
                     break;
                  case 3625706:
                     if (var3.equals("vote")) {
                        var5 = 1;
                     }
                     break;
                  case 109757599:
                     if (var3.equals("stats")) {
                        var5 = 3;
                     }
               }

               switch (var5) {
                  case 0:
                     PartyMenu.tryOpen(this.plugin, var2);
                     break;
                  case 1:
                     PlayMenu.tryOpen(this.plugin, var2);
                     break;
                  case 2:
                     new MapCategoryMenu(this.plugin).open(var2);
                     break;
                  case 3:
                     new SlotMenu(this.plugin, this.plugin.data().get(var2)).open(var2);
                     break;
                  case 4:
                     if (var2.hasPermission("royale.host") && this.plugin.game().state() == MatchPhase.IDLE) {
                        new EventMenu(this.plugin).open(var2);
                     }
                     break;
                  case 5:
                     Match var6 = this.plugin.game().match();
                     if (var6 != null && var6.riding(var2) && var6.bus() != null && var6.bus().canJump()) {
                        var6.drop(var2);
                     }
                     break;
                  case 6:
                     this.launch(var2);
               }
            }
         }
      }
   }

   private void launch(@NotNull Player var1) {
      if (this.lobby(var1.getWorld())) {
         long var2 = System.currentTimeMillis();
         long var4 = this.launchCooldowns.getOrDefault(var1.getUniqueId(), 0L);
         if (var4 > var2) {
            this.plugin.messages().send(var1, "item-cooldown", "{seconds}", String.valueOf((int)Math.ceil((double)(var4 - var2) / 1000.0)));
         } else {
            double var6 = Math.max(0.0, this.plugin.config().getDouble("settings.lobby.launch.cooldown", 5.0));
            this.launchCooldowns.put(var1.getUniqueId(), var2 + (long)(var6 * 1000.0));
            var1.setCooldown(Material.FEATHER, (int)Math.round(var6 * 20.0));
            Vector var8 = var1.getLocation().getDirection().normalize().multiply(this.plugin.config().getDouble("settings.lobby.launch.power", 1.7));
            var8.setY(Math.max(var8.getY(), 0.0) + this.plugin.config().getDouble("settings.lobby.launch.lift", 0.45));
            var1.setVelocity(var8);
            Effects.sound(var1.getLocation(), "minecraft:entity.breeze.wind_burst", 1.0F, 1.2F);
            Effects.particle(var1.getWorld(), "CLOUD", var1.getLocation(), 12, 0.3, 0.05);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPrePlayerAttackEntity(@NotNull PrePlayerAttackEntityEvent var1) {
      Player var2 = var1.getPlayer();
      if (var1.getAttacked() instanceof Player var3 && var2.isSneaking() && this.lobby(var2.getWorld())) {
         var1.setCancelled(true);
         long var6 = System.currentTimeMillis();
         if (this.inviteCooldowns.getOrDefault(var2.getUniqueId(), 0L) > var6) {
            return;
         }

         this.inviteCooldowns.put(var2.getUniqueId(), var6 + 1000L);
         PartyCommands.invite(this.plugin, var2, var3);
         return;
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onMove(PlayerMoveEvent var1) {
      if (var1.getTo().getBlockY() != var1.getFrom().getBlockY()) {
         Player var2 = var1.getPlayer();
         if (this.lobby(var2.getWorld()) && var1.getTo().getY() < (double)this.plugin.config().getInt("settings.lobby.void-y", -10)) {
            var2.teleport(this.plugin.game().lobby());
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onRespawn(PlayerRespawnEvent var1) {
      Player var2 = var1.getPlayer();
      Match var3 = this.plugin.game().match();
      if (var3 == null || !var2.getWorld().equals(var3.world())) {
         if (this.plugin.lobby() != null && (this.lobby(var2.getWorld()) || this.plugin.worlds().isMatchWorld(var2.getWorld()))) {
            var1.setRespawnLocation(this.plugin.game().lobby());
            Bukkit.getScheduler().runTask(this.plugin, () -> {
               if (var2.isOnline()) {
                  this.plugin.game().applyLobby(var2);
               }
            });
         }
      }
   }
}
