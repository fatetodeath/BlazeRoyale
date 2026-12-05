package lol.blazezroyale.world;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lol.blazezroyale.core.ItemFactory;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

public final class EventRegistry {
   private final Map<String, EventDefinition> events = new LinkedHashMap<>();

   public void load(ConfigurationSection var1) {
      this.events.clear();
      if (var1 != null) {
         for (String var3 : var1.getKeys(false)) {
            ConfigurationSection var4 = var1.getConfigurationSection(var3);
            if (var4 != null && var4.getBoolean("enabled", true)) {
               WorldKind var5;
               try {
                  var5 = WorldKind.valueOf(var4.getString("type", "ARENA").toUpperCase(Locale.ROOT));
               } catch (IllegalArgumentException var9) {
                  var5 = WorldKind.ARENA;
               }

               String var6 = var3.toLowerCase(Locale.ROOT);
               Material var7 = ItemFactory.material(var4.getString("icon"), var5 == WorldKind.ROYALE ? Material.END_CRYSTAL : Material.IRON_SWORD);
               List var8 = var4.isList("zone-phases") ? var4.getMapList("zone-phases") : null;
               this.events
                  .put(
                     var6,
                     new EventDefinition(
                        var6,
                        var4.getString("name", var3),
                        var5,
                        var7,
                        var4.getString("accent", "00C1FF"),
                        var4.getStringList("description"),
                        Math.max(0, var4.getInt("freeze-seconds", var5 == WorldKind.ROYALE ? 0 : 5)),
                        Math.max(0, var4.getInt("grace-seconds", 0)),
                        var4.getBoolean("drop-items", true),
                        var4.getBoolean("heads", var5 == WorldKind.ROYALE),
                        var4.getBoolean("ranked", var5 == WorldKind.ROYALE),
                        var8
                     )
                  );
            }
         }
      }

      if (this.events.isEmpty()) {
         this.events
            .put(
               "royale",
               new EventDefinition("royale", "Crystal Royale", WorldKind.ROYALE, Material.END_CRYSTAL, "FF55FF", List.of(), 0, 0, true, true, true, null)
            );
      }
   }

   public EventDefinition get(String var1) {
      return var1 == null ? null : this.events.get(var1.toLowerCase(Locale.ROOT).replace('_', '-'));
   }

   public EventDefinition first() {
      return this.events.values().iterator().next();
   }

   public List<EventDefinition> all() {
      return new ArrayList<>(this.events.values());
   }

   public List<String> ids() {
      return new ArrayList<>(this.events.keySet());
   }
}
