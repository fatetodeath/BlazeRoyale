package lol.blazezroyale.minigame;

import com.destroystokyo.paper.event.player.PlayerStopSpectatingEntityEvent;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.game.SessionRegistry;
import lol.blazezroyale.mapart.MapArtMenu;
import lol.blazezroyale.match.Match;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;

public final class SpectatorListener implements Listener {
   private final RoyalePlugin royalePlugin;

   public SpectatorListener(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onInteract(@NotNull PlayerInteractEvent var1) {
      Player var2 = var1.getPlayer();
      SessionRegistry var3 = this.royalePlugin.getStaffService();
      if (var3.active(var2.getUniqueId()) && var1.getHand() != EquipmentSlot.OFF_HAND) {
         Action var4 = var1.getAction();
         if (var4 != Action.PHYSICAL) {
            var1.setCancelled(true);
            if (var3.debounce(var2.getUniqueId())) {
               var3.cycle(var2, var4.isLeftClick() ? 1 : -1);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onSwing(@NotNull PlayerAnimationEvent var1) {
      Player var2 = var1.getPlayer();
      SessionRegistry var3 = this.royalePlugin.getStaffService();
      if (var3.active(var2.getUniqueId()) && var3.debounce(var2.getUniqueId())) {
         var3.cycle(var2, 1);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onStopSpectating(@NotNull PlayerStopSpectatingEntityEvent var1) {
      Player var2 = var1.getPlayer();
      SessionRegistry var3 = this.royalePlugin.getStaffService();
      if (var3.active(var2.getUniqueId())) {
         var1.setCancelled(true);
         if (var3.debounce(var2.getUniqueId())) {
            var3.cycle(var2, -1);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onInteractEntity(@NotNull PlayerInteractEntityEvent var1) {
      Player var2 = var1.getPlayer();
      SessionRegistry var3 = this.royalePlugin.getStaffService();
      if (var3.active(var2.getUniqueId()) && var1.getHand() != EquipmentSlot.OFF_HAND) {
         var1.setCancelled(true);
         if (var3.debounce(var2.getUniqueId())) {
            var3.cycle(var2, -1);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onSwap(@NotNull PlayerSwapHandItemsEvent var1) {
      Player var2 = var1.getPlayer();
      if (this.royalePlugin.getStaffService().active(var2.getUniqueId())) {
         var1.setCancelled(true);
         new MapArtMenu(this.royalePlugin, 0).open(var2);
      }
   }

   @EventHandler
   public void onQuit(@NotNull PlayerQuitEvent var1) {
      this.royalePlugin.getStaffService().remove(var1.getPlayer().getUniqueId());
   }

   @EventHandler
   public void onWorldChange(@NotNull PlayerChangedWorldEvent var1) {
      Player var2 = var1.getPlayer();
      if (this.royalePlugin.getStaffService().active(var2.getUniqueId())) {
         Match var3 = this.royalePlugin.game().match();
         if (var3 == null || !var2.getWorld().equals(var3.world())) {
            this.royalePlugin.getStaffService().remove(var2.getUniqueId());
            var2.setCollidable(true);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onBreak(@NotNull BlockBreakEvent var1) {
      if (this.royalePlugin.getStaffService().active(var1.getPlayer().getUniqueId())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onPlace(@NotNull BlockPlaceEvent var1) {
      if (this.royalePlugin.getStaffService().active(var1.getPlayer().getUniqueId())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onDrop(@NotNull PlayerDropItemEvent var1) {
      if (this.royalePlugin.getStaffService().active(var1.getPlayer().getUniqueId())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onPickup(@NotNull PlayerAttemptPickupItemEvent var1) {
      if (this.royalePlugin.getStaffService().active(var1.getPlayer().getUniqueId())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onDamage(@NotNull EntityDamageByEntityEvent var1) {
      if (var1.getDamager() instanceof Player var2 && this.royalePlugin.getStaffService().active(var2.getUniqueId())) {
         var1.setCancelled(true);
      }
   }
}
