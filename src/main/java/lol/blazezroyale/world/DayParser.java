package lol.blazezroyale.world;

import java.time.DayOfWeek;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DayParser {
   private DayParser() {
   }

   @Nullable
   public static DayOfWeek day(@NotNull String var0) {
      String var1 = var0.trim().toUpperCase(Locale.ROOT);

      for (DayOfWeek var5 : DayOfWeek.values()) {
         if (var1.length() >= 3 && var5.name().startsWith(var1.substring(0, 3))) {
            return var5;
         }
      }

      return null;
   }
}
