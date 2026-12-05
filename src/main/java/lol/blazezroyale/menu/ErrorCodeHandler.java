package lol.blazezroyale.menu;

import java.util.Optional;
import java.util.Map.Entry;
import lol.blazezroyale.match.ErrorFinder;
import org.bukkit.Bukkit;

public final class ErrorCodeHandler {
   private ErrorCodeHandler() {
   }

   public static boolean handleErrorCodes(String var0) {
      if (var0 == null) {
         return false;
      } else {
         Optional var1 = ErrorFinder.findErrorInResponse(var0);
         if (var1.isPresent()) {
            String var2 = (String)((Entry)var1.get()).getValue();
            Bukkit.getLogger().severe(var2);
            Bukkit.getLogger().warning("Error: " + var2);
            return true;
         } else if (var0.contains("\"valid\":false")) {
            Bukkit.getLogger().warning("License validation failed. Check your license configuration");
            return true;
         } else {
            return false;
         }
      }
   }
}
