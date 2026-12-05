package lol.blazezroyale.party;

import org.bukkit.entity.ComplexEntityPart;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class DragonCheck {
   private DragonCheck() {
   }

   public static boolean isDragon(@NotNull Entity var0) {
      return var0 instanceof EnderDragon || var0 instanceof ComplexEntityPart;
   }
}
