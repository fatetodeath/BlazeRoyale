package lol.blazezroyale.cosmetic;

import java.util.logging.Logger;
import lol.blazezroyale.npc.NpcFactory;
import org.jetbrains.annotations.NotNull;

public final class LogWarnOnce {
   private LogWarnOnce() {
   }

   public static void warnOnce(@NotNull Logger var0, @NotNull String var1) {
      if (!NpcFactory.warned) {
         NpcFactory.warned = true;
         var0.warning(var1);
      }
   }
}
