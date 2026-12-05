package lol.blazezroyale.command;

import java.util.Locale;
import org.bukkit.Color;
import org.jetbrains.annotations.NotNull;

public final class ColorHex {
   private ColorHex() {
   }

   @NotNull
   public static String parseColor(@NotNull Color var0) {
      return var0.getAlpha() == 0 ? "" : String.format(Locale.ROOT, "#%08X", var0.asARGB());
   }
}
