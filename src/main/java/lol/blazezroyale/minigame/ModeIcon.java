package lol.blazezroyale.minigame;

import org.bukkit.Material;

public final class ModeIcon {
   private ModeIcon() {
   }

   public static Material modeIcon(int var0) {
      return switch (var0) {
         case 1 -> Material.IRON_SWORD;
         case 2 -> Material.GOLDEN_SWORD;
         case 3 -> Material.DIAMOND_SWORD;
         case 4 -> Material.NETHERITE_SWORD;
         default -> Material.NAME_TAG;
      };
   }
}
