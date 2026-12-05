package lol.blazezroyale.animation;

import java.awt.image.BufferedImage;
import lol.blazezroyale.core.GlyphAtlas;
import org.jetbrains.annotations.NotNull;

public final class GlyphPainter {
   private GlyphPainter() {
   }

   public static void glyphs(@NotNull BufferedImage var0, @NotNull String var1, int var2, int var3, int var4, int var5) {
      int var6 = var2;

      for (char var10 : var1.toCharArray()) {
         String[] var11 = GlyphAtlas.GLYPHS.get(var10);
         if (var11 != null) {
            for (int var12 = 0; var12 < 7; var12++) {
               for (int var13 = 0; var13 < 5; var13++) {
                  if (var11[var12].charAt(var13) == '1') {
                     for (int var14 = 0; var14 < var4; var14++) {
                        for (int var15 = 0; var15 < var4; var15++) {
                           int var19 = var13 * var4;
                           int var18 = (var6 | var19) + (var6 & var19);
                           int var16 = (var18 ^ var15) + ((var18 & var15) << 1);
                           var19 = var12 * var4;
                           var18 = (var3 | var19) + (var3 & var19);
                           int var17 = (var18 | var14) + (var18 & var14);
                           if (var16 >= 0 && var17 >= 0 && var16 < var0.getWidth() && var17 < var0.getHeight()) {
                              var0.setRGB(var16, var17, var5);
                           }
                        }
                     }
                  }
               }
            }
         }

         int var22 = 6 * var4;
         var6 = (var6 ^ var22) + ((var6 & var22) << 1);
      }
   }
}
