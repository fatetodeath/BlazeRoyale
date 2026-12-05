package lol.blazezroyale.player;

import java.util.Locale;

public final class GlobMatch {
   private GlobMatch() {
   }

   public static boolean matches(String var0, String... var1) {
      String var2 = var0.toLowerCase(Locale.ROOT).replace("_", "");

      for (String var6 : var1) {
         if (var2.equals(var6.toLowerCase(Locale.ROOT).replace("_", ""))) {
            return true;
         }
      }

      return false;
   }
}
