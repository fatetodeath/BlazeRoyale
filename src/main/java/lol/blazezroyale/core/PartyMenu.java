package lol.blazezroyale.core;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.game.PartyCommands;
import lol.blazezroyale.match.MatchManager;
import lol.blazezroyale.match.MatchPhase;
import lol.blazezroyale.npc.PageMenu;
import lol.blazezroyale.party.Party;
import lol.blazezroyale.party.PartyManager;
import lol.blazezroyale.player.Menu;
import lol.blazezroyale.world.SkullMerge;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

public final class PartyMenu extends Menu {
   private static final int[] MEMBER_SLOTS = new int[]{10, 11, 12, 13, 14, 15};
   private static final int[] INVITE_SLOTS = new int[]{19, 20, 21, 22, 23, 24, 25};

   public PartyMenu(RoyalePlugin var1) {
      super(var1);
   }

   public static boolean tryOpen(RoyalePlugin var0, Player var1) {
      MatchManager var2 = var0.game();
      if (var2.mode() != null && (var2.state() == MatchPhase.COUNTDOWN || var2.state() == MatchPhase.TEAM_SELECT)) {
         if (var2.mode().teamSize() <= 1) {
            var0.messages().send(var1, "team-solo");
            return false;
         } else {
            new PartyMenu(var0).open(var1);
            return true;
         }
      } else {
         var0.messages().send(var1, "team-closed");
         return false;
      }
   }

   private int size() {
      return this.plugin.game().mode() == null ? 1 : this.plugin.game().mode().teamSize();
   }

   @Override
   public String title(Player var1) {
      return this.plugin
         .menus()
         .getString("team.title", "&8☀ Royale ┇ Team [{size}/{max}]")
         .replace("{max}", String.valueOf(this.size()))
         .replace("{size}", String.valueOf(this.plugin.parties().members(var1.getUniqueId()).size()));
   }

   @Override
   public void build(Player var1) {
      UUID var2 = var1.getUniqueId();
      PartyManager var3 = this.plugin.parties();
      List var4 = var3.members(var2);
      Party var5 = var3.party(var2);
      UUID var6 = var5 == null ? var2 : var5.leader();
      boolean var7 = var6.equals(var2);
      int var8 = Math.min(this.size(), MEMBER_SLOTS.length);
      ArrayList var9 = new ArrayList();
      var9.add(var6);

      for (UUID var11 : (java.util.Collection<UUID>) (var4)) {
         if (!var11.equals(var6)) {
            var9.add(var11);
         }
      }

      for (int var18 = 0; var18 < var8; var18++) {
         int var20 = MEMBER_SLOTS[var18];
         if (var18 < var9.size()) {
            UUID var12 = (UUID)var9.get(var18);
            OfflinePlayer var13 = Bukkit.getOfflinePlayer(var12);
            String var14 = var13.getName() == null ? "?" : var13.getName();
            String var15 = var12.equals(var6) ? "team.leader" : "team.member";
            ItemStack var16 = this.icon(var15, Material.PLAYER_HEAD, true, new String[]{"{name}", var14});
            ItemStack var17 = ItemFactory.head(var13, "", List.of());
            var17.setItemMeta(SkullMerge.mergeHead(var17, var16));
            this.set(var20, var17, (var4x, var5x) -> {
               if (!var12.equals(var2) && var5x.isShiftClick()) {
                  PartyCommands.kick(this.plugin, var4x, var12);
               }
            });
         } else {
            this.set(
               var20, this.icon("team.empty", Material.LIME_STAINED_GLASS_PANE, new String[0]), (var1x, var2x) -> new PageMenu(this.plugin, 0).open(var1x)
            );
         }
      }

      if (var5 != null) {
         this.set(16, this.icon("team.leave", Material.RED_STAINED_GLASS_PANE, new String[0]), (var1x, var2x) -> PartyCommands.leave(this.plugin, var1x));
      }

      List var19 = var3.inviters(var2);

      for (int var21 = 0; var21 < Math.min(var19.size(), INVITE_SLOTS.length); var21++) {
         UUID var23 = (UUID)var19.get(var21);
         OfflinePlayer var24 = Bukkit.getOfflinePlayer(var23);
         String var25 = var24.getName() == null ? "?" : var24.getName();
         ItemStack var26 = this.icon("team.invite", Material.PLAYER_HEAD, true, new String[]{"{name}", var25});
         ItemStack var27 = ItemFactory.head(var24, "", List.of());
         var27.setItemMeta(SkullMerge.mergeHead(var27, var26));
         this.set(INVITE_SLOTS[var21], var27, (var2x, var3x) -> {
            if (var3x != ClickType.SHIFT_LEFT && var3x != ClickType.SHIFT_RIGHT) {
               PartyCommands.accept(this.plugin, var2x, var23);
            } else {
               PartyCommands.deny(this.plugin, var2x, var23);
            }
         });
      }

      String var22 = this.plugin.game().mode() == null ? "" : this.plugin.game().mode().name();
      this.set(31, this.icon("team.info", Material.WRITABLE_BOOK, new String[]{"{mode}", var22, "{max}", String.valueOf(this.size())}), null);
      this.returnButton(27, null);
   }
}
