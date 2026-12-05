package lol.blazezroyale.cosmetic;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lol.blazezroyale.core.ItemFactory;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public final class CosmeticRegistry {
   private final Map<CosmeticCategory, Map<String, CosmeticItem>> cosmetics = new EnumMap<>(CosmeticCategory.class);

   public void load(YamlConfiguration var1) {
      this.cosmetics.clear();

      for (CosmeticCategory var5 : CosmeticCategory.values()) {
         LinkedHashMap var6 = new LinkedHashMap();
         ConfigurationSection var7 = var1.getConfigurationSection(var5.id());
         if (var7 != null) {
            for (String var9 : var7.getKeys(false)) {
               ConfigurationSection var10 = var7.getConfigurationSection(var9);
               if (var10 != null) {
                  Material var11 = ItemFactory.material(var10.getString("material"), var5.icon());
                  String var12 = var10.getString("effect", var10.getString("particle", ""));
                  var6.put(
                     var9.toLowerCase(Locale.ROOT),
                     new CosmeticItem(
                        var5,
                        var9.toLowerCase(Locale.ROOT),
                        var10.getString("name", var9),
                        var11,
                        Math.max(0, var10.getInt("price", 0)),
                        var10.getString("permission", ""),
                        var12,
                        var10.getString("item-model", ""),
                        var10.getBoolean("reward-only", false),
                        var10.getBoolean("glint", false)
                     )
                  );
               }
            }
         }

         this.cosmetics.put(var5, var6);
      }
   }

   public List<CosmeticItem> all(CosmeticCategory var1) {
      return new ArrayList<>(this.cosmetics.getOrDefault(var1, Map.of()).values());
   }

   public CosmeticItem get(CosmeticCategory var1, String var2) {
      return var2 == null ? null : this.cosmetics.getOrDefault(var1, Map.of()).get(var2.toLowerCase(Locale.ROOT));
   }
}
