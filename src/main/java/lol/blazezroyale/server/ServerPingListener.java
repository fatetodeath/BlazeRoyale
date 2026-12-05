package lol.blazezroyale.server;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import lol.blazez.royale.RoyalePlugin;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

public final class ServerPingListener implements Listener {
   private final RoyalePlugin royalePlugin;

   public ServerPingListener(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPaperServerListPing(@NotNull PaperServerListPingEvent var1) {
      if (this.royalePlugin.config().getBoolean("motd.enabled", true)) {
         String[] var2 = new String[]{
            "{status}",
            this.royalePlugin.getLobbyService().statusLine(),
            "{online}",
            String.valueOf(var1.getNumPlayers()),
            "{max}",
            String.valueOf(var1.getMaxPlayers()),
            "{discord}",
            this.royalePlugin.config().getString("branding.discord", "")
         };
         Component var3 = TextFormat.mini(this.royalePlugin.titles().getString("motd.line-1", ""), var2);
         Component var4 = TextFormat.mini(this.royalePlugin.titles().getString("motd.line-2", ""), var2);
         var1.motd(var3.append(Component.newline()).append(var4));
      }
   }
}
