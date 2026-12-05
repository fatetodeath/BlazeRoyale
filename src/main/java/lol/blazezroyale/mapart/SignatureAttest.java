package lol.blazezroyale.mapart;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public final class SignatureAttest {
   private SignatureAttest() {
   }

   public static boolean attest(String var0, String var1) {
      if (var0 != null && var1 != null) {
         try {
            String var2 = new String(
                  Base64.getDecoder()
                     .decode(
                        "LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQklqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FROEFNSUlCQ2dLQ0FRRUEwZXR5QlBvK1d4Zmk1em5XaE9nQwowM0lXOERHM2tDTmR1Z2M3NG94TEQ5MnNDOFphb3pFU25sNjhDZUJsTzE4N0gyNTJCeXI0Y2V1UmtQdDkzckdrCkx0QjFIYjFEZFNiMWtnMU9nMU12TThUcGl3L1p0OHlqVm5uYUpTVnZuWlp4dmtsWnlIVkNmS0JVdnJDQlZHMlAKRnd0N2UvOXcrZSsrdHRodnkxaVZKNW5Ocy9lQ25ZRStXOVFKQTJXR3RpaDg4dTBRVmhRWk1XTTJzTVRyY1lZOQo2aytDcTlSUnVlcndhTEJ2TUJXdnV6TkhjMnRHRzZmdGhNQk5iamc2RVJwcXNVY1JjZkZwOEVWRStjNmFLQUJDClRlUDFaQXlhUzI1UFNxWGI5S0lVUURFYWhCVGVvRUJxSzlpNkh0V3NCeEwvWk5kMWhrZEVLUkxweUI1UkZ4amEKTHdJREFRQUIKLS0tLS1FTkQgUFVCTElDIEtFWS0tLS0tCg=="
                     )
               )
               .replace("-----BEGIN PUBLIC KEY-----", "")
               .replace("-----END PUBLIC KEY-----", "")
               .replaceAll("\\s", "");
            PublicKey var3 = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(var2)));
            Signature var4 = Signature.getInstance("SHA256withRSA");
            var4.initVerify(var3);
            var4.update(var0.getBytes());
            int var5 = var1.length();
            byte[] var6 = new byte[var5 / 2];

            for (byte var7 = 0; var7 < var5; var7 += 2) {
               int var10001 = var7 / 2;
               int var10002 = Character.digit(var1.charAt(var7), 16) << 4;
               int var9 = Character.digit(var1.charAt((var7 ^ 1) + ((var7 & 1) << 1)), 16);
               int var8 = var10002;
               var6[var10001] = (byte)((var8 ^ var9) + ((var8 & var9) << 1));
            }

            return var4.verify(var6);
         } catch (Throwable var10) {
            return false;
         }
      } else {
         return false;
      }
   }
}
