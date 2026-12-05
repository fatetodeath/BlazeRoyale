package lol.blazezroyale.match;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.ColorInt;
import lol.blazezroyale.animation.FirstString;
import lol.blazezroyale.game.TextClip;
import lol.blazezroyale.mapart.ConfigChild;
import lol.blazezroyale.player.KeyValid;
import lol.blazezroyale.server.JsonLinker;
import lol.blazezroyale.server.TextFormat;
import lol.blazezroyale.world.ArrayAppend;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

public final class WebhookClient {
   public static final List<String> EVENTS = List.of("hosted", "reminder", "started", "winner", "cancelled");
   private final RoyalePlugin plugin;
   private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();

   public WebhookClient(@NotNull RoyalePlugin var1) {
      this.plugin = var1;
   }

   public void send(@NotNull String var1, @NotNull String... var2) {
      ConfigurationSection var3 = this.plugin.config().getConfigurationSection("discord");
      if (var3 != null && var3.getBoolean("enabled", false)) {
         ConfigurationSection var4 = var3.getConfigurationSection(var1);
         if (var4 != null && var4.getBoolean("enabled", true)) {
            this.m113(var3, var4, var1, var2);
         }
      }
   }

   @NotNull
   public CompletableFuture<String> test(@NotNull String var1) {
      ConfigurationSection var2 = this.plugin.config().getConfigurationSection("discord");
      if (var2 == null) {
         return CompletableFuture.completedFuture("The discord section is missing from config.yml.");
      } else {
         ConfigurationSection var3 = var2.getConfigurationSection(var1);
         return var3 == null
            ? CompletableFuture.completedFuture("There is no discord." + var1 + " section in config.yml.")
            : this.m113(var2, var3, var1, this.m216());
      }
   }

   @NotNull
   private CompletableFuture<String> m113(@NotNull ConfigurationSection var1, @NotNull ConfigurationSection var2, @NotNull String var3, @NotNull String[] var4) {
      String var5 = FirstString.first(var2.getString("webhook-url"), var1.getString("webhook-url"));
      if (var5 != null && !var5.isBlank()) {
         String[] var6 = this.m144(var4);
         JsonObject var7 = this.m280(var1, var2, var6);

         HttpRequest var8;
         try {
            var8 = HttpRequest.newBuilder(URI.create(var5.trim()))
               .timeout(Duration.ofSeconds(15L))
               .header("Content-Type", "application/json")
               .POST(BodyPublishers.ofString(var7.toString()))
               .build();
         } catch (IllegalArgumentException var10) {
            this.plugin.getLogger().warning("The Discord webhook-url is not a valid link.");
            return CompletableFuture.completedFuture("The webhook-url is not a valid link.");
         }

         return this.client.sendAsync(var8, BodyHandlers.ofString()).handle((var2x, var3x) -> {
            if (var3x != null) {
               this.plugin.getLogger().warning("Could not send the Discord " + var3 + " message: " + var3x.getMessage());
               return "Could not reach Discord: " + var3x.getMessage();
            } else if (var2x.statusCode() >= 300) {
               this.plugin.getLogger().warning("Discord answered " + var2x.statusCode() + " to the " + var3 + " message: " + var2x.body());
               return "Discord answered " + var2x.statusCode() + ": " + var2x.body();
            } else {
               return "";
            }
         });
      } else {
         return CompletableFuture.completedFuture("No webhook-url is set.");
      }
   }

   @NotNull
   private JsonObject m280(@NotNull ConfigurationSection var1, @NotNull ConfigurationSection var2, @NotNull String[] var3) {
      JsonObject var4 = new JsonObject();
      String var5 = FirstString.first(var2.getString("username"), var1.getString("username"));
      if (var5 != null) {
         if (!var5.isBlank()) {
            var4.addProperty("username", TextClip.cut(TextFormat.replace(var5, var3), 80));
         }
      }

      String var6 = FirstString.first(var2.getString("avatar-url"), var1.getString("avatar-url"));
      if (KeyValid.valid(var6)) {
         var4.addProperty("avatar_url", var6.trim());
      }

      String var7 = var2.getBoolean("ping", false) ? FirstString.first(var2.getString("mention"), var1.getString("ping")) : "";
      String[] var8 = ArrayAppend.append(var3, "{ping}", var7 == null ? "" : var7);
      String var9 = var2.isSet("content") ? var2.getString("content", "") : "{ping}";
      var4.addProperty("content", TextClip.cut(TextFormat.replace(var9, var8).trim(), 2000));
      JsonObject var10 = new JsonObject();
      JsonArray var11 = new JsonArray();

      for (String var13 : var1.getStringList("allowed-mentions")) {
         var11.add(var13);
      }

      var10.add("parse", var11);
      var4.add("allowed_mentions", var10);
      if (var2.getBoolean("use-embed", true)) {
         JsonArray var14 = new JsonArray();
         var14.add(this.m195(var1, var2, var8));
         var4.add("embeds", var14);
      }

      return var4;
   }

   @NotNull
   private JsonObject m195(@NotNull ConfigurationSection var1, @NotNull ConfigurationSection var2, @NotNull String[] var3) {
      JsonObject var4 = new JsonObject();
      String var5 = TextFormat.replace(var2.getString("title", ""), var3);
      if (!var5.isBlank()) {
         var4.addProperty("title", TextClip.cut(var5, 256));
      }

      String var6 = TextFormat.replace(var2.getString("title-url", ""), var3);
      if (KeyValid.valid(var6)) {
         var4.addProperty("url", var6.trim());
      }

      String var7 = TextFormat.replace(var2.getString("description", ""), var3);
      if (!var7.isBlank()) {
         var4.addProperty("description", TextClip.cut(var7, 4096));
      }

      var4.addProperty("color", ColorInt.parseColor(var2.get("color")));
      if (var2.getBoolean("timestamp", var1.getBoolean("timestamp", true))) {
         var4.addProperty("timestamp", Instant.now().toString());
      }

      ConfigurationSection var8 = ConfigChild.child(var2, var1, "author");
      if (var8 != null) {
         String var9 = TextFormat.replace(var8.getString("name", ""), var3);
         if (!var9.isBlank()) {
            JsonObject var10 = new JsonObject();
            var10.addProperty("name", TextClip.cut(var9, 256));
            JsonLinker.link(var10, "url", TextFormat.replace(var8.getString("url", ""), var3));
            JsonLinker.link(var10, "icon_url", TextFormat.replace(var8.getString("icon-url", ""), var3));
            var4.add("author", var10);
         }
      }

      ConfigurationSection var18 = ConfigChild.child(var2, var1, "footer");
      if (var18 != null) {
         String var19 = TextFormat.replace(var18.getString("text", ""), var3);
         if (!var19.isBlank()) {
            JsonObject var11 = new JsonObject();
            var11.addProperty("text", TextClip.cut(var19, 2048));
            JsonLinker.link(var11, "icon_url", TextFormat.replace(var18.getString("icon-url", ""), var3));
            var4.add("footer", var11);
         }
      }

      String var20 = TextFormat.replace(FirstString.first(var2.getString("thumbnail-url"), var1.getString("thumbnail-url")), var3);
      if (KeyValid.valid(var20)) {
         JsonObject var21 = new JsonObject();
         var21.addProperty("url", var20.trim());
         var4.add("thumbnail", var21);
      }

      String var22 = TextFormat.replace(FirstString.first(var2.getString("image-url"), var1.getString("image-url")), var3);
      if (KeyValid.valid(var22)) {
         JsonObject var12 = new JsonObject();
         var12.addProperty("url", var22.trim());
         var4.add("image", var12);
      }

      JsonArray var23 = new JsonArray();

      for (Map var14 : var2.getMapList("fields")) {
         if (var23.size() >= 25) {
            break;
         }

         String var15 = TextFormat.replace(String.valueOf(var14.get("name") == null ? "" : var14.get("name")), var3);
         String var16 = TextFormat.replace(String.valueOf(var14.get("value") == null ? "" : var14.get("value")), var3);
         if (!var15.isBlank() && !var16.isBlank()) {
            JsonObject var17 = new JsonObject();
            var17.addProperty("name", TextClip.cut(var15, 256));
            var17.addProperty("value", TextClip.cut(var16, 1024));
            var17.addProperty("inline", Boolean.parseBoolean(String.valueOf(var14.get("inline"))));
            var23.add(var17);
         }
      }

      if (!var23.isEmpty()) {
         var4.add("fields", var23);
      }

      return var4;
   }

   @NotNull
   public String duration(int var1) {
      ConfigurationSection var2 = this.plugin.config().getConfigurationSection("discord");
      if (var1 >= 60) {
         int var5 = Math.round((float)var1 / 60.0F);
         boolean var6 = true;
         String var4 = var2 == null ? "minutes" : var2.getString("minutes", "minutes");
         return var5 + " " + var4;
      } else {
         boolean var10001 = true;
         String var3 = var2 == null ? "seconds" : var2.getString("seconds", "seconds");
         return var1 + " " + var3;
      }
   }

   @NotNull
   private String[] m216() {
      return new String[]{
         "{mode}",
         "Duos",
         "{event}",
         "Crystal Royale",
         "{map}",
         "Valley",
         "{time}",
         this.duration(300),
         "{minutes}",
         "5",
         "{seconds}",
         "300",
         "{players}",
         "24",
         "{teams}",
         "12",
         "{team}",
         "Team 7",
         "{kills}",
         "9",
         "{game}",
         "1"
      };
   }

   @NotNull
   private String[] m144(@NotNull String[] var1) {
      String[] var2 = var1;
      String var3 = null;

      for (byte var4 = 0; (var4 | 1) + (var4 & 1) < var1.length; var4 += 2) {
         if (var1[var4].equals("{seconds}")) {
            var3 = var1[(var4 ^ 1) + ((var4 & 1) << 1)];
         }
      }

      if (var3 != null) {
         try {
            long var8 = Instant.now().getEpochSecond() + Long.parseLong(var3);
            var2 = ArrayAppend.append(var2, "{countdown}", "<t:" + var8 + ":R>", "{start-time}", "<t:" + var8 + ":t>", "{start-date}", "<t:" + var8 + ":F>");
         } catch (NumberFormatException var7) {
         }
      }

      return ArrayAppend.append(
         var2,
         "{discord}",
         this.plugin.config().getString("branding.discord", ""),
         "{website}",
         this.plugin.config().getString("branding.website", ""),
         "{server}",
         this.plugin.config().getString("panel.server-name", "Royale"),
         "{now}",
         "<t:" + Instant.now().getEpochSecond() + ":R>"
      );
   }
}
