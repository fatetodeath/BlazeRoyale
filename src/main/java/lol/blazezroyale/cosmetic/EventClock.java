package lol.blazezroyale.cosmetic;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.game.ComponentText;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.match.MatchPhase;
import lol.blazezroyale.party.GameMode;
import lol.blazezroyale.world.DayParser;
import lol.blazezroyale.world.EventDefinition;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class EventClock {
   private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
   private final RoyalePlugin plugin;
   private final Set<String> done = new HashSet<>();
   private BukkitTask task;
   private long lastIntervalHost;

   public EventClock(@NotNull RoyalePlugin var1) {
      this.plugin = var1;
   }

   public void start() {
      this.lastIntervalHost = System.currentTimeMillis();
      this.task = Bukkit.getScheduler().runTaskTimer(this.plugin, this::m257, 200L, 200L);
   }

   public void stop() {
      if (this.task != null) {
         this.task.cancel();
      }
   }

   @NotNull
   public ZoneId zone() {
      try {
         return ZoneId.of(this.plugin.config().getString("schedule.timezone", "UTC"));
      } catch (Exception var2) {
         return ZoneId.of("UTC");
      }
   }

   @NotNull
   public List<ScheduledEvent> slots() {
      ArrayList var1 = new ArrayList();

      for (Map var3 : this.plugin.config().getMapList("schedule.slots")) {
         LocalTime var4 = TimeParser.parse(String.valueOf(var3.get("time")));
         if (var4 != null) {
            HashSet var5 = new HashSet();
            Object var7 = var3.get("days");
            if (var7 instanceof List) {
               for (Object var8 : (List)var7) {
                  DayOfWeek var9 = DayParser.day(String.valueOf(var8));
                  if (var9 != null) {
                     var5.add(var9);
                  }
               }
            }

            if (var5.isEmpty()) {
               var5.addAll(List.of(DayOfWeek.values()));
            }

            var1.add(
               new ScheduledEvent(
                  var4,
                  var5,
                  ComponentText.text(var3.get("event")),
                  ComponentText.text(var3.get("mode")),
                  ComponentText.text(var3.get("map")),
                  var3.get("countdown") instanceof Number var13 ? var13.intValue() : -1
               )
            );
         }
      }

      for (String var11 : this.plugin.config().getStringList("schedule.times")) {
         LocalTime var12 = TimeParser.parse(var11);
         if (var12 != null) {
            var1.add(new ScheduledEvent(var12, Set.of(DayOfWeek.values()), null, null, null, -1));
         }
      }

      return var1;
   }

   @Nullable
   public String next() {
      if (!this.plugin.config().getBoolean("schedule.enabled", false)) {
         return null;
      } else {
         ZonedDateTime var1 = ZonedDateTime.now(this.zone());
         ZonedDateTime var2 = null;

         for (ScheduledEvent var4 : this.slots()) {
            for (int var5 = 0; var5 <= 7; var5++) {
               ZonedDateTime var6 = var1.toLocalDate().plusDays((long)var5).atTime(var4.time()).atZone(this.zone());
               if (var6.isAfter(var1)) {
                  if (var4.days().contains(var6.getDayOfWeek())) {
                     if (var2 == null || var6.isBefore(var2)) {
                        var2 = var6;
                        break;
                     }
                  }
               }
            }
         }

         int var7 = this.plugin.config().getInt("schedule.interval-minutes", 0);
         if (var2 == null) {
            if (var7 <= 0) {
               return null;
            }
         }

         if (var2 == null) {
            long var8 = Math.max(0L, (long)var7 - (System.currentTimeMillis() - this.lastIntervalHost) / 60000L);
            return "in " + var8 + " min";
         } else {
            return var2.format(DateTimeFormatter.ofPattern("EEE HH:mm", Locale.ENGLISH)) + " " + this.zone().getId();
         }
      }
   }

   private void m257() {
      if (this.plugin.config().getBoolean("schedule.enabled", false)) {
         ZonedDateTime var1 = ZonedDateTime.now(this.zone());
         String var2 = var1.format(CLOCK);
         LocalDate var3 = var1.toLocalDate();

         for (ScheduledEvent var5 : this.slots()) {
            String var6 = var3 + " " + var5.time().format(CLOCK) + " " + var5.event() + var5.mode();
            if (var5.time().format(CLOCK).equals(var2)) {
               if (var5.days().contains(var1.getDayOfWeek())) {
                  if (!this.done.contains(var6)) {
                     this.done.add(var6);
                     this.host(var5.event(), var5.mode(), var5.map(), var5.countdown());
                  }
               }
            }
         }

         int var7 = this.plugin.config().getInt("schedule.interval-minutes", 0);
         if (var7 > 0 && this.plugin.game().state() == MatchPhase.IDLE && System.currentTimeMillis() - this.lastIntervalHost >= (long)var7 * 60000L) {
            this.lastIntervalHost = System.currentTimeMillis();
            this.host(null, null, null, -1);
         }

         if (this.done.size() > 64) {
            this.done.clear();
         }
      }
   }

   private void host(@Nullable String var1, @Nullable String var2, @Nullable String var3, int var4) {
      if (this.plugin.game().state() == MatchPhase.IDLE) {
         if (this.plugin.getServer().getOnlinePlayers().size() >= this.plugin.config().getInt("schedule.min-online", 0)) {
            GameMode var5 = this.plugin.modes().get(var2 != null ? var2 : this.m96("schedule.modes", this.plugin.config().getString("schedule.mode", "duos")));
            if (var5 == null) {
               var5 = this.plugin.modes().first();
            }

            String var6 = var3 != null ? var3 : this.plugin.config().getString("schedule.map", "");
            GameMap var7 = var6 != null && !var6.isBlank() ? this.plugin.maps().get(var6) : null;
            int var8 = Math.max(1, var4 > 0 ? var4 : this.plugin.config().getInt("schedule.countdown", 15));
            String var9 = var1 != null ? var1 : this.m96("schedule.events", this.plugin.config().getString("schedule.event", "royale"));
            EventDefinition var10 = "vote".equalsIgnoreCase(var9)
               ? null
               : (this.plugin.events().get(var9) != null ? this.plugin.events().get(var9) : this.plugin.events().first());
            this.plugin.game().host(Bukkit.getConsoleSender(), var10, var5, var8 * 60, var7);
         }
      }
   }

   @NotNull
   private String m96(@NotNull String var1, @NotNull String var2) {
      List var3 = this.plugin.config().getStringList(var1);
      return var3.isEmpty() ? var2 : (String)var3.get(ThreadLocalRandom.current().nextInt(var3.size()));
   }
}
