package lol.blazezroyale.player;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import lol.blazezroyale.game.LicenseGate;

public final class PublicKeyLoader {
   private PublicKeyLoader() {
   }

   public static PublicKey materialise() throws Exception {
      String var0 = new String(Base64.getDecoder().decode(new String(LicenseGate.PUB)));
      String var1 = var0.replace("-----BEGIN PUBLIC KEY-----", "").replace("-----END PUBLIC KEY-----", "").replaceAll("\\s", "");
      return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(var1)));
   }
}
