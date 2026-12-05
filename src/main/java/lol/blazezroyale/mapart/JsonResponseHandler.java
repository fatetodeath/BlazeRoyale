package lol.blazezroyale.mapart;

import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import lol.blazezroyale.menu.ErrorCodeHandler;
import lol.blazezroyale.van.LicenseVerifier;
import org.bukkit.Bukkit;

public final class JsonResponseHandler {
   private JsonResponseHandler() {
   }

   public static boolean handleJsonResponse(InputStream var0, String var1, String var2) throws IOException {
      if (var0 == null) {
         throw new IOException("Input stream is null");
      }

      try (BufferedReader var3 = new BufferedReader(new InputStreamReader(var0, StandardCharsets.UTF_8))) {
         JsonObject var4 = (JsonObject)LicenseVerifier.GSON.fromJson(var3, JsonObject.class);
         String var5 = LicenseVerifier.GSON.toJson(var4);
         if (var1 != null && var2 != null && ResponseValidator.validateResponse(var4) && LicenseVerifier.validateChallenge(var4, var2, var1)) {
            try {
               LicenseVerifier.capturedSignature = var4.getAsJsonObject("result").get("challengeResponse").getAsString();
            } catch (Exception var11) {
            }

            LicenseVerifier.valid = true;
            return true;
         }

         if (var4.has("result")) {
            JsonObject var6 = var4.getAsJsonObject("result");
            if (var6.has("code")) {
               String var7 = var6.get("code").getAsString();
               String var8 = LicenseVerifier.ERROR_MESSAGES.getOrDefault(var7, "License check failed with code: " + var7);
               if (var6.has("details")) {
                  var8 = var8 + " (" + var6.get("details").getAsString() + ")";
               }

               Bukkit.getLogger().warning("Error: " + var8);
               return false;
            }
         }

         return !ErrorCodeHandler.handleErrorCodes(var5);
      }
   }
}
