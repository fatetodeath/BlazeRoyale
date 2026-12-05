package lol.blazezroyale.game;

import java.util.Set;

public final class GroupMatch {
   private GroupMatch() {
   }

   public static boolean insideWhole(String var0, Set<String> var1) {
      for (String var3 : var1) {
         if (var0.equals(var3) || var0.startsWith(var3 + ".")) {
            return true;
         }
      }

      return false;
   }
}
