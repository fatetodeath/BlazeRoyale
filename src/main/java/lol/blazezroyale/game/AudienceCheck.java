package lol.blazezroyale.game;

import net.kyori.adventure.audience.Audience;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class AudienceCheck {
   private AudienceCheck() {
   }

   public static boolean isConsole(@NotNull Audience var0) {
      return !(var0 instanceof Player);
   }
}
