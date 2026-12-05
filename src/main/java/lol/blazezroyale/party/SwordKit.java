package lol.blazezroyale.party;

import java.util.List;
import lol.blazezroyale.mapart.ArmorSetBuilder;
import lol.blazezroyale.mapart.EnchantedItem;
import lol.blazezroyale.world.KitDefinition;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class SwordKit {
   private SwordKit() {
   }

   public static KitDefinition sword() {
      ItemStack[] var0 = ArmorSetBuilder.armor("NETHERITE", false);
      var0[0] = EnchantedItem.enchanted(Material.NETHERITE_SWORD, 1, "sharpness", 5, "unbreaking", 3);
      var0[1] = EnchantedItem.enchanted(Material.NETHERITE_AXE, 1, "sharpness", 5, "unbreaking", 3);
      var0[2] = new ItemStack(Material.GOLDEN_APPLE, 16);
      var0[3] = new ItemStack(Material.COOKED_BEEF, 32);
      var0[40] = new ItemStack(Material.SHIELD);
      return new KitDefinition("netherite-sword", "Netherite Sword", Material.NETHERITE_SWORD, List.of("sword"), var0);
   }
}
