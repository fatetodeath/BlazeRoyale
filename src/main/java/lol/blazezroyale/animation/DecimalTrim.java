package lol.blazezroyale.animation;

public final class DecimalTrim {
   private DecimalTrim() {
   }

   public static String trim(double var0) {
      return var0 == Math.floor(var0) ? String.valueOf((long)var0) : String.valueOf(var0);
   }
}
