package lol.blazezroyale.game;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.function.Consumer;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class MapScanner {
   private final RoyalePlugin royalePlugin;

   public MapScanner(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   public void scan(@NotNull World var1, @NotNull GameMap var2, @Nullable CommandSender var3, @NotNull Consumer<ChestScan> var4) {
      HashMap var5 = new HashMap();

      for (String var7 : this.royalePlugin.config().getStringList("chests.scan-blocks")) {
         String[] var8 = var7.split(":");
         Material var9 = ItemFactory.block(var8[0], null);
         if (var9 != null) {
            var5.put(var9, var8.length > 1 ? Math.max(0, Math.min(3, ItemFactory.parseInt(var8[1], 0))) : 0);
         }
      }

      int var16 = (int)Math.floor(var2.centerX() - (double)var2.radius()) >> 4;
      int var17 = (int)Math.floor(var2.centerX() + (double)var2.radius()) >> 4;
      int var18 = (int)Math.floor(var2.centerZ() - (double)var2.radius()) >> 4;
      int var19 = (int)Math.floor(var2.centerZ() + (double)var2.radius()) >> 4;
      ArrayDeque var10 = new ArrayDeque();

      for (int var11 = var16; var11 <= var17; var11++) {
         for (int var12 = var18; var12 <= var19; var12++) {
            var10.add(new int[]{var11, var12});
         }
      }

      int var20 = var10.size();
      if (var3 != null) {
         this.royalePlugin.messages().send(var3, "scan-started", "{chunks}", String.valueOf(var20), "{map}", var2.id());
      }

      int[] var21 = new int[]{0, 0, 0, var1.getMinHeight()};
      double var13 = (double)var2.radius() * (double)var2.radius();
      Runnable[] var15 = new Runnable[1];
      var15[0] = () -> {
         while (var21[2] < 8 && !var10.isEmpty()) {
            int[] var12x = (int[])var10.poll();
            int var13x = var21[2];
            var21[2] = (var13x ^ 1) + ((var13x & 1) << 1);
            var1.getChunkAtAsync(var12x[0], var12x[1], false)
               .whenComplete(
                  (var12xx, var13xx) -> {
                     if (var12xx != null) {
                        for (BlockState var17x : var12xx.getTileEntities()) {
                           Integer var18x = (Integer)var5.get(var17x.getType());
                           if (var18x != null) {
                              double var19x = (double)var17x.getX() + 0.5 - var2.centerX();
                              double var21x = (double)var17x.getZ() + 0.5 - var2.centerZ();
                              if (!(var19x * var19x + var21x * var21x > var13) && var2.chest(var17x.getX(), var17x.getY(), var17x.getZ()) == null) {
                                 var2.putChest(new ChestKey(var17x.getX(), var17x.getY(), var17x.getZ(), var18x));
                                 int var23 = var21[1];
                                 var21[1] = (var23 ^ 1) + ((var23 & 1) << 1);
                              }
                           }
                        }

                        for (byte var25 = 2; var25 < 16; var25 += 4) {
                           for (byte var26 = 2; var26 < 16; var26 += 4) {
                              int var10002 = var21[3];
                              int var27 = var12x[0] << 4;
                              int var10004 = (var27 ^ var25) + ((var27 & var25) << 1);
                              var27 = var12x[1] << 4;
                              var21[3] = Math.max(var10002, var1.getHighestBlockYAt(var10004, (var27 | var26) + (var27 & var26)));
                           }
                        }
                     }

                     int var29 = var21[0];
                     var21[0] = (var29 | 1) + (var29 & 1);
                     var29 = var21[2];
                     var21[2] = (var29 & -2) - (~var29 & 1);
                     if (var3 != null && var21[0] % Math.max(1, var20 / 10) == 0 && var21[0] < var20) {
                        this.royalePlugin
                           .messages()
                           .send(
                              var3, "scan-progress", "{done}", String.valueOf(var21[0]), "{chunks}", String.valueOf(var20), "{found}", String.valueOf(var21[1])
                           );
                     }

                     if (var21[0] >= var20) {
                        var4.accept(new ChestScan(var21[1], var21[3]));
                     } else {
                        Bukkit.getScheduler().runTask(this.royalePlugin, var15[0]);
                     }
                  }
               );
         }
      };
      var15[0].run();
   }
}
