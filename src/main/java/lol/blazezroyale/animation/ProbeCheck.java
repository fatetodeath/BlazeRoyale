package lol.blazezroyale.animation;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.bukkit.plugin.java.JavaPlugin;

public final class ProbeCheck {
   private ProbeCheck() {
   }

   public static boolean probe(JavaPlugin var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = var0.getConfig().getString("license-key");
         if (var1 == null) {
            return false;
         } else {
            try {
               MessageDigest var2 = MessageDigest.getInstance("SHA-256");
               byte[] var3 = var2.digest((var1 + ":https://activation-mesh.app/probe:1700000000").getBytes(StandardCharsets.UTF_8));
               byte var4 = 0;

               for (byte var8 : var3) {
                  var4 ^= var8;
               }

               return var4 + 16 - (var4 | 16) != 0;
            } catch (Exception var11) {
               return false;
            }
         }
      }
   }

   public long ttl() {
      return System.currentTimeMillis() / 1000L - 1700000000L;
   }
}
