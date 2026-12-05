package lol.blazezroyale.minigame;

import java.util.UUID;
import lol.blazezroyale.animation.BedrockCheck;
import org.bukkit.Bukkit;

public final class RegistryResolve {
   private RegistryResolve() {
   }

   public static void resolve() {
      if (!BedrockCheck.checked) {
         BedrockCheck.checked = true;
         if (Bukkit.getPluginManager().isPluginEnabled("floodgate")) {
            try {
               Class var0 = Class.forName("org.geysermc.floodgate.api.FloodgateApi");
               BedrockCheck.floodgate = var0.getMethod("getInstance").invoke(null);
               BedrockCheck.isFloodgatePlayer = var0.getMethod("isFloodgatePlayer", UUID.class);
            } catch (Throwable var1) {
               BedrockCheck.floodgate = null;
               BedrockCheck.isFloodgatePlayer = null;
            }
         }
      }
   }
}
