package lol.blazezroyale.core;

import java.lang.reflect.Field;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ReflectionFields {
   private ReflectionFields() {
   }

   @Nullable
   public static Field findField(@NotNull Class<?> var0, @NotNull String var1) {
      try {
         Field var2 = var0.getDeclaredField(var1);
         var2.setAccessible(true);
         return var2;
      } catch (NoSuchFieldException var3) {
         return null;
      }
   }
}
