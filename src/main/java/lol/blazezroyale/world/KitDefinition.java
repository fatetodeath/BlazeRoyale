package lol.blazezroyale.world;

import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public record KitDefinition(String id, String name, Material icon, List<String> events, ItemStack[] contents) {
   public static final int SIZE = 41;

   public void apply(Player var1) {
      PlayerInventory var2 = var1.getInventory();
      var2.clear();
      ItemStack[] var3 = new ItemStack[41];

      for (int var4 = 0; var4 < 41 && var4 < this.contents.length; var4++) {
         var3[var4] = this.contents[var4] == null ? null : this.contents[var4].clone();
      }

      var2.setContents(var3);
      var1.updateInventory();
   }

   public boolean supports(String var1) {
      return this.events.contains(var1);
   }
}
