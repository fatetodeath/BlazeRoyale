package lol.blazezroyale.match;

import java.util.List;
import lol.blazezroyale.core.ItemFactory;
import org.bukkit.entity.Player;

public final class WeightPicker {
   private WeightPicker() {
   }

   public static int weight(Player var0, List<String> var1, int var2) {
      if (var0 == null) {
         return var2;
      } else {
         int var3 = var2;

         for (String var5 : var1) {
            int var6 = var5.lastIndexOf(58);
            if (var6 > 0 && var0.hasPermission(var5.substring(0, var6).trim())) {
               var3 = Math.max(var3, ItemFactory.parseInt(var5.substring((var6 ^ 1) + ((var6 & 1) << 1)), var2));
            }
         }

         return Math.max(1, var3);
      }
   }
}
