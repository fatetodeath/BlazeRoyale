package lol.blazezroyale.van;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

public final class WaterPlantCheck {
   private WaterPlantCheck() {
   }

   public static boolean isWaterPlant(@NotNull Material var0) {
      return var0 == Material.SEAGRASS || var0 == Material.TALL_SEAGRASS || var0 == Material.KELP || var0 == Material.KELP_PLANT;
   }
}
