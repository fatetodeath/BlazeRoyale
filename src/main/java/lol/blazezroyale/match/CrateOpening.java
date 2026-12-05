package lol.blazezroyale.match;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.BlockDisplay;

public final class CrateOpening {
   public BlockDisplay crate;
   public final List<DisplayTransform> parts = new ArrayList<>();
   public Location target;
   public double startY;
   public int ticks;
   public int total;

   public CrateOpening() {
   }
}
