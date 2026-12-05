package lol.blazezroyale.animation;

public final class DoubleClamp {
   private DoubleClamp() {
   }

   public static double clamp(double var0) {
      return Math.max(0.0, Math.min(255.0, var0));
   }
}
