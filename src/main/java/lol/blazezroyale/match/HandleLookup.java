package lol.blazezroyale.match;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class HandleLookup {
   private HandleLookup() {
   }

   @NotNull
   public static Object handle(@NotNull Player var0) throws ReflectiveOperationException {
      return var0.getClass().getMethod("getHandle").invoke(var0);
   }
}
