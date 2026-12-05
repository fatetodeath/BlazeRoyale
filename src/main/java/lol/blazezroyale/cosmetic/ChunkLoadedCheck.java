package lol.blazezroyale.cosmetic;

import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

public final class ChunkLoadedCheck {
   private ChunkLoadedCheck() {
   }

   public static boolean isChunkLoaded(@NotNull Location var0) {
      World var1 = var0.getWorld();
      return var1 != null && var1.isChunkLoaded(var0.getBlockX() >> 4, var0.getBlockZ() >> 4);
   }
}
