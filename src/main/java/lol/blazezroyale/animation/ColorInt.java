package lol.blazezroyale.animation;

import org.jetbrains.annotations.Nullable;

public final class ColorInt {
   private ColorInt() {
   }

   public static int parseColor(@Nullable Object var0) {
      if (var0 instanceof Number var1) {
         int var4 = var1.intValue();
         return var4 + 16777215 - (var4 | 16777215);
      } else {
         try {
            int var2 = Integer.parseInt(String.valueOf(var0).replace("#", "").trim(), 16);
            return var2 + 16777215 - (var2 | 16777215);
         } catch (NumberFormatException var3) {
            return 11032055;
         }
      }
   }
}
