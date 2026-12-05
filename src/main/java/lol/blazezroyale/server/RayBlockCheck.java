package lol.blazezroyale.server;

import org.bukkit.GameMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class RayBlockCheck {
   private RayBlockCheck() {
   }

   public static boolean blocksRay(@NotNull Player var0, @NotNull Entity var1) {
      if (!var1.equals(var0) && !(var1 instanceof Item)) {
         if (var1 instanceof Player var2 && (var2.getGameMode() == GameMode.SPECTATOR || !var0.canSee(var2))) {
            return false;
         }

         return true;
      } else {
         return false;
      }
   }
}
