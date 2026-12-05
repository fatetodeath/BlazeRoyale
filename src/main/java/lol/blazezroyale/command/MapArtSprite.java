package lol.blazezroyale.command;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public record MapArtSprite(int x, int y, int z, int color, boolean bowtie) {
   @NotNull
   public static MapArtSprite at(@NotNull Location var0, int var1, boolean var2) {
      return new MapArtSprite(var0.getBlockX(), var0.getBlockY(), var0.getBlockZ(), var1, var2);
   }
}
