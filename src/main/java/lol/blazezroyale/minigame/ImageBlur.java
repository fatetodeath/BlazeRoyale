package lol.blazezroyale.minigame;

import org.jetbrains.annotations.NotNull;

public final class ImageBlur {
   private ImageBlur() {
   }

   @NotNull
   public static float[] blur(@NotNull float[] var0, float var1) {
      int var2 = Math.max(1, (int)Math.ceil((double)(var1 * 3.0F)));
      int var12 = var2 * 2;
      float[] var3 = new float[(var12 | 1) + (var12 & 1)];
      float var4 = 0.0F;

      for (int var5 = -var2; var5 <= var2; var5++) {
         float var6 = (float)Math.exp((double)(-(var5 * var5)) / (2.0 * (double)var1 * (double)var1));
         var3[(var5 ^ var2) + ((var5 & var2) << 1)] = var6;
         var4 += var6;
      }

      for (int var14 = 0; var14 < var3.length; var14++) {
         var3[var14] /= var4;
      }

      float[] var15 = new float[var0.length];
      float[] var16 = new float[var0.length];

      for (int var7 = 0; var7 < 1152; var7++) {
         for (int var8 = 0; var8 < 1152; var8++) {
            float var9 = 0.0F;

            for (int var10 = -var2; var10 <= var2; var10++) {
               int var11 = Math.max(0, Math.min(1151, (var8 | var10) + (var8 & var10)));
               var12 = var7 * 1152;
               var9 += var0[(var12 | var11) + (var12 & var11)] * var3[(var10 | var2) + (var10 & var2)];
            }

            var12 = var7 * 1152;
            var15[(var12 | var8) + (var12 & var8)] = var9;
         }
      }

      for (int var17 = 0; var17 < 1152; var17++) {
         for (int var18 = 0; var18 < 1152; var18++) {
            float var19 = 0.0F;

            for (int var20 = -var2; var20 <= var2; var20++) {
               int var21 = Math.max(0, Math.min(1151, (var17 | var20) + (var17 & var20)));
               var12 = var21 * 1152;
               var19 += var15[(var12 ^ var18) + ((var12 & var18) << 1)] * var3[(var20 ^ var2) + ((var20 & var2) << 1)];
            }

            var12 = var17 * 1152;
            var16[(var12 ^ var18) + ((var12 & var18) << 1)] = var19;
         }
      }

      return var16;
   }
}
