package lol.blazezroyale.mapart;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

public final class DurabilityRestore {
   private DurabilityRestore() {
   }

   public static void restoreDamage(ItemStack var0, int var1) {
      ItemMeta var2 = var0.getItemMeta();
      if (var2 instanceof Damageable var3) {
         var3.setDamage(Math.max(0, Math.min(var1, var3.getDamage())));
         var0.setItemMeta(var2);
      }
   }
}
