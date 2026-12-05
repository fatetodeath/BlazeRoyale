package lol.blazezroyale.match;

import java.util.Locale;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.cosmetic.ItemConfig;
import lol.blazezroyale.game.LootEntry;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class LootItemFactory {
   private LootItemFactory() {
   }

   public static ItemStack create(LootEntry var0, int var1, ItemConfig var2) {
      if (var0.item().startsWith("custom:")) {
         return var2.create(var0.item().substring(7), var1);
      } else if (var0.item().toLowerCase(Locale.ROOT).startsWith("gear:")) {
         ItemStack var5 = var2.gear(var0.item().substring(5));
         if (var5 != null) {
            ItemFactory.enchant(var5, var0.enchants());
         }

         return var5;
      } else {
         Material var3 = ItemFactory.material(var0.item(), null);
         if (var3 == null) {
            return null;
         } else {
            ItemStack var4 = new ItemStack(var3, Math.max(1, Math.min(var1, var3.getMaxStackSize())));
            ItemFactory.enchant(var4, var0.enchants());
            return var4;
         }
      }
   }
}
