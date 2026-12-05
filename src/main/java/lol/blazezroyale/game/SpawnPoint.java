package lol.blazezroyale.game;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public record SpawnPoint(String world, double x, double y, double z, float yaw, float pitch) {
   public Location location() {
      World var1 = Bukkit.getWorld(this.world);
      return var1 == null ? null : new Location(var1, this.x, this.y, this.z, this.yaw, this.pitch);
   }
}
