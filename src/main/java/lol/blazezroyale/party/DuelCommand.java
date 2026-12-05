package lol.blazezroyale.party;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lol.blazez.royale.RoyalePlugin;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Command;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Completer;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import lol.blazez.royale.libs.command.minecraft.command.target.CommandTarget;
import lol.blazezroyale.match.TextCodec;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class DuelCommand {
   private final RoyalePlugin royalePlugin;

   public DuelCommand(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @Command(
      name = "duel",
      permission = "royale.duel",
      target = CommandTarget.PLAYER
   )
   public void handleDuelCommand(@NotNull Context<Player> var1) {
      Player var2 = (Player)var1.getSender();
      String[] var3 = var1.getArgs();
      if (var3.length == 0) {
         this.m319(var2);
      } else {
         String var4 = var3[0].toLowerCase(Locale.ROOT);
         byte var5 = -1;
         switch (var4.hashCode()) {
            case -1423461112:
               if (var4.equals("accept")) {
                  var5 = 0;
               }
               break;
            case -1367724422:
               if (var4.equals("cancel")) {
                  var5 = 2;
               }
               break;
            case 3079692:
               if (var4.equals("deny")) {
                  var5 = 1;
               }
         }

         switch (var5) {
            case 0:
               this.royalePlugin.getDuelService().accept(var2, var3.length >= 2 ? var3[1] : null);
               break;
            case 1:
               this.royalePlugin.getDuelService().deny(var2);
               break;
            case 2:
               this.royalePlugin.getDuelService().cancel(var2);
               break;
            default:
               Player var6 = Bukkit.getPlayerExact(var3[0]);
               if (var6 == null) {
                  this.royalePlugin.messages().send(var2, "unknown-player");
                  return;
               }

               GameMode var7 = this.royalePlugin.getDuelService().mode(var3.length >= 2 ? var3[1] : "solo");
               if (var7 == null) {
                  this.royalePlugin.messages().send(var2, "unknown-mode", "{mode}", var3.length >= 2 ? var3[1] : "");
                  return;
               }

               this.royalePlugin.getDuelService().challenge(var2, var6, var7);
         }
      }
   }

   @Completer(
      name = "duel"
   )
   public List<String> tabComplete(@NotNull Context<Player> var1) {
      String[] var2 = var1.getArgs();
      Player var3 = (Player)var1.getSender();
      if (var2.length <= 1) {
         String var8 = var2.length == 0 ? "" : var1.getArg(0).toLowerCase(Locale.ROOT);
         ArrayList<String> var9 = new ArrayList<>(List.of("accept", "deny", "cancel"));

         for (Player var7 : Bukkit.getOnlinePlayers()) {
            if (!var7.equals(var3)) {
               var9.add(var7.getName());
            }
         }

         return var9.stream().filter(var1x -> var1x.toLowerCase(Locale.ROOT).startsWith(var8)).toList();
      } else {
         String var4 = var2[0].toLowerCase(Locale.ROOT);
         if (var2.length == 2 && var4.equals("accept")) {
            return this.royalePlugin.getDuelService().challengers(var3);
         } else if (var2.length == 2 && !var4.equals("deny") && !var4.equals("cancel")) {
            String var5 = var1.getArg(1).toLowerCase(Locale.ROOT);
            return this.royalePlugin.getDuelService().modeNames().stream().filter(var1x -> var1x.startsWith(var5)).toList();
         } else {
            return List.of();
         }
      }
   }

   private void m319(@NotNull Player var1) {
      var1.sendMessage(this.royalePlugin.messages().raw("duel-usage-header"));

      for (String var3 : List.of(
         "• /duel <player> [solo|duo|trio|squad] - &fChallenge a player",
         "• /duel accept [player] - &fAccept a challenge",
         "• /duel deny - &fDeny a challenge",
         "• /duel cancel - &fCancel your challenge"
      )) {
         var1.sendMessage(TextCodec.translate("&#FF55FF" + var3));
      }
   }
}
