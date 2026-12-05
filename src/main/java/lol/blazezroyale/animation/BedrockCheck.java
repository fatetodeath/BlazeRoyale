package lol.blazezroyale.animation;

import java.lang.reflect.Method;
import java.util.UUID;
import lol.blazezroyale.minigame.RegistryResolve;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class BedrockCheck {
   public static Object floodgate;
   public static Method isFloodgatePlayer;
   public static boolean checked;

   private BedrockCheck() {
   }

   public static boolean bedrock(@NotNull Player var0) {
      UUID var1 = var0.getUniqueId();
      if (var1.getMostSignificantBits() == 0L) {
         return true;
      } else {
         RegistryResolve.resolve();
         if (floodgate != null && isFloodgatePlayer != null) {
            try {
               return (Boolean)isFloodgatePlayer.invoke(floodgate, var1);
            } catch (Throwable var3) {
               return false;
            }
         } else {
            return false;
         }
      }
   }
}
