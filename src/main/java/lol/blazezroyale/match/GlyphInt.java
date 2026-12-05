package lol.blazezroyale.match;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.format.TextColor;
import org.jetbrains.annotations.NotNull;

public final class GlyphInt {
   private GlyphInt() {
   }

   @NotNull
   public static Component glyph(@NotNull String var0, @NotNull Key var1, int var2) {
      return ((TextComponent)((TextComponent)Component.text(var0).font(var1)).color(TextColor.color(var2 & 16777215))).shadowColor(ShadowColor.none());
   }
}
