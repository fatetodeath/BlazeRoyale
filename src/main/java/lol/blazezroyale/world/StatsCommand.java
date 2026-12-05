package lol.blazezroyale.world;

import java.util.List;
import java.util.Locale;
import lol.blazez.royale.RoyalePlugin;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Command;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Completer;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import lol.blazez.royale.libs.command.minecraft.command.target.CommandTarget;
import lol.blazezroyale.player.SlotMenu;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class StatsCommand {
   private final RoyalePlugin royalePlugin;

   public StatsCommand(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @Command(
      name = "stats",
      aliases = {"stat"},
      target = CommandTarget.PLAYER
   )
   public void handleStatsCommand(@NotNull Context<Player> var1) {
      String[] var2 = var1.getArgs();
      SlotMenu.openFor(this.royalePlugin, (Player)var1.getSender(), var2.length == 0 ? null : var2[0]);
   }

   @Completer(
      name = "stats"
   )
   public List<String> completeStatsCommand(@NotNull Context<Player> var1) {
      if (var1.getArgs().length > 1) {
         return List.of();
      } else {
         String var2 = var1.getArgs().length == 0 ? "" : var1.getArg(0).toLowerCase(Locale.ROOT);
         return Bukkit.getOnlinePlayers().stream().<String>map(Player::getName).filter(var1x -> {
            return var1x.toLowerCase(Locale.ROOT).startsWith(var2);
         }).toList();
      }
   }
}
