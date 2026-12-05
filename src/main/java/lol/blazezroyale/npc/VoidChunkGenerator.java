package lol.blazezroyale.npc;

import java.util.Random;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;
import org.jetbrains.annotations.Nullable;

public final class VoidChunkGenerator extends ChunkGenerator {
   public boolean shouldGenerateNoise() {
      return false;
   }

   public boolean shouldGenerateSurface() {
      return false;
   }

   public boolean shouldGenerateCaves() {
      return false;
   }

   public boolean shouldGenerateDecorations() {
      return false;
   }

   public boolean shouldGenerateMobs() {
      return false;
   }

   public boolean shouldGenerateStructures() {
      return false;
   }

   @Nullable
   public Location getFixedSpawnLocation(World var1, Random var2) {
      return new Location(var1, 0.5, 64.0, 0.5);
   }
}
