package lol.blazezroyale.game;

import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.StoreMenu;
import lol.blazezroyale.cosmetic.CosmeticCategory;
import lol.blazezroyale.menu.LayoutMenu;
import lol.blazezroyale.player.Menu;
import lol.blazezroyale.player.PlayerAccount;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class MapCategoryMenu extends Menu {
   private static final int[] CATEGORY_SLOTS = new int[]{10, 12, 14, 16};

   public MapCategoryMenu(RoyalePlugin var1) {
      super(var1);
   }

   @Override
   public String title(Player var1) {
      PlayerAccount var2 = this.plugin.data().get(var1);
      return this.plugin.menus().getString("shop.title", "&8☀ Royale ┇ Cosmetics [{coins} Coins]").replace("{coins}", TextFormat.shorten((long)var2.coins()));
   }

   @Override
   public void build(Player var1) {
      this.set(CATEGORY_SLOTS[0], this.icon("shop.daily", Material.CLOCK, new String[0]), (var1x, var2x) -> new LayoutMenu(this.plugin).open(var1x));
      CosmeticCategory[] var2 = CosmeticCategory.values();

      for (int var3 = 0; var3 < var2.length && (var3 ^ 1) + ((var3 & 1) << 1) < CATEGORY_SLOTS.length; var3++) {
         CosmeticCategory var4 = var2[var3];
         this.set(
            CATEGORY_SLOTS[(var3 ^ 1) + ((var3 & 1) << 1)],
            this.icon("shop.categories." + var4.id(), var4.icon(), new String[0]),
            (var2x, var3x) -> new StoreMenu(this.plugin, var4, 0).open(var2x)
         );
      }

      PlayerAccount var6 = this.plugin.data().get(var1);
      this.set(22, this.icon("shop.balance", Material.SUNFLOWER, new String[]{"{coins}", TextFormat.number((long)var6.coins())}), null);
      this.returnButton(27, null);
   }
}
