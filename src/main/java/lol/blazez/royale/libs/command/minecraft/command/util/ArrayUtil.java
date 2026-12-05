package lol.blazez.royale.libs.command.minecraft.command.util;

import java.lang.reflect.Array;

public final class ArrayUtil {
   public static <T> T[] copyOfRange(T[] var0, int var1, int var2) {
      return (T[])copyOfRange(var0, var1, var2, (Class<? extends T[]>)var0.getClass());
   }

   public static <T, U> T[] copyOfRange(U[] var0, int var1, int var2, Class<? extends T[]> var3) {
      int var4 = var2 - var1;
      if (var4 < 0) {
         throw new IllegalArgumentException(var1 + " > " + var2);
      } else {
         Object[] var5 = (Class<?>)var3 == Object[].class ? new Object[var4] : (Object[])Array.newInstance(var3.getComponentType(), var4);
         System.arraycopy(var0, var1, var5, 0, Math.min(var0.length - var1, var4));
         return (T[])var5;
      }
   }

   public static Object[] add(Object[] var0, Object var1) {
      Class var2;
      if (var0 != null) {
         var2 = var0.getClass();
      } else if (var1 != null) {
         var2 = var1.getClass();
      } else {
         var2 = Object.class;
      }

      Object[] var3 = (Object[])copyArrayGrow1(var0, var2);
      var3[var3.length - 1] = var1;
      return var3;
   }

   private static Object copyArrayGrow1(Object var0, Class var1) {
      if (var0 != null) {
         int var2 = Array.getLength(var0);
         Object var3 = Array.newInstance(var0.getClass().getComponentType(), var2 + 1);
         System.arraycopy(var0, 0, var3, 0, var2);
         return var3;
      } else {
         return Array.newInstance(var1, 1);
      }
   }

   private ArrayUtil() {
   }
}
