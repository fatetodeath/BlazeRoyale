package lol.blazezroyale.match;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.game.Zone;
import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapView;
import org.bukkit.map.MinecraftFont;
import org.jetbrains.annotations.NotNull;

public final class MapRenderer extends org.bukkit.map.MapRenderer {
   public final int col;
   public final int row;
   public final Map<UUID, Integer> drawn;
   public final MapPicker this$0;

   public MapRenderer(MapPicker var1, int var2, int var3) {
      super(true);
      this.this$0 = var1;
      this.drawn = new HashMap<>();
      this.col = var2;
      this.row = var3;
   }

   public void render(@NotNull MapView var1, @NotNull MapCanvas var2, @NotNull Player var3) {
      GameMap var4 = this.this$0.shown;
      if (var4 != null) {
         int var10000 = this.this$0.generation * 4096;
         int var21 = this.this$0.versions.getOrDefault(var3.getUniqueId(), 0);
         int var20 = var10000;
         int var5 = (var20 | var21) + (var20 & var21);
         Integer var6 = this.drawn.get(var3.getUniqueId());
         if (var6 == null || var6 != var5) {
            this.drawn.put(var3.getUniqueId(), var5);
            int var7 = this.this$0.size * 128;
            byte[] var8 = this.this$0.cells;
            if (var8.length == var7 * var7) {
               for (int var9 = 0; var9 < 128; var9++) {
                  var20 = this.row * 128;
                  int var10 = (var20 | var9) + (var20 & var9);

                  for (int var11 = 0; var11 < 128; var11++) {
                     int var10004 = var10 * var7;
                     var21 = this.col * 128;
                     var20 = var10004;
                     var20 = (var20 ^ var21) + ((var20 & var21) << 1);
                     var2.setPixel(var11, var9, var8[(var20 | var11) + (var20 & var11)]);
                  }
               }

               double var22 = (double)var4.radius() * 2.0;
               double var23 = var4.centerX() - (double)var4.radius();
               double var13 = var4.centerZ() - (double)var4.radius();

               for (Zone var16 : var4.pois()) {
                  var10000 = (int)((var16.x() - var23) / var22 * (double)var7);
                  var21 = this.col * 128;
                  var20 = var10000;
                  int var17 = var20 + ~var21 + 1;
                  var10000 = (int)((var16.z() - var13) / var22 * (double)var7);
                  var21 = this.row * 128;
                  var20 = var10000;
                  int var18 = var20 + ~var21 + 1;
                  this.m31(var2, var17, var18, 1, this.this$0.white);
                  String var19 = "§" + this.this$0.white + ";" + var16.name();
                  var21 = MinecraftFont.Font.getWidth(var16.name()) / 2;
                  var2.drawText(var17 + ~var21 + 1, (var18 ^ 3) + ((var18 & 3) << 1), MinecraftFont.Font, var19);
               }

               double[] var24 = this.this$0.picks.get(var3.getUniqueId());
               if (var24 != null) {
                  var10000 = (int)((var24[0] - var23) / var22 * (double)var7);
                  var21 = this.col * 128;
                  var20 = var10000;
                  int var25 = var20 + ~var21 + 1;
                  var10000 = (int)((var24[1] - var13) / var22 * (double)var7);
                  var21 = this.row * 128;
                  var20 = var10000;
                  int var26 = var20 + ~var21 + 1;

                  for (int var27 = -5; var27 <= 5; var27++) {
                     this.m31(var2, (var25 | var27) + (var25 & var27), var26, 0, this.this$0.red);
                     this.m31(var2, var25, (var26 | var27) + (var26 & var27), 0, this.this$0.red);
                  }

                  this.m31(var2, var25, var26, 1, this.this$0.white);
               }
            }
         }
      }
   }

   public void m31(MapCanvas var1, int var2, int var3, int var4, byte var5) {
      for (int var6 = -var4; var6 <= var4; var6++) {
         for (int var7 = -var4; var7 <= var4; var7++) {
            int var8 = (var2 | var7) + (var2 & var7);
            int var9 = (var3 | var6) + (var3 & var6);
            if (var8 >= 0 && var9 >= 0) {
               if (var8 < 128) {
                  if (var9 < 128) {
                     var1.setPixel(var8, var9, var5);
                  }
               }
            }
         }
      }
   }
}
