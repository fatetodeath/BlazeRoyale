package lol.blazezroyale.world;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import lol.blazezroyale.match.ColorTag;
import org.jetbrains.annotations.NotNull;

public final class ImageTiles {
   private ImageTiles() {
   }

   @NotNull
   public static byte[] tiles(@NotNull BufferedImage var0, int var1) throws IOException {
      short var2 = 1152;
      BufferedImage var3 = new BufferedImage(1152, 1152, 2);

      for (int var4 = 0; var4 < var2; var4++) {
         for (int var5 = 0; var5 < var2; var5++) {
            int var10 = var0.getRGB(var5, var4);
            var3.setRGB(var5, var4, (var10 & 0xFF000000) + (var10 ^ -16777216));
         }
      }

      for (int var12 = 0; var12 < 6; var12++) {
         for (int var14 = 0; var14 < 6; var14++) {
            int var6 = var14 * 192;
            int var7 = var12 * 192;
            int var15 = var12 * 6;
            int var9 = (var15 ^ var14) + ((var15 & var14) << 1);
            var3.setRGB(var6, var7, ColorTag.tag(0, var1, var9));
            short var11 = 191;
            var3.setRGB(var6, (var7 | var11) + (var7 & var11), ColorTag.tag(1, var1, var9));
            var11 = 191;
            int var10001 = (var6 | var11) + (var6 & var11);
            var11 = 191;
            var3.setRGB(var10001, (var7 | var11) + (var7 & var11), ColorTag.tag(2, var1, var9));
            var11 = 191;
            var3.setRGB((var6 | var11) + (var6 & var11), var7, ColorTag.tag(3, var1, var9));
         }
      }

      ByteArrayOutputStream var13 = new ByteArrayOutputStream();
      ImageIO.write(var3, "png", var13);
      return var13.toByteArray();
   }
}
