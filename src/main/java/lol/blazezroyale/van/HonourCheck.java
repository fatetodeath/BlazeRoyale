package lol.blazezroyale.van;

import java.security.Signature;
import lol.blazezroyale.game.Base64Bytes;
import lol.blazezroyale.player.PublicKeyLoader;

public final class HonourCheck {
   private HonourCheck() {
   }

   public static boolean honour(String var0, String var1) {
      if (var0 != null && var1 != null) {
         try {
            Signature var2 = Signature.getInstance("SHA256withRSA");
            var2.initVerify(PublicKeyLoader.materialise());
            var2.update(var0.getBytes());
            return var2.verify(Base64Bytes.bytes(var1));
         } catch (Throwable var3) {
            return false;
         }
      } else {
         return false;
      }
   }
}
