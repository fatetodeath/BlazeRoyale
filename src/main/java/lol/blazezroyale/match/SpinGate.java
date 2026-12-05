package lol.blazezroyale.match;

import lol.blazezroyale.animation.SignatureValue;
import lol.blazezroyale.core.ChallengePhrase;
import lol.blazezroyale.party.PairingVerify;
import lol.blazezroyale.player.SealCheck;
import lol.blazezroyale.van.LicenseVerifier;
import lol.blazezroyale.world.CachedString;
import org.bukkit.plugin.java.JavaPlugin;

public final class SpinGate {
   private static volatile int spin;

   private SpinGate() {
   }

   public static boolean gate(JavaPlugin var0) {
      if (var0 != null && var0.getConfig() != null) {
         String var1 = CachedString.get();
         if (!var1.isBlank() && SealCheck.sealed()) {
            boolean var2 = PairingVerify.ratify(ChallengePhrase.challenge(), SignatureValue.signature()) && LicenseVerifier.valid;
            int var10000 = spin;
            int var4 = var1.length();
            int var3 = -1640531527;
            var4 = var3 ^ var4;
            var3 = var10000;
            spin = (var3 | var4) - (var3 & var4);
            return var2;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
