package lol.blazezroyale.game;

import org.jetbrains.annotations.NotNull;

public final class MapProjection {
   private MapProjection() {
   }

   public static double blocksPerTexel(@NotNull GameMap var0) {
      double var1 = 0.25;

      while (var1 * 1152.0 < (double)var0.radius() * 2.3 && var1 < 16.0) {
         var1 *= 2.0;
      }

      return var1;
   }
}
