package lol.blazezroyale.van;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import org.jetbrains.annotations.NotNull;

public final class FontBytes {
   private FontBytes() {
   }

   @NotNull
   public static byte[] font(@NotNull JsonElement var0, @NotNull String var1, @NotNull String var2) {
      JsonArray var3 = new JsonArray();

      for (int var4 = 0; var4 < 6; var4++) {
         StringBuilder var5 = new StringBuilder();

         for (int var6 = 0; var6 < 6; var6++) {
            int var8 = var4 * 6;
            int var7 = 58368;
            var7 = (var7 ^ var8) + ((var7 & var8) << 1);
            var5.append((char)((var7 ^ var6) + ((var7 & var6) << 1)));
         }

         var3.add(var5.toString());
      }

      JsonObject var9 = new JsonObject();
      var9.addProperty("type", "bitmap");
      var9.addProperty("file", "royale:hud/map/" + var1 + "_" + var2 + ".png");
      var9.addProperty("ascent", 7);
      var9.addProperty("height", 8);
      var9.add("chars", var3);
      JsonArray var10 = new JsonArray();
      var10.add(var0);
      var10.add(var9);
      JsonObject var11 = new JsonObject();
      var11.add("providers", var10);
      return var11.toString().getBytes(StandardCharsets.UTF_8);
   }
}
