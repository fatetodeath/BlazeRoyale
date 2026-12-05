package lol.blazezroyale.cosmetic;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.DecimalTrim;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

public final class ItemConfig {
   private final RoyalePlugin plugin;
   private YamlConfiguration config;

   public ItemConfig(RoyalePlugin var1) {
      this.plugin = var1;
   }

   public void load(YamlConfiguration var1) {
      this.config = var1;
   }

   public ConfigurationSection section(ItemAbility var1) {
      ConfigurationSection var2 = this.config.getConfigurationSection(var1.id());
      return var2 == null ? this.config.createSection(var1.id()) : var2;
   }

   public boolean enabled(ItemAbility var1) {
      return this.section(var1).getBoolean("enabled", true);
   }

   public Material material(ItemAbility var1) {
      return ItemFactory.material(this.section(var1).getString("material"), var1.fallback);
   }

   public int cooldownTicks(ItemAbility var1) {
      return (int)Math.round(this.section(var1).getDouble("cooldown", 0.0) * 20.0);
   }

   public ItemStack gear(String var1) {
      return this.plugin.loadout().gear(var1);
   }

   public ItemStack create(String var1, int var2) {
      ItemAbility var3 = ItemAbility.parse(var1);
      return var3 == null ? null : this.create(var3, var2);
   }

   public ItemStack create(ItemAbility var1, int var2) {
      ConfigurationSection var3 = this.section(var1);
      Material var4 = this.material(var1);
      ItemStack var5 = new ItemStack(var4, Math.max(1, Math.min(var2, var1.single ? 1 : var4.getMaxStackSize())));
      ItemMeta var6 = var5.getItemMeta();
      if (var6 == null) {
         return var5;
      } else {
         var6.getPersistentDataContainer().set(this.plugin.keys().item(), PersistentDataType.STRING, var1.id());
         int var7 = var3.getInt("uses", 0);
         if (var7 > 0) {
            var6.getPersistentDataContainer().set(this.plugin.keys().uses(), PersistentDataType.INTEGER, var7);
         }

         if (var1 == ItemAbility.SHARPNESS_BOOK && var6 instanceof EnchantmentStorageMeta var8) {
            var8.addStoredEnchant(Enchantment.SHARPNESS, 1, true);
         }

         if (var1 == ItemAbility.PROTECTION_BOOK && var6 instanceof EnchantmentStorageMeta var10) {
            var10.addStoredEnchant(Enchantment.PROTECTION, 1, true);
         }

         if (var1.single) {
            try {
               var6.setMaxStackSize(1);
            } catch (Throwable var9) {
            }
         }

         var6.addItemFlags(ItemFlag.values());
         var5.setItemMeta(var6);
         this.decorate(var5, var1, null);
         ItemFactory.model(var5, var3.getInt("custom-model-data", 0), var3.getString("item-model", ""));
         if (var1 == ItemAbility.SHARPNESS_BOOK
            || var1 == ItemAbility.PROTECTION_BOOK
            || var1 == ItemAbility.ARMOR_UPGRADE
            || var1 == ItemAbility.TOTEM_BUNDLE
            || var1 == ItemAbility.HOTBAR_SCRAMBLER
            || var1 == ItemAbility.REBOOT_CARD) {
            ItemFactory.glint(var5, true);
         }

         return var5;
      }
   }

   public void decorate(ItemStack var1, ItemAbility var2, String var3) {
      ConfigurationSection var4 = this.section(var2);
      int var5 = ItemFactory.getInt(var1, this.plugin.keys().uses(), var4.getInt("uses", 0));
      String var6 = var3 != null ? var3 : ItemFactory.tag(var1, this.plugin.keys().ownerName());
      String[] var7 = new String[]{
         "{duration}",
         DecimalTrim.trim(var4.getDouble("duration", 0.0)),
         "{uses}",
         String.valueOf(var5),
         "{cooldown}",
         DecimalTrim.trim(var4.getDouble("cooldown", 0.0)),
         "{radius}",
         DecimalTrim.trim(var4.getDouble("radius", 0.0)),
         "{max}",
         String.valueOf(this.plugin.config().getInt("loadout.sword.max-sharpness", 7)),
         "{max-protection}",
         String.valueOf(this.plugin.config().getInt("loadout.max-protection", 5)),
         "{amount}",
         var4.getString("amount", "3-5"),
         "{player}",
         var6 == null ? "" : var6,
         "{PLAYER}",
         var6 == null ? "" : var6.toUpperCase(Locale.ROOT)
      };
      ArrayList var8 = new ArrayList();

      for (String var10 : var4.getStringList("lore")) {
         var8.add(TextFormat.replace(var10, var7));
      }

      ItemFactory.name(var1, TextFormat.replace(var4.getString("name", var2.id()), var7), var8);
   }

   public ItemAbility type(ItemStack var1) {
      String var2 = ItemFactory.tag(var1, this.plugin.keys().item());
      return var2 == null ? null : ItemAbility.parse(var2);
   }

   public boolean is(ItemStack var1, ItemAbility var2) {
      return var2 == this.type(var1);
   }

   public ItemStack card(UUID var1, String var2) {
      ItemStack var3 = this.create(ItemAbility.REBOOT_CARD, 1);
      ItemMeta var4 = var3.getItemMeta();
      var4.getPersistentDataContainer().set(this.plugin.keys().owner(), PersistentDataType.STRING, var1.toString());
      var4.getPersistentDataContainer().set(this.plugin.keys().ownerName(), PersistentDataType.STRING, var2);
      var3.setItemMeta(var4);
      this.decorate(var3, ItemAbility.REBOOT_CARD, var2);
      return var3;
   }

   public ItemStack head(UUID var1, String var2) {
      ItemStack var3 = this.create(ItemAbility.HEAD, 1);
      ItemMeta var4 = var3.getItemMeta();
      var4.getPersistentDataContainer().set(this.plugin.keys().owner(), PersistentDataType.STRING, var1.toString());
      var4.getPersistentDataContainer().set(this.plugin.keys().ownerName(), PersistentDataType.STRING, var2);
      if (var4 instanceof SkullMeta var5) {
         Player var6 = Bukkit.getPlayer(var1);
         if (var6 != null) {
            var5.setPlayerProfile(var6.getPlayerProfile());
         } else {
            var5.setOwningPlayer(Bukkit.getOfflinePlayer(var1));
         }
      }

      var3.setItemMeta(var4);
      this.decorate(var3, ItemAbility.HEAD, var2);
      return var3;
   }

   public UUID owner(ItemStack var1) {
      String var2 = ItemFactory.tag(var1, this.plugin.keys().owner());
      if (var2 == null) {
         return null;
      } else {
         try {
            return UUID.fromString(var2);
         } catch (IllegalArgumentException var4) {
            return null;
         }
      }
   }

   public String ownerName(ItemStack var1) {
      return ItemFactory.tag(var1, this.plugin.keys().ownerName());
   }

   public int uses(ItemStack var1, ItemAbility var2) {
      return ItemFactory.getInt(var1, this.plugin.keys().uses(), this.section(var2).getInt("uses", 1));
   }

   public boolean consumeUse(ItemStack var1, ItemAbility var2) {
      int var4 = this.uses(var1, var2);
      int var3 = (var4 & -2) - (~var4 & 1);
      if (var3 <= 0) {
         return true;
      } else {
         ItemFactory.setInt(var1, this.plugin.keys().uses(), var3);
         this.decorate(var1, var2, null);
         return false;
      }
   }

   public List<String> ids() {
      ArrayList var1 = new ArrayList();

      for (ItemAbility var5 : ItemAbility.values()) {
         if (var5 != ItemAbility.REBOOT_CARD && var5 != ItemAbility.HEAD) {
            var1.add(var5.id());
         }
      }

      return var1;
   }
}
