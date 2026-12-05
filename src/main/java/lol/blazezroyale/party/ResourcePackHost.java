package lol.blazezroyale.party;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.BedrockCheck;
import lol.blazezroyale.animation.ResourcePackExporter;
import lol.blazezroyale.command.Branding;
import lol.blazezroyale.command.MapFileStore;
import lol.blazezroyale.game.MapMeta;
import lol.blazezroyale.mapart.Sha1Util;
import lol.blazezroyale.match.MapTile;
import lol.blazezroyale.match.TextCodec;
import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackInfoLike;
import net.kyori.adventure.resource.ResourcePackRequest;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ResourcePackHost implements Listener {
   private final RoyalePlugin plugin;
   private final ResourcePackExporter itemsAdderHook;
   private final Map<String, MapTile> mapArts = new HashMap<>();
   private byte[] zip;
   private String hash;
   private String baseHash;
   private UUID id;
   private UUID activeId;
   private volatile CompletableFuture<String> remote;
   private HttpServer server;
   private ExecutorService executor;
   private boolean enabled;
   private boolean itemsAdderActive;

   public ResourcePackHost(RoyalePlugin var1) {
      this.plugin = var1;
      this.itemsAdderHook = new ResourcePackExporter(var1);
      this.itemsAdderHook.register();
   }

   public void load() {
      this.stop();
      this.itemsAdderActive = false;
      YamlConfiguration var1 = this.plugin.config();
      this.enabled = var1.getBoolean("resource-pack.enabled", true);
      Branding.pack(this.enabled);
      if (this.enabled) {
         try {
            label132: {
               try (InputStream var2 = this.plugin.getResource("pack/BlazeRoyale-pack.zip")) {
                  if (var2 != null) {
                     byte[] var3 = var2.readAllBytes();
                     this.baseHash = Sha1Util.sha1(var3);
                     File var4 = new File(this.plugin.getDataFolder(), "pack-overrides");
                     if (!var4.isDirectory() && !var4.mkdirs()) {
                        this.plugin.getLogger().warning("Could not create the pack-overrides folder.");
                     }

                     this.zip = PatchApplier.apply(MapFileStore.merge(var3, new File(this.plugin.getDataFolder(), "mapart")), var4);
                     break label132;
                  }

                  this.plugin.getLogger().warning("The resource pack is missing from the jar, the HUD falls back to plain text.");
                  this.enabled = false;
                  Branding.pack(false);
               }

               return;
            }
         } catch (IOException var12) {
            this.plugin.getLogger().warning("Could not read the resource pack: " + var12.getMessage());
            this.enabled = false;
            Branding.pack(false);
            return;
         }

         this.hash = Sha1Util.sha1(this.zip);
         this.m313(this.zip);
         Branding.wordmarks(this.m271(this.zip));
         Branding.wordmarkVariant(var1.getString("branding.wordmark", "stacked"));
         Branding.logoText(var1.getString("branding.logo", "CRYSTAL ROYALE"));
         Branding.gate(this::withoutPack);
         this.id = UUID.nameUUIDFromBytes(("BlazeRoyale:" + this.hash).getBytes(StandardCharsets.UTF_8));
         File var13 = new File(this.plugin.getDataFolder(), "BlazeRoyale-pack.zip");

         try {
            if (!var13.isFile() || !this.hash.equals(Sha1Util.sha1(Files.readAllBytes(var13.toPath())))) {
               Files.write(var13.toPath(), this.zip);
            }
         } catch (IOException var10) {
            this.plugin.getLogger().warning("Could not export the resource pack: " + var10.getMessage());
         }

         if ("itemsadder".equalsIgnoreCase(var1.getString("resource-pack.provider", "plugin"))) {
            if (this.itemsAdderHook.isEnabled()) {
               this.itemsAdderActive = true;
               this.m238();
               return;
            }

            this.plugin.getLogger().warning("resource-pack.provider is itemsadder but ItemsAdder is not running, so BlazeRoyale sends its own resource pack.");
         }

         String var14 = var1.getString("resource-pack.url", "");
         if (var14 != null
            && var14.trim().equals("https://raw.githubusercontent.com/BlazeZStudio/BlazeRoyale-pack/main/BlazeRoyale-pack.zip")
            && !this.hash.equals(this.baseHash)) {
            this.plugin
               .getLogger()
               .warning(
                  "The pack has map art or pack-overrides, so it differs from the default download. Host plugins/BlazeRoyale/BlazeRoyale-pack.zip and set resource-pack.url to that link."
               );
         }

         String var15 = this.m36();
         if (var15 != null && !var15.isBlank()) {
            this.m169(var15.trim());
         }

         if ((var15 == null || var15.isBlank()) && var1.getBoolean("resource-pack.self-host.enabled", true)) {
            int var5 = var1.getInt("resource-pack.self-host.port", 8164);
            String var6 = var1.getString("resource-pack.self-host.bind", "0.0.0.0");

            try {
               this.server = HttpServer.create(new InetSocketAddress(var6 != null && !var6.isBlank() ? var6 : "0.0.0.0", var5), 0);
               byte[] var7 = this.zip;
               this.server.createContext("/", var1x -> {
                  HttpExchange var2x = var1x;

                  try {
                     var1x.getResponseHeaders().add("Content-Type", "application/zip");
                     var1x.sendResponseHeaders(200, (long)var7.length);

                     try (OutputStream var3x = var1x.getResponseBody()) {
                        var3x.write(var7);
                     }
                  } catch (Throwable var9x) {
                     if (var1x != null) {
                        try {
                           var2x.close();
                        } catch (Throwable var6x) {
                           var9x.addSuppressed(var6x);
                        }
                     }

                     throw var9x;
                  }

                  if (var1x != null) {
                     var1x.close();
                  }
               });
               this.executor = Executors.newFixedThreadPool(2, var0 -> {
                  Thread var1x = new Thread(var0, "BlazeRoyale-Pack");
                  var1x.setDaemon(true);
                  return var1x;
               });
               this.server.setExecutor(this.executor);
               this.server.start();
            } catch (IOException var9) {
               this.plugin
                  .getLogger()
                  .warning(
                     "Could not host the resource pack on port "
                        + var5
                        + ": "
                        + var9.getMessage()
                        + ". Upload plugins/BlazeRoyale/BlazeRoyale-pack.zip somewhere and set resource-pack.url instead."
                  );
               this.server = null;
            }
         }
      }
   }

   public void install(@NotNull MapMeta var1) {
      try {
         MapFileStore.store(new File(this.plugin.getDataFolder(), "mapart"), var1);
      } catch (IOException var5) {
         this.plugin.getLogger().warning("Could not store the map art of " + var1.id() + ": " + var5.getMessage());
         return;
      }

      UUID var2 = this.activeId == null ? this.id : this.activeId;
      this.load();
      if (this.enabled) {
         if (this.itemsAdderActive) {
            this.plugin.getLogger().info("Map art for " + var1.id() + " is in the resource pack. ItemsAdder rebuilds its pack and sends it to the players.");
         } else {
            for (Player var4 : Bukkit.getOnlinePlayers()) {
               if (var2 != null) {
                  var4.removeResourcePacks(var2, new UUID[0]);
               }

               this.send(var4);
            }

            this.plugin
               .getLogger()
               .info(
                  "Map art for "
                     + var1.id()
                     + " is in the resource pack. If you host the pack yourself, upload plugins/BlazeRoyale/BlazeRoyale-pack.zip again."
               );
         }
      }
   }

   public void stop() {
      this.remote = null;
      if (this.server != null) {
         this.server.stop(0);
         this.server = null;
      }

      if (this.executor != null) {
         this.executor.shutdownNow();
         this.executor = null;
      }
   }

   public boolean enabled() {
      return this.enabled;
   }

   public boolean isItemsAdderAvailable() {
      return this.itemsAdderHook.isEnabled();
   }

   public boolean isServedByItemsAdder() {
      return this.itemsAdderActive;
   }

   @Nullable
   public String getPackUrl() {
      if (!this.itemsAdderActive && this.hash != null) {
         String var1 = this.m36();
         return var1 != null && !var1.isBlank() ? var1.trim() : null;
      } else {
         return null;
      }
   }

   public int getSelfHostPort() {
      return this.server == null ? -1 : this.server.getAddress().getPort();
   }

   public boolean useItemsAdder() throws IOException {
      boolean var1 = this.itemsAdderHook.disableTextEffects();
      UUID var2 = this.activeId == null ? this.id : this.activeId;
      this.plugin.config().set("resource-pack.provider", "itemsadder");
      this.plugin.saveConfigFile();
      this.load();
      if (this.itemsAdderActive && this.zip != null) {
         this.itemsAdderHook.export(this.zip);
         this.itemsAdderHook.zip();
         if (var2 != null) {
            for (Player var4 : Bukkit.getOnlinePlayers()) {
               var4.removeResourcePacks(var2, new UUID[0]);
            }
         }

         return var1;
      } else {
         throw new IOException("ItemsAdder is not running");
      }
   }

   public void usePlugin() throws IOException {
      boolean var1 = this.itemsAdderHook.remove();
      this.plugin.config().set("resource-pack.provider", "plugin");
      this.plugin.saveConfigFile();
      this.load();

      for (Player var3 : Bukkit.getOnlinePlayers()) {
         this.send(var3);
      }

      this.itemsAdderHook.zip();
   }

   private void m238() {
      if (this.itemsAdderHook.isTextEffectsEnabled()) {
         this.plugin
            .getLogger()
            .warning(
               "ItemsAdder text effects are on, so the royale map HUD cannot draw on 1.21.11 and 26.1 clients. Run /royale pack itemsadder to turn them off."
            );
      }

      try {
         if (!this.itemsAdderHook.export(this.zip)) {
            return;
         }
      } catch (IOException var2) {
         this.plugin.getLogger().warning("Could not copy the resource pack into ItemsAdder: " + var2.getMessage());
         return;
      }

      this.plugin.getLogger().info("Copied the resource pack into ItemsAdder, rebuilding the ItemsAdder pack.");
      this.itemsAdderHook.zip();
   }

   @Nullable
   public MapTile mapArt(@NotNull String var1) {
      return this.enabled ? this.mapArts.get(var1.toLowerCase(Locale.ROOT)) : null;
   }

   public boolean eventOnly() {
      if ("minigame".equalsIgnoreCase(this.plugin.config().getString("resource-pack.send-on", "join"))) {
         if (this.plugin.getMinigameService() != null && this.plugin.getMinigameService().enabled()) {
            return true;
         }
      }

      return false;
   }

   public boolean withoutPack(@NotNull Player var1) {
      return this.eventOnly() && !this.plugin.getMinigameService().participant(var1.getUniqueId());
   }

   public void remove(@NotNull Player var1) {
      UUID var2 = this.activeId == null ? this.id : this.activeId;
      if (var2 != null) {
         if (this.eventOnly()) {
            var1.removeResourcePacks(var2, new UUID[0]);
         }
      }
   }

   public void send(Player var1) {
      if (this.enabled && !this.itemsAdderActive && this.zip != null) {
         if (!BedrockCheck.bedrock(var1)) {
            if (!this.withoutPack(var1)) {
               String var2 = this.url(var1);
               if (var2 == null) {
                  return;
               }

               String var3 = this.hash;
               UUID var4 = this.id;
               String var5 = this.m36();
               CompletableFuture var6 = this.remote;
               if (var5 != null && !var5.isBlank() && var6 != null) {
                  String var7 = (String)var6.getNow(null);
                  if (var7 == null && !var6.isDone()) {
                     var6.thenRun(() -> Bukkit.getScheduler().runTask(this.plugin, () -> {
                           if (var1.isOnline()) {
                              this.send(var1);
                           }
                        }));
                     return;
                  }

                  if (var7 != null) {
                     var3 = var7;
                     var4 = UUID.nameUUIDFromBytes(("BlazeRoyale:" + var7).getBytes(StandardCharsets.UTF_8));
                  }
               }

               this.activeId = var4;

               ResourcePackInfo var10;
               try {
                  var10 = ResourcePackInfo.resourcePackInfo(var4, URI.create(var2), var3);
               } catch (IllegalArgumentException var9) {
                  this.plugin.getLogger().warning("Invalid resource pack url " + var2 + ": " + var9.getMessage());
                  return;
               }

               YamlConfiguration var8 = this.plugin.config();
               var1.sendResourcePacks(
                  (ResourcePackRequest)ResourcePackRequest.resourcePackRequest()
                     .packs(var10, new ResourcePackInfoLike[0])
                     .required(var8.getBoolean("resource-pack.required", true))
                     .replace(false)
                     .prompt(TextCodec.component(var8.getString("resource-pack.prompt", "")))
                     .build()
               );
               return;
            }
         }
      }
   }

   private void m169(@NotNull String var1) {
      CompletableFuture<String> var2 = new CompletableFuture<>();
      this.remote = var2;
      Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () -> {
         HttpResponse<byte[]> var4;
         try {
            HttpClient var3 = HttpClient.newBuilder().followRedirects(Redirect.NORMAL).connectTimeout(Duration.ofSeconds(10L)).build();
            var4 = var3.send(HttpRequest.newBuilder(URI.create(var1)).timeout(Duration.ofSeconds(60L)).GET().build(), BodyHandlers.ofByteArray());
            if (var4.statusCode() != 200) {
               this.plugin
                  .getLogger()
                  .warning("Could not download resource-pack.url, the host answered HTTP " + var4.statusCode() + ". Players will not get the pack.");
               var2.complete(null);
               return;
            }
         } catch (InterruptedException var6) {
            Thread.currentThread().interrupt();
            var2.complete(null);
            return;
         } catch (IllegalArgumentException | IOException var7) {
            this.plugin.getLogger().warning("Could not download resource-pack.url: " + var7.getMessage() + ". Players will not get the pack.");
            var2.complete(null);
            return;
         }

         try {
            String var5 = Sha1Util.sha1(var4.body());
            if (var5.equals(this.hash)) {
               this.plugin.getLogger().info("The pack at resource-pack.url matches the pack BlazeRoyale built.");
            } else {
               this.plugin
                  .getLogger()
                  .info("The pack at resource-pack.url is not the pack BlazeRoyale built, so players get the hosted file as it is.");
            }

            var2.complete(var5);
         } catch (RuntimeException var8) {
            this.plugin.getLogger().warning("Could not hash the downloaded pack: " + var8.getMessage() + ". Players will not get the pack.");
            var2.complete(null);
         }
      });
   }

   private String m36() {
      String var1 = this.plugin.config().getString("resource-pack.url", "");
      if (var1 != null) {
         if (var1.trim().equals("https://raw.githubusercontent.com/BlazeZStudio/BlazeRoyale-pack/main/BlazeRoyale-pack.zip")
            && !this.hash.equals(this.baseHash)) {
            return "";
         }
      }

      return var1;
   }

   private String url(Player var1) {
      YamlConfiguration var2 = this.plugin.config();
      String var3 = this.m36();
      if (var3 != null) {
         if (!var3.isBlank()) {
            return var3.trim();
         }
      }

      if (this.server == null) {
         return null;
      } else {
         String var4 = var2.getString("resource-pack.self-host.public-address", "");
         if (var4 == null || var4.isBlank()) {
            InetSocketAddress var5 = var1.getVirtualHost();
            var4 = var5 != null ? var5.getHostString() : Bukkit.getIp();
         }

         if (var4 == null || var4.isBlank()) {
            var4 = "localhost";
         }

         return "http://" + var4 + ":" + this.server.getAddress().getPort() + "/" + this.hash.substring(0, 12) + "/BlazeRoyale-pack.zip";
      }
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent var1) {
      Player var2 = var1.getPlayer();
      Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
         if (var2.isOnline()) {
            this.send(var2);
         }
      }, 10L);
   }

   private Map<String, int[]> m271(byte[] var1) {
      HashMap var2 = new HashMap();
      String var3 = "assets/royale/font/wordmark_";

      ZipEntry var5;
      try (ZipInputStream var4 = new ZipInputStream(new ByteArrayInputStream(var1))) {
         while ((var5 = var4.getNextEntry()) != null) {
            String var6 = var5.getName();
            if (var6.startsWith(var3) && var6.endsWith(".json")) {
               JsonObject var7 = JsonParser.parseString(new String(var4.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
               int var8 = 0;
               int var9 = 9;

               for (JsonElement var11 : var7.getAsJsonArray("providers")) {
                  JsonObject var12 = var11.getAsJsonObject();
                  if ("bitmap".equals(var12.get("type").getAsString())) {
                     var8++;
                     var9 = var12.get("height").getAsInt();
                  }
               }

               int var10002 = var3.length();
               int var13 = var6.length();
               var2.put(var6.substring(var10002, var13 + -6 + 1), new int[]{var8, var9});
            }
         }
      } catch (RuntimeException | IOException var16) {
         this.plugin.getLogger().warning("Could not read the wordmark from the resource pack: " + var16.getMessage());
      }

      return var2;
   }

   private void m313(@NotNull byte[] var1) {
      this.mapArts.clear();
      String var2 = "assets/royale/maps/";

      try {
         ZipInputStream var3 = new ZipInputStream(new ByteArrayInputStream(var1));

         while (true) {
            try {
               ZipEntry var4;
               if ((var4 = var3.getNextEntry()) == null) {
                  break;
               }

               String var5 = var4.getName();
               if (var5.startsWith(var2) && var5.endsWith(".json") && !var5.equals(var2 + "canvas.json")) {
                  JsonObject var6 = JsonParser.parseString(new String(var3.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
                  MapTile var7 = new MapTile(
                     var6.get("id").getAsString(),
                     var6.get("originX").getAsInt(),
                     var6.get("originZ").getAsInt(),
                     var6.get("blocksPerTexel").getAsDouble(),
                     var6.get("size").getAsInt(),
                     var6.get("grid").getAsInt(),
                     var6.get("tile").getAsInt(),
                     var6.get("char").getAsInt()
                  );
                  this.mapArts.put(var7.id().toLowerCase(Locale.ROOT), var7);
               }
            } catch (Throwable var9) {
               try {
                  var3.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }

               throw var9;
            }
         }

         var3.close();
      } catch (RuntimeException | IOException var10) {
         this.plugin.getLogger().warning("Could not read the map art from the resource pack: " + var10.getMessage());
      }
   }
}
