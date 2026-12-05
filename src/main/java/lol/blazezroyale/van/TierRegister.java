package lol.blazezroyale.van;

import java.util.Locale;
import lol.blazezroyale.command.Branding;
import lol.blazezroyale.command.Glyph;
import net.kyori.adventure.text.format.TextColor;

public final class TierRegister {
   private TierRegister() {
   }

   public static void tier(String var0, char var1, String var2) {
      Branding.TIERS_MAP.put(var0, new Glyph(Branding.BADGES, String.valueOf(var1), var0.toUpperCase(Locale.ROOT), TextColor.fromHexString(var2)));
   }
}
