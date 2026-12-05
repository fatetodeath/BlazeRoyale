package lol.blazezroyale.core;

import java.lang.reflect.Constructor;
import org.jetbrains.annotations.NotNull;

public final class PlayerNmsLookup {
   private PlayerNmsLookup() {
   }

   @NotNull
   public static Constructor<?> findServerPlayerConstructor(@NotNull Class<?> var0, @NotNull Class<?> var1, @NotNull Class<?> var2) throws NoSuchMethodException {
      for (Constructor var6 : var0.getConstructors()) {
         Class[] var7 = var6.getParameterTypes();
         if (var7.length == 4) {
            if (var7[2] == var1) {
               if (var7[3] == var2) {
                  return var6;
               }
            }
         }
      }

      throw new NoSuchMethodException("ServerPlayer(MinecraftServer, ServerLevel, GameProfile, ClientInformation)");
   }
}
