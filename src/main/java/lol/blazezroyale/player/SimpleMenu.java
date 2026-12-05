package lol.blazezroyale.player;

import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.mapart.MapArtMenu;
import lol.blazezroyale.match.Match;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class SimpleMenu extends Menu {
   public SimpleMenu(RoyalePlugin var1) {
      super(var1);
   }

   @Override
   public int rows() {
      return 3;
   }

   @Override
   public String title(Player var1) {
      return this.plugin.menus().getString("staff-admin.title", "&8☀ Royale ┇ Match Admin");
   }

   @Override
   public void build(Player var1) {
      Match var2 = this.plugin.game().match();
      boolean var3 = var2 != null && var2.frozen();
      this.set(10, this.icon("staff-admin.refill", Material.CHEST, new String[0]), (var1x, var2x) -> {
         Match var3x = this.plugin.game().match();
         if (var3x != null && !var3x.ended() && var3x.royale()) {
            var3x.refillChests();
            this.plugin.messages().send(var1x, "refill-forced");
         } else {
            this.plugin.messages().send(var1x, "no-royale-running");
         }
      });
      this.set(12, this.icon("staff-admin.airdrop", Material.FIREWORK_ROCKET, new String[0]), (var1x, var2x) -> {
         Match var3x = this.plugin.game().match();
         if (var3x != null) {
            if (!var3x.ended()) {
               if (var3x.royale()) {
                  if (var3x.launched()) {
                     var3x.getAirdropService().launch();
                     this.plugin.messages().send(var1x, "airdrop-forced");
                     return;
                  }
               }
            }
         }

         this.plugin.messages().send(var1x, "no-royale-running");
      });
      this.set(14, this.icon("staff-admin.unfreeze", Material.LIME_DYE, new String[0]), (var1x, var2x) -> {
         Match var3x = this.plugin.game().match();
         if (var3x != null && !var3x.ended()) {
            var3x.frozen(!var3x.frozen());
            this.plugin.messages().send(var1x, var3x.frozen() ? "admin-frozen" : "admin-unfrozen");
            new SimpleMenu(this.plugin).open(var1x);
         } else {
            this.plugin.messages().send(var1x, "not-running");
         }
      });
      this.set(16, this.icon("staff-admin.end", Material.TNT, new String[0]), (var1x, var2x) -> {
         var1x.closeInventory();
         this.plugin.game().stop(var1x);
      });
      this.returnButton(22, () -> new MapArtMenu(this.plugin, 0).open(var1));
   }
}
