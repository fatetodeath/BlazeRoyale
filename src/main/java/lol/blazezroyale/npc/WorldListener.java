package lol.blazezroyale.npc;

import lol.blazez.royale.RoyalePlugin;
import org.bukkit.entity.EnderDragon.Phase;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EnderDragonChangePhaseEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.jetbrains.annotations.NotNull;

public final class WorldListener implements Listener {
   private final RoyalePlugin royalePlugin;

   public WorldListener(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onEnderDragonChangePhase(@NotNull EnderDragonChangePhaseEvent var1) {
      if (var1.getNewPhase() != Phase.CIRCLING) {
         if (this.royalePlugin.getLobbyService().isLobbyEntity(var1.getEntity())) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onEntityExplode(@NotNull EntityExplodeEvent var1) {
      if (this.royalePlugin.getLobbyService().isLobbyEntity(var1.getEntity())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onEntityChangeBlock(@NotNull EntityChangeBlockEvent var1) {
      if (this.royalePlugin.getLobbyService().isLobbyEntity(var1.getEntity())) {
         var1.setCancelled(true);
      }
   }
}
