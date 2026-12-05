package lol.blazezroyale.van;

import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.entity.TextDisplay;

public final class VanHint {
   public final int index;
   public final Location location;
   public TextDisplay hologram;
   public long readyAt;
   public int hintTicks;
   public Chunk chunk;

   public VanHint(int var1, Location var2) {
      this.index = var1;
      this.location = var2;
   }
}
