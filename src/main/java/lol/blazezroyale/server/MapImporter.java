package lol.blazezroyale.server;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Set;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.game.MapScanner;
import lol.blazezroyale.mapart.MapFileOps;
import lol.blazezroyale.npc.VoidChunkGenerator;
import lol.blazezroyale.party.MapDefinition;
import lol.blazezroyale.party.MapSource;
import lol.blazezroyale.party.SchematicPaster;
import lol.blazezroyale.world.WorldManager;
import net.kyori.adventure.util.TriState;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.World.Environment;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class MapImporter {
   private final RoyalePlugin royalePlugin;
   private final MapScanner scanner;
   private volatile List<MapDefinition> cached = List.of();
   private volatile boolean refreshing;
   private volatile long refreshedAt;
   private boolean running;

   public MapImporter(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
      this.scanner = new MapScanner(var1);
   }

   public List<MapDefinition> cachedSources() {
      long var1 = System.currentTimeMillis();
      if (var1 - this.refreshedAt > 5000L && !this.refreshing) {
         this.refreshing = true;
         this.refreshedAt = var1;
         Bukkit.getScheduler().runTaskAsynchronously(this.royalePlugin, () -> {
            try {
               this.sources();
            } finally {
               this.refreshing = false;
            }
         });
      }

      return this.cached;
   }

   public boolean running() {
      return this.running;
   }

   @NotNull
   public File importFolder() {
      File var1 = new File(this.royalePlugin.getDataFolder(), "import");
      var1.mkdirs();
      return var1;
   }

   public boolean worldEditAvailable() {
      return Bukkit.getPluginManager().isPluginEnabled("FastAsyncWorldEdit") || Bukkit.getPluginManager().isPluginEnabled("WorldEdit");
   }

   @NotNull
   public List<MapDefinition> sources() {
      ArrayList<MapDefinition> var1 = new ArrayList<>();
      ArrayList<MapDefinition> var2 = new ArrayList<>();
      Set<String> var3 = new HashSet<>();
      File var4 = this.importFolder();
      File[] var5 = var4.listFiles();
      if (var5 != null) {
         for (File var9 : var5) {
            String var10 = var9.getName().toLowerCase(Locale.ROOT);
            if (var9.isDirectory() && !var9.getName().startsWith(".")) {
               File var30 = this.m27(var9);
               if (var30 != null && var3.add("w:" + var9.getName().toLowerCase(Locale.ROOT))) {
                  var1.add(this.m57(var9.getName(), var30));
               }
            } else if (var10.endsWith(".zip")) {
               File var11 = this.m210(var9);
               int var17 = var9.getName().length();
               String var12 = var9.getName().substring(0, var17 + -5 + 1);
               if (var11 != null && var3.add("w:" + var12.toLowerCase(Locale.ROOT))) {
                  var1.add(this.m57(var12, var11));
               }
            }
         }
      }

      File[] var18 = Bukkit.getWorldContainer().listFiles();
      if (var18 != null) {
         Set<String> var19 = new HashSet<>();

         for (GameMap var25 : this.royalePlugin.maps().all()) {
            var19.add(var25.world().toLowerCase(Locale.ROOT));
         }

         Location var22 = this.royalePlugin.lobby();
         if (var22 != null && var22.getWorld() != null) {
            var19.add(var22.getWorld().getName().toLowerCase(Locale.ROOT));
         }

         var19.add(this.royalePlugin.worlds().name().toLowerCase(Locale.ROOT));

         for (File var33 : var18) {
            String var13 = var33.getName().toLowerCase(Locale.ROOT);
            if (var33.isDirectory()
               && !var19.contains(var13)
               && Bukkit.getWorld(var33.getName()) == null
               && new File(var33, "level.dat").isFile()
               && var3.add("w:" + var13)) {
               var1.add(this.m57(var33.getName(), var33));
            }
         }
      }

      for (File var27 : List.of(
         var4,
         new File(this.royalePlugin.getDataFolder().getParentFile(), "FastAsyncWorldEdit" + File.separator + "schematics"),
         new File(this.royalePlugin.getDataFolder().getParentFile(), "WorldEdit" + File.separator + "schematics")
      )) {
         File[] var29 = var27.listFiles();
         if (var29 != null) {
            for (File var14 : var29) {
               String var15 = var14.getName().toLowerCase(Locale.ROOT);
               if (var14.isFile()) {
                  if (!var15.endsWith(".schem")) {
                     if (!var15.endsWith(".schematic")) {
                        continue;
                     }
                  }

                  String var16 = var14.getName().substring(0, var14.getName().lastIndexOf(46));
                  if (var3.add("s:" + var16.toLowerCase(Locale.ROOT))) {
                     var2.add(this.m202(var16, var14));
                  }
               }
            }
         }
      }

      var1.sort(Comparator.comparing(var0 -> var0.name().toLowerCase(Locale.ROOT)));
      var2.sort(Comparator.comparing(var0 -> var0.name().toLowerCase(Locale.ROOT)));
      ArrayList<MapDefinition> var24 = new ArrayList<>(var1);
      var24.addAll(var2);
      this.cached = var24;
      return var24;
   }

   @Nullable
   public MapDefinition find(@NotNull List<MapDefinition> var1, @NotNull String var2) {
      String var3 = var2.toLowerCase(Locale.ROOT);

      for (MapDefinition var5 : var1) {
         if (var5.id().equals(var3)) {
            return var5;
         }
      }

      return null;
   }

   public void importMap(@NotNull MapDefinition var1, @NotNull String var2, int var3, @NotNull CommandSender var4) {
      if (this.running) {
         this.royalePlugin.messages().send(var4, "map-import-busy");
      } else if (this.royalePlugin.maps().get(var2) != null) {
         this.royalePlugin.messages().send(var4, "map-exists", "{map}", var2);
      } else {
         String var5 = "royale_" + var2;
         File var6 = new File(this.royalePlugin.worlds().parentFolder(), var5);
         if (!var6.exists() && Bukkit.getWorld(var5) == null) {
            boolean var7 = var1.kind() == MapSource.SCHEMATIC;
            if (!this.worldEditAvailable()) {
               this.royalePlugin.messages().send(var4, "map-import-no-fawe");
            } else {
               int var8 = Math.max(16, var3);
               this.running = true;
               this.royalePlugin.messages().send(var4, "map-import-started", "{source}", var1.name(), "{map}", var2);
               this.m311(var1, var2, var5, var8, var4);
            }
         } else {
            this.royalePlugin.messages().send(var4, "map-import-world-exists", "{world}", var5);
         }
      }
   }

   private void m311(@NotNull MapDefinition var1, @NotNull String var2, @NotNull String var3, int var4, @NotNull CommandSender var5) {
      File var6 = new File(this.royalePlugin.worlds().parentFolder(), var3);

      World var7;
      try {
         var7 = this.m163(var3);
      } catch (Throwable var9) {
         this.m129(var5, var6, var9);
         return;
      }

      this.royalePlugin.messages().send(var5, "map-import-pasting", "{source}", var1.name());
      Bukkit.getScheduler().runTaskAsynchronously(this.royalePlugin, () -> {
         try {
            SchematicPaster.paste(var1.file(), var7, 64);
         } catch (Throwable var8) {
            Bukkit.getScheduler().runTask(this.royalePlugin, () -> {
               Bukkit.unloadWorld(var7, false);
               this.m129(var5, var6, var8);
            });
            return;
         }

         Bukkit.getScheduler().runTask(this.royalePlugin, () -> this.m261(var7, var2, 0.0, 0.0, var4, var5));
      });
   }

   private World m163(@NotNull String var1) {
      WorldCreator var2 = new WorldCreator(var1).environment(Environment.NORMAL).generator(new VoidChunkGenerator());

      try {
         var2.keepSpawnLoaded(TriState.FALSE);
      } catch (Throwable var4) {
      }

      World var3 = var2.createWorld();
      if (var3 == null) {
         throw new IllegalStateException("Paper refused to load the world.");
      } else {
         return var3;
      }
   }

   private void m261(@NotNull World var1, @NotNull String var2, double var3, double var5, int var7, @NotNull CommandSender var8) {
      WorldManager.prepare(var1);
      var1.setSpawnLocation((int)var3, 65, (int)var5);
      var1.save();
      GameMap var9 = new GameMap(var2, var1.getName(), var3, var5, var7);
      this.scanner
         .scan(
            var1,
            var9,
            var8,
            var5x -> {
               int var10 = var1.getMaxHeight();
               int var6 = var10 - 8;
               var10 = var5x.highest();
               var9.busHeight(Math.min(var6, Math.max(120, (var10 | 60) + (var10 & 60))));
               this.royalePlugin.maps().add(var9);
               var1.save();
               this.running = false;
               String var7x = var7 * 2 + " x " + var7 * 2;

               for (String var9x : this.royalePlugin
                  .messages()
                  .list(
                     "map-import-done",
                     "{map}",
                     var9.id(),
                     "{radius}",
                     String.valueOf(var7),
                     "{blocks}",
                     var7x,
                     "{chests}",
                     String.valueOf(var5x.chests()),
                     "{height}",
                     String.valueOf(var9.busHeight())
                  )) {
                  var8.sendMessage(var9x);
               }

               var8.sendMessage(TextFormat.mini(this.royalePlugin.config().getString("messages.map-import-next", ""), "{map}", var9.id()));
               this.royalePlugin.mapArt().build(var9, var8);
            }
         );
   }

   private void m129(@NotNull CommandSender var1, @NotNull File var2, @NotNull Throwable var3) {
      this.royalePlugin.getLogger().warning("Map import failed: " + var3);
      Bukkit.getScheduler().runTaskAsynchronously(this.royalePlugin, () -> {
         try {
            MapFileOps.delete(var2);
         } catch (IOException var2x) {
         }
      });
      this.running = false;
      this.royalePlugin.messages().send(var1, "map-import-failed", "{error}", String.valueOf(var3.getMessage()));
   }

   @Nullable
   private File m27(@NotNull File var1) {
      if (new File(var1, "level.dat").isFile()) {
         return var1;
      } else {
         File[] var2 = var1.listFiles();
         if (var2 == null) {
            return null;
         } else {
            for (File var6 : var2) {
               if (var6.isDirectory() && new File(var6, "level.dat").isFile()) {
                  return var6;
               }
            }

            return null;
         }
      }
   }

   @Nullable
   private File m210(@NotNull File var1) {
      File var2 = new File(this.importFolder(), ".unpacked" + File.separator + var1.getName());

      try {
         if (!var2.isDirectory() || var2.lastModified() < var1.lastModified()) {
            MapFileOps.delete(var2);
            var2.mkdirs();
            Path var3 = var2.toPath().toAbsolutePath().normalize();

            try (ZipFile var4 = new ZipFile(var1)) {
               for (ZipEntry var6 : Collections.list(var4.entries())) {
                  Path var7 = var3.resolve(var6.getName()).normalize();
                  if (var7.startsWith(var3)) {
                     if (var6.isDirectory()) {
                        Files.createDirectories(var7);
                     } else {
                        Files.createDirectories(var7.getParent());

                        try (InputStream var8 = var4.getInputStream(var6)) {
                           Files.copy(var8, var7, StandardCopyOption.REPLACE_EXISTING);
                        }
                     }
                  }
               }
            }

            var2.setLastModified(System.currentTimeMillis());
         }
      } catch (IOException var15) {
         this.royalePlugin.getLogger().warning("Could not unpack " + var1.getName() + ": " + var15.getMessage());
         return null;
      }

      return this.m27(var2) != null ? this.m27(var2) : this.m324(var2);
   }

   @Nullable
   private File m324(@NotNull File var1) {
      File[] var2 = var1.listFiles();
      if (var2 == null) {
         return null;
      } else {
         for (File var6 : var2) {
            if (var6.isDirectory()) {
               File var7 = this.m27(var6);
               if (var7 != null) {
                  return var7;
               }
            }
         }

         return null;
      }
   }

   @NotNull
   private MapDefinition m57(@NotNull String var1, @NotNull File var2) {
      double var3 = 0.0;
      double var5 = 0.0;
      double var7 = 0.0;
      try {
         Map var13 = JsonMapReader.child(JsonMapReader.read(new File(var2, "level.dat")), "Data");
         var3 = JsonMapReader.number(var13, "BorderSize", 0.0);
         var5 = JsonMapReader.number(var13, "BorderCenterX", 0.0);
         var7 = JsonMapReader.number(var13, "BorderCenterZ", 0.0);
         double var9 = JsonMapReader.number(var13, "SpawnX", 0.0);
         double var11 = JsonMapReader.number(var13, "SpawnZ", 0.0);
      } catch (IOException var28) {
      }

      int var29 = Integer.MAX_VALUE;
      int var14 = Integer.MIN_VALUE;
      int var15 = Integer.MAX_VALUE;
      int var16 = Integer.MIN_VALUE;
      File[] var17 = new File(var2, "region").listFiles();
      if (var17 != null) {
         for (File var21 : var17) {
            String[] var22 = var21.getName().split("\\.");
            if (var22.length == 4 && var22[3].equals("mca") && var21.length() > 8192L) {
               try {
                  int var23 = Integer.parseInt(var22[1]);
                  int var24 = Integer.parseInt(var22[2]);
                  var29 = Math.min(var29, var23);
                  var14 = Math.max(var14, var23);
                  var15 = Math.min(var15, var24);
                  var16 = Math.max(var16, var24);
               } catch (NumberFormatException var27) {
               }
            }
         }
      }

      boolean var30 = var29 <= var14;
      int var25 = var14 + ~var29 + 1;
      int var31 = ((var25 ^ 1) + ((var25 & 1) << 1)) * 512;
      var25 = var16 - var15;
      int var32 = ((var25 | 1) + (var25 & 1)) * 512;
      if (var3 >= 16.0) {
         if (var3 < 100000.0) {
            int var33 = (int)var3;
            return new MapDefinition(var1, MapSource.WORLD, var2, var33, var33, 0, var5, var7, Math.max(16, var33 / 2));
         }
      }

      var25 = (var29 ^ var14) + ((var29 & var14) << 1);
      double var10008 = (double)((var25 ^ 1) + ((var25 & 1) << 1)) * 256.0;
      var25 = (var15 ^ var16) + ((var15 & var16) << 1);
      return new MapDefinition(
         var1, MapSource.WORLD, var2, var31, var32, 0, var10008, (double)((var25 | 1) + (var25 & 1)) * 256.0, Math.max(16, Math.min(var31, var32) / 2)
      );
   }

   @NotNull
   private MapDefinition m202(@NotNull String var1, @NotNull File var2) {
      int var3 = 0;
      int var4 = 0;
      int var5 = 0;

      try {
         Map var6 = JsonMapReader.read(var2);
         Map var7 = var6.containsKey("Schematic") ? JsonMapReader.child(var6, "Schematic") : var6;
         int var8 = (int)JsonMapReader.number(var7, "Width", 0.0);
         var3 = var8 + 65535 - (var8 | 65535);
         var8 = (int)JsonMapReader.number(var7, "Height", 0.0);
         var4 = var8 & 65535;
         var8 = (int)JsonMapReader.number(var7, "Length", 0.0);
         var5 = var8 & 65535;
      } catch (IOException var9) {
      }

      return new MapDefinition(var1, MapSource.SCHEMATIC, var2, var3, var5, var4, 0.0, 0.0, var3 > 0 && var5 > 0 ? Math.max(16, Math.min(var3, var5) / 2) : 250);
   }
}
