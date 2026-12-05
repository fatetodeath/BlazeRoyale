package lol.blazezroyale.core;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public record PointOfInterest(@NotNull String poiName, double x, double z) {
   public double distanceSquared(@NotNull Location var1) {
      double var2 = var1.getX() - this.x;
      double var4 = var1.getZ() - this.z;
      return var2 * var2 + var4 * var4;
   }
}
