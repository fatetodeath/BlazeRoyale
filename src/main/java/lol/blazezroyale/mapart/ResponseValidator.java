package lol.blazezroyale.mapart;

import com.google.gson.JsonObject;

public final class ResponseValidator {
   private ResponseValidator() {
   }

   public static boolean validateResponse(JsonObject var0) {
      try {
         JsonObject var1 = var0.getAsJsonObject("result");
         return var1 != null && var1.has("valid") && var1.get("valid").getAsBoolean();
      } catch (Exception var2) {
         return false;
      }
   }
}
