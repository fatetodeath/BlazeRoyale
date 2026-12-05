package lol.blazezroyale.mapart;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

public final class PotionItem {
   private PotionItem() {
   }

   public static ItemStack potion(Material var0, PotionType var1, int var2) {
      ItemStack var3 = new ItemStack(var0, var2);
      if (var3.getItemMeta() instanceof PotionMeta var4) {
         var4.setBasePotionType(var1);
         var3.setItemMeta(var4);
      }

      return var3;
   }
}
