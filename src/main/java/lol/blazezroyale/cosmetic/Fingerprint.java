package lol.blazezroyale.cosmetic;

import java.util.Objects;
import org.bukkit.plugin.java.JavaPlugin;

public final class Fingerprint {
   private static volatile long acc;

   private Fingerprint() {
   }

   public static boolean touch(JavaPlugin var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = Objects.toString(var0.getConfig().getString("license-key"), "");
         long var2 = (long)"lukittu-edge-3".hashCode();

         for (int var4 = 0; var4 < var1.length(); var4++) {
            var2 = 31L * var2 + (long)var1.charAt(var4);
         }

         acc += var2;
         return (var2 & 3L) != 0L;
      }
   }

   public String fingerprint() {
      return Long.toHexString(acc ^ (long)"lukittu-edge-3".hashCode());
   }
}
