package lol.blazezroyale.game;

import lol.blazez.royale.RoyalePlugin;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Command;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import lol.blazez.royale.libs.command.minecraft.command.target.CommandTarget;
import lol.blazezroyale.match.Match;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class SpawnCommand {
   private final RoyalePlugin royalePlugin;

   public SpawnCommand(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @Command(
      name = "spawn",
      aliases = {"lobby"},
      target = CommandTarget.PLAYER
   )
   public void handleSpawnCommand(@NotNull Context<Player> var1) {
      Player var2 = (Player)var1.getSender();
      Match var3 = this.royalePlugin.game().match();
      if (var3 != null && var3.isAlive(var2)) {
         this.royalePlugin.messages().send(var2, "spawn-in-game");
      } else {
         if (var3 != null && var2.getWorld().equals(var3.world())) {
            this.royalePlugin.game().sendToLobby(var2);
         } else {
            var2.teleport(this.royalePlugin.game().lobby());
         }

         this.royalePlugin.messages().send(var2, "spawn-teleported");
      }
   }
}
