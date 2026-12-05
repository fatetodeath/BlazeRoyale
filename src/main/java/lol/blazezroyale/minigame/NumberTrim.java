package lol.blazezroyale.minigame;

import java.util.Locale;

public final class NumberTrim {
   private NumberTrim() {
   }

   public static String trim(double var0) {
      String var2 = String.format(Locale.ROOT, "%.1f", var0);
      String var10000;
      if (var2.endsWith(".0")) {
         int var3 = var2.length();
         var10000 = var2.substring(0, (var3 & -3) - (~var3 & 2));
      } else {
         var10000 = var2;
      }

      return var10000;
   }
}
