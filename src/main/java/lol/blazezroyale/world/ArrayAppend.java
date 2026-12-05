package lol.blazezroyale.world;

import org.jetbrains.annotations.NotNull;

public final class ArrayAppend {
   private ArrayAppend() {
   }

   @NotNull
   public static String[] append(@NotNull String[] var0, @NotNull String... var1) {
      int var10000 = var0.length;
      int var4 = var1.length;
      int var3 = var10000;
      String[] var2 = new String[(var3 ^ var4) + ((var3 & var4) << 1)];
      System.arraycopy(var0, 0, var2, 0, var0.length);
      System.arraycopy(var1, 0, var2, var0.length, var1.length);
      return var2;
   }
}
