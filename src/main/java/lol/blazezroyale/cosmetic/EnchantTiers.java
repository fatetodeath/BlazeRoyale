package lol.blazezroyale.cosmetic;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.mapart.ToolCheck;
import lol.blazezroyale.match.MatchPlayer;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

public final class EnchantTiers {
   public static final String ARMOR_TAG = "armor";
   public static final String SWORD_TAG = "sword";
   public static final String TOOL_TAG = "tool";
   private final RoyalePlugin plugin;
   private final List<String> tiers = new ArrayList<>();
   private final List<ArmorPiece> order = new ArrayList<>();
   private List<String> armorEnchants = List.of();
   private List<String> leggingsEnchants = List.of();
   private Material swordMaterial = Material.DIAMOND_SWORD;
   private List<String> swordEnchants = List.of();
   private final Map<UUID, Integer> lastSwordSlots = new ConcurrentHashMap<>();
   private int maxSharpness = 7;
   private int maxProtection = 5;
   private int killsPerUpgrade = 1;
   private final List<ItemStack> extras = new ArrayList<>();
   private final List<PotionEffect> effects = new ArrayList<>();
   private ItemStack offhand;
   private String trimMaterial = "";
   private String trimPattern = "";
   private boolean unbreakable = true;

   public EnchantTiers(RoyalePlugin var1) {
      this.plugin = var1;
   }

   public void load(ConfigurationSection var1) {
      this.tiers.clear();
      this.order.clear();
      this.extras.clear();
      this.effects.clear();
      if (var1 == null) {
         this.tiers.add("IRON");
         this.order.add(ArmorPiece.BOOTS);
      } else {
         for (String var3 : var1.getStringList("armor-tiers")) {
            String var4 = var3.trim().toUpperCase(Locale.ROOT);
            if (Material.matchMaterial(var4 + "_BOOTS") != null) {
               this.tiers.add(var4);
            }
         }

         if (this.tiers.isEmpty()) {
            this.tiers.add("IRON");
         }

         for (String var13 : var1.getStringList("upgrade-order")) {
            try {
               ArmorPiece var16 = ArmorPiece.valueOf(var13.trim().toUpperCase(Locale.ROOT));
               if (!this.order.contains(var16)) {
                  this.order.add(var16);
               }
            } catch (IllegalArgumentException var9) {
            }
         }

         if (this.order.isEmpty()) {
            this.order.add(ArmorPiece.BOOTS);
            this.order.add(ArmorPiece.LEGGINGS);
            this.order.add(ArmorPiece.CHESTPLATE);
         }

         this.unbreakable = var1.getBoolean("unbreakable", true);
         this.armorEnchants = var1.getStringList("armor-enchants");
         this.leggingsEnchants = var1.getStringList("leggings-enchants");
         this.swordMaterial = ItemFactory.material(var1.getString("sword.material"), Material.DIAMOND_SWORD);
         this.swordEnchants = var1.getStringList("sword.enchants");
         this.maxSharpness = Math.max(1, var1.getInt("sword.max-sharpness", 7));
         this.maxProtection = Math.max(1, var1.getInt("max-protection", 5));
         this.killsPerUpgrade = Math.max(0, var1.getInt("kills-per-upgrade", 1));

         for (String var14 : var1.getStringList("items")) {
            ItemStack var17 = ItemFactory.parseItem(var14);
            if (var17 != null) {
               if (ToolCheck.tool(var17.getType())) {
                  this.m19(var17);
                  if (var1.getBoolean("items-soulbound", true)) {
                     var17 = ItemFactory.tagged(var17, this.plugin.keys().soulbound(), "tool");
                  }
               }

               this.extras.add(var17);
            }
         }

         String var12 = var1.getString("offhand", "");
         this.offhand = var12 != null && !var12.isBlank() ? ItemFactory.parseItem(var12) : null;
         this.trimMaterial = var1.getString("trim.material", "");
         this.trimPattern = var1.getString("trim.pattern", "");

         for (String var18 : var1.getStringList("effects")) {
            String[] var5 = var18.split(":");
            PotionEffectType var6 = (PotionEffectType)Registry.EFFECT.get(NamespacedKey.minecraft(var5[0].trim().toLowerCase(Locale.ROOT)));
            if (var6 != null) {
               int var7 = var5.length > 1 ? ItemFactory.parseInt(var5[1], 0) : 0;
               int var8 = var5.length > 2 ? ItemFactory.parseInt(var5[2], 600) : 600;
               this.effects.add(new PotionEffect(var6, var8 * 20, Math.max(0, var7), false, false, true));
            }
         }
      }
   }

   public void effects(Player var1) {
      if (!this.plugin.game().emptyStart()) {
         for (PotionEffect var3 : this.effects) {
            var1.addPotionEffect(var3);
         }
      }
   }

   public int maxLevel() {
      int var10000 = this.order.size();
      int var1 = this.tiers.size();
      return var10000 * (var1 + -2 + 1);
   }

   public int maxSharpness() {
      return this.maxSharpness;
   }

   public int maxProtection() {
      return this.maxProtection;
   }

   public int killsPerUpgrade() {
      return this.plugin.game().emptyStart() ? 0 : this.killsPerUpgrade;
   }

   public int tierOf(ArmorPiece var1, int var2) {
      int var3 = this.order.indexOf(var1);
      if (var3 < 0) {
         return 0;
      } else {
         int var4 = this.order.size();
         int var5 = this.tiers.size();
         int var10000 = var5 + -2 + 1;
         int var6 = var3 < var2 % var4 ? 1 : 0;
         var5 = var2 / var4;
         return Math.min(var10000, (var5 | var6) + (var5 & var6));
      }
   }

   public void give(Player var1, MatchPlayer var2) {
      if (this.plugin.game().emptyStart()) {
         this.hat(var1);
      } else {
         PlayerInventory var3 = var1.getInventory();
         var3.setBoots(this.piece(ArmorPiece.BOOTS, this.tierOf(ArmorPiece.BOOTS, var2.armorLevel())));
         var3.setLeggings(this.piece(ArmorPiece.LEGGINGS, this.tierOf(ArmorPiece.LEGGINGS, var2.armorLevel())));
         this.plugin.glide().replaceOriginal(var1, this.piece(ArmorPiece.CHESTPLATE, this.tierOf(ArmorPiece.CHESTPLATE, var2.armorLevel())));
         ItemStack var4 = this.plugin.cosmeticService().hat(var1);
         var3.setHelmet(var4);
         var3.addItem(new ItemStack[]{this.sword()});

         for (ItemStack var6 : this.extras) {
            var3.addItem(new ItemStack[]{var6.clone()});
         }

         if (this.offhand != null) {
            ItemStack var7 = var3.getItemInOffHand();
            if (var7.getType().isAir()) {
               var3.setItemInOffHand(this.offhand.clone());
            } else {
               var3.addItem(new ItemStack[]{this.offhand.clone()});
            }
         }
      }
   }

   public void hat(Player var1) {
      ItemStack var2 = var1.getInventory().getHelmet();
      if (var2 == null || var2.getType().isAir()) {
         var1.getInventory().setHelmet(this.plugin.cosmeticService().hat(var1));
      }
   }

   public ItemStack piece(ArmorPiece var1, int var2) {
      List var10000 = this.tiers;
      int var6 = this.tiers.size();
      String var3 = (String)var10000.get(Math.max(0, Math.min(var6 + -2 + 1, var2)));
      Material var4 = Material.matchMaterial(var3 + "_" + var1.name());
      if (var4 == null) {
         var4 = Material.matchMaterial("IRON_" + var1.name());
      }

      ItemStack var5 = new ItemStack(var4);
      ItemFactory.enchant(var5, var1 == ArmorPiece.LEGGINGS && !this.leggingsEnchants.isEmpty() ? this.leggingsEnchants : this.armorEnchants);
      this.m51(var5);
      this.m19(var5);
      return ItemFactory.tagged(var5, this.plugin.keys().soulbound(), "armor");
   }

   private void m51(ItemStack var1) {
      if (this.trimMaterial != null && !this.trimMaterial.isBlank() && this.trimPattern != null && !this.trimPattern.isBlank()) {
         try {
            TrimMaterial var2 = (TrimMaterial)Registry.TRIM_MATERIAL.get(NamespacedKey.minecraft(this.trimMaterial.trim().toLowerCase(Locale.ROOT)));
            TrimPattern var3 = (TrimPattern)Registry.TRIM_PATTERN.get(NamespacedKey.minecraft(this.trimPattern.trim().toLowerCase(Locale.ROOT)));
            ItemMeta var4 = var1.getItemMeta();
            if (var2 != null) {
               if (var3 != null) {
                  if (var4 instanceof ArmorMeta var5) {
                     var5.setTrim(new ArmorTrim(var2, var3));
                     var1.setItemMeta(var5);
                     return;
                  }
               }
            }
         } catch (Throwable var6) {
         }
      }
   }

   public ItemStack sword() {
      ItemStack var1 = new ItemStack(this.swordMaterial);
      ItemFactory.enchant(var1, this.swordEnchants);
      this.m19(var1);
      return ItemFactory.tagged(var1, this.plugin.keys().soulbound(), "sword");
   }

   public ItemStack gear(@NotNull String var1) {
      String[] var2 = var1.split(":");
      if (var2.length < 2) {
         return null;
      } else {
         String var3 = var2[0].trim().toLowerCase(Locale.ROOT);
         Material var4 = Material.matchMaterial(var2[1].trim().toUpperCase(Locale.ROOT) + "_" + var3.toUpperCase(Locale.ROOT));
         if (var4 == null) {
            return null;
         } else {
            ItemStack var5 = new ItemStack(var4);
            byte var7 = -1;
            switch (var3.hashCode()) {
               case -578028723:
                  if (var3.equals("pickaxe")) {
                     var7 = 4;
                  }
                  break;
               case 93922241:
                  if (var3.equals("boots")) {
                     var7 = 2;
                  }
                  break;
               case 109860349:
                  if (var3.equals("sword")) {
                     var7 = 0;
                  }
                  break;
               case 1069952181:
                  if (var3.equals("chestplate")) {
                     var7 = 3;
                  }
                  break;
               case 1735676010:
                  if (var3.equals("leggings")) {
                     var7 = 1;
                  }
            }

            switch (var7) {
               case 0:
                  ItemFactory.enchant(var5, this.swordEnchants);
                  break;
               case 1:
                  ItemFactory.enchant(var5, this.leggingsEnchants.isEmpty() ? this.armorEnchants : this.leggingsEnchants);
                  this.m51(var5);
                  break;
               case 2:
               case 3:
                  ItemFactory.enchant(var5, this.armorEnchants);
                  this.m51(var5);
               case 4:
                  break;
               default:
                  return null;
            }

            this.m19(var5);
            return var5;
         }
      }
   }

   private void m19(@NotNull ItemStack var1) {
      if (this.unbreakable) {
         ItemMeta var2 = var1.getItemMeta();
         if (var2 != null) {
            var2.setUnbreakable(true);
            var2.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_UNBREAKABLE});
            var1.setItemMeta(var2);
         }
      }
   }

   public ArmorUpgrade upgrade(Player var1, MatchPlayer var2) {
      PlayerInventory var3 = var1.getInventory();
      ArmorPiece var4 = null;
      int var5 = Integer.MAX_VALUE;

      for (ArmorPiece var7 : this.order) {
         ItemStack var8 = this.m12(var1, var7);
         boolean var9 = var8 == null || var8.getType().isAir();
         int var10 = this.m21(var7, var8);
         int var12 = this.tiers.size();
         if (var10 < (var12 & -2) - (~var12 & 1) && var10 < var5) {
            var5 = var10;
            var4 = var7;
         }
      }

      if (var4 == null) {
         return null;
      } else {
         int var14 = (var5 | 1) + (var5 & 1);
         ItemStack var15 = this.m12(var1, var4);
         ItemStack var16 = this.piece(var4, var14);
         if (var15 != null) {
            if (!var15.getType().isAir()) {
               int var17 = var15.getEnchantmentLevel(Enchantment.PROTECTION);
               if (var17 > var16.getEnchantmentLevel(Enchantment.PROTECTION)) {
                  var16.addUnsafeEnchantment(Enchantment.PROTECTION, var17);
               }
            }
         }

         switch (var4) {
            case BOOTS:
               var3.setBoots(var16);
               break;
            case LEGGINGS:
               var3.setLeggings(var16);
               break;
            case CHESTPLATE:
               this.plugin.glide().replaceOriginal(var1, var16);
         }

         int var18 = 0;

         for (ArmorPiece var11 : this.order) {
            int var13 = Math.max(0, this.m21(var11, this.m12(var1, var11)));
            var18 = (var18 | var13) + (var18 & var13);
         }

         var2.armorLevel(var18);
         return new ArmorUpgrade(TextFormat.capitalize(var4.name()), TextFormat.capitalize(this.tiers.get(var14)));
      }
   }

   private ItemStack m12(@NotNull Player var1, @NotNull ArmorPiece var2) {
      PlayerInventory var3 = var1.getInventory();

      return switch (var2) {
         case BOOTS -> var3.getBoots();
         case LEGGINGS -> var3.getLeggings();
         case CHESTPLATE -> this.plugin.glide().chestplate(var1);
      };
   }

   private int m21(@NotNull ArmorPiece var1, ItemStack var2) {
      if (var2 != null && !var2.getType().isAir()) {
         String var3 = var2.getType().name();
         String var4 = "_" + var1.name();
         if (!var3.endsWith(var4)) {
            return -1;
         } else {
            List var10000 = this.tiers;
            int var10003 = var3.length();
            int var6 = var4.length();
            int var5 = var10003;
            return var10000.indexOf(var3.substring(0, var5 + ~var6 + 1));
         }
      } else {
         return -1;
      }
   }

   public void rememberSword(@NotNull Player var1, int var2) {
      ItemStack var3 = var1.getInventory().getItem(var2);
      if (var3 != null && ItemFactory.isSword(var3.getType())) {
         this.lastSwordSlots.put(var1.getUniqueId(), var2);
      }
   }

   public void forgetSword(@NotNull UUID var1) {
      this.lastSwordSlots.remove(var1);
   }

   public int findSword(Player var1) {
      PlayerInventory var2 = var1.getInventory();
      ItemStack var3 = var2.getItemInMainHand();
      if (ItemFactory.isSword(var3.getType())) {
         this.lastSwordSlots.put(var1.getUniqueId(), var2.getHeldItemSlot());
         return var2.getHeldItemSlot();
      } else {
         Integer var4 = this.lastSwordSlots.get(var1.getUniqueId());
         if (var4 != null) {
            ItemStack var5 = var2.getItem(var4);
            if (var5 != null) {
               if (ItemFactory.isSword(var5.getType())) {
                  return var4;
               }
            }
         }

         int var9 = -1;
         ItemStack[] var6 = var2.getContents();

         for (int var7 = 0; var7 < var6.length; var7++) {
            ItemStack var8 = var6[var7];
            if (var8 != null && ItemFactory.isSword(var8.getType())) {
               if ("sword".equals(ItemFactory.tag(var8, this.plugin.keys().soulbound()))) {
                  return var7;
               }

               if (var9 < 0) {
                  var9 = var7;
               }
            }
         }

         return var9;
      }
   }

   public SwordUpgrade sharpen(Player var1) {
      int var2 = this.findSword(var1);
      if (var2 < 0) {
         return new SwordUpgrade(false, 0, true);
      } else {
         ItemStack var3 = var1.getInventory().getItem(var2);
         int var4 = var3.getEnchantmentLevel(Enchantment.SHARPNESS);
         if (var4 >= this.maxSharpness) {
            return new SwordUpgrade(false, var4, false);
         } else {
            var3.addUnsafeEnchantment(Enchantment.SHARPNESS, (var4 | 1) + (var4 & 1));
            var1.getInventory().setItem(var2, var3);
            return new SwordUpgrade(true, (var4 | 1) + (var4 & 1), false);
         }
      }
   }

   public SwordUpgrade protect(Player var1) {
      PlayerInventory var2 = var1.getInventory();
      ArmorPiece var3 = null;
      int var4 = Integer.MAX_VALUE;

      for (ArmorPiece var6 : this.order) {
         ItemStack var7 = this.m12(var1, var6);
         if (var7 != null && !var7.getType().isAir() && this.m21(var6, var7) >= 0) {
            int var8 = var7.getEnchantmentLevel(Enchantment.PROTECTION);
            if (var8 < this.maxProtection && var8 < var4) {
               var4 = var8;
               var3 = var6;
            }
         }
      }

      if (var3 == null) {
         boolean var12 = false;
         int var13 = 0;

         for (ArmorPiece var15 : this.order) {
            ItemStack var9 = this.m12(var1, var15);
            if (var9 != null && !var9.getType().isAir() && this.m21(var15, var9) >= 0) {
               var12 = true;
               var13 = Math.max(var13, var9.getEnchantmentLevel(Enchantment.PROTECTION));
            }
         }

         return new SwordUpgrade(false, var13, !var12);
      } else {
         ItemStack var11 = this.m12(var1, var3).clone();
         var11.addUnsafeEnchantment(Enchantment.PROTECTION, (var4 ^ 1) + ((var4 & 1) << 1));
         switch (var3) {
            case BOOTS:
               var2.setBoots(var11);
               break;
            case LEGGINGS:
               var2.setLeggings(var11);
               break;
            case CHESTPLATE:
               this.plugin.glide().replaceOriginal(var1, var11);
         }

         return new SwordUpgrade(true, (var4 | 1) + (var4 & 1), false);
      }
   }

   public boolean soulbound(ItemStack var1) {
      return ItemFactory.tag(var1, this.plugin.keys().soulbound()) != null;
   }
}
