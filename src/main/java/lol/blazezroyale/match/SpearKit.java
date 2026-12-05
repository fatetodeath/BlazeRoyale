package lol.blazezroyale.match;

import java.util.List;
import lol.blazezroyale.mapart.ArmorSetBuilder;
import lol.blazezroyale.mapart.EnchantedItem;
import lol.blazezroyale.world.KitDefinition;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class SpearKit {
   private SpearKit() {
   }

   public static KitDefinition spear() {
      Material var0 = Material.matchMaterial("NETHERITE_SPEAR");
      if (var0 == null) {
         return null;
      } else {
         ItemStack[] var1 = ArmorSetBuilder.armor("NETHERITE", false);
         var1[0] = EnchantedItem.enchanted(var0, 1, "lunge", 3, "sharpness", 5, "unbreaking", 3);
         var1[1] = EnchantedItem.enchanted(Material.NETHERITE_SWORD, 1, "sharpness", 5, "unbreaking", 3);
         var1[2] = new ItemStack(Material.GOLDEN_APPLE, 16);
         var1[3] = new ItemStack(Material.COOKED_BEEF, 32);
         var1[40] = new ItemStack(Material.SHIELD);
         return new KitDefinition("spear", "Spear", var0, List.of("spear"), var1);
      }
   }
}
