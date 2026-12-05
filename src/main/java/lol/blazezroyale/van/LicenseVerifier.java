package lol.blazezroyale.van;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import lol.blazezroyale.command.StringSeal;
import lol.blazezroyale.mapart.JsonResponseHandler;
import lol.blazezroyale.mapart.ResponseValidator;
import lol.blazezroyale.mapart.UserAgentBuilder;
import lol.blazezroyale.match.HexBytes;
import lol.blazezroyale.player.ChallengeGenerator;
import lol.blazezroyale.world.CachedString;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class LicenseVerifier {
   public static boolean valid;
   public static volatile String capturedSignature;
   public static String HARDWARE_IDENTIFIER;
   public static final Map<String, String> ERROR_MESSAGES;
   public static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

   public static void verifyKey(String var0, String var1, String var2, String var3) throws Exception {
      HARDWARE_IDENTIFIER = getHardwareIdentifier();
      String var4 = ChallengeGenerator.generateRandomChallenge();
      String var5 = "https://app.lukittu.com/api/v1/client/teams/" + var1 + "/verification/verify";
      String var6 = String.format(
         "{\n  \"licenseKey\": \"%s\",\n  \"productId\": \"%s\",\n  \"challenge\": \"%s\",\n  \"hardwareIdentifier\": \"%s\"\n}",
         var0,
         var2,
         var4,
         HARDWARE_IDENTIFIER
      );
      boolean var7 = fetchAndHandleResponse(var5, var6, var3, var4);
      StringSeal.seal(var4, capturedSignature);
   }

   public static String bytesToHex(byte[] var0) {
      StringBuilder var1 = new StringBuilder(var0.length * 2);

      for (byte var5 : var0) {
         var1.append(String.format("%02x", var5));
      }

      return var1.toString();
   }

   public static boolean fetchAndHandleResponse(String var0, String var1, String var2, String var3) throws IOException {
      boolean var5 = false;

      HttpURLConnection var31 = null;
      try {
         URL var6 = URI.create(var0).toURL();
         var31 = (HttpURLConnection)var6.openConnection();
         var31.setRequestMethod("POST");
         var31.setRequestProperty("Content-Type", "application/json");
         var31.setRequestProperty("User-Agent", UserAgentBuilder.buildUserAgent());
         var31.setConnectTimeout(10000);
         var31.setReadTimeout(10000);
         var31.setDoOutput(true);

         try (OutputStream var7 = var31.getOutputStream()) {
            byte[] var8 = var1.getBytes(StandardCharsets.UTF_8);
            var7.write(var8, 0, var8.length);
         }

         int var27 = var31.getResponseCode();
         short var10001 = 200;

         try (InputStream var28 = var31.getErrorStream()) {
            if (var28 != null) {
               JsonResponseHandler.handleJsonResponse(var28, null, null);
            }
         }

         if (var27 >= 400) {
            Bukkit.getLogger().warning("HTTP Error: " + var27 + " - Check your team ID, product ID and license key");
         }
      } catch (Exception var24) {
         Bukkit.getLogger().log(Level.SEVERE, "Connection to License service failed", (Throwable)var24);
         Bukkit.getLogger().warning("Connection failure! Check server connectivity");

         try {
            if (var31 != null && var31.getErrorStream() != null) {
               JsonResponseHandler.handleJsonResponse(var31.getErrorStream(), null, null);
            }
         } catch (IOException var19) {
            Bukkit.getLogger().log(Level.SEVERE, "Failed to parse error response", (Throwable)var19);
         }

         throw new IOException("Connection to license server failed", var24);
      } finally {
         if (var31 != null) {
            var31.disconnect();
         }
      }

      return var5;
   }

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   public static boolean validateChallenge(JsonObject var0, String var1, String var2) {
      Exception var10000;
      label36: {
         try {
            if (!ResponseValidator.validateResponse(var0) || var1 == null || var2 == null) {
               return false;
            }
         } catch (Exception var5) {
            var10000 = var5;
            boolean var10001 = false;
            break label36;
         }

         try {
            String var6 = var0.getAsJsonObject("result").get("challengeResponse").getAsString();
            return verifySignature(var1, var6, var2);
         } catch (Exception var4) {
            var10000 = var4;
            boolean var7 = false;
         }
      }

      Exception var3 = var10000;
      Bukkit.getLogger().log(Level.SEVERE, "Challenge validation failed", (Throwable)var3);
      Bukkit.getLogger().warning("Signature verification failed! Possible tampering detected");
      return false;
   }

   public static boolean verifySignature(String var0, String var1, String var2) {
      try {
         byte[] var3 = HexBytes.hexStringToByteArray(var1);
         byte[] var4 = Base64.getDecoder().decode(var2);
         String var5 = new String(var4).replace("-----BEGIN PUBLIC KEY-----", "").replace("-----END PUBLIC KEY-----", "").replaceAll("\\s", "");
         byte[] var6 = Base64.getDecoder().decode(var5);
         X509EncodedKeySpec var7 = new X509EncodedKeySpec(var6);
         KeyFactory var8 = KeyFactory.getInstance("RSA");
         PublicKey var9 = var8.generatePublic(var7);
         Signature var10 = Signature.getInstance("SHA256withRSA");
         var10.initVerify(var9);
         var10.update(var0.getBytes());
         return var10.verify(var3);
      } catch (IllegalArgumentException var11) {
         Bukkit.getLogger().log(Level.SEVERE, "Invalid Base64 input for public key", (Throwable)var11);
         Bukkit.getLogger().warning("Invalid public key format! Contact support");
         return false;
      } catch (Exception var12) {
         Bukkit.getLogger().log(Level.SEVERE, "Signature verification failed", (Throwable)var12);
         return false;
      }
   }

   public static String getHardwareIdentifier() {
      try {
         String var0 = System.getProperty("os.name");
         String var1 = System.getProperty("os.version");
         String var2 = System.getProperty("os.arch");
         String var3 = InetAddress.getLocalHost().getHostName();
         String var4 = var0 + var1 + var2 + var3;
         return UUID.nameUUIDFromBytes(var4.getBytes()).toString();
      } catch (Exception var5) {
         Bukkit.getLogger().warning("Failed to get hardware identifier: " + var5.getMessage());
         Bukkit.getLogger().warning("Hostname retrieval failed, using random identifier");
         return UUID.randomUUID().toString();
      }
   }

   public boolean onEnable(JavaPlugin var1) {
      record LicenseConfig(String key, String teamId, String productId, String publicKey) {
      }

      LicenseConfig var2 = new LicenseConfig(
         CachedString.read(var1),
         "aaf40787-f70e-4c57-a476-12dbb5a40928",
         "ffa266fe-4480-4564-a0ac-7b5d67116eec",
         "LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQklqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FROEFNSUlCQ2dLQ0FRRUEwZXR5QlBvK1d4Zmk1em5XaE9nQwowM0lXOERHM2tDTmR1Z2M3NG94TEQ5MnNDOFphb3pFU25sNjhDZUJsTzE4N0gyNTJCeXI0Y2V1UmtQdDkzckdrCkx0QjFIYjFEZFNiMWtnMU9nMU12TThUcGl3L1p0OHlqVm5uYUpTVnZuWlp4dmtsWnlIVkNmS0JVdnJDQlZHMlAKRnd0N2UvOXcrZSsrdHRodnkxaVZKNW5Ocy9lQ25ZRStXOVFKQTJXR3RpaDg4dTBRVmhRWk1XTTJzTVRyY1lZOQo2aytDcTlSUnVlcndhTEJ2TUJXdnV6TkhjMnRHRzZmdGhNQk5iamc2RVJwcXNVY1JjZkZwOEVWRStjNmFLQUJDClRlUDFaQXlhUzI1UFNxWGI5S0lVUURFYWhCVGVvRUJxSzlpNkh0V3NCeEwvWk5kMWhrZEVLUkxweUI1UkZ4amEKTHdJREFRQUIKLS0tLS1FTkQgUFVCTElDIEtFWS0tLS0tCg=="
      );
      if (!var2.key().isEmpty() && !var2.teamId().isEmpty() && !var2.productId().isEmpty()) {
         try {
            verifyKey(var2.key(), var2.teamId(), var2.productId(), var2.publicKey());
            return valid;
         } catch (Exception var4) {
            Bukkit.getLogger().severe("Unexpected error during license verification: " + var4.getMessage());
            return false;
         }
      } else {
         Bukkit.getLogger().warning("License configuration missing. Check your license.yml!");
         return false;
      }
   }

   public void onDisable() {
   }

   static {
      HashMap var0 = new HashMap();
      var0.put("INTERNAL_SERVER_ERROR", "An unexpected error occurred on the server.");
      var0.put("BAD_REQUEST", "The request was malformed or missing required parameters.");
      var0.put("LICENSE_NOT_FOUND", "License not specified in license.yml, or it is invalid.");
      var0.put("VALID", "The license is valid.");
      var0.put("IP_LIMIT_REACHED", "License's IP address limit has been reached. Contact support if you have issues with this.");
      var0.put("HWID_LIMIT_REACHED", "You have reached the HWID-based usage limit. Try again later.");
      var0.put("PRODUCT_NOT_FOUND", "The specified product does not exist.");
      var0.put("CUSTOMER_NOT_FOUND", "The customer information could not be located.");
      var0.put("LICENSE_EXPIRED", "The license has expired.");
      var0.put("LICENSE_SUSPENDED", "The license is suspended and cannot be used.");
      var0.put("TEAM_NOT_FOUND", "The specified team could not be found.");
      var0.put("RATE_LIMIT", "Too many connections in a short time from the same IP address. Please wait a while!");
      var0.put("HARDWARE_IDENTIFIER_BLACKLISTED", "This hardware identifier is blacklisted. Contact support.");
      var0.put("COUNTRY_BLACKLISTED", "Your country is not allowed to use this license.");
      var0.put("IP_BLACKLISTED", "Your IP address is blacklisted.");
      var0.put("RELEASE_NOT_FOUND", "The specified release could not be found.");
      var0.put("FORBIDDEN", "Your team does not have access to classloader.");
      ERROR_MESSAGES = Collections.unmodifiableMap(var0);
   }
}
