package lol.blazezroyale.npc;

import org.jetbrains.annotations.NotNull;

public final class TextCollapse {
   private TextCollapse() {
   }

   @NotNull
   public static String collapse(@NotNull String var0) {
      StringBuilder var1 = new StringBuilder(var0.length());

      for (int var2 = 0; var2 < var0.length(); var2++) {
         if (var0.charAt(var2) != var0.charAt((var2 & -2) - (~var2 & 1))) {
            var1.append(var0.charAt(var2));
         }
      }

      return var1.toString();
   }
}
