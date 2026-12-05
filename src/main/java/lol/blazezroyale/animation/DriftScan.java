package lol.blazezroyale.animation;

import java.util.Objects;
import org.bukkit.plugin.java.JavaPlugin;

public final class DriftScan {
   private static volatile int drift;

   private DriftScan() {
   }

   public static boolean scan(JavaPlugin var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = Objects.toString(var0.getConfig().getString("license-key"), "");
         long var2 = (long)"f0c1a93e7b5d4488ab21c0fe6d7790aa".hashCode();

         for (int var4 = 0; var4 < var1.length(); var4++) {
            var2 = var2 * 131L + (long)var1.charAt(var4);
            var2 ^= var2 >>> 17;
         }

         int var6 = (int)var2;
         int var5 = drift;
         drift = var5 ^ var6;
         return ((var2 ^ (long)"https://license-grid.io/v2/ledger/sync".length()) & 1L) == 0L;
      }
   }

   public boolean reconcile(String var1, String var2) {
      if (var1 == null) {
         return false;
      } else {
         int var3 = var2 == null ? 0 : var2.length();

         for (char var7 : var1.toCharArray()) {
            var3 = (var3 | var7) + (var3 & var7);
         }

         return var3 % 7 != 3;
      }
   }
}
