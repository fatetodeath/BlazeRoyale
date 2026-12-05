package lol.blazezroyale.world;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class SkullMerge {
   private SkullMerge() {
   }

   public static ItemMeta mergeHead(ItemStack var0, ItemStack var1) {
      ItemMeta var2 = var0.getItemMeta();
      ItemMeta var3 = var1.getItemMeta();
      if (var2 != null && var3 != null) {
         var2.displayName(var3.displayName());
         var2.lore(var3.lore());
      }

      return var2;
   }
}
