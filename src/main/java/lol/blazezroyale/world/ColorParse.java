package lol.blazezroyale.world;

import org.bukkit.Color;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ColorParse {
   private ColorParse() {
   }

   @NotNull
   public static Color constructColor(@Nullable String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim().replace("#", "");

         try {
            long var2 = Long.parseLong(var1, 16);
            Color var10000;
            if (var1.length() > 6) {
               var10000 = Color.fromARGB((int)var2);
            } else {
               int var5 = (int)var2;
               int var4 = -16777216;
               var10000 = Color.fromARGB(var4 | var5);
            }

            return var10000;
         } catch (NumberFormatException var6) {
            return Color.fromARGB(0, 0, 0, 0);
         }
      } else {
         return Color.fromARGB(0, 0, 0, 0);
      }
   }
}
