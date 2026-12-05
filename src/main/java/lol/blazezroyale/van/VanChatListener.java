package lol.blazezroyale.van;

import io.papermc.paper.event.player.AsyncChatEvent;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.menu.ChatFilter;
import lol.blazezroyale.menu.FilterResult;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

public final class VanChatListener implements Listener {
   private final RoyalePlugin royalePlugin;

   public VanChatListener(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @EventHandler(
      priority = EventPriority.LOW,
      ignoreCancelled = true
   )
   public void onChat(@NotNull AsyncChatEvent var1) {
      Player var2 = var1.getPlayer();
      ChatFilter var3 = this.royalePlugin.getChatService();
      if (!var2.hasPermission("royale.chat.bypass")) {
         if (var3.paused()) {
            var1.setCancelled(true);
            this.royalePlugin.messages().send(var2, "chat-paused");
         } else if (var3.enabled()) {
            String var4 = PlainTextComponentSerializer.plainText().serialize(var1.message());
            String var5 = var3.spam(var2.getUniqueId(), var4);
            if (var5 != null) {
               var1.setCancelled(true);
               this.royalePlugin.messages().send(var2, var5);
            } else {
               FilterResult var6 = var3.check(var4);
               if (var6.flagged()) {
                  this.m230(var2, var4);
                  if (this.royalePlugin.config().getString("chat.filter.mode", "block").equalsIgnoreCase("censor")) {
                     var1.message(Component.text(var6.censored()));
                  } else {
                     var1.setCancelled(true);
                     this.royalePlugin.messages().send(var2, "chat-filter-blocked");
                  }
               } else {
                  if (var3.caps(var4)) {
                     var1.message(Component.text(var4.toLowerCase()));
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onQuit(@NotNull PlayerQuitEvent var1) {
      this.royalePlugin.getChatService().forget(var1.getPlayer().getUniqueId());
   }

   private void m230(@NotNull Player var1, @NotNull String var2) {
      if (this.royalePlugin.config().getBoolean("chat.filter.notify-staff", true)) {
         Bukkit.getScheduler().runTask(this.royalePlugin, () -> {
            for (Player var4 : Bukkit.getOnlinePlayers()) {
               if (var4.hasPermission("royale.staff")) {
                  this.royalePlugin.messages().send(var4, "chat-filter-alert", "{player}", var1.getName(), "{message}", var2);
               }
            }
         });
      }
   }
}
