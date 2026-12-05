package lol.blazezroyale.game;

import java.util.Locale;
import lol.blazezroyale.menu.ChatFilter;
import org.jetbrains.annotations.NotNull;

public final class NameNormalizer {
   private NameNormalizer() {
   }

   @NotNull
   public static String normalize(@NotNull String var0) {
      StringBuilder var1 = new StringBuilder(var0.length());

      for (char var5 : var0.toLowerCase(Locale.ROOT).toCharArray()) {
         Character var6 = ChatFilter.LEET.get(var5);
         if (var6 != null) {
            var1.append(var6);
         } else if (!Character.isLetter(var5)) {
            byte var10001 = 32;
         } else {
            var1.append(var5);
         }
      }

      return var1.toString();
   }
}
