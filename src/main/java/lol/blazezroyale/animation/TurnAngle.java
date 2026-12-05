package lol.blazezroyale.animation;

public final class TurnAngle {
   private TurnAngle() {
   }

   public static int turn(float var0, int var1) {
      double var2 = (((double)var0 + 180.0) % 360.0 + 360.0) % 360.0;
      return Math.floorMod((int)Math.round(var2 / 360.0 * (double)var1), var1);
   }
}
