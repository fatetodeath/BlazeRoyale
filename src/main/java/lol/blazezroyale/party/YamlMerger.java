package lol.blazezroyale.party;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Set;
import lol.blazezroyale.animation.YamlLoader;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class YamlMerger {
   private YamlMerger() {
   }

   public static int mergeEntries(JavaPlugin var0, String var1, YamlConfiguration var2, YamlConfiguration var3, Set<String> var4) {
      if (var4.isEmpty()) {
         return 0;
      } else {
         File var5 = new File(var0.getDataFolder(), "offered-defaults.yml");
         YamlConfiguration var6 = YamlConfiguration.loadConfiguration(var5);
         int var7 = 0;

         for (String var9 : var4) {
            ConfigurationSection var10 = var3.getConfigurationSection(var9);
            if (var10 != null) {
               String var11 = var1.replace('.', '_') + "." + var9;
               ArrayList var12 = new ArrayList(var6.getStringList(var11));

               for (String var14 : var10.getKeys(false)) {
                  if (!var12.contains(var14)) {
                     var12.add(var14);
                     String var15 = var9 + "." + var14;
                     if (!var2.isSet(var15)) {
                        var2.set(var15, var10.get(var14));
                        YamlLoader.ADDED_ENTRIES.computeIfAbsent(var9, key -> new ArrayList<>()).add(var14);
                        var7++;
                     }
                  }
               }

               var6.set(var11, var12);
            }
         }

         try {
            var6.save(var5);
         } catch (IOException var16) {
            var0.getLogger().warning("Could not save " + var5.getName() + ": " + var16.getMessage());
         }

         return var7;
      }
   }
}
