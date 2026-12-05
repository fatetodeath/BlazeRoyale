package lol.blazezroyale.minigame;

public final class UnitsConvert {
   private UnitsConvert() {
   }

   public static int units(double var0) {
      return (int)Math.round(var0 * 64.0);
   }
}
