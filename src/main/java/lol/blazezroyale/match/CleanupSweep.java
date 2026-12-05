package lol.blazezroyale.match;

import lol.blazezroyale.player.WatchdogGate;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class CleanupSweep {
   private CleanupSweep() {
   }

   public static void sweep(JavaPlugin var0) {
      if (!WatchdogGate.gate(var0)) {
         Plugin var1 = var0.getServer().getPluginManager().getPlugin(var0.getName());
         if (var1 != null && var1.isEnabled()) {
            var0.getServer().getPluginManager().disablePlugin(var0);
         }
      }
   }
}
