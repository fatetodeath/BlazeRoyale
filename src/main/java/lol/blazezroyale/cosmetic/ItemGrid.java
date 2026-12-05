package lol.blazezroyale.cosmetic;

import java.util.List;
import org.bukkit.inventory.ItemStack;

public final class ItemGrid {
   private ItemGrid() {
   }

   public static ItemStack[] items(List<?> var0, int var1) {
      ItemStack[] var2 = new ItemStack[var1];
      if (var0 == null) {
         return var2;
      } else {
         for (int var3 = 0; var3 < var0.size() && var3 < var1; var3++) {
            var2[var3] = var0.get(var3) instanceof ItemStack var4 ? var4 : null;
         }

         return var2;
      }
   }
}
