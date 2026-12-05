package lol.blazezroyale.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public final class LootTables {
   private final Map<String, LootRoll> tables = new HashMap<>();

   public void load(YamlConfiguration var1, Logger var2) {
      this.tables.clear();

      for (String var4 : var1.getKeys(false)) {
         ConfigurationSection var5 = var1.getConfigurationSection(var4);
         if (var5 != null) {
            ArrayList var6 = new ArrayList();

            for (Map var8 : var5.getMapList("entries")) {
               Object var9 = var8.get("item");
               if (var9 != null) {
                  String var10 = String.valueOf(var9).trim();
                  if (!var10.startsWith("custom:") && !var10.toLowerCase(Locale.ROOT).startsWith("gear:") && ItemFactory.material(var10, null) == null) {
                     var2.warning("Unknown loot item " + var10 + " in loot.yml table " + var4 + ".");
                  } else {
                     int var11 = var8.get("weight") instanceof Number var12 ? var12.intValue() : 1;
                     int var17 = var8.get("max") instanceof Number var18 ? var18.intValue() : 0;
                     ArrayList var19 = new ArrayList();
                     Object var15 = var8.get("enchants");
                     if (var15 instanceof List) {
                        for (Object var16 : (List)var15) {
                           var19.add(String.valueOf(var16));
                        }
                     }

                     String var21 = var10.toLowerCase(Locale.ROOT);
                     var6.add(
                        new LootEntry(
                           !var21.startsWith("custom:") && !var21.startsWith("gear:") ? var10 : var21,
                           TextFormat.range(String.valueOf(var8.get("amount") == null ? "1" : var8.get("amount")), 1),
                           Math.max(0, var11),
                           var17,
                           var19
                        )
                     );
                  }
               }
            }

            this.tables.put(var4.toLowerCase(Locale.ROOT), new LootRoll(TextFormat.range(var5.getString("rolls", "3-5"), 3), var6));
         }
      }
   }

   public LootRoll get(String var1) {
      return this.tables.get(var1.toLowerCase(Locale.ROOT));
   }

   public LootRoll tier(int var1) {
      return this.get("tier-" + Math.max(1, Math.min(3, var1)));
   }
}
