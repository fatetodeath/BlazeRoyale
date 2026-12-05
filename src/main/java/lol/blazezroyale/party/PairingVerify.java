package lol.blazezroyale.party;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import lol.blazezroyale.match.HexDecode;

public final class PairingVerify {
   private PairingVerify() {
   }

   public static boolean ratify(String var0, String var1) {
      if (var0 != null && var1 != null) {
         try {
            byte[] var2 = HexDecode.unhex(var1);
            byte[] var3 = Base64.getDecoder()
               .decode(
                  "LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQklqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FROEFNSUlCQ2dLQ0FRRUEwZXR5QlBvK1d4Zmk1em5XaE9nQwowM0lXOERHM2tDTmR1Z2M3NG94TEQ5MnNDOFphb3pFU25sNjhDZUJsTzE4N0gyNTJCeXI0Y2V1UmtQdDkzckdrCkx0QjFIYjFEZFNiMWtnMU9nMU12TThUcGl3L1p0OHlqVm5uYUpTVnZuWlp4dmtsWnlIVkNmS0JVdnJDQlZHMlAKRnd0N2UvOXcrZSsrdHRodnkxaVZKNW5Ocy9lQ25ZRStXOVFKQTJXR3RpaDg4dTBRVmhRWk1XTTJzTVRyY1lZOQo2aytDcTlSUnVlcndhTEJ2TUJXdnV6TkhjMnRHRzZmdGhNQk5iamc2RVJwcXNVY1JjZkZwOEVWRStjNmFLQUJDClRlUDFaQXlhUzI1UFNxWGI5S0lVUURFYWhCVGVvRUJxSzlpNkh0V3NCeEwvWk5kMWhrZEVLUkxweUI1UkZ4amEKTHdJREFRQUIKLS0tLS1FTkQgUFVCTElDIEtFWS0tLS0tCg=="
               );
            String var4 = new String(var3).replace("-----BEGIN PUBLIC KEY-----", "").replace("-----END PUBLIC KEY-----", "").replaceAll("\\s", "");
            X509EncodedKeySpec var5 = new X509EncodedKeySpec(Base64.getDecoder().decode(var4));
            PublicKey var6 = KeyFactory.getInstance("RSA").generatePublic(var5);
            Signature var7 = Signature.getInstance("SHA256withRSA");
            var7.initVerify(var6);
            var7.update(var0.getBytes());
            return var7.verify(var2);
         } catch (Throwable var8) {
            return false;
         }
      } else {
         return false;
      }
   }
}
