package lol.blazezroyale.world;

import lol.blazezroyale.player.Menu;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

public final class ClickGuard implements Listener {
   @EventHandler
   public void onClick(InventoryClickEvent var1) {
      Inventory var2 = var1.getInventory();
      if (var2.getHolder() instanceof Menu var3) {
         var1.setCancelled(true);
         Inventory var7 = var1.getClickedInventory();
         if (var1.getWhoClicked() instanceof Player var5 && var7 != null && var7.equals(var2)) {
            var3.click(var5, var1.getSlot(), var1.getClick());
         }
      }
   }

   @EventHandler
   public void onDrag(InventoryDragEvent var1) {
      if (var1.getInventory().getHolder() instanceof Menu) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onClose(InventoryCloseEvent var1) {
      if (var1.getInventory().getHolder() instanceof Menu var2 && var1.getPlayer() instanceof Player var3) {
         Menu.closed(var3, var2);
      }
   }
}
