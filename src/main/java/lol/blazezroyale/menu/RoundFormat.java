package lol.blazezroyale.menu;

public final class RoundFormat {
   private RoundFormat() {
   }

   public static String round(double var0) {
      return String.valueOf((double)Math.round(var0 * 100.0) / 100.0);
   }
}
