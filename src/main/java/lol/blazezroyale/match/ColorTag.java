package lol.blazezroyale.match;

public final class ColorTag {
   private ColorTag() {
   }

   public static int tag(int var0, int var1, int var2) {
      int var3 = 200;
      int var4 = (var3 | var0) + (var3 & var0) << 16;
      var3 = 16777216;
      int var10000 = var3 | var4;
      var4 = var1 << 8;
      var3 = var10000;
      var3 |= var4;
      return ~(~var3 & ~var2);
   }
}
