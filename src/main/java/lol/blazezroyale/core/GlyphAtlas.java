package lol.blazezroyale.core;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import lol.blazezroyale.animation.GlyphPainter;
import lol.blazezroyale.npc.CharTable;
import org.jetbrains.annotations.NotNull;

public final class GlyphAtlas {
   public static final int WIDTH = 5;
   public static final int HEIGHT = 7;
   public static final Map<Character, String[]> GLYPHS = new HashMap<>();

   private GlyphAtlas() {
   }

   public static int width(@NotNull String var0, int var1) {
      int var10000;
      if (var0.isEmpty()) {
         var10000 = 0;
      } else {
         int var2 = var0.length() * 6;
         var10000 = (var2 + -2 + 1) * var1;
      }

      return var10000;
   }

   public static int height(int var0) {
      return 7 * var0;
   }

   public static void draw(@NotNull BufferedImage var0, @NotNull String var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      String var8 = var1.toUpperCase(Locale.ROOT);
      if (var7 > 0) {
         for (int var9 = -var7; var9 <= var7; var9++) {
            for (int var10 = -var7; var10 <= var7; var10++) {
               int var10000 = var10 * var10;
               int var12 = var9 * var9;
               int var11 = var10000;
               var10000 = (var11 ^ var12) + ((var11 & var12) << 1);
               var11 = var7 * var7;
               if (var10000 <= (var11 ^ 1) + ((var11 & 1) << 1)) {
                  GlyphPainter.glyphs(var0, var8, (var2 ^ var10) + ((var2 & var10) << 1), (var3 ^ var9) + ((var3 & var9) << 1), var4, var6);
               }
            }
         }
      }

      GlyphPainter.glyphs(var0, var8, var2, var3, var4, var5);
   }

   static {
      CharTable.put('A', "01110", "10001", "10001", "11111", "10001", "10001", "10001");
      CharTable.put('B', "11110", "10001", "10001", "11110", "10001", "10001", "11110");
      CharTable.put('C', "01110", "10001", "10000", "10000", "10000", "10001", "01110");
      CharTable.put('D', "11110", "10001", "10001", "10001", "10001", "10001", "11110");
      CharTable.put('E', "11111", "10000", "10000", "11110", "10000", "10000", "11111");
      CharTable.put('F', "11111", "10000", "10000", "11110", "10000", "10000", "10000");
      CharTable.put('G', "01110", "10001", "10000", "10111", "10001", "10001", "01111");
      CharTable.put('H', "10001", "10001", "10001", "11111", "10001", "10001", "10001");
      CharTable.put('I', "01110", "00100", "00100", "00100", "00100", "00100", "01110");
      CharTable.put('J', "00111", "00010", "00010", "00010", "00010", "10010", "01100");
      CharTable.put('K', "10001", "10010", "10100", "11000", "10100", "10010", "10001");
      CharTable.put('L', "10000", "10000", "10000", "10000", "10000", "10000", "11111");
      CharTable.put('M', "10001", "11011", "10101", "10101", "10001", "10001", "10001");
      CharTable.put('N', "10001", "11001", "10101", "10011", "10001", "10001", "10001");
      CharTable.put('O', "01110", "10001", "10001", "10001", "10001", "10001", "01110");
      CharTable.put('P', "11110", "10001", "10001", "11110", "10000", "10000", "10000");
      CharTable.put('Q', "01110", "10001", "10001", "10001", "10101", "10010", "01101");
      CharTable.put('R', "11110", "10001", "10001", "11110", "10100", "10010", "10001");
      CharTable.put('S', "01111", "10000", "10000", "01110", "00001", "00001", "11110");
      CharTable.put('T', "11111", "00100", "00100", "00100", "00100", "00100", "00100");
      CharTable.put('U', "10001", "10001", "10001", "10001", "10001", "10001", "01110");
      CharTable.put('V', "10001", "10001", "10001", "10001", "10001", "01010", "00100");
      CharTable.put('W', "10001", "10001", "10001", "10101", "10101", "10101", "01010");
      CharTable.put('X', "10001", "10001", "01010", "00100", "01010", "10001", "10001");
      CharTable.put('Y', "10001", "10001", "01010", "00100", "00100", "00100", "00100");
      CharTable.put('Z', "11111", "00001", "00010", "00100", "01000", "10000", "11111");
      CharTable.put('0', "01110", "10001", "10011", "10101", "11001", "10001", "01110");
      CharTable.put('1', "00100", "01100", "00100", "00100", "00100", "00100", "01110");
      CharTable.put('2', "01110", "10001", "00001", "00010", "00100", "01000", "11111");
      CharTable.put('3', "11110", "00001", "00001", "01110", "00001", "00001", "11110");
      CharTable.put('4', "00010", "00110", "01010", "10010", "11111", "00010", "00010");
      CharTable.put('5', "11111", "10000", "11110", "00001", "00001", "10001", "01110");
      CharTable.put('6', "00110", "01000", "10000", "11110", "10001", "10001", "01110");
      CharTable.put('7', "11111", "00001", "00010", "00100", "01000", "01000", "01000");
      CharTable.put('8', "01110", "10001", "10001", "01110", "10001", "10001", "01110");
      CharTable.put('9', "01110", "10001", "10001", "01111", "00001", "00010", "01100");
      CharTable.put('-', "00000", "00000", "00000", "11111", "00000", "00000", "00000");
      CharTable.put('.', "00000", "00000", "00000", "00000", "00000", "00110", "00110");
      CharTable.put('\'', "00100", "00100", "01000", "00000", "00000", "00000", "00000");
      CharTable.put(':', "00000", "00110", "00110", "00000", "00110", "00110", "00000");
      CharTable.put('!', "00100", "00100", "00100", "00100", "00100", "00000", "00100");
   }
}
