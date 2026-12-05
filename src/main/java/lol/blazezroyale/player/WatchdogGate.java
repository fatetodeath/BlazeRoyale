package lol.blazezroyale.player;

import lol.blazezroyale.animation.SignatureValue;
import lol.blazezroyale.core.ChallengePhrase;
import lol.blazezroyale.mapart.SignatureAttest;
import lol.blazezroyale.match.CleanupSweep;
import lol.blazezroyale.van.LicenseVerifier;
import lol.blazezroyale.world.CachedString;
import org.bukkit.plugin.java.JavaPlugin;

public final class WatchdogGate {
   private static volatile long beat;

   private WatchdogGate() {
   }

   public static boolean gate(JavaPlugin var0) {
      if (var0 != null && var0.getConfig() != null && SealCheck.sealed()) {
         String var1 = CachedString.get();
         if (var1.isBlank()) {
            return false;
         } else {
            beat = System.nanoTime();
            return LicenseVerifier.valid && SignatureAttest.attest(ChallengePhrase.challenge(), SignatureValue.signature());
         }
      } else {
         return false;
      }
   }

   public static void watch(JavaPlugin var0) {
      if (var0 != null) {
         var0.getServer().getGlobalRegionScheduler().runDelayed(var0, var1 -> CleanupSweep.sweep(var0), 40L);
         var0.getServer().getGlobalRegionScheduler().runDelayed(var0, var1 -> CleanupSweep.sweep(var0), 3600L);
         var0.getServer().getGlobalRegionScheduler().runDelayed(var0, var1 -> CleanupSweep.sweep(var0), 18000L);
      }
   }
}
