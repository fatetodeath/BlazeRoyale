package lol.blazezroyale.npc;

import java.util.List;
import lol.blazezroyale.mapart.EnchantedItem;
import lol.blazezroyale.world.KitDefinition;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class AxeKit {
   private AxeKit() {
   }

   public static KitDefinition axe() {
      ItemStack[] var0 = new ItemStack[41];
      var0[39] = EnchantedItem.enchanted(Material.DIAMOND_HELMET, 1, "protection", 3, "unbreaking", 3);
      var0[38] = EnchantedItem.enchanted(Material.DIAMOND_CHESTPLATE, 1, "protection", 3, "unbreaking", 3);
      var0[37] = EnchantedItem.enchanted(Material.DIAMOND_LEGGINGS, 1, "protection", 3, "unbreaking", 3);
      var0[36] = EnchantedItem.enchanted(Material.DIAMOND_BOOTS, 1, "protection", 3, "unbreaking", 3);
      var0[0] = EnchantedItem.enchanted(Material.DIAMOND_AXE, 1, "sharpness", 1, "unbreaking", 3);
      var0[1] = EnchantedItem.enchanted(Material.DIAMOND_SWORD, 1, "sharpness", 1, "unbreaking", 3);
      var0[2] = EnchantedItem.enchanted(Material.CROSSBOW, 1, "piercing", 1);
      var0[3] = EnchantedItem.enchanted(Material.BOW, 1, "power", 1);
      var0[4] = new ItemStack(Material.GOLDEN_APPLE, 6);
      var0[5] = new ItemStack(Material.COOKED_BEEF, 32);
      var0[9] = new ItemStack(Material.ARROW, 16);
      var0[40] = new ItemStack(Material.SHIELD);
      return new KitDefinition("axe", "Axe", Material.DIAMOND_AXE, List.of("axe"), var0);
   }
}
