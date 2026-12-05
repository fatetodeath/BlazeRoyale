package lol.blazezroyale.player;

import lol.blazezroyale.game.GameMap;
import org.bukkit.block.Block;

public final class BlockKey {
   private BlockKey() {
   }

   public static long key(Block var0) {
      return GameMap.pack(var0.getX(), var0.getY(), var0.getZ());
   }
}
