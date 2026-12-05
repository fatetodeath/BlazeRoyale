package lol.blazezroyale.server;

import lol.blazezroyale.command.Branding;
import lol.blazezroyale.command.Glyph;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

public final class GlyphComponent {
   private GlyphComponent() {
   }

   public static Component render(Glyph var0, boolean var1) {
      if (var0 == null) {
         return Component.empty();
      } else if (Branding.pack) {
         return Component.text(var0.character()).style(Style.style().font(var0.font()).color(TextColor.color(16777215)).build());
      } else {
         Component var2 = Component.text(var0.fallback()).color(var0.color());
         return var2.decorate(TextDecoration.BOLD);
      }
   }
}
