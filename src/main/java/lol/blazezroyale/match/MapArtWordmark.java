package lol.blazezroyale.match;

import lol.blazezroyale.command.Branding;
import lol.blazezroyale.command.MapArtRender;

public final class MapArtWordmark {
   private MapArtWordmark() {
   }

   public static MapArtRender wordmarkInfo(boolean var0) {
      return Branding.pack ? Branding.WORDMARKS.get(Branding.wordmarkVariant + "_title") : null;
   }
}
