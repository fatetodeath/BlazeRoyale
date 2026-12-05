package lol.blazezroyale.match;

import lol.blazez.royale.RoyalePlugin;
import org.jetbrains.annotations.NotNull;

public final class ZoneMultiplier {
   private ZoneMultiplier() {
   }

   public static double zoneMultiplier(@NotNull RoyalePlugin var0, int var1) {
      if (!var0.config().getBoolean("arena.zone-scaling.enabled", true)) {
         return 1.0;
      } else {
         int var2 = Math.max(1, var0.config().getInt("arena.zone-scaling.base-players", 2));
         double var3 = Math.max(0.0, var0.config().getDouble("arena.zone-scaling.per-player", 0.08));
         double var5 = Math.max(1.0, var0.config().getDouble("arena.zone-scaling.max-multiplier", 3.0));
         return Math.min(var5, 1.0 + (double)Math.max(0, var1 + ~var2 + 1) * var3);
      }
   }
}
