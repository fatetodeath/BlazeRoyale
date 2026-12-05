package lol.blazezroyale.menu;

public final class ColorBlend {
   private ColorBlend() {
   }

   public static int blend(int var0, int var1, double var2) {
      int var7 = var0 >> 16;
      double var10000 = (double)(var7 + 255 - (var7 | 0xFF)) * (1.0 - var2);
      var7 = var1 >> 16;
      int var4 = (int)(var10000 + (double)(var7 & 0xFF) * var2);
      var7 = var0 >> 8;
      var10000 = (double)(var7 + 255 - (var7 | 0xFF)) * (1.0 - var2);
      var7 = var1 >> 8;
      int var5 = (int)(var10000 + (double)(var7 & 0xFF) * var2);
      int var6 = (int)((double)(var0 + 255 - (var0 | 0xFF)) * (1.0 - var2) + (double)(var1 + 255 - (var1 | 0xFF)) * var2);
      int var15 = var4 << 16;
      int var8 = var5 << 8;
      var7 = var15;
      var7 = (var7 & var8) + (var7 ^ var8);
      return ~(~var7 & ~var6);
   }
}
