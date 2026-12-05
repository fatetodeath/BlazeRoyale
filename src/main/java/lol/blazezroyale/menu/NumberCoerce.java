package lol.blazezroyale.menu;

import lol.blazezroyale.core.ItemFactory;

public final class NumberCoerce {
   private NumberCoerce() {
   }

   public static double number(Object var0) {
      return var0 instanceof Number var1 ? var1.doubleValue() : ItemFactory.parseDouble(String.valueOf(var0), 0.0);
   }
}
