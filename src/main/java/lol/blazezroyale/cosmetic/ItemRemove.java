package lol.blazezroyale.cosmetic;

import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.inventory.ItemStack;

public final class ItemRemove {
   private ItemRemove() {
   }

   public static void remove(ItemStack var0) {
      try {
         var0.unsetData(DataComponentTypes.GLIDER);
      } catch (Throwable var2) {
      }
   }
}
