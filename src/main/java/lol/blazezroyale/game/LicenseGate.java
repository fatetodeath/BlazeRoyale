package lol.blazezroyale.game;

import lol.blazezroyale.animation.SignatureValue;
import lol.blazezroyale.core.ChallengePhrase;
import lol.blazezroyale.player.SealCheck;
import lol.blazezroyale.van.HonourCheck;
import lol.blazezroyale.van.LicenseVerifier;
import lol.blazezroyale.world.CachedString;
import org.bukkit.plugin.java.JavaPlugin;

public final class LicenseGate {
   public static final char[] PUB = "LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQklqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FROEFNSUlCQ2dLQ0FRRUEwZXR5QlBvK1d4Zmk1em5XaE9nQwowM0lXOERHM2tDTmR1Z2M3NG94TEQ5MnNDOFphb3pFU25sNjhDZUJsTzE4N0gyNTJCeXI0Y2V1UmtQdDkzckdrCkx0QjFIYjFEZFNiMWtnMU9nMU12TThUcGl3L1p0OHlqVm5uYUpTVnZuWlp4dmtsWnlIVkNmS0JVdnJDQlZHMlAKRnd0N2UvOXcrZSsrdHRodnkxaVZKNW5Ocy9lQ25ZRStXOVFKQTJXR3RpaDg4dTBRVmhRWk1XTTJzTVRyY1lZOQo2aytDcTlSUnVlcndhTEJ2TUJXdnV6TkhjMnRHRzZmdGhNQk5iamc2RVJwcXNVY1JjZkZwOEVWRStjNmFLQUJDClRlUDFaQXlhUzI1UFNxWGI5S0lVUURFYWhCVGVvRUJxSzlpNkh0V3NCeEwvWk5kMWhrZEVLUkxweUI1UkZ4amEKTHdJREFRQUIKLS0tLS1FTkQgUFVCTElDIEtFWS0tLS0tCg=="
      .toCharArray();

   private LicenseGate() {
   }

   public static boolean gate(JavaPlugin var0) {
      if (var0 != null && var0.getConfig() != null) {
         String var1 = CachedString.get();
         return var1 != null && var1.trim().length() > 3 && SealCheck.sealed()
            ? LicenseVerifier.valid && HonourCheck.honour(ChallengePhrase.challenge(), SignatureValue.signature())
            : false;
      } else {
         return false;
      }
   }
}
