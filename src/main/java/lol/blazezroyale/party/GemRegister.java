package lol.blazezroyale.party;

import lol.blazezroyale.command.Branding;
import lol.blazezroyale.command.Glyph;
import net.kyori.adventure.text.format.TextColor;

public final class GemRegister {
   private GemRegister() {
   }

   public static void gem(String var0, char var1, String var2) {
      Branding.GEMS_MAP.put(var0, new Glyph(Branding.GEMS, String.valueOf(var1), "◆", TextColor.fromHexString(var2)));
   }
}
