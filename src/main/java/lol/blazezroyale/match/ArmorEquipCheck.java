package lol.blazezroyale.match;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Equippable;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public final class ArmorEquipCheck {
   private ArmorEquipCheck() {
   }

   public static boolean canEquipChest(ItemStack var0) {
      try {
         Equippable var1 = (Equippable)var0.getData(DataComponentTypes.EQUIPPABLE);
         if (var1 != null) {
            if (var1.slot() == EquipmentSlot.CHEST) {
               return true;
            }
         }

         return false;
      } catch (Throwable var2) {
         return false;
      }
   }
}
