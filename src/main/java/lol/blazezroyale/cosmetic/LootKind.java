package lol.blazezroyale.cosmetic;

import java.util.Locale;
import lol.blazezroyale.game.LootEntry;

public final class LootKind {
   private LootKind() {
   }

   public static String kind(LootEntry var0) {
      return var0.item().toLowerCase(Locale.ROOT);
   }
}
