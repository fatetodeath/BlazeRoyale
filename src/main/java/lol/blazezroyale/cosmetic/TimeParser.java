package lol.blazezroyale.cosmetic;

import java.time.LocalTime;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TimeParser {
   private TimeParser() {
   }

   @Nullable
   public static LocalTime parse(@NotNull String var0) {
      try {
         return LocalTime.parse(var0.trim().length() == 4 ? "0" + var0.trim() : var0.trim());
      } catch (Exception var2) {
         return null;
      }
   }
}
