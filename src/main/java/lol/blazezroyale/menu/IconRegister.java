package lol.blazezroyale.menu;

import lol.blazezroyale.command.Branding;
import lol.blazezroyale.command.Glyph;
import net.kyori.adventure.text.format.TextColor;

public final class IconRegister {
   private IconRegister() {
   }

   public static void icon(String var0, char var1, String var2, String var3) {
      Branding.ICONS_MAP.put(var0, new Glyph(Branding.ICONS, String.valueOf(var1), var2, TextColor.fromHexString(var3)));
   }
}
