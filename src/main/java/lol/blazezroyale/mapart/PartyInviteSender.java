package lol.blazezroyale.mapart;

import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.match.TextCodec;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class PartyInviteSender {
   private PartyInviteSender() {
   }

   public static void sendInvite(@NotNull RoyalePlugin var0, @NotNull Player var1, @NotNull String var2) {
      String var3 = var0.messages().prefix() + var0.messages().raw("team-invite-received", "{player}", var2);
      var1.sendMessage(
         TextCodec.component(var3)
            .clickEvent(ClickEvent.runCommand("/team invite " + var2))
            .hoverEvent(HoverEvent.showText(TextCodec.component(var0.messages().raw("team-invite-hover", "{player}", var2))))
      );
   }
}
