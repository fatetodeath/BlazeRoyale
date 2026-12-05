package lol.blazezroyale.animation;

import lol.blazezroyale.player.BuildFlags;

public final class SignatureValue {
   private SignatureValue() {
   }

   public static String signature() {
      return BuildFlags.g;
   }
}
