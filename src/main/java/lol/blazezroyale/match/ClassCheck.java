package lol.blazezroyale.match;

import org.jetbrains.annotations.NotNull;

public final class ClassCheck {
   private ClassCheck() {
   }

   public static boolean classExists(@NotNull String var0) {
      try {
         Class.forName(var0);
         return true;
      } catch (ClassNotFoundException var2) {
         return false;
      }
   }
}
