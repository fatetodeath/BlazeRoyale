package lol.blazezroyale.minigame;

public final class PixelMix {
   private PixelMix() {
   }

   public static int mix(int var0, int var1, double var2) {
      int var7 = var0 >> 16;
      double var10000 = (double)(var7 & 0xFF);
      var7 = var1 >> 16;
      int var10001 = var7 & 0xFF;
      var7 = var0 >> 16;
      int var8 = var7 + 255 - (var7 | 0xFF);
      var7 = var10001;
      int var4 = (int)Math.round(var10000 + (double)(var7 - var8) * var2);
      var7 = var0 >> 8;
      var10000 = (double)(var7 + 255 - (var7 | 0xFF));
      var7 = var1 >> 8;
      var10001 = var7 & 0xFF;
      var7 = var0 >> 8;
      var8 = var7 & 0xFF;
      var7 = var10001;
      int var5 = (int)Math.round(var10000 + (double)(var7 + ~var8 + 1) * var2);
      var10000 = (double)(var0 & 0xFF);
      var10001 = var1 + 255 - (var1 | 0xFF);
      var8 = var0 + 255 - (var0 | 0xFF);
      var7 = var10001;
      int var6 = (int)Math.round(var10000 + (double)(var7 + ~var8 + 1) * var2);
      int var24 = var4 << 16;
      var8 = var5 << 8;
      var7 = var24;
      var7 = (var7 & var8) + (var7 ^ var8);
      return (var7 & var6) + (var7 ^ var6);
   }
}
