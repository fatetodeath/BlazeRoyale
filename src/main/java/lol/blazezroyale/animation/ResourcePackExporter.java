package lol.blazezroyale.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import lol.blazez.royale.RoyalePlugin;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ResourcePackExporter implements Listener {
   private static final Pattern ENABLED_LINE = Pattern.compile("^(\\s+)enabled:\\s*true\\s*$");
   private final RoyalePlugin plugin;
   private boolean loaded;
   private boolean zipPending;
   private boolean zipScheduled;
   private boolean listening;

   public ResourcePackExporter(@NotNull RoyalePlugin var1) {
      this.plugin = var1;
   }

   public boolean isEnabled() {
      return this.m23() != null;
   }

   public boolean export(@NotNull byte[] var1) throws IOException {
      Plugin var2 = this.m23();
      if (var2 == null) {
         throw new IOException("ItemsAdder is not running");
      } else {
         Map var3 = this.m143(var1);
         HashSet var4 = new HashSet();

         for (String var6 : (java.util.Collection<String>) (var3.keySet())) {
            int var7 = var6.indexOf(47);
            if (var7 > 0) {
               var4.add(var6.substring(0, var7));
            }
         }

         Path var12 = new File(var2.getDataFolder(), "contents/blazeroyale/resourcepack").toPath().toAbsolutePath().normalize();
         Files.createDirectories(var12);
         HashSet var13 = new HashSet();

         for (Entry var9 : (java.util.Collection<Entry>) (var3.entrySet())) {
            Path var10 = var12.resolve((String)var9.getKey()).normalize();
            if (var10.startsWith(var12)) {
               byte[] var11 = ((String)var9.getKey()).equals("pack.mcmeta") ? this.m298((byte[])var9.getValue(), var4) : (byte[])var9.getValue();
               var13.add(var10);
               if (!Files.isRegularFile(var10) || !Arrays.equals(Files.readAllBytes(var10), var11)) {
                  Files.createDirectories(var10.getParent());
                  Files.write(var10, var11);
               }
            }
         }

         boolean var14 = this.m183(var12, var13);
         return true;
      }
   }

   public boolean remove() throws IOException {
      Plugin var1 = Bukkit.getPluginManager().getPlugin("ItemsAdder");
      if (var1 == null) {
         return false;
      } else {
         Path var2 = new File(var1.getDataFolder(), "contents/blazeroyale").toPath();
         if (!Files.exists(var2)) {
            return false;
         } else {
            List var3;
            try (Stream var4 = Files.walk(var2)) {
               var3 = var4.sorted(Comparator.reverseOrder()).toList();
            }

            for (Path var5 : (java.util.Collection<Path>) (var3)) {
               Files.delete(var5);
            }

            return true;
         }
      }
   }

   public boolean isTextEffectsEnabled() {
      File var1 = this.m76();
      return var1 != null && var1.isFile() ? YamlConfiguration.loadConfiguration(var1).getBoolean("text_effects.enabled", true) : false;
   }

   public boolean disableTextEffects() throws IOException {
      File var1 = this.m76();
      if (var1 != null && var1.isFile()) {
         String var2 = Files.readString(var1.toPath(), StandardCharsets.UTF_8);
         String var3 = var2.contains("\r\n") ? "\r\n" : "\n";
         String[] var4 = var2.split("\r?\n", -1);
         int var6 = -1;

         for (int var7 = 0; var7 < var4.length; var7++) {
            String var8 = var4[var7];
            String var9 = var8.trim();
            if (!var9.isEmpty()) {
               if (!var9.startsWith("#")) {
                  int var13 = var8.stripLeading().length();
                  int var12 = var8.length();
                  int var10 = var12 + ~var13 + 1;
                  if (var6 < 0) {
                     var6 = var10;
                  }

                  Matcher var11 = ENABLED_LINE.matcher(var8);
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public void register() {
      Plugin var1 = this.m23();
      if (var1 != null) {
         this.m97(var1);
      }
   }

   public void zip() {
      Plugin var1 = this.m23();
      if (var1 != null) {
         this.m97(var1);
         if (this.listening && !this.loaded) {
            this.zipPending = true;
         } else {
            this.m72();
         }
      }
   }

   private void m260() {
      this.loaded = true;
      if (this.zipPending) {
         this.zipPending = false;
         this.m72();
      }
   }

   private void m72() {
      if (!this.zipScheduled) {
         this.zipScheduled = true;
         Bukkit.getScheduler().runTask(this.plugin, () -> {
            this.zipScheduled = false;
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "iazip");
         });
      }
   }

   private void m97(@NotNull Plugin var1) {
      if (!this.listening) {
         try {
            Class var2 = Class.forName("dev.lone.itemsadder.api.Events.ItemsAdderLoadDataEvent", true, var1.getClass().getClassLoader())
               .asSubclass(Event.class);
            Bukkit.getPluginManager().registerEvent(var2, this, EventPriority.MONITOR, (var1x, var2x) -> this.m260(), this.plugin);
            this.listening = true;
            this.loaded = Bukkit.getCurrentTick() > 0;
         } catch (ClassCastException | ClassNotFoundException var3) {
            this.plugin.getLogger().warning("Could not wait for ItemsAdder to load, run /iazip once it is ready: " + var3.getMessage());
         }
      }
   }

   @NotNull
   private byte[] m298(@NotNull byte[] var1, @NotNull Set<String> var2) {
      try {
         JsonObject var3 = JsonParser.parseString(new String(var1, StandardCharsets.UTF_8)).getAsJsonObject();
         JsonObject var4 = var3.getAsJsonObject("overlays");
         if (var4 != null && var4.has("entries")) {
            JsonArray var5 = new JsonArray();

            for (JsonElement var7 : var4.getAsJsonArray("entries")) {
               JsonElement var8 = var7.getAsJsonObject().get("directory");
               if (var8 != null && var2.contains(var8.getAsString())) {
                  var5.add(var7);
               }
            }

            var4.add("entries", var5);
            return var3.toString().getBytes(StandardCharsets.UTF_8);
         } else {
            return var1;
         }
      } catch (RuntimeException var9) {
         this.plugin.getLogger().warning("Could not read the pack.mcmeta overlays: " + var9.getMessage());
         return var1;
      }
   }

   private boolean m183(@NotNull Path var1, @NotNull Set<Path> var2) throws IOException {
      List var3;
      try (Stream var4 = Files.walk(var1)) {
         var3 = var4.sorted(Comparator.reverseOrder()).toList();
      }

      boolean var14 = false;

      for (Path var6 : (java.util.Collection<Path>) (var3)) {
         if (!var6.equals(var1) && !var2.contains(var6)) {
            if (!Files.isDirectory(var6)) {
               Files.delete(var6);
               var14 = true;
            } else {
               label71:
               try (Stream var7 = Files.list(var6)) {
                  if (!var7.findAny().isPresent()) {
                     break label71;
                  }
                  continue;
               }

               Files.delete(var6);
            }
         }
      }

      return var14;
   }

   @NotNull
   private Map<String, byte[]> m143(@NotNull byte[] var1) throws IOException {
      LinkedHashMap var2 = new LinkedHashMap();

      ZipEntry var4;
      try (ZipInputStream var3 = new ZipInputStream(new ByteArrayInputStream(var1))) {
         while ((var4 = var3.getNextEntry()) != null) {
            if (!var4.isDirectory()) {
               var2.put(var4.getName(), var3.readAllBytes());
            }
         }
      }

      return var2;
   }

   @Nullable
   private File m76() {
      Plugin var1 = Bukkit.getPluginManager().getPlugin("ItemsAdder");
      return var1 == null ? null : new File(var1.getDataFolder(), "config.yml");
   }

   @Nullable
   private Plugin m23() {
      Plugin var1 = Bukkit.getPluginManager().getPlugin("ItemsAdder");
      if (var1 != null) {
         if (var1.isEnabled()) {
            return var1;
         }
      }

      return null;
   }
}
