package lol.blazezroyale.cosmetic;

import lol.blazezroyale.command.Branding;
import lol.blazezroyale.command.Glyph;
import net.kyori.adventure.text.format.TextColor;

public final class BadgeRegister {
   private BadgeRegister() {
   }

   public static void badge(String var0, char var1, String var2, String var3) {
      Branding.BADGES_MAP.put(var0, new Glyph(Branding.BADGES, String.valueOf(var1), "[" + var2 + "]", TextColor.fromHexString(var3)));
   }
}
