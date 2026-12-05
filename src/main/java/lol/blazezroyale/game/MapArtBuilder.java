package lol.blazezroyale.game;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import lol.blazezroyale.command.PlantCheck;
import lol.blazezroyale.van.WaterPlantCheck;
import org.bukkit.Bukkit;
import org.bukkit.ChunkSnapshot;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.jetbrains.annotations.NotNull;

public final class MapArtBuilder {
   private final World world;
   private final int originX;
   private final int originZ;
   private final int texelsPerBlock;
   private final int chunksWide;
   private final double blocksPerTexel;
   private final Consumer<String> progress;
   private final Consumer<FireworkSpec> done;
   private final FireworkSpec grid;
   private final ExecutorService executor;
   private final AtomicInteger pending;
   private final AtomicInteger finished;
   public int next;
   public int inFlight;
   public int total;
   public final MapGenerator this$0;

   public MapArtBuilder(
      MapGenerator this$0,
      @NotNull World world,
      int originX,
      int originZ,
      double blocksPerTexel,
      @NotNull Consumer<String> progress,
      @NotNull Consumer<FireworkSpec> done
   ) {
      this.this$0 = this$0;
      this.grid = new FireworkSpec(this$0);
      this.executor = Executors.newFixedThreadPool(2, runnable -> {
         Thread thread = new Thread(runnable, "BlazeRoyale-MapArt");
         thread.setDaemon(true);
         return thread;
      });
      this.pending = new AtomicInteger();
      this.finished = new AtomicInteger();
      this.world = world;
      this.originX = originX;
      this.originZ = originZ;
      this.blocksPerTexel = blocksPerTexel;
      this.progress = progress;
      this.done = done;
      this.texelsPerBlock = blocksPerTexel < 1.0 ? (int)Math.round(1.0 / blocksPerTexel) : 1;
      this.chunksWide = (int)Math.ceil(1152.0 * blocksPerTexel / 16.0);
   }

   public void start() {
      this.total = this.chunksWide * this.chunksWide;
      this.pending.set(this.total);
      this.progress.accept("Sampling " + this.total + " chunks for the map art.");
      this.m123();
   }

   public void m123() {
      while (this.inFlight < 12 && this.next < this.total) {
         int var4;
         int var10000 = var4 = this.next;
         this.next = (var4 ^ 1) + ((var4 & 1) << 1);
         int var1 = var10000;
         var10000 = this.originX >> 4;
         int var5 = var1 % this.chunksWide;
         var4 = var10000;
         int var2 = (var4 ^ var5) + ((var4 & var5) << 1);
         var10000 = this.originZ >> 4;
         var5 = var1 / this.chunksWide;
         var4 = var10000;
         int var3 = (var4 ^ var5) + ((var4 & var5) << 1);
         var4 = this.inFlight;
         this.inFlight = (var4 ^ 1) + ((var4 & 1) << 1);
         this.world.getChunkAtAsync(var2, var3, false).whenComplete((var3x, var4x) -> Bukkit.getScheduler().runTask(this.this$0.plugin, () -> {
               int var5x = this.inFlight;
               this.inFlight = (var5x & -2) - (~var5x & 1);
               if (var3x == null) {
                  this.m69();
               } else {
                  ChunkSnapshot var4xx = var3x.getChunkSnapshot(true, true, false);
                  this.executor.execute(() -> {
                     try {
                        this.m274(var4xx, var2, var3);
                     } catch (RuntimeException var5xx) {
                        this.this$0.plugin.getLogger().warning("Map art chunk failed: " + var5xx);
                     }

                     this.m69();
                  });
               }

               this.m123();
            }));
      }
   }

   public void m69() {
      int var1 = this.pending.decrementAndGet();
      int var2 = this.finished.incrementAndGet();
      int var10000 = var2 % 2000;
   }

   public void add(int var1, @NotNull float[] var2, int var3) {
      this.grid.red[var1] = this.grid.red[var1] + var2[0];
      this.grid.green[var1] = this.grid.green[var1] + var2[1];
      this.grid.blue[var1] = this.grid.blue[var1] + var2[2];
      this.grid.height[var1] = this.grid.height[var1] + (float)var3;
      short var4 = this.grid.count[var1];
      this.grid.count[var1] = (short)((var4 ^ 1) + ((var4 & 1) << 1));
   }

   public void m274(@NotNull ChunkSnapshot var1, int var2, int var3) {
      int var4 = this.world.getMinHeight();

      for (int var5 = 0; var5 < 16; var5++) {
         for (int var6 = 0; var6 < 16; var6++) {
            int var7 = var1.getHighestBlockYAt(var6, var5);
            if (var7 > var4) {
               Material var8 = var1.getBlockType(var6, var7, var5);
               if (!var8.isAir()) {
                  int var9 = var7;
                  Material var10 = var8;
                  if (WaterPlantCheck.isWaterPlant(var8)) {
                     var10 = Material.WATER;
                  } else if (PlantCheck.isPlant(var8)) {
                     while (var9 > var4 && PlantCheck.isPlant(var10)) {
                        var10 = var1.getBlockType(var6, --var9, var5);
                     }
                  }

                  Biome var12 = var1.getBiome(var6, Math.max(var4, var9), var5);
                  float[] var13 = this.this$0.color(var10, var12);
                  if (var10 == Material.WATER) {
                     int var14 = 0;
                     Material var15 = var10;
                     int var16 = var9;

                     while (var15 == Material.WATER && var14 < 24 && var16 > var4) {
                        var16--;
                        var14++;
                        var15 = var1.getBlockType(var6, var16, var5);
                        if (WaterPlantCheck.isWaterPlant(var15)) {
                           var15 = Material.WATER;
                        }
                     }

                     float[] var17 = this.this$0.color(var15, var12);
                     float var18 = Math.max(0.0F, 0.5F - (float)var14 * 0.08F);
                     float var19 = Math.max(0.5F, 1.0F - (float)var14 * 0.025F);

                     for (int var20 = 0; var20 < 3; var20++) {
                        var13[var20] = (var13[var20] * (1.0F - var18) + var17[var20] * var18) * var19;
                     }
                  } else {
                     float[] var23 = this.this$0.color(var8, var12);

                     for (int var25 = 0; var25 < 3; var25++) {
                        var13[var25] = var13[var25] * 0.72F + var23[var25] * 0.28F;
                     }
                  }

                  int var21 = var2 * 16;
                  int var10000 = (var21 | var6) + (var21 & var6);
                  int var22 = this.originX;
                  var21 = var10000;
                  int var24 = var21 + ~var22 + 1;
                  var21 = var3 * 16;
                  var10000 = (var21 ^ var5) + ((var21 & var5) << 1);
                  var22 = this.originZ;
                  var21 = var10000;
                  int var26 = var21 + ~var22 + 1;
                  if (this.blocksPerTexel >= 1.0) {
                     int var28 = (int)this.blocksPerTexel;
                     var10000 = var26 / var28 * 1152;
                     var22 = var24 / var28;
                     var21 = var10000;
                     int var30 = (var21 ^ var22) + ((var21 & var22) << 1);
                     this.add(var30, var13, var9);
                  } else {
                     for (int var27 = 0; var27 < this.texelsPerBlock; var27++) {
                        var21 = var26 * this.texelsPerBlock;
                        int var29 = (var21 ^ var27) + ((var21 & var27) << 1);
                        if (var29 >= 0 && var29 < 1152) {
                           for (int var31 = 0; var31 < this.texelsPerBlock; var31++) {
                              var21 = var24 * this.texelsPerBlock;
                              int var32 = (var21 ^ var31) + ((var21 & var31) << 1);
                              if (var32 >= 0) {
                                 if (var32 < 1152) {
                                    var21 = var29 * 1152;
                                    this.add((var21 ^ var32) + ((var21 & var32) << 1), var13, var9);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
