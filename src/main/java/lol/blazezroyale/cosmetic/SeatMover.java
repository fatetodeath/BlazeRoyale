package lol.blazezroyale.cosmetic;

import io.papermc.paper.entity.TeleportFlag;
import io.papermc.paper.entity.TeleportFlag.EntityState;
import org.bukkit.Location;
import org.bukkit.entity.ItemDisplay;

public final class SeatMover {
   private SeatMover() {
   }

   public static void moveSeat(ItemDisplay var0, Location var1) {
      try {
         var0.teleport(var1, new TeleportFlag[]{EntityState.RETAIN_PASSENGERS});
      } catch (Throwable var3) {
         var0.teleport(var1);
      }
   }
}
