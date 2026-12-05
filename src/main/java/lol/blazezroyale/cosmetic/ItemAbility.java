package lol.blazezroyale.cosmetic;

import java.util.Locale;
import org.bukkit.Material;

public enum ItemAbility {
   FEATHER_BOOST("feather-boost", Material.FEATHER, false),
   SWITCHER_EGG("switcher-egg", Material.EGG, false),
   PORTAFORT("portafort", Material.BRICK, false),
   LAUNCH_PAD("launch-pad", Material.HEAVY_WEIGHTED_PRESSURE_PLATE, false),
   ANTI_PEARL_STICK("anti-pearl-stick", Material.STICK, true),
   ARMOR_UPGRADE("armor-upgrade", Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE, false),
   SHARPNESS_BOOK("sharpness-book", Material.ENCHANTED_BOOK, false),
   PROTECTION_BOOK("protection-book", Material.ENCHANTED_BOOK, false),
   TOTEM_BUNDLE("totem-bundle", Material.PAPER, false),
   SPEED_BOOST("speed-boost", Material.SUGAR, true),
   GRAVITY_GRENADE("gravity-grenade", Material.SLIME_BALL, false),
   HOTBAR_SCRAMBLER("hotbar-scrambler", Material.CROSSBOW, true),
   FIREBALL("fireball", Material.FIRE_CHARGE, false),
   REBOOT_CARD("reboot-card", Material.PAPER, true),
   HEAD("head", Material.PLAYER_HEAD, false);

   private final String id;
   public final Material fallback;
   public final boolean single;

   private ItemAbility(String var3, Material var4, boolean var5) {
      this.id = var3;
      this.fallback = var4;
      this.single = var5;
   }

   public String id() {
      return this.id;
   }

   public static ItemAbility parse(String var0) {
      if (var0 == null) {
         return null;
      } else {
         String var1 = var0.toLowerCase(Locale.ROOT).replace('_', '-');
         if (var1.startsWith("custom:")) {
            var1 = var1.substring(7);
         }

         for (ItemAbility var5 : values()) {
            if (var5.id.equals(var1)) {
               return var5;
            }
         }

         return null;
      }
   }
}