package lol.blazezroyale.party;

import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.HashSet;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.command.Branding;
import lol.blazezroyale.game.AudienceCheck;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchPlayer;
import lol.blazezroyale.match.TextCodec;
import lol.blazezroyale.npc.HudService;
import lol.blazezroyale.server.TextFormat;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ChatListener implements Listener {
   private final RoyalePlugin royalePlugin;

   public ChatListener(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @EventHandler(
      priority = EventPriority.LOWEST,
      ignoreCancelled = true
   )
   public void onPrompt(@NotNull AsyncChatEvent var1) {
      if (this.royalePlugin.prompts().pending(var1.getPlayer().getUniqueId())) {
         var1.setCancelled(true);
         this.royalePlugin.prompts().answer(var1.getPlayer(), PlainTextComponentSerializer.plainText().serialize(var1.message()));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onIsolate(@NotNull AsyncChatEvent var1) {
      Match var2 = this.royalePlugin.game().match();
      if (var2 != null && !var2.ended()) {
         Player var3 = var1.getPlayer();
         boolean var4 = var2.isAlive(var3);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onAsyncChat(@NotNull AsyncChatEvent var1) {
      if (this.royalePlugin.config().getBoolean("chat.enabled", true) && !this.royalePlugin.getMinigameService().enabled()) {
         Player var2 = var1.getPlayer();
         String var3 = PlainTextComponentSerializer.plainText().serialize(var1.message());
         Component var4 = var2.hasPermission("royale.chat.color") ? TextCodec.component(var3) : var1.message();
         Match var5 = this.royalePlugin.game().match();
         MatchPlayer var6 = var5 == null ? null : var5.player(var2.getUniqueId());
         String var7 = this.royalePlugin.config().getString("chat.team-prefix", "@");
         if (var6 != null
            && var6.alive()
            && var6.team() != null
            && var6.team().members().size() > 1
            && var7 != null
            && !var7.isEmpty()
            && var3.startsWith(var7)
            && var3.length() > var7.length()) {
            HashSet var8 = new HashSet();

            for (MatchPlayer var10 : var6.team().members()) {
               var8.add(var10.uuid());
            }

            var1.viewers().removeIf(var1x -> {
               if (var1x instanceof Player var2x) {
                  if (!var8.contains(var2x.getUniqueId())) {
                     return true;
                  }
               }

               return false;
            });
            TextComponent var11 = Component.text(var3.substring(var7.length()).trim());
            this.m84(var1, var2, "chat.team-format", "[TEAM] ", var11);
         } else {
            label76: {
               if (var5 != null) {
                  if (!var5.ended() && (var6 != null ? !var6.alive() : var2.getWorld().equals(var5.world()))) {
                     boolean var10000 = true;
                     break label76;
                  }
               }

               boolean var12 = false;
            }

            this.m84(var1, var2, "chat.spectator-format", "[SPEC] ", var4);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onPlayerJoin(@NotNull PlayerJoinEvent var1) {
      if (this.royalePlugin.config().getBoolean("chat.enabled", true) && !this.royalePlugin.getMinigameService().enabled()) {
         var1.joinMessage(this.m102("chat.join", var1.getPlayer()));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onPlayerQuit(@NotNull PlayerQuitEvent var1) {
      this.royalePlugin.prompts().remove(var1.getPlayer().getUniqueId());
      if (this.royalePlugin.config().getBoolean("chat.enabled", true) && !this.royalePlugin.getMinigameService().enabled()) {
         var1.quitMessage(this.m102("chat.quit", var1.getPlayer()));
      }
   }

   private void m84(@NotNull AsyncChatEvent var1, @NotNull Player var2, @NotNull String var3, @NotNull String var4, @NotNull Component var5) {
      String var6 = this.m142(this.royalePlugin.titles().getString(var3, "{name}: {message}"), var2).replace("{message}", "<message>");
      Component var7 = TextFormat.mini(var6, Placeholder.component("message", var5));
      Component var8 = Component.text(var4 + var2.getName() + " » ").append(var5);
      var1.renderer(
         (var2x, var3x, var4x, var5x) -> AudienceCheck.isConsole(var5x) ? var8 : (var5x instanceof Player var6x ? Branding.forViewer(var6x, var7) : var7)
      );
   }

   @Nullable
   private Component m102(@NotNull String var1, @NotNull Player var2) {
      String var3 = this.royalePlugin.titles().getString(var1, "");
      return var3 != null && !var3.isEmpty() ? TextFormat.mini(this.m142(var3, var2).replace("{message}", "")) : null;
   }

   @NotNull
   private String m142(@NotNull String var1, @NotNull Player var2) {
      HudService var3 = this.royalePlugin.hud();
      String var4 = var3.badge(var2);
      String var5 = this.royalePlugin.ranks().rank(this.royalePlugin.data().get(var2).rating()).tier();
      String var6 = Branding.badgeExists(var4) ? var1 : HudService.withoutBadge(var1);
      return TextFormat.replace(var6, "{badge}", var4, "{tier}", var5, "{name}", var2.getName());
   }
}
