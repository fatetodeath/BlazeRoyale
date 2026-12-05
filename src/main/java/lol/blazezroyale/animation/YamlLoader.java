package lol.blazezroyale.animation;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazezroyale.game.GroupMatch;
import lol.blazezroyale.party.YamlMerger;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class YamlLoader {
   public static final Map<String, List<String>> ADDED_ENTRIES = new ConcurrentHashMap<>();

   private YamlLoader() {
   }

   public static YamlConfiguration load(JavaPlugin var0, String var1, Set<String> var2) {
      return load(var0, var1, var2, Set.of());
   }

   public static YamlConfiguration load(JavaPlugin var0, String var1, Set<String> var2, Set<String> var3) {
      File var4 = new File(var0.getDataFolder(), var1);
      if (!var4.exists()) {
         var0.saveResource(var1, false);
      }

      YamlConfiguration var5 = YamlConfiguration.loadConfiguration(var4);
      InputStream var6 = var0.getResource(var1);
      if (var6 == null) {
         return var5;
      } else {
         YamlConfiguration var7 = YamlConfiguration.loadConfiguration(new InputStreamReader(var6, StandardCharsets.UTF_8));
         int var8 = 0;

         for (String var10 : var7.getKeys(true)) {
            if (!var7.isConfigurationSection(var10) && !GroupMatch.insideWhole(var10, var2) && !var5.isSet(var10)) {
               var5.set(var10, var7.get(var10));
               var8++;
            }
         }

         for (String var16 : var2) {
            if (var7.isSet(var16) && !var5.isSet(var16)) {
               var5.set(var16, var7.get(var16));
               var8++;
            }
         }

         int var12 = YamlMerger.mergeEntries(var0, var1, var5, var7, var3);
         var8 = (var8 | var12) + (var8 & var12);
         if (var8 > 0) {
            try {
               var5.save(var4);
               var0.getLogger().info("Added " + var8 + " new settings to " + var1 + ".");
            } catch (IOException var13) {
               var0.getLogger().warning("Could not save " + var1 + ": " + var13.getMessage());
            }
         }

         var5.setDefaults(var7);
         return var5;
      }
   }

   public static List<String> takeAdded(String var0) {
      List var1 = ADDED_ENTRIES.remove(var0);
      return var1 == null ? List.of() : var1;
   }
}
