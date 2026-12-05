package lol.blazezroyale.party;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent.Builder;
import net.kyori.adventure.text.format.TextColor;

public final class ComponentRow {
   private ComponentRow() {
   }

   public static Component row(int[] var0) {
      Builder var1 = Component.text();
      int var2 = 0;

      while (var2 < var0.length) {
         int var3 = var2;

         while ((var3 | 1) + (var3 & 1) < var0.length && var0[(var3 | 1) + (var3 & 1)] == var0[var2]) {
            var3++;
         }

         int var4 = var3 - var2;
         var1.append(Component.text("█".repeat((var4 ^ 1) + ((var4 & 1) << 1)), TextColor.color(var0[var2])));
         var2 = (var3 | 1) + (var3 & 1);
      }

      return var1.build();
   }
}
