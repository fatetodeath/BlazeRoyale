package lol.blazezroyale.npc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.core.PartyMenu;
import lol.blazezroyale.game.PartyCommands;
import lol.blazezroyale.match.MatchPhase;
import lol.blazezroyale.player.Menu;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class PageMenu extends Menu {
   private final int page;

   public PageMenu(RoyalePlugin var1, int var2) {
      super(var1);
      this.page = Math.max(0, var2);
   }

   private List<Player> m137(Player var1) {
      List var2 = this.plugin.parties().members(var1.getUniqueId());
      ArrayList var3 = new ArrayList();

      for (Player var5 : Bukkit.getOnlinePlayers()) {
         if (!var5.equals(var1)
            && !var2.contains(var5.getUniqueId())
            && !this.plugin.game().optedOut(var5.getUniqueId())
            && (this.plugin.game().state() != MatchPhase.TEAM_SELECT || this.plugin.game().inRoster(var5.getUniqueId()))) {
            var3.add(var5);
         }
      }

      var3.sort(Comparator.comparing(Player::getName, String.CASE_INSENSITIVE_ORDER));
      return var3;
   }

   private int m297(Player var1) {
      int var10001 = this.m137(var1).size();
      int var3 = CONTENT.length;
      int var2 = var10001;
      var2 = (var2 ^ var3) + ((var2 & var3) << 1);
      return Math.max(1, ((var2 & -2) - (~var2 & 1)) / CONTENT.length);
   }

   @Override
   public String title(Player var1) {
      int var2 = this.m297(var1);
      String var10000 = this.plugin.menus().getString("invite.title", "&8☀ Royale ┇ Invite [{page}/{pages}]");
      int var3 = this.page;
      return var10000.replace("{page}", String.valueOf(Math.min((var3 | 1) + (var3 & 1), var2))).replace("{pages}", String.valueOf(var2));
   }

   @Override
   public void build(Player var1) {
      List var2 = this.m137(var1);
      int var10001 = var2.size();
      int var12 = CONTENT.length;
      int var11 = var10001;
      var11 = (var11 | var12) + (var11 & var12);
      int var3 = Math.max(1, ((var11 & -2) - (~var11 & 1)) / CONTENT.length);
      int var4 = Math.min(this.page, (var3 & -2) - (~var3 & 1));
      int var5 = var4 * CONTENT.length;

      for (int var6 = 0; var6 < CONTENT.length && (var5 | var6) + (var5 & var6) < var2.size(); var6++) {
         Player var7 = (Player)var2.get((var5 | var6) + (var5 & var6));
         ItemStack var8 = this.icon("invite.player", Material.PLAYER_HEAD, true, new String[]{"{name}", var7.getName()});
         ItemStack var9 = ItemFactory.head(var7, "", List.of());
         ItemMeta var10 = var9.getItemMeta();
         if (var10 != null && var8.getItemMeta() != null) {
            var10.displayName(var8.getItemMeta().displayName());
            var10.lore(var8.getItemMeta().lore());
            var9.setItemMeta(var10);
         }

         this.set(CONTENT[var6], var9, (var2x, var3x) -> {
            PartyCommands.invite(this.plugin, var2x, Bukkit.getPlayer(var7.getUniqueId()));
            new PartyMenu(this.plugin).open(var2x);
         });
      }

      if (var4 > 0) {
         this.set(
            30,
            this.icon("previous-page", Material.RED_STAINED_GLASS_PANE, new String[0]),
            (var2x, var3x) -> new PageMenu(this.plugin, var4 + -2 + 1).open(var2x)
         );
      }

      this.returnButton(31, () -> new PartyMenu(this.plugin).open(var1));
      if (var4 < (var3 & -2) - (~var3 & 1)) {
         this.set(
            32,
            this.icon("next-page", Material.LIME_STAINED_GLASS_PANE, new String[0]),
            (var2x, var3x) -> new PageMenu(this.plugin, (var4 ^ 1) + ((var4 & 1) << 1)).open(var2x)
         );
      }
   }
}
