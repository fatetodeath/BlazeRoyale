package lol.blazezroyale.match;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

public final class ExpiringBlocks {
   public final long expiresAt;
   public final Map<Block, BlockData> originals = new HashMap<>();

   public ExpiringBlocks(long var1) {
      this.expiresAt = var1;
   }
}
