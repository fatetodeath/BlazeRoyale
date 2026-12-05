package lol.blazezroyale.command;

import java.util.List;
import lol.blazez.royale.RoyalePlugin;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Command;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Completer;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import lol.blazez.royale.libs.command.minecraft.command.target.CommandTarget;
import lol.blazezroyale.match.Match;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class DisguiseCommand {
   private final RoyalePlugin royalePlugin;

   public DisguiseCommand(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @Command(
      name = "disguise",
      aliases = {"nick"},
      permission = "royale.disguise",
      target = CommandTarget.PLAYER
   )
   public void handleDisguiseCommand(@NotNull Context<Player> var1) {
      Player var2 = (Player)var1.getSender();
      if (this.m138(var2)) {
         this.royalePlugin.messages().send(var2, "disguise-lobby-only");
      } else {
         String var3 = this.royalePlugin.getDisguiseService().disguise(var2);
         this.royalePlugin.hud().invalidateTags();
         this.royalePlugin.messages().send(var2, "disguised", "{name}", var3);
      }
   }

   @Command(
      name = "undisguise",
      aliases = {"unnick"},
      permission = "royale.disguise",
      target = CommandTarget.PLAYER
   )
   public void handleUndisguiseCommand(@NotNull Context<Player> var1) {
      Player var2 = (Player)var1.getSender();
      if (this.m138(var2)) {
         this.royalePlugin.messages().send(var2, "disguise-lobby-only");
      } else if (!this.royalePlugin.getDisguiseService().undisguise(var2)) {
         this.royalePlugin.messages().send(var2, "not-disguised");
      } else {
         this.royalePlugin.hud().invalidateTags();
         this.royalePlugin.messages().send(var2, "undisguised");
      }
   }

   @Completer(
      name = "disguise"
   )
   public List<String> tabCompleteDisguise(@NotNull Context<Player> var1) {
      return List.of();
   }

   @Completer(
      name = "undisguise"
   )
   public List<String> tabCompleteUndisguise(@NotNull Context<Player> var1) {
      return List.of();
   }

   private boolean m138(@NotNull Player var1) {
      Match var2 = this.royalePlugin.game().match();
      return var2 != null && !var2.ended() && var1.getWorld().equals(var2.world());
   }
}
