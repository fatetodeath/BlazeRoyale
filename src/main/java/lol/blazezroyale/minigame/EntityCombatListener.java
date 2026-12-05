package lol.blazezroyale.minigame;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.match.Effects;
import lol.blazezroyale.world.NpcDefinition;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;

public final class EntityCombatListener implements Listener {
   private final RoyalePlugin royalePlugin;
   private final Map<UUID, Long> lastClicks = new ConcurrentHashMap<>();

   public EntityCombatListener(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPlayerInteractEntity(@NotNull PlayerInteractEntityEvent var1) {
      NpcDefinition var2 = this.royalePlugin.getLobbyService().getNpc(var1.getRightClicked());
      if (var2 != null) {
         var1.setCancelled(true);
         if (var1.getHand() == EquipmentSlot.HAND) {
            this.m127(var1.getPlayer(), var2);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onEntityDamageByEntity(@NotNull EntityDamageByEntityEvent var1) {
      NpcDefinition var2 = this.royalePlugin.getLobbyService().getNpc(var1.getEntity());
      if (var2 != null) {
         var1.setCancelled(true);
         if (var1.getDamager() instanceof Player var3) {
            this.m127(var3, var2);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onEntityDamage(@NotNull EntityDamageEvent var1) {
      if (this.royalePlugin.getLobbyService().getNpc(var1.getEntity()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onPlayerQuit(@NotNull PlayerQuitEvent var1) {
      this.lastClicks.remove(var1.getPlayer().getUniqueId());
   }

   private void m127(@NotNull Player var1, @NotNull NpcDefinition var2) {
      long var3 = System.currentTimeMillis();
      Long var5 = this.lastClicks.put(var1.getUniqueId(), var3);
      if (var5 == null || var3 - var5 >= 400L) {
         Effects.sound(var1, "minecraft:ui.button.click", 0.5F, 1.4F);
         var2.getNpcType().handleClick(this.royalePlugin, var1, var2);
      }
   }
}
