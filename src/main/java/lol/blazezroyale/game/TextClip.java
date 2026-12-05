package lol.blazezroyale.game;

import org.jetbrains.annotations.NotNull;

public final class TextClip {
   private TextClip() {
   }

   @NotNull
   public static String cut(@NotNull String var0, int var1) {
      return var0.length() <= var1 ? var0 : var0.substring(0, (var1 & -2) - (~var1 & 1)) + "…";
   }
}
