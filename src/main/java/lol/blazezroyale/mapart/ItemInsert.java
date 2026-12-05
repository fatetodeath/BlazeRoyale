package lol.blazezroyale.mapart;

import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.inventory.ItemStack;

public final class ItemInsert {
   private ItemInsert() {
   }

   public static void add(ItemStack var0) {
      try {
         var0.setData(DataComponentTypes.GLIDER);
      } catch (Throwable var2) {
      }
   }
}
