package lol.blazezroyale.world;

import lol.blazez.royale.RoyalePlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

public final class QuitListener implements Listener {
   private final RoyalePlugin royalePlugin;

   public QuitListener(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onPlayerQuit(@NotNull PlayerQuitEvent var1) {
      this.royalePlugin.getDisguiseService().remove(var1.getPlayer().getUniqueId());
   }
}
