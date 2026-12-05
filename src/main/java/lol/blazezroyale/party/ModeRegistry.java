package lol.blazezroyale.party;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.configuration.ConfigurationSection;

public final class ModeRegistry {
   public static final GameMode VOTE = new GameMode("vote", "Player Vote", 1, List.of());
   private final Map<String, GameMode> modes = new LinkedHashMap<>();

   public void load(ConfigurationSection var1) {
      this.modes.clear();
      if (var1 != null) {
         for (String var3 : var1.getKeys(false)) {
            ConfigurationSection var4 = var1.getConfigurationSection(var3);
            if (var4 != null && var4.getBoolean("enabled", true)) {
               String var5 = var3.toLowerCase(Locale.ROOT);
               ArrayList var6 = new ArrayList();

               for (String var8 : var4.getStringList("pool")) {
                  var6.add(var8.toLowerCase(Locale.ROOT));
               }

               this.modes.put(var5, new GameMode(var5, var4.getString("name", var3), Math.max(1, Math.min(8, var4.getInt("team-size", 1))), var6));
            }
         }
      }

      if (this.modes.isEmpty()) {
         this.modes.put("solo", new GameMode("solo", "Solo", 1, List.of()));
      }

      for (GameMode var10 : new ArrayList<>(this.modes.values())) {
         if (var10.random()) {
            int var11 = 1;

            for (GameMode var13 : this.m104(var10)) {
               var11 = Math.max(var11, var13.teamSize());
            }

            this.modes.put(var10.id(), new GameMode(var10.id(), var10.name(), var11, var10.pool()));
         }
      }
   }

   public GameMode resolve(GameMode var1) {
      if (var1 != null && var1.random()) {
         List var2 = this.m104(var1);
         return var2.isEmpty() ? var1 : (GameMode)var2.get(ThreadLocalRandom.current().nextInt(var2.size()));
      } else {
         return var1;
      }
   }

   private List<GameMode> m104(GameMode var1) {
      ArrayList var2 = new ArrayList();

      for (String var4 : var1.pool()) {
         GameMode var5 = this.modes.get(var4);
         if (var5 != null && !var5.random()) {
            var2.add(var5);
         }
      }

      if (var2.isEmpty()) {
         for (GameMode var7 : this.modes.values()) {
            if (!var7.random()) {
               var2.add(var7);
            }
         }
      }

      return var2;
   }

   public GameMode get(String var1) {
      if (var1 != null && var1.equalsIgnoreCase("vote")) {
         return VOTE;
      } else {
         return var1 == null ? null : this.modes.get(var1.toLowerCase(Locale.ROOT));
      }
   }

   public GameMode first() {
      for (GameMode var2 : this.modes.values()) {
         if (!var2.random()) {
            return var2;
         }
      }

      return this.modes.values().iterator().next();
   }

   public List<GameMode> all() {
      return new ArrayList<>(this.modes.values());
   }

   public List<String> ids() {
      return new ArrayList<>(this.modes.keySet());
   }
}
