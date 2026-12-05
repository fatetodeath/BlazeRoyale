package lol.blazezroyale.match;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public final class DamageRead {
   private DamageRead() {
   }

   public static int damage(ItemStack var0) {
      return var0.getItemMeta() instanceof Damageable var2 ? var2.getDamage() : -1;
   }
}
