package lol.blazezroyale.match;

import java.util.List;
import java.util.Locale;
import lol.blazez.royale.RoyalePlugin;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Command;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Completer;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class PingCommand {
   private final RoyalePlugin royalePlugin;

   public PingCommand(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @Command(
      name = "ping",
      aliases = {"ms", "latency"}
   )
   public void handlePingCommand(@NotNull Context<CommandSender> var1) {
      CommandSender var2 = (CommandSender)var1.getSender();
      String[] var3 = var1.getArgs();
      if (var3.length == 0) {
         if (var2 instanceof Player var5) {
            this.royalePlugin.messages().send(var5, "ping-self", "{ping}", String.valueOf(var5.getPing()));
         } else {
            this.royalePlugin.messages().send(var2, "players-only");
         }
      } else {
         Player var4 = Bukkit.getPlayerExact(var3[0]);
         if (var4 == null) {
            this.royalePlugin.messages().send(var2, "unknown-player");
         } else {
            this.royalePlugin.messages().send(var2, "ping-other", "{player}", var4.getName(), "{ping}", String.valueOf(var4.getPing()));
         }
      }
   }

   @Completer(
      name = "ping"
   )
   public List<String> completePingCommand(@NotNull Context<CommandSender> var1) {
      if (var1.getArgs().length > 1) {
         return List.of();
      } else {
         String var2 = var1.getArgs().length == 0 ? "" : var1.getArg(0).toLowerCase(Locale.ROOT);
         return Bukkit.getOnlinePlayers().stream().<String>map(Player::getName).filter(var1x -> var1x.toLowerCase(Locale.ROOT).startsWith(var2)).toList();
      }
   }
}
