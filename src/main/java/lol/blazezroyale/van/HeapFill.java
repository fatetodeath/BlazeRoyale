package lol.blazezroyale.van;

import org.jetbrains.annotations.NotNull;

public final class HeapFill {
   private HeapFill() {
   }

   public static void fillHeights(@NotNull float[] var0, @NotNull boolean[] var1) {
      double var2 = 0.0;
      int var4 = 0;

      for (int var5 = 0; var5 < var0.length; var5++) {
         if (var1[var5]) {
            var2 += (double)var0[var5];
            var4++;
         }
      }

      float var7 = (float)(var2 / (double)var4);

      for (int var6 = 0; var6 < var0.length; var6++) {
         if (!var1[var6]) {
            var0[var6] = var7;
         }
      }
   }
}
