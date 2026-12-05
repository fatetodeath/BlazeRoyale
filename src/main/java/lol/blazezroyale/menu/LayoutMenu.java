package lol.blazezroyale.menu;

import java.util.List;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.StoreMenu;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.cosmetic.CosmeticCategory;
import lol.blazezroyale.cosmetic.CosmeticItem;
import lol.blazezroyale.game.MapCategoryMenu;
import lol.blazezroyale.player.Menu;
import lol.blazezroyale.player.PlayerAccount;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

public final class LayoutMenu extends Menu {
   private static final int[][] LAYOUTS = new int[][]{
      {13}, {12, 14}, {11, 13, 15}, {10, 12, 14, 16}, {11, 12, 13, 14, 15}, {10, 11, 12, 14, 15, 16}, {10, 11, 12, 13, 14, 15, 16}
   };

   public LayoutMenu(@NotNull RoyalePlugin var1) {
      super(var1);
   }

   @Override
   public String title(Player var1) {
      return this.plugin.menus().getString("daily-shop.title", "ᴅᴀɪʟʏ ꜱʜᴏᴘ");
   }

   @Override
   public void build(Player var1) {
      List var2 = this.plugin.hatShop().today();
      PlayerAccount var3 = this.plugin.data().get(var1);
      if (var2.isEmpty()) {
         this.set(13, this.icon("daily-shop.empty", Material.BARRIER, new String[0]), null);
      }

      int[][] var10000 = LAYOUTS;
      int var7 = Math.min(LAYOUTS.length, Math.max(1, var2.size()));
      int[] var4 = var10000[(var7 & -2) - (~var7 & 1)];

      for (int var5 = 0; var5 < var2.size() && var5 < var4.length; var5++) {
         CosmeticItem var6 = (CosmeticItem)var2.get(var5);
         this.set(
            var4[var5],
            this.m275(var1, var3, var6),
            (var2x, var3x) -> StoreMenu.purchase(this.plugin, var2x, var6, () -> new LayoutMenu(this.plugin).open(var2x))
         );
      }

      this.set(
         22, this.icon("daily-shop.refresh", Material.CLOCK, new String[]{"{time}", TextFormat.duration(this.plugin.hatShop().secondsUntilRefresh())}), null
      );
      this.set(
         31,
         this.icon("daily-shop.all-hats", Material.PAPER, new String[0]),
         (var1x, var2x) -> new StoreMenu(this.plugin, CosmeticCategory.HATS, 0).open(var1x)
      );
      this.returnButton(27, () -> new MapCategoryMenu(this.plugin).open(var1));
   }

   @NotNull
   private ItemStack m275(@NotNull Player var1, @NotNull PlayerAccount var2, @NotNull CosmeticItem var3) {
      boolean var4 = var2.owns(CosmeticCategory.HATS.id(), var3.id()) || var3.free(var1);
      boolean var5 = var3.id().equals(var2.selected(CosmeticCategory.HATS.id()));
      String var6 = "daily-shop.equipped";
      ItemStack var7 = this.icon(var6, var3.material(), true, new String[]{"{name}", var3.name(), "{price}", TextFormat.number((long)var3.price())});
      ItemStack var8 = var3.stack();
      ItemMeta var9 = var8.getItemMeta();
      if (var9 != null && var9.hasItemModel()) {
         ItemMeta var10 = var7.getItemMeta();
         var10.setItemModel(var9.getItemModel());
         var7.setItemMeta(var10);
      }

      ItemFactory.glint(var7, true);
      return var7;
   }
}
