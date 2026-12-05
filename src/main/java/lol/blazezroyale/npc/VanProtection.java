package lol.blazezroyale.npc;

import lol.blazezroyale.match.Match;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

public final class VanProtection {
   private VanProtection() {
   }

   public static boolean protectedByVan(@NotNull Match var0, @NotNull Block var1) {
      return var0.reboots().protects(var1) && !var0.items().isDecaying(var1);
   }
}
