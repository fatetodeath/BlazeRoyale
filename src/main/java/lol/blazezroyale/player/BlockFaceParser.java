package lol.blazezroyale.player;

import java.util.Locale;
import org.bukkit.block.BlockFace;

public final class BlockFaceParser {
   private BlockFaceParser() {
   }

   public static BlockFace face(String var0) {
      try {
         return BlockFace.valueOf(var0.toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException var2) {
         return null;
      }
   }
}
