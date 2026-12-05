package lol.blazezroyale.player;

import java.util.List;
import lol.blazezroyale.mapart.EnchantedItem;
import lol.blazezroyale.mapart.PotionItem;
import lol.blazezroyale.world.KitDefinition;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionType;

public final class NethPotKit {
   private NethPotKit() {
   }

   public static KitDefinition nethPot() {
      ItemStack[] var0 = new ItemStack[41];
      var0[39] = EnchantedItem.enchanted(Material.NETHERITE_HELMET, 1, "protection", 4, "unbreaking", 3, "mending", 1);
      var0[38] = EnchantedItem.enchanted(Material.NETHERITE_CHESTPLATE, 1, "protection", 4, "unbreaking", 3, "mending", 1);
      var0[37] = EnchantedItem.enchanted(Material.NETHERITE_LEGGINGS, 1, "protection", 4, "unbreaking", 3, "mending", 1);
      var0[36] = EnchantedItem.enchanted(Material.NETHERITE_BOOTS, 1, "protection", 4, "feather_falling", 4, "unbreaking", 3, "mending", 1);
      var0[0] = EnchantedItem.enchanted(Material.NETHERITE_SWORD, 1, "sharpness", 5, "fire_aspect", 2, "unbreaking", 3, "mending", 1);
      var0[1] = PotionItem.potion(Material.SPLASH_POTION, PotionType.STRONG_STRENGTH, 1);
      var0[2] = PotionItem.potion(Material.SPLASH_POTION, PotionType.STRONG_SWIFTNESS, 1);
      var0[3] = PotionItem.potion(Material.SPLASH_POTION, PotionType.LONG_FIRE_RESISTANCE, 1);
      var0[4] = new ItemStack(Material.GOLDEN_APPLE, 64);
      var0[5] = new ItemStack(Material.ENDER_PEARL, 16);
      var0[6] = new ItemStack(Material.EXPERIENCE_BOTTLE, 64);
      var0[7] = PotionItem.potion(Material.SPLASH_POTION, PotionType.STRONG_HEALING, 1);
      var0[8] = new ItemStack(Material.TOTEM_OF_UNDYING);
      var0[9] = PotionItem.potion(Material.SPLASH_POTION, PotionType.STRONG_STRENGTH, 1);
      var0[10] = PotionItem.potion(Material.SPLASH_POTION, PotionType.STRONG_SWIFTNESS, 1);
      var0[11] = PotionItem.potion(Material.SPLASH_POTION, PotionType.STRONG_STRENGTH, 1);
      var0[12] = PotionItem.potion(Material.SPLASH_POTION, PotionType.STRONG_SWIFTNESS, 1);
      var0[13] = new ItemStack(Material.EXPERIENCE_BOTTLE, 64);

      for (int var1 = 14; var1 < 36; var1++) {
         var0[var1] = var1 >= 27 && var1 < 32
            ? new ItemStack(Material.TOTEM_OF_UNDYING)
            : PotionItem.potion(Material.SPLASH_POTION, PotionType.STRONG_HEALING, 1);
      }

      var0[40] = new ItemStack(Material.TOTEM_OF_UNDYING);
      return new KitDefinition("nethpot", "NethPot", Material.SPLASH_POTION, List.of("nethpot"), var0);
   }
}
