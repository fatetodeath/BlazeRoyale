package lol.blazezroyale.menu;

import java.util.Locale;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.PartyMenu;
import lol.blazezroyale.core.StatValue;
import lol.blazezroyale.game.MapCategoryMenu;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchManager;
import lol.blazezroyale.match.MatchPhase;
import lol.blazezroyale.player.PlayMenu;
import lol.blazezroyale.player.SlotMenu;
import lol.blazezroyale.server.TextFormat;
import lol.blazezroyale.world.NpcDefinition;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum MenuTab {
   PLAY("play") {
      @Override
      public void handleClick(@NotNull RoyalePlugin var1, @NotNull Player var2, @NotNull NpcDefinition var3) {
         MatchManager var4 = var1.game();
         switch (var4.state()) {
            case IDLE:
               if (var2.hasPermission("royale.host")) {
                  new EventMenu(var1).open(var2);
                  return;
               }

               var1.messages().send(var2, "npc-play-idle", "{discord}", var1.config().getString("branding.discord", ""));
               break;
            case COUNTDOWN:
            case PURGING:
            case TEAM_SELECT:
               if (var4.optedOut(var2.getUniqueId())) {
                  var4.toggleOptOut(var2.getUniqueId());
                  var4.giveLobbyItems(var2);
                  var1.messages().send(var2, "opted-in");
               }

               if (var4.mode() != null && var4.mode().teamSize() > 1 && PartyMenu.tryOpen(var1, var2)) {
                  return;
               }

               int var6 = var4.state() == MatchPhase.TEAM_SELECT ? var4.teamSelectLeft() : var4.countdown();
               var1.messages().send(var2, "npc-play-queued", "{time}", TextFormat.time(var6));
               break;
            case PREPARING:
            case RUNNING:
               Match var5 = var4.match();
               if (var5 == null || var5.ended()) {
                  var1.messages().send(var2, "npc-play-ending");
                  return;
               }

               var5.spectate(var2);
               var1.messages().send(var2, "spectating");
               break;
            case ENDING:
               var1.messages().send(var2, "npc-play-ending");
         }
      }
   },
   COSMETICS("cosmetics") {
      @Override
      public void handleClick(@NotNull RoyalePlugin var1, @NotNull Player var2, @NotNull NpcDefinition var3) {
         new MapCategoryMenu(var1).open(var2);
      }
   },
   STATS("stats") {
      @Override
      public void handleClick(@NotNull RoyalePlugin var1, @NotNull Player var2, @NotNull NpcDefinition var3) {
         new SlotMenu(var1, var1.data().get(var2)).open(var2);
      }
   },
   TEAM("team") {
      @Override
      public void handleClick(@NotNull RoyalePlugin var1, @NotNull Player var2, @NotNull NpcDefinition var3) {
         if (!PartyMenu.tryOpen(var1, var2)) {
            var1.messages().send(var2, "npc-team-closed");
         }
      }
   },
   VOTE("vote") {
      @Override
      public void handleClick(@NotNull RoyalePlugin var1, @NotNull Player var2, @NotNull NpcDefinition var3) {
         PlayMenu.tryOpen(var1, var2);
      }
   },
   HOST("host") {
      @Override
      public void handleClick(@NotNull RoyalePlugin var1, @NotNull Player var2, @NotNull NpcDefinition var3) {
         if (!var2.hasPermission("royale.host")) {
            var1.messages().send(var2, "no-permission");
         } else if (var1.game().state() != MatchPhase.IDLE) {
            var1.messages().send(var2, "already-running");
         } else {
            new EventMenu(var1).open(var2);
         }
      }
   },
   TOP("top") {
      @Override
      public void handleClick(@NotNull RoyalePlugin var1, @NotNull Player var2, @NotNull NpcDefinition var3) {
         StatValue var4 = var1.leaderboards().entry(var3.getStat(), var3.getPosition());
         if (var4 == null) {
            var1.messages().send(var2, "npc-top-empty");
         } else {
            var1.data().lookup(var4.uuid(), var4.name()).thenAccept(var2x -> Bukkit.getScheduler().runTask(var1, () -> {
                  if (var2.isOnline()) {
                     new SlotMenu(var1, var2x).open(var2);
                  }
               }));
         }
      }
   },
   COMMAND("command") {
      @Override
      public void handleClick(@NotNull RoyalePlugin var1, @NotNull Player var2, @NotNull NpcDefinition var3) {
         String var4 = var3.getCommand();
         if (var4 != null && !var4.isBlank()) {
            String var5 = var4.replace("{player}", var2.getName());
            if (var5.startsWith("console:")) {
               Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var5.substring(8).trim());
            } else {
               var2.performCommand(var5.startsWith("/") ? var5.substring(1) : var5);
            }
         }
      }
   };

   private final String name;

   private MenuTab(@NotNull String var3) {
      this.name = var3;
   }

   @NotNull
   public String getName() {
      return this.name;
   }

   public abstract void handleClick(@NotNull RoyalePlugin var1, @NotNull Player var2, @NotNull NpcDefinition var3);

   @Nullable
   public static MenuTab getByName(@Nullable String var0) {
      if (var0 == null) {
         return null;
      } else {
         String var1 = var0.toLowerCase(Locale.ROOT);

         for (MenuTab var5 : values()) {
            if (var5.getName().equals(var1)) {
               return var5;
            }
         }

         return null;
      }
   }
}
