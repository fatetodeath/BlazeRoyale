package lol.blazezroyale.mapart;

import java.util.Locale;
import lol.blazezroyale.cosmetic.GhastType;
import lol.blazezroyale.menu.RideKind;

public final class RideKindResolver {
   private RideKindResolver() {
   }

   public static RideKind resolveKind(String var0) {
      String var1 = var0 == null ? "DRAGON" : var0.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
      if (var1.equals("HAPPY_GHAST")) {
         if (GhastType.happyGhastType() == null) {
            return RideKind.DRAGON;
         }
      }

      try {
         return RideKind.valueOf(var1);
      } catch (IllegalArgumentException var3) {
         return RideKind.DRAGON;
      }
   }
}
