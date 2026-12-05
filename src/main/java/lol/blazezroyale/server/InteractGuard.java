package lol.blazezroyale.server;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.match.Effects;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.RayTraceResult;
import org.jetbrains.annotations.NotNull;

public final class InteractGuard implements Listener {
   private final RoyalePlugin plugin;
   private final Map<UUID, Long> clicks = new HashMap<>();

   public InteractGuard(RoyalePlugin var1) {
      this.plugin = var1;
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onInteract(@NotNull PlayerInteractEntityEvent var1) {
      if (var1.getRightClicked() instanceof ItemFrame var2 && this.m44(var2)) {
         var1.setCancelled(true);
         this.plugin.picker().touch(var1.getPlayer().getUniqueId());
         if (var1 instanceof PlayerInteractAtEntityEvent var8) {
            if (!this.plugin.game().pickingOpen(var1.getPlayer())) {
               this.plugin.messages().send(var1.getPlayer(), "picker-closed");
               return;
            }

            long var4 = System.currentTimeMillis();
            Long var6 = this.clicks.put(var1.getPlayer().getUniqueId(), var4);
            if (var6 != null && var4 - var6 < 150L) {
               return;
            }

            String var7 = this.plugin.picker().choose(var1.getPlayer(), var2, var8.getClickedPosition());
            if (var7 == null) {
               return;
            }

            this.plugin.messages().send(var1.getPlayer(), "picker-set", "{place}", var7);
            Effects.sound(var1.getPlayer(), "minecraft:block.note_block.pling", 0.8F, 1.6F);
            return;
         }

         return;
      }
   }

   @EventHandler(
      priority = EventPriority.LOW
   )
   public void onUse(@NotNull PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND && (var1.getAction() == Action.RIGHT_CLICK_AIR || var1.getAction() == Action.RIGHT_CLICK_BLOCK)) {
         Player var2 = var1.getPlayer();
         if (this.plugin.picker().shown() && this.plugin.game().pickingOpen(var2)) {
            Location var3 = var2.getEyeLocation();
            RayTraceResult var4 = var2.getWorld()
               .rayTraceEntities(var3, var3.getDirection(), 24.0, 0.0, var1x -> var1x instanceof ItemFrame && this.m44(var1x));
            if (var4 != null && var4.getHitEntity() instanceof ItemFrame var5 && var4.getHitPosition() != null) {
               var1.setCancelled(true);
               this.plugin.picker().touch(var2.getUniqueId());
               long var10 = System.currentTimeMillis();
               Long var8 = this.clicks.put(var2.getUniqueId(), var10);
               if (var8 == null || var10 - var8 >= 150L) {
                  String var9 = this.plugin.picker().choose(var2, var5, var4.getHitPosition().subtract(var5.getLocation().toVector()));
                  if (var9 != null) {
                     this.plugin.messages().send(var2, "picker-set", "{place}", var9);
                     Effects.sound(var2, "minecraft:block.note_block.pling", 0.8F, 1.6F);
                  }
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onBreak(@NotNull HangingBreakEvent var1) {
      if (this.m44(var1.getEntity())) {
         var1.setCancelled(true);
      }
   }

   private boolean m44(@NotNull Entity var1) {
      return "picker".equals(var1.getPersistentDataContainer().get(this.plugin.keys().entity(), PersistentDataType.STRING));
   }
}
