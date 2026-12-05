package lol.blazezroyale.cosmetic;

import lol.blazezroyale.animation.TurnAngle;
import lol.blazezroyale.command.IntClamp;
import lol.blazezroyale.mapart.FontLayout;
import lol.blazezroyale.match.GlyphInt;
import lol.blazezroyale.match.MapTile;
import lol.blazezroyale.minigame.UnitsConvert;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent.Builder;
import org.jetbrains.annotations.NotNull;

public final class MinimapRenderer {
   private static final Key CANVAS_FONT = Key.key("royale", "hud_canvas");
   private final MapTile mapArt;
   private final Builder builder = Component.text();
   private int cursor;

   public MinimapRenderer(@NotNull MapTile var1) {
      this.mapArt = var1;
   }

   @NotNull
   public MinimapRenderer miniTiles(double var1, double var3) {
      double var5 = this.mapArt.texelX(var1);
      double var7 = this.mapArt.texelZ(var3);
      int var9 = this.mapArt.tile();
      int var10 = (int)Math.floor((var5 - 84.0) / (double)var9);
      int var11 = (int)Math.floor((var5 + 84.0) / (double)var9);
      int var12 = (int)Math.floor((var7 - 84.0) / (double)var9);
      int var13 = (int)Math.floor((var7 + 84.0) / (double)var9);
      Key var14 = Key.key("royale", "map_" + this.mapArt.id() + "_mini");
      int var15 = Math.max(0, var12);

      while (true) {
         int var20 = this.mapArt.grid();
         if (var15 > Math.min(var20 + -2 + 1, var13)) {
            return this;
         }

         StringBuilder var16 = new StringBuilder();
         int var17 = this.cursor;
         int var18 = Math.max(0, var10);

         while (true) {
            var20 = this.mapArt.grid();
            if (var18 > Math.min((var20 & -2) - (~var20 & 1), var11)) {
               if (!var16.isEmpty()) {
                  int var27 = (int)Math.round(((double)(var15 * var9) - var7) * 256.0);
                  var20 = 8388608;
                  var18 = (var20 | var27) + (var20 & var27);
                  this.builder.append(GlyphInt.glyph(var16.toString(), var14, var18));
                  this.cursor = var17;
               }

               var15++;
               break;
            }

            int var19 = UnitsConvert.units((double)(var18 * var9) - var5);
            StringBuilder var10000 = var16.append(FontLayout.spaces(var19 + ~var17 + 1));
            int var21 = var15 * this.mapArt.grid();
            var20 = this.mapArt.tileChar();
            var20 = (var20 ^ var21) + ((var20 & var21) << 1);
            var10000.append((char)((var20 ^ var18) + ((var20 & var18) << 1)));
            var17 = (var19 ^ 576) + ((var19 & 576) << 1);
            var18++;
         }
      }
   }

   @NotNull
   public MinimapRenderer miniZone(boolean var1, double var2, double var4, double var6, boolean var8, double var9, double var11) {
      double var13 = (var2 - var9) / this.mapArt.blocksPerTexel();
      double var15 = (var4 - var11) / this.mapArt.blocksPerTexel();
      double var17 = Math.max(1.0, var6 / this.mapArt.blocksPerTexel());
      int var19 = IntClamp.clamp((int)Math.round(Math.log(var17) / 0.004402), 0, 2047);
      int var20 = Math.floorMod((int)Math.round(Math.atan2(var15, var13) / (Math.PI * 2) * 4096.0), 4096);
      double var21 = Math.max(-400.0, Math.min(400.0, Math.hypot(var13, var15) - Math.exp((double)var19 * 0.004402)));
      int var10002 = UnitsConvert.units(var21);
      int var10003 = var20 << 12;
      int var24 = var19 << 1;
      int var23 = var10003;
      var10003 = var23 | var24;
      var24 = var8 ? 1 : 0;
      var23 = var10003;
      return this.m11(2, var10002, var23 | var24);
   }

   @NotNull
   public MinimapRenderer miniFrame() {
      return this.m11(6, 0, 0);
   }

   @NotNull
   public MinimapRenderer miniMate(double var1, double var3, float var5, int var6, double var7, double var9) {
      int var10004 = TurnAngle.turn(var5, 128) << 5;
      int var12 = var6 & 31;
      int var11 = var10004;
      return this.m103(4, var1, var3, (var11 & var12) + (var11 ^ var12), var7, var9);
   }

   @NotNull
   public MinimapRenderer miniDrop(double var1, double var3, double var5, double var7) {
      return this.m103(5, var1, var3, 0, var5, var7);
   }

   @NotNull
   public MinimapRenderer miniSelf(float var1) {
      return this.m11(3, 0, TurnAngle.turn(var1, 512) << 15);
   }

   @NotNull
   public MinimapRenderer tabTiles() {
      String var1 = FontLayout.spaces(-576);
      StringBuilder var2 = new StringBuilder(FontLayout.spaces(-this.cursor));

      for (int var3 = 0; var3 < this.mapArt.grid() * this.mapArt.grid(); var3++) {
         int var4 = this.mapArt.tileChar();
         var2.append((char)((var4 ^ var3) + ((var4 & var3) << 1))).append(var1);
      }

      this.builder.append(GlyphInt.glyph(var2.toString(), Key.key("royale", "map_" + this.mapArt.id() + "_tab"), 16777215));
      this.cursor = 0;
      return this;
   }

   @NotNull
   public MinimapRenderer tabZone(boolean var1, double var2, double var4, double var6, boolean var8) {
      int var9 = IntClamp.clamp((int)Math.round(var6 / this.mapArt.blocksPerTexel() / (double)this.mapArt.size() * 2048.0), 0, 2047);
      int var10004 = var9 << 1;
      int var11 = var8 ? 1 : 0;
      int var10 = var10004;
      return this.m10(12, var2, var4, var10 | var11);
   }

   @NotNull
   public MinimapRenderer tabRoute(double var1, double var3, double var5, double var7) {
      int var9 = Math.floorMod((int)Math.round(Math.atan2(var7, var5) / (Math.PI * 2) * 4096.0), 4096);
      return this.m10(13, var1, var3, var9);
   }

   @NotNull
   public MinimapRenderer tabFrame() {
      return this.m11(18, 0, 0);
   }

   @NotNull
   public MinimapRenderer tabSelf(double var1, double var3, float var5) {
      return this.m10(14, var1, var3, TurnAngle.turn(var5, 4096));
   }

   @NotNull
   public MinimapRenderer tabMate(double var1, double var3, float var5, int var6) {
      int var10004 = TurnAngle.turn(var5, 128) << 5;
      int var8 = var6 + 31 - (var6 | 31);
      int var7 = var10004;
      return this.m10(15, var1, var3, (var7 & var8) + (var7 ^ var8));
   }

   @NotNull
   public MinimapRenderer tabDrop(double var1, double var3) {
      return this.m10(16, var1, var3, 0);
   }

   @NotNull
   public MinimapRenderer tabDragon(double var1, double var3, float var5) {
      return this.m10(17, var1, var3, TurnAngle.turn(var5, 4096));
   }

   @NotNull
   public Component build() {
      if (this.cursor != 0) {
         this.builder.append(Component.text(FontLayout.spaces(-this.cursor)).font(CANVAS_FONT));
         this.cursor = 0;
      }

      return this.builder.build();
   }

   @NotNull
   private MinimapRenderer m103(int var1, double var2, double var4, int var6, double var7, double var9) {
      double var11 = Math.max(-1000.0, Math.min(1000.0, (var2 - var7) / this.mapArt.blocksPerTexel()));
      double var13 = Math.max(-1000.0, Math.min(1000.0, (var4 - var9) / this.mapArt.blocksPerTexel()));
      int var16 = (int)Math.round(var13 * 2.0);
      int var15 = IntClamp.clamp((var16 | 2048) + (var16 & 2048), 0, 4095);
      int var10002 = UnitsConvert.units(var11);
      var16 = var15 << 12;
      return this.m11(var1, var10002, var16 | var6);
   }

   @NotNull
   private MinimapRenderer m10(int var1, double var2, double var4, int var6) {
      double var7 = Math.max(0.0, Math.min(0.99998, this.mapArt.texelX(var2) / (double)this.mapArt.size()));
      double var9 = Math.max(0.0, Math.min(0.99998, this.mapArt.texelZ(var4) / (double)this.mapArt.size()));
      int var12 = (int)(var9 * 4096.0);
      int var11 = var12 + 4095 - (var12 | 4095);
      int var10002 = UnitsConvert.units(var7 * 256.0 - 128.0);
      int var10003 = var11 << 12;
      int var13 = var6 & 4095;
      var12 = var10003;
      return this.m11(var1, var10002, var12 | var13);
   }

   @NotNull
   private MinimapRenderer m11(int var1, int var2, int var3) {
      Builder var10000 = this.builder;
      int var5 = this.cursor;
      String var10001 = FontLayout.spaces(var2 + ~var5 + 1);
      char var4 = '\ue600';
      var10000.append(GlyphInt.glyph(var10001 + (char)((var4 | var1) + (var4 & var1)), CANVAS_FONT, var3));
      this.cursor = (var2 ^ 576) + ((var2 & 576) << 1);
      return this;
   }
}
