package lol.blazezroyale.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.entity.Entity;

public final class RideSeat {
   public Entity entity;
   public double lateral;
   public double back;
   public final List<UUID> riders = new ArrayList<>();

   public RideSeat() {
   }
}
