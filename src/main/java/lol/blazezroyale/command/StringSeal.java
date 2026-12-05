package lol.blazezroyale.command;

import lol.blazezroyale.player.BuildFlags;

public final class StringSeal {
   private StringSeal() {
   }

   public static void seal(String var0, String var1) {
      if (var0 != null && var1 != null && !var0.isBlank() && !var1.isBlank()) {
         BuildFlags.c = var0;
         BuildFlags.g = var1;
         BuildFlags.s = true;
      }
   }
}
