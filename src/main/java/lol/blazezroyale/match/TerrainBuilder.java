package lol.blazezroyale.match;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.game.Zone;
import lol.blazezroyale.mapart.BorderPhase;
import lol.blazezroyale.mapart.BorderShrink;
import lol.blazezroyale.mapart.FontLayout;
import lol.blazezroyale.party.ComponentRow;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent.Builder;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.BlockVector;
import org.jetbrains.annotations.NotNull;

public final class TerrainBuilder {
   private final RoyalePlugin plugin;
   private final World world;
   private final GameMap map;
   private final int[] terrain = new int[16384];
   private final float[] heights = new float[16384];
   private final double minX;
   private final double minZ;
   private final double cell;
   private boolean ready;
   private boolean sampling;

   public TerrainBuilder(RoyalePlugin var1, World var2, GameMap var3) {
      this.plugin = var1;
      this.world = var2;
      this.map = var3;
      this.minX = var3.centerX() - (double)var3.radius();
      this.minZ = var3.centerZ() - (double)var3.radius();
      this.cell = (double)var3.radius() * 2.0 / 128.0;
      Arrays.fill(this.terrain, 3955240);
      this.m159(var3.preview());
   }

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   private void m159(String var1) {
      if (var1 != null && !var1.isBlank()) {
         byte[] var2;
         try {
            var2 = Base64.getDecoder().decode(var1);
            if (var2.length != 49152) {
               return;
            }
         } catch (IllegalArgumentException var7) {
            boolean var10001 = false;
            return;
         }

         try {
            for (int var3 = 0; var3 < this.terrain.length; var3++) {
               int var4 = var2[var3 * 3];
               int var10002 = var4 + 255 - (var4 | 0xFF) << 16;
               var4 = var3 * 3;
               int var9 = var2[(var4 ^ 1) + ((var4 & 1) << 1)];
               int var5 = (var9 & 0xFF) << 8;
               var9 = var10002;
               var10002 = var9 | var5;
               var9 = var3 * 3;
               int var12 = var2[(var9 | 2) + (var9 & 2)];
               var5 = var12 & 0xFF;
               var12 = var10002;
               this.terrain[var3] = (var12 & var5) + (var12 ^ var5);
            }

            this.ready = true;
         } catch (IllegalArgumentException var6) {
            boolean var15 = false;
         }
      }
   }

   public void prepare() {
      if (!this.ready && !this.sampling) {
         this.sampling = true;
         HashMap<Long, List<Integer>> var1 = new HashMap<>();

         for (int var2 = 0; var2 < this.terrain.length; var2++) {
            int var3 = (int)Math.floor(this.minX + ((double)(var2 % 128) + 0.5) * this.cell);
            int var4 = (int)Math.floor(this.minZ + ((double)(var2 / 128) + 0.5) * this.cell);
            var1.computeIfAbsent((long)(var3 >> 4) << 32 ^ (long)(var4 >> 4) & 4294967295L, var0 -> new ArrayList<>()).add(var2);
         }

         AtomicInteger var7 = new AtomicInteger(var1.size());
         ArrayList<Entry<Long, List<Integer>>> var8 = new ArrayList<>(var1.entrySet());
         int[] var9 = new int[]{0};
         int[] var5 = new int[]{0};
         Runnable[] var6 = new Runnable[1];
         var6[0] = () -> {
            while (var5[0] < 16 && var9[0] < var8.size()) {
               int var9x;
               int var10001 = var9x = var9[0];
               var9[0] = (var9x ^ 1) + ((var9x & 1) << 1);
               Entry<Long, List<Integer>> var6x = var8.get(var10001);
               int var7x = (int)((Long)var6x.getKey() >> 32);
               int var8x = (int)((Long)var6x.getKey()).longValue();
               var9x = var5[0];
               var5[0] = (var9x ^ 1) + ((var9x & 1) << 1);
               this.world.getChunkAtAsync(var7x, var8x, false).whenComplete((var5xx, var6xx) -> {
                  int var11 = var5[0];
                  var5[0] = var11 + -2 + 1;

                  for (int var8xx : var6x.getValue()) {
                     int var9xx = (int)Math.floor(this.minX + ((double)(var8xx % 128) + 0.5) * this.cell);
                     int var10x = (int)Math.floor(this.minZ + ((double)(var8xx / 128) + 0.5) * this.cell);
                     if (var5xx != null) {
                        this.terrain[var8xx] = this.m116(var9xx, var10x, var8xx);
                     } else {
                        this.terrain[var8xx] = 1776411;
                        this.heights[var8xx] = Float.NaN;
                     }
                  }

                  if (var7.decrementAndGet() == 0) {
                     this.m198();
                     this.ready = true;
                     this.sampling = false;
                     this.save();
                  } else {
                     Bukkit.getScheduler().runTask(this.plugin, var6[0]);
                  }
               });
            }
         };
         var6[0].run();
      }
   }

   private int m188(int var1, int var2) {
      return this.m116(var1, var2, -1);
   }

   private void height(int var1, float var2) {
      if (var1 >= 0) {
         this.heights[var1] = var2;
      }
   }

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   private int m116(int var1, int var2, int var3) {
      label66: {
         Block var4;
         try {
            var4 = this.world.getHighestBlockAt(var1, var2, HeightMap.WORLD_SURFACE);
            if (var4.getY() <= this.world.getMinHeight()) {
               this.height(var3, Float.NaN);
               return 1776411;
            }
         } catch (Throwable var20) {
            boolean var10001 = false;
            break label66;
         }

         int var5;
         try {
            var5 = var4.getBlockData().getMapColor().asRGB();
         } catch (Throwable var19) {
            boolean var29 = false;
            break label66;
         }

         try {
            if (var4.getType() == Material.WATER) {
               int var6 = 0;

               Block var7;
               for (var7 = var4; var7.getType() == Material.WATER && var6 < 14 && var7.getY() > this.world.getMinHeight(); var6++) {
                  var7 = var7.getRelative(0, -1, 0);
               }

               int var8 = var7.getBlockData().getMapColor().asRGB();
               double var9 = Math.max(0.0, 0.55 - (double)var6 * 0.05);
               double var11 = Math.max(0.55, 1.0 - (double)var6 * 0.035);
               int var16 = var5 >> 16;
               double var10000 = (double)(var16 + 255 - (var16 | 0xFF)) * (1.0 - var9);
               var16 = var8 >> 16;
               int var13 = (int)((var10000 + (double)(var16 + 255 - (var16 | 0xFF)) * var9) * var11);
               var16 = var5 >> 8;
               var10000 = (double)(var16 + 255 - (var16 | 0xFF)) * (1.0 - var9);
               var16 = var8 >> 8;
               int var14 = (int)((var10000 + (double)(var16 & 0xFF) * var9) * var11);
               int var15 = (int)(((double)(var5 + 255 - (var5 | 0xFF)) * (1.0 - var9) + (double)(var8 + 255 - (var8 | 0xFF)) * var9) * var11);
               this.height(var3, (float)var4.getY());
               int var28 = var13 << 16;
               int var17 = var14 << 8;
               var16 = var28;
               var16 |= var17;
               return var16 | var15;
            }
         } catch (Throwable var21) {
            boolean var30 = false;
            break label66;
         }

         try {
            this.height(var3, (float)var4.getY());
            return var5;
         } catch (Throwable var18) {
            boolean var31 = false;
         }
      }

      this.height(var3, Float.NaN);
      return 3955240;
   }

   private void m198() {
      int[] var1 = new int[this.terrain.length];

      for (int var2 = 0; var2 < 128; var2++) {
         for (int var3 = 0; var3 < 128; var3++) {
            int var20 = var2 * 128;
            int var4 = (var20 ^ var3) + ((var20 & var3) << 1);
            int var5 = this.terrain[var4];
            float var6 = this.heights[var4];
            if (Float.isNaN(var6)) {
               var1[var4] = var5;
            } else {
               float var7 = this.m35((var3 ^ 1) + ((var3 & 1) << 1), var2, var6);
               float var8 = this.m35(var3 + -2 + 1, var2, var6);
               float var9 = this.m35(var3, (var2 | 1) + (var2 & 1), var6);
               float var10 = this.m35(var3, (var2 & -2) - (~var2 & 1), var6);
               double var11 = (double)(var7 - var8) / (2.0 * this.cell);
               double var13 = (double)(var9 - var10) / (2.0 * this.cell);
               double var15 = 1.0 + 1.4 * (var11 + var13) * 0.7071;
               var15 = Math.max(0.74, Math.min(1.22, var15));
               var20 = var5 >> 16;
               int var17 = (int)Math.min(255.0, (double)(var20 & 0xFF) * var15);
               var20 = var5 >> 8;
               int var18 = (int)Math.min(255.0, (double)(var20 & 0xFF) * var15);
               int var19 = (int)Math.min(255.0, (double)(var5 + 255 - (var5 | 0xFF)) * var15);
               int var10002 = var17 << 16;
               int var21 = var18 << 8;
               var20 = var10002;
               var20 |= var21;
               var1[var4] = var20 | var19;
            }
         }
      }

      System.arraycopy(var1, 0, this.terrain, 0, this.terrain.length);
   }

   private float m35(int var1, int var2, float var3) {
      if (var1 >= 0 && var2 >= 0 && var1 < 128 && var2 < 128) {
         int var5 = var2 * 128;
         float var4 = this.heights[(var5 ^ var1) + ((var5 & var1) << 1)];
         return Float.isNaN(var4) ? var3 : var4;
      } else {
         return var3;
      }
   }

   public int smoothTerrain(double var1, double var3) {
      if (!this.ready) {
         return 3955240;
      } else {
         double var5 = (var1 - this.minX) / this.cell - 0.5;
         double var7 = (var3 - this.minZ) / this.cell - 0.5;
         int var9 = (int)Math.floor(var5);
         int var10 = (int)Math.floor(var7);
         double var11 = var5 - (double)var9;
         double var13 = var7 - (double)var10;
         int[] var15 = new int[]{
            this.m22(var9, var10),
            this.m22((var9 | 1) + (var9 & 1), var10),
            this.m22(var9, (var10 ^ 1) + ((var10 & 1) << 1)),
            this.m22((var9 ^ 1) + ((var9 & 1) << 1), (var10 | 1) + (var10 & 1))
         };
         int var16 = 0;

         for (byte var17 = 16; var17 >= 0; var17 -= 8) {
            int var22 = var15[0] >> var17;
            double var10000 = (double)(var22 & 0xFF) * (1.0 - var11);
            var22 = var15[1] >> var17;
            double var18 = var10000 + (double)(var22 & 0xFF) * var11;
            var22 = var15[2] >> var17;
            var10000 = (double)(var22 & 0xFF) * (1.0 - var11);
            var22 = var15[3] >> var17;
            double var20 = var10000 + (double)(var22 & 0xFF) * var11;
            var22 = (int)Math.round(var18 * (1.0 - var13) + var20 * var13);
            int var23 = var22 + 255 - (var22 | 0xFF) << var17;
            var16 = (var16 & var23) + (var16 ^ var23);
         }

         return var16;
      }
   }

   private int m22(int var1, int var2) {
      int[] var10000 = this.terrain;
      int var10001 = Math.max(0, Math.min(127, var2)) * 128;
      int var4 = Math.max(0, Math.min(127, var1));
      int var3 = var10001;
      return var10000[(var3 ^ var4) + ((var3 & var4) << 1)];
   }

   private void save() {
      byte[] var1 = new byte[this.terrain.length * 3];

      for (int var2 = 0; var2 < this.terrain.length; var2++) {
         var1[var2 * 3] = (byte)(this.terrain[var2] >> 16);
         int var3 = var2 * 3;
         var1[(var3 ^ 1) + ((var3 & 1) << 1)] = (byte)(this.terrain[var2] >> 8);
         var3 = var2 * 3;
         var1[(var3 | 2) + (var3 & 2)] = (byte)this.terrain[var2];
      }

      GameMap var4 = this.plugin.maps().get(this.map.id());
      if (var4 != null && var4.centerX() == this.map.centerX() && var4.centerZ() == this.map.centerZ() && var4.radius() == this.map.radius()) {
         var4.preview(Base64.getEncoder().encodeToString(var1));
         this.plugin.maps().save();
      }
   }

   public int coarseTerrain(double var1, double var3) {
      return this.ready ? this.m77(var1, var3) : 3955240;
   }

   private int m77(double var1, double var3) {
      int var5 = (int)Math.floor((var1 - this.minX) / this.cell);
      int var6 = (int)Math.floor((var3 - this.minZ) / this.cell);
      if (var5 >= 0 && var6 >= 0 && var5 < 128 && var6 < 128) {
         int var7 = var6 * 128;
         return this.terrain[(var7 ^ var5) + ((var7 & var5) << 1)];
      } else {
         return 1776411;
      }
   }

   private int m185(double var1, double var3) {
      int var5 = (int)Math.floor(var1);
      int var6 = (int)Math.floor(var3);
      return this.world.isChunkLoaded(var5 >> 4, var6 >> 4) ? this.m188(var5, var6) : this.m77(var1, var3);
   }

   public List<Component> tab(Player var1, Match var2, int var3) {
      double var4 = (double)this.map.radius() * 2.0 / (double)var3;
      double var6 = this.map.centerX() - (double)this.map.radius();
      double var8 = this.map.centerZ() - (double)this.map.radius();
      List var10 = this.m82(var1, var2, var3, var3, var6, var8, var4, false);
      return this.m256(var10, var3, var6, var8, var4);
   }

   @NotNull
   private List<Component> m256(@NotNull List<Component> var1, int var2, double var3, double var5, double var7) {
      int var9 = var2 * 9;
      HashMap var10 = new HashMap();
      HashMap var11 = new HashMap();

      for (Zone var13 : this.map.pois()) {
         int var14 = (int)Math.floor((var13.x() - var3) / var7);
         int var15 = (int)Math.floor((var13.z() - var5) / var7);
         if (var14 >= 0 && var14 < var2 && var15 >= 0 && var15 < var2) {
            String var16 = FontLayout.fit(var13.name(), var9);
            int var17 = FontLayout.width(var16);
            int var18 = var15 > 0 ? var15 + -2 + 1 : var15;
            int var10001 = var9 - var17;
            int var23 = var14 * 9;
            int var10002 = (var23 ^ 4) + ((var23 & 4) << 1);
            int var24 = var17 / 2;
            var23 = var10002;
            int var19 = Math.max(0, Math.min(var10001, var23 - var24));

            for (int[] var22 : (java.util.Collection<int[]>) (var10.getOrDefault(var18, List.of()))) {
               var10001 = var22[0];
               var24 = var22[1];
               var23 = var10001;
               var23 = (var23 | var24) + (var23 & var24);
               if (var19 < (var23 | 2) + (var23 & 2)) {
                  int var10000 = var22[0];
                  var23 = (var19 ^ var17) + ((var19 & var17) << 1);
                  if (var10000 < (var23 ^ 2) + ((var23 & 2) << 1)) {
                     break;
                  }
               }
            }
         }
      }

      ArrayList var25 = new ArrayList(var1);

      for (Entry var27 : (java.util.Collection<Entry>) (var10.entrySet())) {
         int var28 = (Integer)var27.getKey();
         if (var28 >= 0 && var28 < var25.size()) {
            Builder var29 = (Builder)Component.text().append((Component)var25.get(var28));
            int var30 = var9;
            List var31 = (List)var27.getValue();
            List var32 = (List)var11.get(var28);

            for (int var20 = 0; var20 < var31.size(); var20++) {
               int[] var33 = (int[])var31.get(var20);
               int var38 = var33[0];
               var29.append(FontLayout.space(var38 + ~var30 + 1));
               var29.append(Component.text((String)var32.get(var20), TextColor.color(16777215)));
               int var42 = var33[0];
               int var41 = var33[1];
               var38 = var42;
               var30 = (var38 | var41) + (var38 & var41);
            }

            var29.append(FontLayout.space(var9 + ~var30 + 1));
            var25.set(var28, var29.build());
         }
      }

      return var25;
   }

   public List<Component> mini(Player var1, Match var2, int var3, int var4, double var5) {
      Location var7 = var1.getLocation();
      double var8 = var7.getX() - (double)var3 * var5 / 2.0;
      double var10 = var7.getZ() - (double)var4 * var5 / 2.0;
      return this.m82(var1, var2, var3, var4, var8, var10, var5, true);
   }

   private List<Component> m82(Player var1, Match var2, int var3, int var4, double var5, double var7, double var9, boolean var11) {
      BorderShrink var12 = var2.zone();
      MatchPlayer var13 = var2.player(var1.getUniqueId());
      ArrayList var14 = new ArrayList();
      if (var13 != null && var13.team() != null) {
         for (MatchPlayer var16 : var13.team().members()) {
            if (var16.alive() && var16 != var13) {
               Player var17 = Bukkit.getPlayer(var16.uuid());
               if (var17 != null && var17.getWorld().equals(this.world)) {
                  var14.add(new double[]{var17.getLocation().getX(), var17.getLocation().getZ()});
               }
            }
         }
      }

      ArrayList var33 = new ArrayList();
      if (var2.reboots().active()) {
         for (BlockVector var36 : this.map.vans()) {
            var33.add(new double[]{var36.getX() + 0.5, var36.getZ() + 0.5});
         }
      }

      List var35 = var2.chests().airdrops();
      double var37 = var9 * 0.75;
      boolean var19 = var12.stage() == BorderPhase.WAIT;
      ArrayList var20 = new ArrayList(var4);

      for (int var21 = 0; var21 < var4; var21++) {
         int[] var22 = new int[var3];

         for (int var23 = 0; var23 < var3; var23++) {
            double var24 = var5 + ((double)var23 + 0.5) * var9;
            double var26 = var7 + ((double)var21 + 0.5) * var9;
            double var29 = Math.hypot(var24 - this.map.centerX(), var26 - this.map.centerZ());
            int var28;
            if (var29 > (double)this.map.radius()) {
               var28 = 1776411;
            } else {
               var28 = this.m185(var24, var26);
               double var31 = Math.hypot(var24 - var12.x(), var26 - var12.z());
               if (var31 > var12.radius()) {
                  var28 = ColorMix.blend(var28, 6953882, 0.6);
               }

               if (Math.abs(var31 - var12.radius()) <= var37) {
                  var28 = 13992191;
               } else if (Math.abs(Math.hypot(var24 - var12.targetX(), var26 - var12.targetZ()) - var12.targetRadius()) <= var37) {
                  var28 = 16777215;
               }
            }

            for (double[] var32 : (java.util.Collection<double[]>) (var33)) {
               if (Math.abs(var32[0] - var24) <= var9 / 2.0 && Math.abs(var32[1] - var26) <= var9 / 2.0) {
                  var28 = 49663;
               }
            }

            for (int[] var42 : (java.util.Collection<int[]>) (var35)) {
               if (Math.abs((double)var42[0] + 0.5 - var24) <= var9 / 2.0) {
                  if (Math.abs((double)var42[1] + 0.5 - var26) <= var9 / 2.0) {
                     var28 = 16755200;
                  }
               }
            }

            for (double[] var43 : (java.util.Collection<double[]>) (var14)) {
               if (Math.abs(var43[0] - var24) <= var9 / 2.0 && Math.abs(var43[1] - var26) <= var9 / 2.0) {
                  var28 = 5635925;
               }
            }

            Location var41 = var1.getLocation();
            if (Math.abs(var41.getX() - var24) <= var9 / 2.0 && Math.abs(var41.getZ() - var26) <= var9 / 2.0) {
               var28 = 16777045;
            }

            var22[var23] = var28;
         }

         var20.add(ComponentRow.row(var22));
      }

      return var20;
   }

   public boolean ready() {
      return this.ready;
   }
}
