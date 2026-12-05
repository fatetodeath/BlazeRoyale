package lol.blazezroyale.game;

import org.bukkit.Location;
import org.bukkit.World;

public record EntityLocation(double x, double y, double z, float yaw, float pitch) {
   public Location location(World var1) {
      return new Location(var1, this.x, this.y, this.z, this.yaw, this.pitch);
   }
}
