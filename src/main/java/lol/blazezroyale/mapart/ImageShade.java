package lol.blazezroyale.mapart;

import java.awt.image.BufferedImage;
import lol.blazezroyale.animation.DoubleClamp;
import org.jetbrains.annotations.NotNull;

public final class ImageShade {
   private ImageShade() {
   }

   public static void shadeLine(@NotNull BufferedImage var0, int var1, int var2) {
      if (var1 >= 0 && var2 >= 0 && var1 < 1152 && var2 < 1152) {
         int var3 = var0.getRGB(var1, var2);
         int var10 = var3 >> 16;
         double var4 = (double)(var10 & 0xFF);
         var10 = var3 >> 8;
         double var6 = (double)(var10 + 255 - (var10 | 0xFF));
         double var8 = (double)(var3 & 0xFF);
         var4 = var4 * 0.86 + 45.9;
         var6 = var6 * 0.86 + 45.9;
         var8 = var8 * 0.86 + 45.9;
         int var11 = (int)DoubleClamp.clamp(var4) << 16;
         var10 = -16777216;
         int var10003 = var10 | var11;
         var11 = (int)DoubleClamp.clamp(var6) << 8;
         var10 = var10003;
         var10003 = var10 | var11;
         var11 = (int)DoubleClamp.clamp(var8);
         var10 = var10003;
         var0.setRGB(var1, var2, var10 | var11);
      }
   }
}
