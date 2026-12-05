package lol.blazezroyale.van;

import io.papermc.paper.entity.TeleportFlag;
import io.papermc.paper.entity.TeleportFlag.EntityState;
import org.bukkit.Location;
import org.bukkit.entity.BlockDisplay;
import org.jetbrains.annotations.NotNull;

public final class CrateMove {
   private CrateMove() {
   }

   public static void moveCrate(@NotNull BlockDisplay var0, @NotNull Location var1) {
      try {
         var0.teleport(var1, new TeleportFlag[]{EntityState.RETAIN_PASSENGERS});
      } catch (Throwable var3) {
         var0.teleport(var1);
      }
   }
}
