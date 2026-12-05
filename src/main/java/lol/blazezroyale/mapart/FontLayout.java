package lol.blazezroyale.mapart;

import lol.blazezroyale.match.GlyphTag;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.format.TextColor;
import org.jetbrains.annotations.NotNull;

public final class FontLayout {
   public static final int ANCHOR_RIGHT = 1;
   public static final int ANCHOR_LEFT = 2;
   public static final int PALETTE_WHITE = 240;
   public static final int PALETTE_GRAY = 241;
   public static final int PALETTE_DARK_GRAY = 242;
   public static final int PALETTE_RED = 243;
   public static final int PALETTE_GOLD = 244;
   public static final int PALETTE_GREEN = 245;
   public static final int PALETTE_PINK = 246;
   public static final int PALETTE_CYAN = 247;
   public static final int PALETTE_YELLOW = 248;
   public static final int PALETTE_BLACK = 249;
   public static final int ICON_TEAMMATE = 8;
   public static final int ICON_AIRDROP = 9;
   public static final int ICON_VAN = 10;
   public static final int ICON_POI = 11;
   public static final int ICON_ZONE = 12;
   public static final int TEAM_HEART = 0;
   public static final int TEAM_HALF_HEART = 1;
   public static final int TEAM_EMPTY_HEART = 2;
   public static final int TEAM_TOTEM = 3;
   public static final int TEAM_SKULL = 4;
   public static final int TEAM_CARD = 5;
   public static final int MAP_CELLS = 20;
   public static final int CELL_SIZE = 5;
   public static final int MAP_OFFSET = 6;
   public static final int FRAME_SIZE = 112;
   public static final int ICON_SIZE = 8;
   public static final int PANEL_WIDTH = 118;
   public static final int TEAM_LINES = 4;
   public static final int SPACE_UNITS = 64;
   public static final char LABEL_SWORD = '\ue002';
   public static final char LABEL_CLOCK = '\ue004';
   public static final char LABEL_ALIVE = '\ue005';
   private static final Key SPACE_FONT = Key.key("royale", "space");
   private static final Key FRAME_FONT = Key.key("royale", "hud_frame");
   private static final Key PANEL_FONT = Key.key("royale", "hud_panel");
   private static final int[] SPACE_STEPS = new int[]{256, 128, 64, 32, 16, 8, 4, 2, 1};
   private static final int[] FRACTION_STEPS = new int[]{32, 16, 8, 4, 2, 1};
   private static final char[] NEGATIVE_SPACES = new char[]{'\uf809', '\uf808', '\uf807', '\uf806', '\uf805', '\uf804', '\uf803', '\uf802', '\uf801'};
   private static final char[] POSITIVE_SPACES = new char[]{'\uf829', '\uf828', '\uf827', '\uf826', '\uf825', '\uf824', '\uf823', '\uf822', '\uf821'};
   private static final char[] NEGATIVE_FRACTIONS = new char[]{'\uf80a', '\uf80b', '\uf80c', '\uf80d', '\uf80e', '\uf80f'};
   private static final char[] POSITIVE_FRACTIONS = new char[]{'\uf82a', '\uf82b', '\uf82c', '\uf82d', '\uf82e', '\uf82f'};
   private static final int[] ASCII_ADVANCES = new int[]{
      4,
      2,
      4,
      6,
      6,
      6,
      6,
      2,
      4,
      4,
      4,
      6,
      2,
      6,
      2,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      2,
      2,
      5,
      6,
      5,
      6,
      7,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      4,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      4,
      6,
      4,
      6,
      6,
      3,
      6,
      6,
      6,
      6,
      6,
      5,
      6,
      6,
      2,
      6,
      5,
      3,
      6,
      6,
      6,
      6,
      6,
      6,
      6,
      4,
      6,
      6,
      6,
      6,
      6,
      6,
      4,
      2,
      4,
      7
   };

   private FontLayout() {
   }

   @NotNull
   public static TextColor code(int var0, int var1) {
      return TextColor.color(254, var0, Math.max(0, Math.min(255, var1)));
   }

   public static int palette(int var0) {
      int var4 = var0 >> 16;
      int var1 = var4 + 255 - (var4 | 0xFF);
      var4 = var0 >> 8;
      int var2 = var4 + 255 - (var4 | 0xFF);
      int var3 = var0 + 255 - (var0 | 0xFF);
      int var10000 = Math.round((float)var1 / 255.0F * 5.0F) * 40;
      int var5 = Math.round((float)var2 / 255.0F * 7.0F) * 5;
      var4 = var10000;
      var10000 = (var4 | var5) + (var4 & var5);
      var5 = Math.round((float)var3 / 255.0F * 4.0F);
      var4 = var10000;
      return (var4 ^ var5) + ((var4 & var5) << 1);
   }

   @NotNull
   public static Component space(int var0) {
      return Component.text(spaces(var0 * 64)).font(SPACE_FONT);
   }

   @NotNull
   public static String spaces(int var0) {
      char[] var1 = var0 > 0 ? POSITIVE_SPACES : NEGATIVE_SPACES;
      char[] var2 = var0 > 0 ? POSITIVE_FRACTIONS : NEGATIVE_FRACTIONS;
      int var3 = Math.abs(var0) / 64;
      int var4 = Math.abs(var0) % 64;
      StringBuilder var5 = new StringBuilder();

      for (int var6 = 0; var6 < SPACE_STEPS.length; var6++) {
         while (var3 >= SPACE_STEPS[var6]) {
            var5.append(var1[var6]);
            int var8 = SPACE_STEPS[var6];
            var3 = var3 + ~var8 + 1;
         }
      }

      for (int var9 = 0; var9 < FRACTION_STEPS.length; var9++) {
         if (var4 >= FRACTION_STEPS[var9]) {
            var5.append(var2[var9]);
            int var10 = FRACTION_STEPS[var9];
            var4 = var4 + ~var10 + 1;
         }
      }

      return var5.toString();
   }

   @NotNull
   public static Component frame() {
      return GlyphTag.glyph("\ue300", FRAME_FONT, code(1, 240));
   }

   @NotNull
   public static Component run(int var0, int var1, int var2) {
      int var4 = Math.max(1, Math.min(20, var1));
      int var3 = 58128;
      var3 = (var3 ^ var4) + ((var3 & var4) << 1);
      return GlyphTag.glyph(String.valueOf((char)(var3 + -2 + 1)), Key.key("royale", "hud_row_" + var0), code(1, var2));
   }

   @NotNull
   public static Component icon(int var0, int var1) {
      char var2 = '\ue330';
      return GlyphTag.glyph(
         String.valueOf((char)((var2 ^ var1) + ((var2 & var1) << 1))), Key.key("royale", "hud_icon_" + Math.max(0, Math.min(20, var0))), code(1, 240)
      );
   }

   @NotNull
   public static Component panel(int var0) {
      int var2 = Math.max(1, Math.min(4, var0));
      int var1 = 58208;
      var1 = (var1 | var2) + (var1 & var2);
      return GlyphTag.glyph(String.valueOf((char)(var1 + -2 + 1)), PANEL_FONT, code(2, 240));
   }

   @NotNull
   public static Component text(int var0, @NotNull String var1, int var2) {
      return GlyphTag.glyph(var1, Key.key("royale", "hud_text_" + var0), code(2, var2));
   }

   @NotNull
   public static Component label(int var0, @NotNull String var1, int var2) {
      return ((TextComponent)((TextComponent)Component.text(var1).font(Key.key("royale", "hud_label_" + var0))).color(code(1, var2)))
         .shadowColor(ShadowColor.shadowColor(code(1, 249), 255));
   }

   public static int labelIconWidth(char var0) {
      char var10001 = '\ue002';
      var10001 = '\ue004';
      return 10;
   }

   @NotNull
   public static Component teamIcon(int var0, int var1) {
      char var2 = '\ue350';
      return GlyphTag.glyph(String.valueOf((char)((var2 | var1) + (var2 & var1))), Key.key("royale", "hud_text_" + var0), code(2, 240));
   }

   public static int width(@NotNull String var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.length(); var2++) {
         char var3 = var0.charAt(var2);
         int var5 = var3 >= ' ' && var3 < 127 ? ASCII_ADVANCES[var3 - ' '] : 6;
         var1 = (var1 | var5) + (var1 & var5);
      }

      return var1;
   }

   @NotNull
   public static String fit(@NotNull String var0, int var1) {
      StringBuilder var2 = new StringBuilder();
      int var3 = 0;

      for (int var4 = 0; var4 < var0.length(); var4++) {
         char var5 = var0.charAt(var4);
         int var6 = var5 >= ' ' && var5 < 127 ? ASCII_ADVANCES[var5 + -33 + 1] : 6;
         if ((var3 ^ var6) + ((var3 & var6) << 1) > var1) {
            break;
         }

         var2.append(var5 >= ' ' && var5 < 127 ? var5 : '?');
         var3 = (var3 | var6) + (var3 & var6);
      }

      return var2.toString();
   }
}
