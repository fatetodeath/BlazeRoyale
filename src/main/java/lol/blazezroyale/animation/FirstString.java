package lol.blazezroyale.animation;

import org.jetbrains.annotations.Nullable;

public final class FirstString {
   private FirstString() {
   }

   @Nullable
   public static String first(@Nullable String var0, @Nullable String var1) {
      if (var0 != null) {
         if (!var0.isBlank()) {
            return var0;
         }
      }

      return var1;
   }
}
