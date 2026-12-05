package lol.blazezroyale.animation;

import java.util.ArrayList;
import java.util.List;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.cosmetic.CosmeticCategory;
import lol.blazezroyale.cosmetic.CosmeticItem;
import lol.blazezroyale.game.MapCategoryMenu;
import lol.blazezroyale.match.Effects;
import lol.blazezroyale.player.Menu;
import lol.blazezroyale.player.PlayerAccount;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class StoreMenu extends Menu {
   private final CosmeticCategory category;
   private final int page;

   public StoreMenu(RoyalePlugin var1, CosmeticCategory var2, int var3) {
      super(var1);
      this.category = var2;
      this.page = Math.max(0, var3);
   }

   private int m111() {
      int var10001 = this.plugin.cosmetics().all(this.category).size();
      int var2 = CONTENT.length;
      int var1 = var10001;
      var1 = (var1 ^ var2) + ((var1 & var2) << 1);
      return Math.max(1, ((var1 & -2) - (~var1 & 1)) / CONTENT.length);
   }

   @Override
   public String title(Player var1) {
      int var2 = this.m111();
      String var10000 = this.plugin
         .menus()
         .getString("cosmetics.title", "&8☀ Royale ┇ {category} [{page}/{pages}]")
         .replace("{category}", this.plugin.menus().getString("cosmetics.names." + this.category.id(), TextFormat.capitalize(this.category.id())));
      int var3 = this.page;
      return var10000.replace("{page}", String.valueOf(Math.min((var3 | 1) + (var3 & 1), var2))).replace("{pages}", String.valueOf(var2));
   }

   @Override
   public void build(Player var1) {
      List var2 = this.plugin.cosmetics().all(this.category);
      PlayerAccount var3 = this.plugin.data().get(var1);
      String var4 = this.plugin.menus().getString("cosmetics.accents." + this.category.id(), "00C1FF");
      int var5 = this.m111();
      int var6 = Math.min(this.page, (var5 & -2) - (~var5 & 1));
      int var7 = var6 * CONTENT.length;

      for (int var8 = 0; var8 < CONTENT.length && (var7 | var8) + (var7 & var8) < var2.size(); var8++) {
         CosmeticItem var9 = (CosmeticItem)var2.get((var7 | var8) + (var7 & var8));
         boolean var10 = var3.owns(this.category.id(), var9.id()) || var9.free(var1);
         boolean var11 = var9.id().equals(var3.selected(this.category.id()));
         String var12 = "cosmetics.equipped";
         ItemStack var14 = this.icon(
            var12, var9.material(), true, new String[]{"{name}", var9.name(), "{accent}", var4, "{price}", TextFormat.number((long)var9.price())}
         );
         ItemStack var15 = var9.stack();
         if (var15.getItemMeta() != null && var15.getItemMeta().hasItemModel()) {
            ItemMeta var16 = var14.getItemMeta();
            var16.setItemModel(var15.getItemMeta().getItemModel());
            var14.setItemMeta(var16);
         }

         ItemFactory.glint(var14, true);
         this.set(CONTENT[var8], var14, (var2x, var3x) -> this.m220(var2x, var9));
      }

      if (var6 > 0) {
         this.set(
            30,
            this.icon("previous-page", Material.RED_STAINED_GLASS_PANE, new String[0]),
            (var2x, var3x) -> new StoreMenu(this.plugin, this.category, (var6 & -2) - (~var6 & 1)).open(var2x)
         );
      }

      this.returnButton(31, () -> new MapCategoryMenu(this.plugin).open(var1));
      if (var6 < var5 + -2 + 1) {
         this.set(
            32,
            this.icon("next-page", Material.LIME_STAINED_GLASS_PANE, new String[0]),
            (var2x, var3x) -> new StoreMenu(this.plugin, this.category, (var6 ^ 1) + ((var6 & 1) << 1)).open(var2x)
         );
      }
   }

   private void m220(Player var1, CosmeticItem var2) {
      purchase(this.plugin, var1, var2, () -> new StoreMenu(this.plugin, this.category, this.page).open(var1));
   }

   public static void purchase(RoyalePlugin var0, Player var1, CosmeticItem var2, Runnable var3) {
      CosmeticCategory var4 = var2.category();
      PlayerAccount var5 = var0.data().get(var1);
      if (!var5.loaded()) {
         var0.messages().send(var1, "data-loading");
      } else {
         boolean var6 = var5.owns(var4.id(), var2.id()) || var2.free(var1);
         if (var2.id().equals(var5.selected(var4.id()))) {
            var5.select(var4.id(), null);
            var0.messages().send(var1, "shop-unequipped", "{cosmetic}", var2.name());
         } else {
            var5.select(var4.id(), var2.id());
            var0.messages().send(var1, "shop-equipped", "{cosmetic}", var2.name());
            Effects.sound(var1, "minecraft:item.armor.equip_generic", 1.0F, 1.2F);
         }

         var0.data().save(var5);
         var3.run();
      }
   }

   public static List<String> categoryIds() {
      ArrayList var0 = new ArrayList();

      for (CosmeticCategory var4 : CosmeticCategory.values()) {
         var0.add(var4.id());
      }

      return var0;
   }
}
