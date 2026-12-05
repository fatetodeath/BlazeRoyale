package lol.blazezroyale.world;

import lol.blazezroyale.npc.ChatFormat;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class PlaceholderApply {
   private static Boolean enabled;

   private PlaceholderApply() {
   }

   public static String apply(Player var0, String var1) {
      if (var1 != null && var1.indexOf(37) >= 0) {
         if (enabled == null) {
            enabled = Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI");
         }

         if (!enabled) {
            return var1;
         } else {
            try {
               return ChatFormat.apply(var0, var1);
            } catch (Throwable var3) {
               enabled = false;
               return var1;
            }
         }
      } else {
         return var1;
      }
   }
}
