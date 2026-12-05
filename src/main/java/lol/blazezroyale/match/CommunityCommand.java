package lol.blazezroyale.match;

import lol.blazez.royale.RoyalePlugin;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Command;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public final class CommunityCommand {
   private final RoyalePlugin royalePlugin;

   public CommunityCommand(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @Command(
      name = "discord"
   )
   public void handleDiscordCommand(@NotNull Context<CommandSender> var1) {
      this.m66((CommandSender)var1.getSender(), "discord");
   }

   @Command(
      name = "store",
      aliases = {"buy"}
   )
   public void handleStoreCommand(@NotNull Context<CommandSender> var1) {
      this.m66((CommandSender)var1.getSender(), "store");
   }

   private void m66(@NotNull CommandSender var1, @NotNull String var2) {
      String var3 = this.royalePlugin.config().getString("links." + var2, "");
      if (var3 != null && !var3.isBlank()) {
         String var4 = var3.startsWith("http") ? var3 : "https://" + var3;
         String var5 = this.royalePlugin.messages().prefix() + this.royalePlugin.messages().raw("link-" + var2, "{link}", var3);
         var1.sendMessage(
            TextCodec.component(var5)
               .clickEvent(ClickEvent.openUrl(var4))
               .hoverEvent(HoverEvent.showText(TextCodec.component(this.royalePlugin.messages().raw("link-hover"))))
         );
      } else {
         this.royalePlugin.messages().send(var1, "link-missing");
      }
   }
}
