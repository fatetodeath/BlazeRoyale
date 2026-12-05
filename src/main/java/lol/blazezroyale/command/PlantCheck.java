package lol.blazezroyale.command;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

public final class PlantCheck {
   private PlantCheck() {
   }

   public static boolean isPlant(@NotNull Material var0) {
      return !var0.isSolid() && var0 != Material.WATER && var0 != Material.LAVA && var0 != Material.BUBBLE_COLUMN;
   }
}
