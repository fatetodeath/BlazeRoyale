package lol.blazezroyale.cosmetic;

import java.util.Locale;
import lol.blazezroyale.command.Branding;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public record CosmeticItem(
   CosmeticCategory category,
   String id,
   String name,
   Material material,
   int price,
   String permission,
   String effect,
   String itemModel,
   boolean reward,
   boolean glint
) {
   public boolean free(Player var1) {
      return this.price <= 0 && !this.reward || this.permission != null && !this.permission.isBlank() && var1.hasPermission(this.permission);
   }

   public ItemStack stack() {
      ItemStack var1 = new ItemStack(this.material);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 == null) {
         return var1;
      } else {
         if (this.itemModel != null && !this.itemModel.isBlank() && Branding.pack()) {
            NamespacedKey var3 = NamespacedKey.fromString(this.itemModel.trim().toLowerCase(Locale.ROOT));
            if (var3 != null) {
               try {
                  var2.setItemModel(var3);
               } catch (Throwable var5) {
               }
            }
         }

         if (this.glint) {
            var2.setEnchantmentGlintOverride(true);
         }

         var1.setItemMeta(var2);
         return var1;
      }
   }
}
