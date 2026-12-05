package lol.blazezroyale.match;

import org.jetbrains.annotations.NotNull;

public record MapTile(@NotNull String id, int originX, int originZ, double blocksPerTexel, int size, int grid, int tile, int tileChar) {
   public double texelX(double var1) {
      return (var1 - (double)this.originX) / this.blocksPerTexel;
   }

   public double texelZ(double var1) {
      return (var1 - (double)this.originZ) / this.blocksPerTexel;
   }
}
