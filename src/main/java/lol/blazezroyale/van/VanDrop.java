package lol.blazezroyale.van;

import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.entity.Item;

public final class VanDrop {
   public final long droppedAt;
   public boolean expired;
   public Item entity;
   public UUID holder;
   public Location location;

   public VanDrop(long var1) {
      this.droppedAt = var1;
   }
}
