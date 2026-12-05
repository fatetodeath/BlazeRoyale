package lol.blazezroyale.match;

import java.util.List;
import lol.blazezroyale.mapart.ArmorSetBuilder;
import lol.blazezroyale.mapart.EnchantedItem;
import lol.blazezroyale.world.KitDefinition;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class MaceKit {
   private MaceKit() {
   }

   public static KitDefinition mace() {
      Material var0 = Material.matchMaterial("MACE");
      Material var1 = Material.matchMaterial("WIND_CHARGE");
      if (var0 == null) {
         return null;
      } else {
         ItemStack[] var2 = ArmorSetBuilder.armor("NETHERITE", false);
         var2[0] = EnchantedItem.enchanted(var0, 1, "density", 5, "wind_burst", 1, "unbreaking", 3);
         var2[1] = EnchantedItem.enchanted(Material.NETHERITE_SWORD, 1, "sharpness", 5, "unbreaking", 3);
         if (var1 != null) {
            var2[2] = new ItemStack(var1, 64);
         }

         var2[3] = new ItemStack(Material.GOLDEN_APPLE, 16);
         var2[4] = new ItemStack(Material.ENDER_PEARL, 16);
         var2[5] = new ItemStack(Material.COOKED_BEEF, 32);
         var2[40] = new ItemStack(Material.TOTEM_OF_UNDYING);
         return new KitDefinition("mace", "Mace", var0, List.of("mace"), var2);
      }
   }
}
