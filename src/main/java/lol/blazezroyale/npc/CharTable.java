package lol.blazezroyale.npc;

import lol.blazezroyale.core.GlyphAtlas;
import org.jetbrains.annotations.NotNull;

public final class CharTable {
   private CharTable() {
   }

   public static void put(char var0, @NotNull String... var1) {
      GlyphAtlas.GLYPHS.put(var0, var1);
   }
}
