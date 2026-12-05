package lol.blazezroyale.cosmetic;

import java.util.Locale;
import org.bukkit.Material;

public enum CosmeticCategory {
   HATS("hats", Material.DRAGON_HEAD),
   KILL_EFFECTS("kill-effects", Material.DIAMOND_SWORD),
   VICTORY_EFFECTS("victory-effects", Material.FIREWORK_ROCKET);

   private final String id;
   private final Material icon;

   private CosmeticCategory(String var3, Material var4) {
      this.id = var3;
      this.icon = var4;
   }

   public String id() {
      return this.id;
   }

   public Material icon() {
      return this.icon;
   }

   public static CosmeticCategory parse(String var0) {
      if (var0 == null) {
         return null;
      } else {
         String var1 = var0.toLowerCase(Locale.ROOT).replace('_', '-');

         for (CosmeticCategory var5 : values()) {
            if (var5.id.equals(var1)) {
               return var5;
            }
         }

         return null;
      }
   }
}
