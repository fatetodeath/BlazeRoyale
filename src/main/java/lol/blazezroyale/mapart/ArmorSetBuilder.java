package lol.blazezroyale.mapart;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class ArmorSetBuilder {
   private ArmorSetBuilder() {
   }

   public static ItemStack[] armor(String var0, boolean var1) {
      ItemStack[] var2 = new ItemStack[41];
      var2[39] = EnchantedItem.enchanted(Material.valueOf(var0 + "_HELMET"), 1, "protection", 4, "unbreaking", 3, "mending", 1);
      var2[38] = EnchantedItem.enchanted(Material.valueOf(var0 + "_CHESTPLATE"), 1, "protection", 4, "unbreaking", 3, "mending", 1);
      var2[37] = var1
         ? EnchantedItem.enchanted(Material.valueOf(var0 + "_LEGGINGS"), 1, "blast_protection", 4, "unbreaking", 3, "mending", 1)
         : EnchantedItem.enchanted(Material.valueOf(var0 + "_LEGGINGS"), 1, "protection", 4, "unbreaking", 3, "mending", 1);
      var2[36] = EnchantedItem.enchanted(Material.valueOf(var0 + "_BOOTS"), 1, "protection", 4, "feather_falling", 4, "unbreaking", 3, "mending", 1);
      return var2;
   }
}
