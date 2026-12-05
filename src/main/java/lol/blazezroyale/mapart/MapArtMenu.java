package lol.blazezroyale.mapart;

import java.util.List;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.player.Menu;
import lol.blazezroyale.player.SimpleMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class MapArtMenu extends Menu {
   private final int page;

   public MapArtMenu(RoyalePlugin var1, int var2) {
      super(var1);
      this.page = Math.max(0, var2);
   }

   @Override
   public String title(Player var1) {
      int var10001 = this.plugin.getStaffService().targets().size();
      int var4 = CONTENT.length;
      int var3 = var10001;
      var3 = (var3 ^ var4) + ((var3 & var4) << 1);
      int var2 = Math.max(1, ((var3 & -2) - (~var3 & 1)) / CONTENT.length);
      String var10000 = this.plugin.menus().getString("staff.title", "&8☀ Royale ┇ Staff [{page}/{pages}]");
      var3 = this.page;
      return var10000.replace("{page}", String.valueOf(Math.min((var3 | 1) + (var3 & 1), var2))).replace("{pages}", String.valueOf(var2));
   }

   @Override
   public void build(Player var1) {
      List var2 = this.plugin.getStaffService().targets();
      int var10001 = var2.size();
      int var13 = CONTENT.length;
      int var12 = var10001;
      var12 = (var12 ^ var13) + ((var12 & var13) << 1);
      int var3 = Math.max(1, ((var12 & -2) - (~var12 & 1)) / CONTENT.length);
      int var4 = Math.min(this.page, (var3 & -2) - (~var3 & 1));
      int var5 = var4 * CONTENT.length;
      boolean var6 = this.plugin.getStaffService().visible(var1.getUniqueId());

      for (int var7 = 0; var7 < CONTENT.length && (var5 ^ var7) + ((var5 & var7) << 1) < var2.size(); var7++) {
         Player var8 = (Player)var2.get((var5 | var7) + (var5 & var7));
         ItemStack var9 = this.icon(
            "staff.player",
            Material.PLAYER_HEAD,
            true,
            new String[]{"{name}", var8.getName(), "{health}", String.valueOf((int)Math.ceil(var8.getHealth())), "{mode}", var6 ? "visible" : "invisible"}
         );
         ItemStack var10 = ItemFactory.head(var8, "", List.of());
         ItemMeta var11 = var10.getItemMeta();
         if (var11 != null && var9.getItemMeta() != null) {
            var11.displayName(var9.getItemMeta().displayName());
            var11.lore(var9.getItemMeta().lore());
            var10.setItemMeta(var11);
         }

         this.set(CONTENT[var7], var10, (var2x, var3x) -> {
            var2x.closeInventory();
            this.plugin.getStaffService().watch(var2x, var8);
         });
      }

      this.set(27, this.icon("staff.mode-visible", Material.ENDER_EYE, new String[0]), (var2x, var3x) -> {
         this.plugin.getStaffService().toggleVisible(var2x);
         new MapArtMenu(this.plugin, var4).open(var2x);
      });
      this.set(35, this.icon("staff.admin", Material.COMMAND_BLOCK, new String[0]), (var1x, var2x) -> {
         if (var1x.hasPermission("royale.staff.admin")) {
            new SimpleMenu(this.plugin).open(var1x);
         }
      });
      if (var4 > 0) {
         this.set(
            30,
            this.icon("previous-page", Material.RED_STAINED_GLASS_PANE, new String[0]),
            (var2x, var3x) -> new MapArtMenu(this.plugin, var4 + -2 + 1).open(var2x)
         );
      }

      this.set(31, this.icon("staff.leave", Material.GLOBE_BANNER_PATTERN, new String[0]), (var1x, var2x) -> {
         var1x.closeInventory();
         this.plugin.getStaffService().leave(var1x);
      });
      if (var4 < (var3 & -2) - (~var3 & 1)) {
         this.set(
            32,
            this.icon("next-page", Material.LIME_STAINED_GLASS_PANE, new String[0]),
            (var2x, var3x) -> new MapArtMenu(this.plugin, (var4 ^ 1) + ((var4 & 1) << 1)).open(var2x)
         );
      }
   }
}
