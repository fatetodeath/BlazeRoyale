package lol.blazezroyale.player;

import java.util.Locale;
import org.bukkit.entity.Display.Billboard;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class BillboardParser {
   private BillboardParser() {
   }

   @NotNull
   public static Billboard constructBillboard(@Nullable String var0) {
      if (var0 == null) {
         return Billboard.CENTER;
      } else {
         try {
            return Billboard.valueOf(var0.toUpperCase(Locale.ROOT));
         } catch (IllegalArgumentException var2) {
            return Billboard.CENTER;
         }
      }
   }
}
