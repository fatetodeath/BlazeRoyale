package lol.blazezroyale.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lol.blazezroyale.command.Branding;
import lol.blazezroyale.match.TextCodec;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class ItemFactory {
   private ItemFactory() {
   }

   public static Material material(String var0, Material var1) {
      if (var0 != null && !var0.isBlank()) {
         Material var2 = Material.matchMaterial(var0.trim().toUpperCase(Locale.ROOT));
         return var2 != null && !var2.isAir() && var2.isItem() ? var2 : var1;
      } else {
         return var1;
      }
   }

   public static Material block(String var0, Material var1) {
      if (var0 != null && !var0.isBlank()) {
         Material var2 = Material.matchMaterial(var0.trim().toUpperCase(Locale.ROOT));
         return var2 != null && var2.isBlock() ? var2 : var1;
      } else {
         return var1;
      }
   }

   public static Enchantment enchantment(String var0) {
      if (var0 == null) {
         return null;
      } else {
         NamespacedKey var1 = NamespacedKey.fromString(var0.trim().toLowerCase(Locale.ROOT));
         return var1 == null ? null : (Enchantment)Registry.ENCHANTMENT.get(var1);
      }
   }

   public static PotionEffectType effect(String var0) {
      if (var0 == null) {
         return null;
      } else {
         NamespacedKey var1 = NamespacedKey.fromString(var0.trim().toLowerCase(Locale.ROOT));
         return var1 == null ? null : (PotionEffectType)Registry.EFFECT.get(var1);
      }
   }

   public static PotionEffect parseEffect(String var0) {
      String[] var1 = var0.split(":");
      PotionEffectType var2 = effect(var1[0]);
      if (var2 == null) {
         return null;
      } else {
         int var3 = var1.length > 1 ? parseInt(var1[1], 0) : 0;
         int var4 = var1.length > 2 ? parseInt(var1[2], 5) : 5;
         return new PotionEffect(var2, var4 * 20, Math.max(0, var3), false, true, true);
      }
   }

   public static ItemStack parseItem(String var0) {
      String[] var1 = var0.split(":");
      Material var2 = material(var1[0], null);
      if (var2 == null) {
         return null;
      } else {
         int var3 = var1.length > 1 ? parseInt(var1[1], 1) : 1;
         ItemStack var4 = new ItemStack(var2, Math.max(1, var3));
         if (var1.length > 2 && !var1[2].isBlank()) {
            ArrayList var5 = new ArrayList();

            for (String var9 : var1[2].split(",")) {
               var5.add(var9.trim().replace('=', ':'));
            }

            enchant(var4, var5);
         }

         return var4;
      }
   }

   public static int parseInt(String var0, int var1) {
      try {
         return Integer.parseInt(var0.trim());
      } catch (NullPointerException | NumberFormatException var3) {
         return var1;
      }
   }

   public static double parseDouble(String var0, double var1) {
      try {
         return Double.parseDouble(var0.trim().replace("%", ""));
      } catch (NullPointerException | NumberFormatException var4) {
         return var1;
      }
   }

   public static ItemStack icon(Material var0, String var1, List<String> var2) {
      ItemStack var3 = new ItemStack(var0);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         var4.displayName(TextCodec.item(var1));
         if (var2 != null && !var2.isEmpty()) {
            var4.lore(TextCodec.itemLines(var2));
         }

         var4.addItemFlags(ItemFlag.values());
         var3.setItemMeta(var4);
      }

      return var3;
   }

   public static ItemStack head(OfflinePlayer var0, String var1, List<String> var2) {
      ItemStack var3 = icon(Material.PLAYER_HEAD, var1, var2);
      if (var0 != null && var3.getItemMeta() instanceof SkullMeta var4) {
         var4.setOwningPlayer(var0);
         var3.setItemMeta(var4);
      }

      return var3;
   }

   public static ItemStack head(UUID var0, String var1, List<String> var2) {
      return head(var0 == null ? null : Bukkit.getOfflinePlayer(var0), var1, var2);
   }

   public static void name(ItemStack var0, String var1, List<String> var2) {
      ItemMeta var3 = var0.getItemMeta();
      if (var3 != null) {
         if (var1 != null) {
            var3.displayName(TextCodec.item(var1));
         }

         if (var2 != null) {
            var3.lore(var2.isEmpty() ? null : TextCodec.itemLines(var2));
         }

         var0.setItemMeta(var3);
      }
   }

   public static ItemStack tagged(ItemStack var0, NamespacedKey var1, String var2) {
      ItemMeta var3 = var0.getItemMeta();
      if (var3 != null) {
         var3.getPersistentDataContainer().set(var1, PersistentDataType.STRING, var2);
         var0.setItemMeta(var3);
      }

      return var0;
   }

   public static String tag(ItemStack var0, NamespacedKey var1) {
      return var0 != null && !var0.getType().isAir() && var0.hasItemMeta()
         ? (String)var0.getItemMeta().getPersistentDataContainer().get(var1, PersistentDataType.STRING)
         : null;
   }

   public static void setInt(ItemStack var0, NamespacedKey var1, int var2) {
      ItemMeta var3 = var0.getItemMeta();
      if (var3 != null) {
         var3.getPersistentDataContainer().set(var1, PersistentDataType.INTEGER, var2);
         var0.setItemMeta(var3);
      }
   }

   public static int getInt(ItemStack var0, NamespacedKey var1, int var2) {
      if (var0 != null && !var0.getType().isAir() && var0.hasItemMeta()) {
         Integer var3 = (Integer)var0.getItemMeta().getPersistentDataContainer().get(var1, PersistentDataType.INTEGER);
         return var3 == null ? var2 : var3;
      } else {
         return var2;
      }
   }

   public static List<String> enchantList(List<String> var0) {
      return var0 == null ? new ArrayList<>() : new ArrayList<>(var0);
   }

   public static void enchant(ItemStack var0, List<String> var1) {
      for (String var3 : var1) {
         String[] var4 = var3.split(":");
         Enchantment var5 = enchantment(var4[0]);
         if (var5 != null) {
            var0.addUnsafeEnchantment(var5, var4.length > 1 ? parseInt(var4[1], 1) : 1);
         }
      }
   }

   public static boolean isSword(Material var0) {
      return var0 != null && var0.name().endsWith("_SWORD");
   }

   public static void glint(ItemStack var0, boolean var1) {
      ItemMeta var2 = var0.getItemMeta();
      if (var2 != null) {
         try {
            var2.setEnchantmentGlintOverride(Boolean.TRUE);
         } catch (Throwable var4) {
         }

         var0.setItemMeta(var2);
      }
   }

   public static void model(ItemStack var0, int var1, String var2) {
      if (var1 <= 0) {
         if (var2 == null || var2.isBlank()) {
            return;
         }
      }

      ItemMeta var3 = var0.getItemMeta();
      if (var3 != null) {
         if (var1 > 0) {
            var3.setCustomModelData(var1);
         }

         if (var2 != null && !var2.isBlank() && Branding.pack()) {
            NamespacedKey var4 = NamespacedKey.fromString(var2.trim().toLowerCase(Locale.ROOT));
            if (var4 != null) {
               try {
                  var3.setItemModel(var4);
               } catch (Throwable var6) {
               }
            }
         }

         var0.setItemMeta(var3);
      }
   }
}
