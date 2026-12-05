package lol.blazezroyale.game;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.DoubleClamp;
import lol.blazezroyale.core.EdgeFalloff;
import lol.blazezroyale.core.GlyphAtlas;
import lol.blazezroyale.mapart.ImageShade;
import lol.blazezroyale.minigame.ImageBlur;
import lol.blazezroyale.npc.VoidChunkGenerator;
import lol.blazezroyale.van.HeapFill;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.World.Environment;
import org.bukkit.block.Biome;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public final class MapGenerator {
   public static final int GRID = 6;
   public static final int TILE = 192;
   public static final int SIZE = 1152;
   public final RoyalePlugin plugin;
   private final Map<String, int[]> blocks = new ConcurrentHashMap<>();
   private final Map<String, int[][]> biomes = new ConcurrentHashMap<>();
   private final Map<Material, int[]> materials = new ConcurrentHashMap<>();
   private final Map<Biome, int[][]> biomeTints = new ConcurrentHashMap<>();
   private boolean running;

   public MapGenerator(@NotNull RoyalePlugin var1) {
      this.plugin = var1;
      this.m314();
   }

   private void m314() {
      try (InputStream var1 = this.plugin.getResource("mapart/blocks.json")) {
         if (var1 != null) {
            for (Entry var3 : JsonParser.parseReader(new InputStreamReader(var1, StandardCharsets.UTF_8)).getAsJsonObject().entrySet()) {
               JsonArray var4 = ((JsonElement)var3.getValue()).getAsJsonArray();
               this.blocks
                  .put((String)var3.getKey(), new int[]{var4.get(0).getAsInt(), var4.get(1).getAsInt(), var4.get(2).getAsInt(), var4.get(3).getAsInt()});
            }
         }
      } catch (RuntimeException | IOException var12) {
         this.plugin.getLogger().warning("Could not read the map art block colors: " + var12.getMessage());
      }

      try (InputStream var13 = this.plugin.getResource("mapart/biomes.json")) {
         if (var13 != null) {
            for (Entry var15 : JsonParser.parseReader(new InputStreamReader(var13, StandardCharsets.UTF_8)).getAsJsonObject().entrySet()) {
               JsonArray var16 = ((JsonElement)var15.getValue()).getAsJsonArray();
               JsonArray var5 = var16.get(0).getAsJsonArray();
               JsonArray var6 = var16.get(1).getAsJsonArray();
               this.biomes
                  .put(
                     (String)var15.getKey(),
                     new int[][]{
                        {var5.get(0).getAsInt(), var5.get(1).getAsInt(), var5.get(2).getAsInt()},
                        {var6.get(0).getAsInt(), var6.get(1).getAsInt(), var6.get(2).getAsInt()}
                     }
                  );
            }
         }
      } catch (RuntimeException | IOException var10) {
         this.plugin.getLogger().warning("Could not read the map art biome colors: " + var10.getMessage());
      }
   }

   public void build(@NotNull GameMap var1, @NotNull CommandSender var2) {
      World var3 = Bukkit.getWorld(var1.world());
      if (var3 == null && new File(Bukkit.getWorldContainer(), var1.world()).isDirectory()) {
         var3 = new WorldCreator(var1.world()).createWorld();
      }

      if (var3 == null) {
         var2.sendMessage("The world of " + var1.id() + " is not loaded.");
      } else if (this.plugin.pack() != null && this.plugin.pack().enabled()) {
         var2.sendMessage("Building the map art of " + var1.id() + ", this takes a minute.");
         this.generate(var1, var3, var2x -> Bukkit.getScheduler().runTask(this.plugin, () -> var2.sendMessage(var2x)), var3x -> {
            this.plugin.pack().install(var3x);
            var2.sendMessage("Map art of " + var1.id() + " is ready. Players get the updated resource pack now.");
         });
      } else {
         var2.sendMessage("The resource pack is off, so there is no map art to build.");
      }
   }

   public void buildMissing() {
      if (this.plugin.pack() != null) {
         if (this.plugin.pack().enabled()) {
            if (this.plugin.config().getBoolean("map-art.auto-build", true)) {
               int var1 = this.plugin.config().getInt("map-art.auto-build-max-radius", 300);
               ArrayList var2 = new ArrayList();

               for (GameMap var4 : this.plugin.maps().all()) {
                  if (var4.radius() <= var1 && this.plugin.pack().mapArt(var4.id()) == null) {
                     var2.add(var4);
                  }
               }

               this.m49(var2);
               return;
            }
         }
      }
   }

   private void m49(@NotNull List<GameMap> var1) {
      if (!var1.isEmpty() && !this.running) {
         GameMap var2 = (GameMap)var1.remove(0);
         World var3 = Bukkit.getWorld(var2.world());
         boolean var4 = false;
         if (var3 == null && new File(Bukkit.getWorldContainer(), var2.world()).isDirectory()) {
            var3 = new WorldCreator(var2.world()).environment(Environment.NORMAL).generator(new VoidChunkGenerator()).createWorld();
            var4 = var3 != null;
         }

         if (var3 == null) {
            this.m49(var1);
         } else {
            World var5 = var3;
            boolean var6 = var4;
            this.plugin.getLogger().info("Building the map art of " + var2.id() + ".");
            this.generate(var2, var5, var0 -> {
            }, var5x -> {
               this.plugin.pack().install(var5x);
               this.plugin.getLogger().info("Map art of " + var2.id() + " is ready.");
               if (var5.getPlayers().isEmpty()) {
                  Bukkit.unloadWorld(var5, false);
               }

               this.m49(var1);
            });
         }
      }
   }

   public boolean running() {
      return this.running;
   }

   public void generate(@NotNull GameMap var1, @NotNull World var2, @NotNull Consumer<String> var3, @NotNull Consumer<MapMeta> var4) {
      if (this.running) {
         var3.accept("Map art is already being generated.");
      } else {
         this.running = true;
         double var5 = MapProjection.blocksPerTexel(var1);
         int var7 = (int)Math.round(1152.0 * var5);
         int var10000 = (int)Math.round(var1.centerX());
         int var12 = var7 / 2;
         int var11 = var10000;
         int var8 = Math.floorDiv(var11 + ~var12 + 1, 16) * 16;
         var10000 = (int)Math.round(var1.centerZ());
         var12 = var7 / 2;
         var11 = var10000;
         int var9 = Math.floorDiv(var11 - var12, 16) * 16;
         MapArtBuilder var10 = new MapArtBuilder(this, var2, var8, var9, var5, var3, var7x -> {
            BufferedImage var8x = this.m152(var7x, var5);
            BufferedImage var9x = this.m122(var8x, var1, var8, var9, var5, true);
            BufferedImage var10x = this.m122(var8x, var1, var8, var9, var5, false);
            JsonObject var11x = new JsonObject();
            var11x.addProperty("id", var1.id());
            var11x.addProperty("originX", var8);
            var11x.addProperty("originZ", var9);
            var11x.addProperty("blocksPerTexel", var5);
            var11x.addProperty("size", 1152);
            var11x.addProperty("centerX", var1.centerX());
            var11x.addProperty("centerZ", var1.centerZ());
            var11x.addProperty("radius", var1.radius());
            var11x.addProperty("shape", "circle");
            Bukkit.getScheduler().runTask(this.plugin, () -> {
               this.running = false;
               var4.accept(new MapMeta(var1.id(), var9x, var10x, var11x));
            });
         });
         var10.start();
      }
   }

   @NotNull
   public float[] color(@NotNull Material var1, @NotNull Biome var2) {
      int[] var3 = this.materials.computeIfAbsent(var1, var1x -> {
         int[] var2x = this.blocks.get(var1x.getKey().getKey());
         return var2x != null ? var2x : new int[]{128, 128, 128, 0};
      });
      float var4 = (float)var3[0];
      float var5 = (float)var3[1];
      float var6 = (float)var3[2];
      if (var3[3] != 0) {
         int[][] var7 = this.biomeTints.computeIfAbsent(var2, var1x -> {
            int[][] var2x = this.biomes.get(var1x.getKey().getKey());
            return var2x != null ? var2x : this.biomes.getOrDefault("plains", new int[][]{{145, 189, 89}, {119, 171, 47}});
         });
         int[] var8 = var7[var3[3] == 1 ? 0 : 1];
         var4 = var4 * (float)var8[0] / 255.0F;
         var5 = var5 * (float)var8[1] / 255.0F;
         var6 = var6 * (float)var8[2] / 255.0F;
      }

      return new float[]{var4, var5, var6};
   }

   @NotNull
   private BufferedImage m152(@NotNull FireworkSpec var1, double var2) {
      int var4 = 1327104;
      float[] var5 = new float[1327104];
      boolean[] var6 = new boolean[1327104];

      for (int var7 = 0; var7 < var4; var7++) {
         short var8 = var1.count[var7];
         if (var8 > 0) {
            var6[var7] = true;
            var1.red[var7] = var1.red[var7] / (float)var8;
            var1.green[var7] = var1.green[var7] / (float)var8;
            var1.blue[var7] = var1.blue[var7] / (float)var8;
            var5[var7] = var1.height[var7] / (float)var8;
         }
      }

      HeapFill.fillHeights(var5, var6);
      float[] var61 = ImageBlur.blur(var5, (float)Math.max(0.6, 0.8 / var2));
      float[] var62 = ImageBlur.blur(var5, (float)Math.min(16.0, 10.0 / var2));
      double var9 = Math.toRadians(315.0);
      double var11 = Math.toRadians(42.0);
      double var13 = Math.cos(var9) * Math.cos(var11);
      double var15 = Math.sin(var9) * Math.cos(var11);
      double var17 = Math.sin(var11);
      double var19 = 1.15 / var2;
      BufferedImage var21 = new BufferedImage(1152, 1152, 2);

      for (int var22 = 0; var22 < 1152; var22++) {
         for (int var23 = 0; var23 < 1152; var23++) {
            int var59 = var22 * 1152;
            int var24 = (var59 ^ var23) + ((var59 & var23) << 1);
            if (!var6[var24]) {
               var21.setRGB(var23, var22, -15000805);
            } else {
               int var10001 = var22 * 1152;
               int var60 = Math.min(1151, (var23 | 1) + (var23 & 1));
               var59 = var10001;
               float var25 = var61[(var59 ^ var60) + ((var59 & var60) << 1)];
               var10001 = var22 * 1152;
               var60 = Math.max(0, var23 + -2 + 1);
               var59 = var10001;
               float var26 = var61[(var59 | var60) + (var59 & var60)];
               var59 = Math.min(1151, (var22 | 1) + (var22 & 1)) * 1152;
               float var27 = var61[(var59 ^ var23) + ((var59 & var23) << 1)];
               var59 = Math.max(0, (var22 & -2) - (~var22 & 1)) * 1152;
               float var28 = var61[(var59 ^ var23) + ((var59 & var23) << 1)];
               double var29 = (double)(var25 - var26) / 2.0;
               double var31 = (double)(var27 - var28) / 2.0;
               double var33 = -var29 * var19;
               double var35 = -var31 * var19;
               double var37 = Math.sqrt(var33 * var33 + var35 * var35 + 1.0);
               double var39 = Math.max(0.0, Math.min(1.0, (var33 * var13 - var35 * var15 + var17) / var37));
               double var41 = Math.max(-1.0, Math.min(1.0, (double)(var5[var24] - var62[var24]) / 6.0));
               double var43 = (0.58 + 0.62 * var39) * (1.0 + 0.1 * var41) * EdgeFalloff.edge(var5, var23, var22, var2);
               double var45 = (double)var1.red[var24] * var43;
               double var47 = (double)var1.green[var24] * var43;
               double var49 = (double)var1.blue[var24] * var43;
               double var51 = (var45 + var47 + var49) / 3.0;
               var45 = var51 + (var45 - var51) * 1.18;
               var47 = var51 + (var47 - var51) * 1.18;
               var49 = var51 + (var49 - var51) * 1.18;
               var45 = DoubleClamp.clamp((var45 - 128.0) * 1.06 + 128.0 + 4.0);
               var47 = DoubleClamp.clamp((var47 - 128.0) * 1.06 + 128.0 + 4.0);
               var49 = DoubleClamp.clamp((var49 - 128.0) * 1.06 + 128.0 + 4.0);
               double var53 = 0.299 * var45 + 0.587 * var47 + 0.114 * var49;
               double var55 = var53 > 150.0 ? 150.0 + (var53 - 150.0) * 0.5 : var53;
               double var57 = var55 / Math.max(var53, 1.0);
               var45 *= var57;
               var47 *= var57;
               var49 *= var57;
               var51 = (var45 + var47 + var49) / 3.0;
               var45 = DoubleClamp.clamp(var51 + (var45 - var51) * 1.12);
               var47 = DoubleClamp.clamp(var51 + (var47 - var51) * 1.12);
               var49 = DoubleClamp.clamp(var51 + (var49 - var51) * 1.12);
               var60 = (int)var45 << 16;
               var59 = -16777216;
               int var10003 = (var59 & var60) + (var59 ^ var60);
               var60 = (int)var47 << 8;
               var59 = var10003;
               var10003 = var59 | var60;
               var60 = (int)var49;
               var59 = var10003;
               var21.setRGB(var23, var22, var59 | var60);
            }
         }
      }

      return var21;
   }

   @NotNull
   private BufferedImage m122(@NotNull BufferedImage var1, @NotNull GameMap var2, int var3, int var4, double var5, boolean var7) {
      BufferedImage var8 = new BufferedImage(1152, 1152, 2);
      double var9 = (var2.centerX() - (double)var3) / var5;
      double var11 = (var2.centerZ() - (double)var4) / var5;
      double var13 = (double)var2.radius() / var5;
      double var15 = 1.6;

      for (int var17 = 0; var17 < 1152; var17++) {
         for (int var18 = 0; var18 < 1152; var18++) {
            int var19 = var1.getRGB(var18, var17);
            int var30 = var19 >> 16;
            double var20 = (double)(var30 & 0xFF);
            var30 = var19 >> 8;
            double var22 = (double)(var30 & 0xFF);
            double var24 = (double)(var19 & 0xFF);
            double var26 = Math.hypot((double)var18 + 0.5 - var9, (double)var17 + 0.5 - var11);
            if (var26 > var13) {
               double var28 = (var20 + var22 + var24) / 3.0;
               var20 = (var20 * 0.35 + var28 * 0.65) * 0.42;
               var22 = (var22 * 0.35 + var28 * 0.65) * 0.42;
               var24 = (var24 * 0.35 + var28 * 0.65) * 0.42;
            }

            if (Math.abs(var26 - var13) <= var15) {
               var20 = var20 * 0.25 + 191.25;
               var22 = var22 * 0.25 + 191.25;
               var24 = var24 * 0.25 + 191.25;
            } else if (var26 > var13 + var15 && var26 <= var13 + var15 * 2.5) {
               var20 *= 0.55;
               var22 *= 0.55;
               var24 *= 0.55;
            }

            int var31 = (int)DoubleClamp.clamp(var20) << 16;
            var30 = -16777216;
            int var10003 = var30 | var31;
            var31 = (int)DoubleClamp.clamp(var22) << 8;
            var30 = var10003;
            var10003 = (var30 & var31) + (var30 ^ var31);
            var31 = (int)DoubleClamp.clamp(var24);
            var30 = var10003;
            var8.setRGB(var18, var17, (var30 & var31) + (var30 ^ var31));
         }
      }

      this.grid(var8);
      this.m180(var8, var2, var3, var4, var5, var7);
      return var8;
   }

   private void grid(@NotNull BufferedImage var1) {
      double var2 = 192.0;

      for (int var4 = 1; var4 < 6; var4++) {
         int var5 = (int)Math.round((double)var4 * var2);

         for (int var6 = 0; var6 < 1152; var6++) {
            ImageShade.shadeLine(var1, var5, var6);
            ImageShade.shadeLine(var1, var6, var5);
         }
      }

      for (int var11 = 0; var11 < 6; var11++) {
         double var12 = ((double)var11 + 0.5) * var2;
         byte var9 = 65;
         String var7 = String.valueOf((char)((var9 ^ var11) + ((var9 & var11) << 1)));
         String var8 = String.valueOf((var11 | 1) + (var11 & 1));
         GlyphAtlas.draw(var1, var7, (int)(var12 - (double)GlyphAtlas.width(var7, 3) / 2.0), 8, 3, -1251594, -15857130, 2);
         GlyphAtlas.draw(var1, var8, 10, (int)(var12 - (double)GlyphAtlas.height(3) / 2.0), 3, -1251594, -15857130, 2);
      }
   }

   private void m180(@NotNull BufferedImage var1, @NotNull GameMap var2, int var3, int var4, double var5, boolean var7) {
      byte var8 = 2;
      byte var9 = 12;
      byte var10 = 2;
      ArrayList var11 = new ArrayList();
      ArrayList var12 = new ArrayList<>(var2.pois());
      var12.sort(Comparator.comparingInt(Zone::radius).reversed());

      for (Zone var14 : (java.util.Collection<Zone>) (var12)) {
         double var15 = (var14.x() - (double)var3) / var5;
         double var17 = (var14.z() - (double)var4) / var5;
         String var19 = var14.name().toUpperCase(Locale.ROOT);
         int var20 = GlyphAtlas.width(var19, var8);
         int var21 = GlyphAtlas.height(var8);
         double[][] var22 = new double[][]{
            {var15 - (double)var20 / 2.0, var17 - (double)var21 / 2.0},
            {var15 - (double)var20 / 2.0, var17 - (double)var9 - (double)var21},
            {var15 - (double)var20 / 2.0, var17 + (double)var9},
            {var15 + (double)var9, var17 - (double)var21 / 2.0},
            {var15 - (double)var9 - (double)var20, var17 - (double)var21 / 2.0}
         };
         int[] var23 = null;

         for (double[] var27 : var22) {
            int[] var10000 = new int[4];
            int var32 = (int)var27[0];
            var10000[0] = (var32 & -4) - (~var32 & 3);
            var32 = (int)var27[1];
            var10000[1] = var32 + -4 + 1;
            var32 = (int)var27[0];
            var32 = (var32 | var20) + (var32 & var20);
            var10000[2] = (var32 ^ 3) + ((var32 & 3) << 1);
            var32 = (int)var27[1];
            var32 = (var32 ^ var21) + ((var32 & var21) << 1);
            var10000[3] = (var32 | 3) + (var32 & 3);
            int[] var28 = var10000;
            if (var28[0] >= 4 && var28[1] >= 4 && var28[2] <= 1148 && var28[3] <= 1148) {
               for (int[] var31 : (java.util.Collection<int[]>) (var11)) {
                  if (var28[0] < var31[2]) {
                     if (var28[2] > var31[0]) {
                        if (var28[1] < var31[3] && var28[3] > var31[1]) {
                           break;
                        }
                     }
                  }
               }
            }
         }

         if (var23 == null) {
            int[] var45 = new int[]{(int)var22[0][0], (int)var22[0][1], 0, 0, 0, 0};
            int var39 = (int)var22[0][0];
            var45[2] = (var39 & -4) - (~var39 & 3);
            var39 = (int)var22[0][1];
            var45[3] = var39 + -4 + 1;
            var39 = (int)var22[0][0];
            var39 = (var39 | var20) + (var39 & var20);
            var45[4] = (var39 | 3) + (var39 & 3);
            var39 = (int)var22[0][1];
            var39 = (var39 | var21) + (var39 & var21);
            var45[5] = (var39 ^ 3) + ((var39 & 3) << 1);
            var23 = var45;
         }

         var11.add(new int[]{var23[2], var23[3], var23[4], var23[5]});
         GlyphAtlas.draw(var1, var19, var23[0], var23[1], var8, -1, -15725546, var10);
      }
   }
}
