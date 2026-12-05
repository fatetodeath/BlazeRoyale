package lol.blazezroyale.player;

import java.security.SecureRandom;
import lol.blazezroyale.van.LicenseVerifier;

public final class ChallengeGenerator {
   private ChallengeGenerator() {
   }

   public static String generateRandomChallenge() {
      SecureRandom var0 = new SecureRandom();
      byte[] var1 = new byte[32];
      var0.nextBytes(var1);
      return LicenseVerifier.bytesToHex(var1);
   }
}
