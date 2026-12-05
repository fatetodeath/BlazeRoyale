package lol.blazezroyale.cosmetic;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lol.blazez.royale.RoyalePlugin;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Command;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Completer;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import lol.blazez.royale.libs.command.minecraft.command.target.CommandTarget;
import lol.blazezroyale.game.PartyCommands;
import lol.blazezroyale.match.TextCodec;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class TeamCommand {
   private static final List<String> SUBCOMMANDS = List.of("invite", "leave", "kick");
   private final RoyalePlugin royalePlugin;

   public TeamCommand(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @Command(
      name = "team",
      aliases = {"party"},
      target = CommandTarget.PLAYER
   )
   public void handleTeamCommand(@NotNull Context<Player> var1) {
      Player var2 = (Player)var1.getSender();
      String[] var3 = var1.getArgs();
      if (var3.length == 0) {
         this.m37(var2);
      } else {
         String var4 = var3[0].toLowerCase(Locale.ROOT);
         switch (var4) {
            case "invite":
               if (var3.length < 2) {
                  this.m37(var2);
                  return;
               }

               PartyCommands.invite(this.royalePlugin, var2, Bukkit.getPlayerExact(var3[1]));
               break;
            case "leave":
               PartyCommands.leave(this.royalePlugin, var2);
               break;
            case "kick":
               if (var3.length < 2) {
                  this.m37(var2);
                  return;
               }

               Player var6 = Bukkit.getPlayerExact(var3[1]);
               if (var6 == null) {
                  this.royalePlugin.messages().send(var2, "unknown-player");
                  return;
               }

               PartyCommands.kick(this.royalePlugin, var2, var6.getUniqueId());
               break;
            default:
               this.m37(var2);
         }
      }
   }

   @Completer(
      name = "team"
   )
   public List<String> completeTeamCommand(@NotNull Context<Player> var1) {
      String[] var2 = var1.getArgs();
      if (var2.length <= 1) {
         String var11 = var2.length == 0 ? "" : var1.getArg(0).toLowerCase(Locale.ROOT);
         return SUBCOMMANDS.stream().filter(var1x -> var1x.startsWith(var11)).toList();
      } else if (var2.length != 2) {
         return List.of();
      } else {
         Player var3 = (Player)var1.getSender();
         String var4 = var1.getArg(1).toLowerCase(Locale.ROOT);
         ArrayList var5 = new ArrayList();
         String var6 = var2[0].toLowerCase(Locale.ROOT);
         switch (var6) {
            case "invite":
               List var12 = this.royalePlugin.parties().members(var3.getUniqueId());

               for (Player var14 : Bukkit.getOnlinePlayers()) {
                  if (!var12.contains(var14.getUniqueId()) && var14.getName().toLowerCase(Locale.ROOT).startsWith(var4)) {
                     var5.add(var14.getName());
                  }
               }
               break;
            case "kick":
               for (UUID var9 : this.royalePlugin.parties().members(var3.getUniqueId())) {
                  Player var10 = Bukkit.getPlayer(var9);
                  if (var10 != null && !var10.equals(var3) && var10.getName().toLowerCase(Locale.ROOT).startsWith(var4)) {
                     var5.add(var10.getName());
                  }
               }
         }

         return var5;
      }
   }

   private void m37(@NotNull Player var1) {
      for (String var4 : List.of(
         "&r",
         "&#FF55FF&lTEAM COMMANDS",
         "&r",
         "&#ff0000&l<> &7- Required, &a&l[] &7- Optional.",
         "&r",
         "&#FF55FF• /team invite <player> - &fInvite a player or accept their invite",
         "&#FF55FF• /team leave - &fLeave your team",
         "&#FF55FF• /team kick <player> - &fRemove a player from your team",
         "&r"
      )) {
         var1.sendMessage(TextCodec.translate(var4));
      }
   }
}
