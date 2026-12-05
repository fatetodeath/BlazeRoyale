package lol.blazezroyale.game;

import org.jetbrains.annotations.Nullable;

public final class ComponentText {
   private ComponentText() {
   }

   @Nullable
   public static String text(@Nullable Object var0) {
      return var0 != null && !String.valueOf(var0).isBlank() ? String.valueOf(var0) : null;
   }
}
