package lol.blazezroyale.animation;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Version;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.PlayerStats;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchManager;
import lol.blazezroyale.match.MatchPhase;
import lol.blazezroyale.party.MatchRecord;
import lol.blazezroyale.party.TeamResult;
import lol.blazezroyale.player.Team;
import lol.blazezroyale.world.CachedString;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class MetricsReporter {
   private final RoyalePlugin royalePlugin;
   private final HttpClient httpClient = HttpClient.newBuilder().version(Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(10L)).build();
   private final Gson gson = new Gson();
   private final Deque<JsonObject> samples = new ArrayDeque<>();
   private BukkitTask task;
   private JsonArray playerRows = new JsonArray();
   private long lastPlayerRefresh;
   private long lastSample;
   private boolean refreshing;
   private boolean failing;

   public MetricsReporter(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   public void start() {
      if (this.royalePlugin.config().getBoolean("panel.enabled", true)) {
         long var1 = (long)Math.max(10, this.royalePlugin.config().getInt("panel.interval-seconds", 15)) * 20L;
         this.task = Bukkit.getScheduler().runTaskTimer(this.royalePlugin, this::m212, 100L, var1);
      }
   }

   public void stop() {
      if (this.task != null) {
         this.task.cancel();
         this.task = null;
      }
   }

   private void m212() {
      String var1 = CachedString.read(this.royalePlugin);
      if (var1 != null && !var1.isBlank()) {
         long var2 = System.currentTimeMillis();
         this.m208(var2);
         this.m287(var2);
         JsonObject var4 = new JsonObject();
         var4.add("server", this.server(var2));
         var4.add("live", this.live(var2));
         var4.add("matches", this.matches());
         var4.add("players", this.playerRows);
         var4.add("hourly", this.hourly());
         String var5 = this.royalePlugin.config().getString("panel.url", "https://portal.blazez.lol/api/blazeroyale/agent/report");
         HttpRequest var6 = HttpRequest.newBuilder(URI.create(var5.trim()))
            .timeout(Duration.ofSeconds(15L))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + var1.trim())
            .POST(BodyPublishers.ofString(this.gson.toJson(var4)))
            .build();
         this.httpClient.sendAsync(var6, BodyHandlers.discarding()).whenComplete((var1x, var2x) -> this.m252((HttpResponse<Void>)var1x, var2x));
      }
   }

   private void m252(@Nullable HttpResponse<Void> var1, @Nullable Throwable var2) {
      String var3 = null;
      if (var2 != null) {
         var3 = var2.getMessage();
      } else if (var1 != null && var1.statusCode() >= 300) {
         var3 = "HTTP " + var1.statusCode();
      }

      if (var3 == null) {
         this.failing = false;
      } else if (!this.failing) {
         this.failing = true;
         this.royalePlugin.getLogger().warning("Could not reach the BlazeRoyale panel: " + var3);
      }
   }

   private void m208(long var1) {
      if (!this.refreshing && var1 - this.lastPlayerRefresh >= 300000L) {
         this.refreshing = true;
         this.royalePlugin.data().panelRows(100).thenAccept(var1x -> {
            JsonArray var2 = new JsonArray();

            for (PlayerStats var4 : var1x) {
               JsonObject var5 = new JsonObject();
               var5.addProperty("uniqueId", var4.uniqueId());
               var5.addProperty("name", var4.name());
               var5.addProperty("wins", var4.wins());
               var5.addProperty("kills", var4.kills());
               var5.addProperty("deaths", var4.deaths());
               var5.addProperty("games", var4.games());
               var5.addProperty("rating", var4.rating());
               var5.addProperty("lastSeen", 0);
               var2.add(var5);
            }

            this.playerRows = var2;
            this.lastPlayerRefresh = System.currentTimeMillis();
            this.refreshing = false;
         });
      }
   }

   private void m287(long var1) {
      if (var1 - this.lastSample >= 1800000L) {
         this.lastSample = var1;
         JsonObject var3 = new JsonObject();
         var3.addProperty("t", var1);
         var3.addProperty("players", Bukkit.getOnlinePlayers().size());
         this.samples.addLast(var3);

         while (this.samples.size() > 48) {
            this.samples.removeFirst();
         }
      }
   }

   private JsonArray hourly() {
      JsonArray var1 = new JsonArray();

      for (JsonObject var3 : this.samples) {
         var1.add(var3);
      }

      return var1;
   }

   private JsonObject server(long var1) {
      JsonObject var3 = new JsonObject();
      var3.addProperty("name", this.royalePlugin.config().getString("panel.server-name", "BlazeRoyale server"));
      var3.addProperty("version", Bukkit.getName() + " " + Bukkit.getMinecraftVersion());
      var3.addProperty("maxPlayers", this.royalePlugin.config().getInt("settings.max-players", Bukkit.getMaxPlayers()));
      var3.addProperty("online", Bukkit.getOnlinePlayers().size());
      var3.addProperty("lastSeen", var1);
      return var3;
   }

   private JsonObject live(long var1) {
      MatchManager var3 = this.royalePlugin.game();
      MatchPhase var4 = var3.state();
      JsonObject var5 = new JsonObject();
      var5.addProperty("state", this.m179(var4));
      var5.addProperty("event", var3.eventName() == null ? "" : var3.eventName());
      var5.addProperty("mode", var3.mode() == null ? "" : var3.mode().name());
      var5.addProperty("map", var3.mapName() == null ? "" : var3.mapName());
      if (var4 != MatchPhase.COUNTDOWN && var4 != MatchPhase.PURGING && var4 != MatchPhase.TEAM_SELECT) {
         boolean var10000 = false;
      } else {
         boolean var19 = true;
      }

      if (var3.countdown() > 0) {
         var5.addProperty("startsAt", var1 + (long)var3.countdown() * 1000L);
      } else {
         var5.add("startsAt", null);
      }

      Match var7 = var3.match();
      int var8 = 0;
      int var9 = 0;
      int var10 = 0;
      int var11 = 0;
      int var12 = 0;
      int var13 = 0;
      int var14 = 0;
      if (var7 != null && !var7.ended()) {
         var12 = var7.aliveCount();
         var13 = var7.playerCount();
         var9 = var7.aliveTeams();

         for (Team var16 : var7.teams()) {
            int var18 = var16.kills();
            var8 = (var8 ^ var18) + ((var8 & var18) << 1);
         }

         if (var7.zone() != null) {
            var10 = var7.zone().phaseIndex();
            var11 = var7.zone().phaseCount();
            var14 = (int)var7.zone().radius();
         }
      }

      var5.addProperty("alive", var12);
      var5.addProperty("teams", var9);
      var5.addProperty("players", var13);
      var5.addProperty("phase", var10);
      var5.addProperty("phases", var11);
      var5.addProperty("stormRadius", var14);
      var5.addProperty("kills", var8);
      return var5;
   }

   private String m179(@NotNull MatchPhase var1) {
      return switch (var1) {
         case IDLE -> "LOBBY";
         case COUNTDOWN, PURGING, TEAM_SELECT, PREPARING -> "COUNTDOWN";
         case RUNNING -> "RUNNING";
         case ENDING -> "ENDED";
      };
   }

   private JsonArray matches() {
      JsonArray var1 = new JsonArray();

      for (MatchRecord var4 : this.royalePlugin.getHistoryService().latest(100)) {
         JsonObject var5 = new JsonObject();
         JsonArray var6 = new JsonArray();
         TeamResult var7 = null;
         int var8 = 0;

         for (TeamResult var10 : var4.entries()) {
            int var12 = var10.players().size();
            var8 = (var8 ^ var12) + ((var8 & var12) << 1);
            if (var10.place() == 1) {
               var10.players().forEach(var6::add);
            }

            if (var7 == null || var10.kills() > var7.kills()) {
               var7 = var10;
            }
         }

         var5.addProperty("id", String.valueOf(var4.id()));
         var5.addProperty("event", var4.event());
         var5.addProperty("mode", var4.mode());
         var5.addProperty("map", var4.map());
         var5.addProperty("startedAt", var4.time() - (long)var4.durationSeconds() * 1000L);
         var5.addProperty("durationSec", var4.durationSeconds());
         var5.addProperty("players", var8);
         var5.add("winners", var6);
         if (var7 != null && var7.kills() > 0) {
            JsonObject var13 = new JsonObject();
            var13.addProperty("name", String.join(" & ", var7.players()));
            var13.addProperty("kills", var7.kills());
            var5.add("topKiller", var13);
         } else {
            var5.add("topKiller", null);
         }

         var1.add(var5);
      }

      return var1;
   }
}
