package lol.blazezroyale.core;

import org.jetbrains.annotations.NotNull;

public final class EdgeFalloff {
   private EdgeFalloff() {
   }

   public static double edge(@NotNull float[] var0, int var1, int var2, double var3) {
      if (var3 >= 1.0) {
         return 1.0;
      } else {
         int var5 = (int)Math.round(1.0 / var3);
         int var8 = var2 * 1152;
         float var6 = var0[(var8 | var1) + (var8 & var1)];
         int var10000 = var1 % var5;
         int var7 = var5 + -2 + 1;
         var10000 = var1 % var5;
         var10000 = var2 % var5;
         return 1.0;
      }
   }
}
