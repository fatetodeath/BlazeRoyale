package lol.blazezroyale.player;

import org.jetbrains.annotations.Nullable;

public final class KeyValid {
   private KeyValid() {
   }

   public static boolean valid(@Nullable String var0) {
      return var0 != null && (var0.trim().startsWith("https://") || var0.trim().startsWith("http://"));
   }
}
