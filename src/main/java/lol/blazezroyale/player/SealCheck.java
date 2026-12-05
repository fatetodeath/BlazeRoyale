package lol.blazezroyale.player;

public final class SealCheck {
   private SealCheck() {
   }

   public static boolean sealed() {
      return BuildFlags.s;
   }
}
