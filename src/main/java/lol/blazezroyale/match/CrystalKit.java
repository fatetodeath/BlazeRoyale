package lol.blazezroyale.match;

import java.util.List;
import lol.blazezroyale.mapart.ArmorSetBuilder;
import lol.blazezroyale.mapart.EnchantedItem;
import lol.blazezroyale.world.KitDefinition;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class CrystalKit {
   private CrystalKit() {
   }

   public static KitDefinition crystal(String var0, String var1, String var2, Material var3) {
      ItemStack[] var4 = ArmorSetBuilder.armor(var2, true);
      var4[0] = EnchantedItem.enchanted(Material.valueOf(var2 + "_SWORD"), 1, "sharpness", 5, "unbreaking", 3, "mending", 1);
      var4[1] = new ItemStack(Material.END_CRYSTAL, 64);
      var4[2] = new ItemStack(Material.OBSIDIAN, 64);
      var4[3] = new ItemStack(Material.RESPAWN_ANCHOR, 64);
      var4[4] = new ItemStack(Material.GLOWSTONE, 64);
      var4[5] = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 8);
      var4[6] = new ItemStack(Material.GOLDEN_APPLE, 64);
      var4[7] = new ItemStack(Material.ENDER_PEARL, 16);
      var4[8] = new ItemStack(Material.TOTEM_OF_UNDYING);
      var4[9] = EnchantedItem.enchanted(Material.valueOf(var2 + "_PICKAXE"), 1, "efficiency", 5, "unbreaking", 3, "mending", 1);
      var4[10] = new ItemStack(Material.EXPERIENCE_BOTTLE, 64);
      var4[11] = new ItemStack(Material.EXPERIENCE_BOTTLE, 64);
      var4[12] = new ItemStack(Material.END_CRYSTAL, 64);
      var4[13] = new ItemStack(Material.OBSIDIAN, 64);

      for (int var5 = 18; var5 < 27; var5++) {
         var4[var5] = new ItemStack(Material.TOTEM_OF_UNDYING);
      }

      var4[40] = new ItemStack(Material.TOTEM_OF_UNDYING);
      return new KitDefinition(var0, var1, var3, List.of("cpvp"), var4);
   }
}
