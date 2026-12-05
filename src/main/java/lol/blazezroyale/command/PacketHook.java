package lol.blazezroyale.command;

import java.util.UUID;
import lol.blazezroyale.van.CornerHudApi;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

public final class PacketHook {
   private PacketHook() {
   }

   public static int protocol(@NotNull UUID var0) {
      if (!CornerHudApi.checked) {
         CornerHudApi.checked = true;
         if (Bukkit.getPluginManager().isPluginEnabled("ViaVersion")) {
            try {
               Class var1 = Class.forName("com.viaversion.viaversion.api.Via");
               CornerHudApi.api = var1.getMethod("getAPI").invoke(null);
               CornerHudApi.playerVersion = CornerHudApi.api.getClass().getMethod("getPlayerVersion", UUID.class);
            } catch (Throwable var3) {
               CornerHudApi.api = null;
               CornerHudApi.playerVersion = null;
            }
         }
      }

      if (CornerHudApi.api != null && CornerHudApi.playerVersion != null) {
         try {
            return (Integer)CornerHudApi.playerVersion.invoke(CornerHudApi.api, var0);
         } catch (Throwable var2) {
            return -1;
         }
      } else {
         return -1;
      }
   }
}
