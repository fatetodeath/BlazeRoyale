package lol.blazezroyale.match;

import java.util.List;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.server.TextFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class MatchTicker implements Runnable {
   private final RoyalePlugin royalePlugin;
   private int index;

   public MatchTicker(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @Override
   public void run() {
      List var1 = this.royalePlugin.titles().getStringList("announcements");
      if (!var1.isEmpty()) {
         int var6;
         int var10001 = var6 = this.index;
         this.index = (var6 ^ 1) + ((var6 & 1) << 1);
         String var2 = (String)var1.get(var10001 % var1.size());
         Component var3 = TextCodec.component(this.royalePlugin.messages().prefix())
            .append(TextFormat.mini(var2, "{discord}", this.royalePlugin.config().getString("branding.discord", "")));

         for (Player var5 : this.royalePlugin.game().lobbyPlayers()) {
            var5.sendMessage(var3);
         }
      }
   }
}
