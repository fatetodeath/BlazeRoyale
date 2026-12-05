package lol.blazezroyale.cosmetic;

public final class NumberCoerceInt {
   private NumberCoerceInt() {
   }

   public static int number(Object var0) {
      return var0 instanceof Number var1 ? var1.intValue() : 0;
   }
}
