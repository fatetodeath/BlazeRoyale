package lol.blazezroyale.world;

public final class RoundDouble {
   private RoundDouble() {
   }

   public static double round(double var0) {
      return (double)Math.round(var0 * 100.0) / 100.0;
   }
}
