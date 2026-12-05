package lol.blazezroyale.player;

import java.util.List;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.match.MatchManager;
import lol.blazezroyale.minigame.ModeIcon;
import lol.blazezroyale.party.GameMode;
import lol.blazezroyale.world.KitDefinition;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class PlayMenu extends Menu {
   public PlayMenu(RoyalePlugin var1) {
      super(var1);
   }

   public static void tryOpen(RoyalePlugin var0, Player var1) {
      MatchManager var2 = var0.game();
      if (!var2.modeVoteOpen() && !var2.eventVoteOpen() && !var2.kitVoteOpen()) {
         var0.messages().send(var1, "vote-none");
      } else {
         new PlayMenu(var0).open(var1);
      }
   }

   private boolean modes() {
      return this.plugin.game().modeVoteOpen();
   }

   private boolean kits() {
      return !this.plugin.game().modeVoteOpen() && !this.plugin.game().eventVoteOpen() && this.plugin.game().kitVoteOpen();
   }

   @Override
   public String title(Player var1) {
      String var2 = this.modes() ? "vote.title-mode" : (this.kits() ? "vote.title-kit" : "vote.title-event");
      return this.plugin.menus().getString(var2, "&8☀ Royale ┇ Vote");
   }

   @Override
   public void build(Player var1) {
      MatchManager var2 = this.plugin.game();
      boolean var3 = this.kits();
      String var4 = var2.voteOf(var1, var3);
      if (this.modes()) {
         List var5 = var2.voteModes();
         String var6 = var2.modeVoteOf(var1);
         int var7 = 0;

         while (true) {
            if (var7 >= var5.size()) {
               break;
            }

            if (var7 >= CONTENT.length) {
               break;
            }

            GameMode var8 = (GameMode)var5.get(var7);
            boolean var9 = var8.id().equals(var6);
            ItemStack var10 = this.icon(
               "vote.option-voted",
               ModeIcon.modeIcon(var8.teamSize()),
               true,
               new String[]{"{name}", var8.name(), "{votes}", String.valueOf(var2.modeVotes(var8.id())), "{accent}", "FFAA55"}
            );
            ItemFactory.glint(var10, true);
            this.set(CONTENT[var7], var10, (var2x, var3x) -> this.plugin.game().voteMode(var2x, var8.id(), var8.name()));
            var7++;
         }
      } else {
         List var11 = var2.voteKits();

         for (int var12 = 0; var12 < var11.size(); var12++) {
            if (var12 >= CONTENT.length) {
               break;
            }

            KitDefinition var13 = (KitDefinition)var11.get(var12);
            boolean var14 = var13.id().equals(var4);
            ItemStack var15 = this.icon(
               "vote.option-voted",
               var13.icon(),
               true,
               new String[]{"{name}", var13.name(), "{votes}", String.valueOf(var2.votes(true, var13.id())), "{accent}", "FF55FF"}
            );
            ItemFactory.glint(var15, true);
            this.set(CONTENT[var12], var15, (var2x, var3x) -> this.plugin.game().vote(var2x, true, var13.id(), var13.name()));
         }
      }

      this.returnButton(31, null);
   }
}
