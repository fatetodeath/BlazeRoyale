package lol.blazezroyale.server;

import com.google.gson.JsonObject;
import lol.blazezroyale.player.KeyValid;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class JsonLinker {
   private JsonLinker() {
   }

   public static void link(@NotNull JsonObject var0, @NotNull String var1, @Nullable String var2) {
      if (KeyValid.valid(var2)) {
         var0.addProperty(var1, var2.trim());
      }
   }
}
