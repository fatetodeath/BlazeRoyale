package lol.blazezroyale.player;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class StandingLocation {
   private StandingLocation() {
   }

   @NotNull
   public static Location standing(@NotNull Player var0) {
      Location var1 = var0.getLocation();
      var1.setPitch(0.0F);
      return var1;
   }
}
