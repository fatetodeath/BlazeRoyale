package lol.blazezroyale.game;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.minigame.ParkourCourse;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SessionRegistry {
   private final RoyalePlugin royalePlugin;
   private final Map<UUID, NpcInteraction> sessions = new ConcurrentHashMap<>();

   public SessionRegistry(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   public boolean active(@NotNull UUID var1) {
      return this.sessions.containsKey(var1);
   }

   public boolean visible(@NotNull UUID var1) {
      NpcInteraction var2 = this.sessions.get(var1);
      return var2 != null && var2.visible;
   }

   public boolean join(@NotNull Player var1) {
      Match var2 = this.royalePlugin.game().match();
      if (var2 == null || var2.ended()) {
         this.royalePlugin.messages().send(var1, "not-running");
         return false;
      } else if (var2.isAlive(var1)) {
         this.royalePlugin.messages().send(var1, "staff-in-match");
         return false;
      } else if (this.sessions.containsKey(var1.getUniqueId())) {
         return true;
      } else {
         ParkourCourse var3 = this.royalePlugin.getMinigameService();
         if (var3.enabled() && !var3.participant(var1.getUniqueId()) && !var3.enter(var1)) {
            return false;
         } else {
            this.sessions.put(var1.getUniqueId(), new NpcInteraction());
            var2.spectate(var1);
            this.royalePlugin.messages().send(var1, "staff-joined");
            return true;
         }
      }
   }

   public void leave(@NotNull Player var1) {
      if (this.sessions.remove(var1.getUniqueId()) != null) {
         var1.setCollidable(true);
         var1.setAllowFlight(false);
         var1.setFlying(false);
         this.royalePlugin.game().sendToLobby(var1);
         if (this.royalePlugin.getMinigameService().participant(var1.getUniqueId())) {
            this.royalePlugin.getMinigameService().exit(var1);
         }

         this.royalePlugin.messages().send(var1, "staff-left");
      }
   }

   public void remove(@NotNull UUID var1) {
      this.sessions.remove(var1);
   }

   public void clear() {
      this.sessions.clear();
   }

   public boolean debounce(@NotNull UUID var1) {
      NpcInteraction var2 = this.sessions.get(var1);
      if (var2 == null) {
         return false;
      } else {
         long var3 = System.currentTimeMillis();
         if (var3 - var2.lastClick < 250L) {
            return false;
         } else {
            var2.lastClick = var3;
            return true;
         }
      }
   }

   @NotNull
   public List<Player> targets() {
      Match var1 = this.royalePlugin.game().match();
      ArrayList var2 = new ArrayList();
      if (var1 == null) {
         return var2;
      } else {
         for (Player var4 : var1.alivePlayers()) {
            if (var4.isOnline()) {
               var2.add(var4);
            }
         }

         var2.sort(Comparator.comparing(Player::getName, String.CASE_INSENSITIVE_ORDER));
         return var2;
      }
   }

   public void cycle(@NotNull Player var1, int var2) {
      NpcInteraction var3 = this.sessions.get(var1.getUniqueId());
      if (var3 != null) {
         List var4 = this.targets();
         if (var4.isEmpty()) {
            this.royalePlugin.messages().send(var1, "staff-no-targets");
         } else {
            int var5 = -1;

            for (int var6 = 0; var6 < var4.size(); var6++) {
               if (((Player)var4.get(var6)).getUniqueId().equals(var3.target)) {
                  var5 = var6;
                  break;
               }
            }

            int var9 = Math.floorMod((var5 | var2) + (var5 & var2), var4.size());
            this.watch(var1, (Player)var4.get(var9));
         }
      }
   }

   public void watch(@NotNull Player var1, @NotNull Player var2) {
      NpcInteraction var3 = this.sessions.get(var1.getUniqueId());
      if (var3 != null) {
         Match var4 = this.royalePlugin.game().match();
         if (var4 != null && var2.getWorld().equals(var4.world())) {
            var3.target = var2.getUniqueId();
            if (var3.visible) {
               var1.teleport(var2.getLocation().add(0.0, 2.0, 0.0));
            } else {
               if (var1.getGameMode() != GameMode.SPECTATOR) {
                  var1.setGameMode(GameMode.SPECTATOR);
               }

               var1.setSpectatorTarget(null);
               var1.teleport(var2.getLocation());
               Bukkit.getScheduler().runTaskLater(this.royalePlugin, () -> {
                  if (var1.isOnline() && this.sessions.containsKey(var1.getUniqueId()) && var2.isOnline()) {
                     var1.setSpectatorTarget(var2);
                  }
               }, 2L);
            }

            this.royalePlugin.messages().send(var1, "staff-watching", "{player}", var2.getName());
         }
      }
   }

   public void toggleVisible(@NotNull Player var1) {
      NpcInteraction var2 = this.sessions.get(var1.getUniqueId());
      if (var2 != null) {
         var2.visible = !var2.visible;
         Player var3 = var2.target == null ? null : Bukkit.getPlayer(var2.target);
         if (var2.visible) {
            var1.setSpectatorTarget(null);
            var1.setGameMode(GameMode.CREATIVE);
            var1.setAllowFlight(true);
            var1.setFlying(true);
            var1.setCollidable(false);
            this.royalePlugin.messages().send(var1, "staff-visible");
         } else {
            var1.setCollidable(true);
            var1.setGameMode(GameMode.SPECTATOR);
            this.royalePlugin.messages().send(var1, "staff-invisible");
         }

         if (var3 != null && var3.isOnline()) {
            this.watch(var1, var3);
         }
      }
   }

   @Nullable
   public Player current(@NotNull Player var1) {
      NpcInteraction var2 = this.sessions.get(var1.getUniqueId());
      return var2 != null && var2.target != null ? Bukkit.getPlayer(var2.target) : null;
   }
}
