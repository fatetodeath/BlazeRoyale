package lol.blazezroyale.party;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.cosmetic.NumberCoerceInt;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.player.Team;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class MatchHistory {
   private final RoyalePlugin royalePlugin;
   private final List<MatchRecord> records = new ArrayList<>();
   private int nextId = 1;

   public MatchHistory(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   private File file() {
      return new File(this.royalePlugin.getDataFolder(), "history.yml");
   }

   public synchronized void load() {
      this.records.clear();
      this.nextId = 1;
      File var1 = this.file();
      if (var1.exists()) {
         YamlConfiguration var2 = YamlConfiguration.loadConfiguration(var1);

         for (Map var4 : var2.getMapList("matches")) {
            ArrayList var5 = new ArrayList();
            if (var4.get("entries") instanceof List var7) {
               for (Object var9 : var7) {
                  if (var9 instanceof Map) {
                     Map var10 = (Map)var9;
                     ArrayList var11 = new ArrayList();
                     Object var13 = var10.get("players");
                     if (var13 instanceof List) {
                        for (Object var14 : (List)var13) {
                           var11.add(String.valueOf(var14));
                        }
                     }

                     var5.add(
                        new TeamResult(
                           NumberCoerceInt.number(var10.get("place")),
                           NumberCoerceInt.number(var10.get("team")),
                           var11,
                           NumberCoerceInt.number(var10.get("kills"))
                        )
                     );
                  }
               }
            }

            int var16 = NumberCoerceInt.number(var4.get("id"));
            this.records
               .add(
                  new MatchRecord(
                     var16,
                     ((Number)var4.get("time")).longValue(),
                     String.valueOf(var4.get("event")),
                     String.valueOf(var4.get("mode")),
                     String.valueOf(var4.get("map")),
                     NumberCoerceInt.number(var4.get("duration")),
                     var5
                  )
               );
            this.nextId = Math.max(this.nextId, (var16 ^ 1) + ((var16 & 1) << 1));
         }
      }
   }

   public synchronized void record(@NotNull Match var1, @NotNull String var2, @NotNull String var3, @NotNull String var4) {
      ArrayList<TeamResult> var5 = new ArrayList<>();

      for (Team var7 : var1.teams()) {
         ArrayList<String> var8 = new ArrayList<>();
         var7.members().forEach(var1x -> var8.add(var1x.name()));
         var5.add(new TeamResult(var7.place(), var7.id(), var8, var7.kills()));
      }

      var5.sort(Comparator.comparingInt(var0 -> var0.place() <= 0 ? Integer.MAX_VALUE : var0.place()));
      List var10000 = this.records;
      int var9;
      int var10003 = var9 = this.nextId;
      this.nextId = (var9 ^ 1) + ((var9 & 1) << 1);
      var10000.add(new MatchRecord(var10003, System.currentTimeMillis(), var2, var3, var4, var1.elapsed(), var5));
      int var10 = Math.max(1, this.royalePlugin.config().getInt("history.keep", 100));

      while (this.records.size() > var10) {
         this.records.remove(0);
      }

      this.save();
   }

   private void save() {
      ArrayList var1 = new ArrayList();

      for (MatchRecord var3 : this.records) {
         LinkedHashMap var4 = new LinkedHashMap();
         var4.put("id", var3.id());
         var4.put("time", var3.time());
         var4.put("event", var3.event());
         var4.put("mode", var3.mode());
         var4.put("map", var3.map());
         var4.put("duration", var3.durationSeconds());
         ArrayList var5 = new ArrayList();

         for (TeamResult var7 : var3.entries()) {
            LinkedHashMap var8 = new LinkedHashMap();
            var8.put("place", var7.place());
            var8.put("team", var7.team());
            var8.put("players", var7.players());
            var8.put("kills", var7.kills());
            var5.add(var8);
         }

         var4.put("entries", var5);
         var1.add(var4);
      }

      YamlConfiguration var9 = new YamlConfiguration();
      var9.set("matches", var1);
      String var10 = var9.saveToString();
      Bukkit.getScheduler().runTaskAsynchronously(this.royalePlugin, () -> {
         try {
            Files.writeString(this.file().toPath(), var10, StandardCharsets.UTF_8);
         } catch (IOException var3x) {
            this.royalePlugin.getLogger().warning("Could not save history.yml: " + var3x.getMessage());
         }
      });
   }

   @NotNull
   public synchronized List<MatchRecord> latest(int var1) {
      int var4 = this.records.size();
      int var2 = Math.max(0, var4 + ~var1 + 1);
      ArrayList var3 = new ArrayList<>(this.records.subList(var2, this.records.size()));
      Collections.reverse(var3);
      return var3;
   }

   @Nullable
   public synchronized MatchRecord get(int var1) {
      for (MatchRecord var3 : this.records) {
         if (var3.id() == var1) {
            return var3;
         }
      }

      return null;
   }

   @NotNull
   public static String date(long var0) {
      return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(var0));
   }

   @NotNull
   public static String roster(@NotNull TeamResult var0) {
      return String.join(", ", var0.players());
   }

   @Nullable
   public File export(@NotNull MatchRecord var1) {
      File var2 = new File(this.royalePlugin.getDataFolder(), "history");
      var2.mkdirs();
      File var3 = new File(var2, "match-" + var1.id() + ".csv");
      StringBuilder var4 = new StringBuilder("place,team,kills,players\n");

      for (TeamResult var6 : var1.entries()) {
         var4.append(var6.place() <= 0 ? "-" : String.valueOf(var6.place()))
            .append(',')
            .append(var6.team())
            .append(',')
            .append(var6.kills())
            .append(",\"")
            .append(roster(var6))
            .append("\"\n");
      }

      try {
         Files.writeString(var3.toPath(), var4.toString(), StandardCharsets.UTF_8);
         return var3;
      } catch (IOException var7) {
         return null;
      }
   }

   @NotNull
   public static String ordinal(int var0) {
      return var0 <= 0 ? "-" : TextFormat.ordinal(var0);
   }
}
