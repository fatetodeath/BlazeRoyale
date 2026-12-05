package lol.blazezroyale.match;

import org.bukkit.Material;
import org.bukkit.block.Block;

public final class RegeneratingBlock {
   public final Block block;
   public final Material material;
   public final long expiresAt;
   public boolean cracking;

   public RegeneratingBlock(Block var1, Material var2, long var3) {
      this.block = var1;
      this.material = var2;
      this.expiresAt = var3;
   }
}
