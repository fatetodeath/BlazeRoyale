package lol.blazezroyale.party;

import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public final class VectorFromYaw {
   private VectorFromYaw() {
   }

   @NotNull
   public static Vector direction(double var0) {
      return new Vector(-Math.sin(var0), 0.0, Math.cos(var0));
   }
}
