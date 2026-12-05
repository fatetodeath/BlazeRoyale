package lol.blazezroyale.mapart;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

public final class EnchantedItem {
   private EnchantedItem() {
   }

   public static ItemStack enchanted(Material var0, int var1, Object... var2) {
      ItemStack var3 = new ItemStack(var0, var1);

      for (byte var4 = 0; (var4 | 1) + (var4 & 1) < var2.length; var4 += 2) {
         Enchantment var5 = (Enchantment)Registry.ENCHANTMENT.get(NamespacedKey.minecraft(String.valueOf(var2[var4])));
         if (var5 != null) {
            var3.addUnsafeEnchantment(var5, (Integer)var2[(var4 ^ 1) + ((var4 & 1) << 1)]);
         }
      }

      return var3;
   }
}
