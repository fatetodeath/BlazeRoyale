package lol.blazezroyale.server;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.game.ChestKey;
import lol.blazezroyale.game.EntityLocation;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.game.MapWall;
import lol.blazezroyale.game.SpawnPoint;
import lol.blazezroyale.game.Zone;
import lol.blazezroyale.menu.NumberCoerce;
import lol.blazezroyale.menu.RoundFormat;
import lol.blazezroyale.world.EventDefinition;
import lol.blazezroyale.world.EventRegistry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.util.BlockVector;

public final class MapRegistry {
   private final RoyalePlugin plugin;
   private final Map<String, GameMap> maps = new LinkedHashMap<>();
   private File file;

   public MapRegistry(RoyalePlugin var1) {
      this.plugin = var1;
   }

   public void load() {
      this.maps.clear();
      this.file = new File(this.plugin.getDataFolder(), "maps.yml");
      YamlConfiguration var1 = YamlConfiguration.loadConfiguration(this.file);
      ConfigurationSection var2 = var1.getConfigurationSection("maps");
      if (var2 != null) {
         for (String var4 : var2.getKeys(false)) {
            ConfigurationSection var5 = var2.getConfigurationSection(var4);
            if (var5 != null) {
               GameMap var6 = new GameMap(
                  var4, var5.getString("world", var4), var5.getDouble("center.x"), var5.getDouble("center.z"), var5.getInt("radius", 500)
               );
               var6.busHeight(var5.getInt("bus-height", 0));
               var6.preview(var5.getString("preview", ""));

               for (Map var8 : var5.getMapList("pois")) {
                  Object var9 = var8.get("name");
                  if (var9 != null) {
                     var6.pois()
                        .add(
                           new Zone(
                              String.valueOf(var9),
                              NumberCoerce.number(var8.get("x")),
                              NumberCoerce.number(var8.get("y")),
                              NumberCoerce.number(var8.get("z")),
                              var8.get("radius") == null ? 40 : (int)NumberCoerce.number(var8.get("radius"))
                           )
                        );
                  }
               }

               for (String var17 : var5.getStringList("chests")) {
                  String[] var21 = var17.split(",");
                  if (var21.length >= 3) {
                     var6.putChest(
                        new ChestKey(
                           ItemFactory.parseInt(var21[0], 0),
                           ItemFactory.parseInt(var21[1], 0),
                           ItemFactory.parseInt(var21[2], 0),
                           var21.length > 3 ? ItemFactory.parseInt(var21[3], 0) : 0
                        )
                     );
                  }
               }

               for (String var18 : var5.getStringList("vans")) {
                  String[] var22 = var18.split(",");
                  if (var22.length >= 3) {
                     var6.vans().add(new BlockVector(ItemFactory.parseInt(var22[0], 0), ItemFactory.parseInt(var22[1], 0), ItemFactory.parseInt(var22[2], 0)));
                  }
               }

               for (String var19 : var5.getStringList("spawns")) {
                  String[] var23 = var19.split(",");
                  if (var23.length >= 3) {
                     var6.spawns()
                        .add(
                           new EntityLocation(
                              ItemFactory.parseDouble(var23[0], 0.0),
                              ItemFactory.parseDouble(var23[1], 0.0),
                              ItemFactory.parseDouble(var23[2], 0.0),
                              var23.length > 3 ? (float)ItemFactory.parseDouble(var23[3], 0.0) : 0.0F,
                              var23.length > 4 ? (float)ItemFactory.parseDouble(var23[4], 0.0) : 0.0F
                           )
                        );
                  }
               }

               String var16 = var5.getString("prelobby", "");
               String[] var20 = var16.split(",");
               if (var20.length >= 6) {
                  var6.prelobby(
                     new SpawnPoint(
                        var20[0],
                        ItemFactory.parseDouble(var20[1], 0.0),
                        ItemFactory.parseDouble(var20[2], 0.0),
                        ItemFactory.parseDouble(var20[3], 0.0),
                        (float)ItemFactory.parseDouble(var20[4], 0.0),
                        (float)ItemFactory.parseDouble(var20[5], 0.0)
                     )
                  );
               }

               String var24 = var5.getString("picker", "");
               String[] var10 = var24.split(",");
               if (var10.length >= 6) {
                  var6.picker(
                     new MapWall(
                        var10[0],
                        ItemFactory.parseInt(var10[1], 0),
                        ItemFactory.parseInt(var10[2], 0),
                        ItemFactory.parseInt(var10[3], 0),
                        var10[4],
                        Math.max(1, ItemFactory.parseInt(var10[5], 4))
                     )
                  );
               }

               for (String var12 : var5.getStringList("events")) {
                  var6.events().add(var12.toLowerCase(Locale.ROOT));
               }

               this.maps.put(var6.id(), var6);
            }
         }
      }
   }

   public void adopt(List<String> var1, EventRegistry var2) {
      ArrayList var3 = new ArrayList();

      for (String var5 : var1) {
         EventDefinition var6 = var2.get(var5);
         if (var6 != null && !var6.royale()) {
            var3.add(var6.id());
         }
      }

      if (!var3.isEmpty()) {
         for (GameMap var11 : this.maps.values()) {
            boolean var7 = var11.events().stream().map(var2::get).anyMatch(var0 -> var0 != null && !var0.royale());

            for (String var9 : (java.util.Collection<String>) (var3)) {
               if (!var11.events().contains(var9)) {
                  var11.events().add(var9);
               }
            }
         }

         this.save();
      }
   }

   public void save() {
      YamlConfiguration var1 = new YamlConfiguration();

      for (GameMap var3 : this.maps.values()) {
         String var4 = "maps." + var3.id() + ".";
         var1.set(var4 + "world", var3.world());
         var1.set(var4 + "center.x", var3.centerX());
         var1.set(var4 + "center.z", var3.centerZ());
         var1.set(var4 + "radius", var3.radius());
         var1.set(var4 + "bus-height", var3.busHeight());
         ArrayList var5 = new ArrayList();

         for (Zone var7 : var3.pois()) {
            LinkedHashMap var8 = new LinkedHashMap();
            var8.put("name", var7.name());
            var8.put("x", var7.x());
            var8.put("y", var7.y());
            var8.put("z", var7.z());
            var8.put("radius", var7.radius());
            var5.add(var8);
         }

         var1.set(var4 + "pois", var5);
         ArrayList var12 = new ArrayList();

         for (ChestKey var15 : var3.chests()) {
            var12.add(var15.x() + "," + var15.y() + "," + var15.z() + "," + var15.tier());
         }

         var1.set(var4 + "chests", var12);
         ArrayList var14 = new ArrayList();

         for (BlockVector var9 : var3.vans()) {
            var14.add(var9.getBlockX() + "," + var9.getBlockY() + "," + var9.getBlockZ());
         }

         var1.set(var4 + "vans", var14);
         ArrayList var17 = new ArrayList();

         for (EntityLocation var10 : var3.spawns()) {
            var17.add(
               RoundFormat.round(var10.x())
                  + ","
                  + RoundFormat.round(var10.y())
                  + ","
                  + RoundFormat.round(var10.z())
                  + ","
                  + RoundFormat.round((double)var10.yaw())
                  + ","
                  + RoundFormat.round((double)var10.pitch())
            );
         }

         var1.set(var4 + "spawns", var17);
         var1.set(var4 + "events", new ArrayList<>(var3.events()));
         var1.set(var4 + "preview", var3.preview());
         SpawnPoint var19 = var3.prelobby();
         var1.set(
            var4 + "prelobby",
            var19 == null
               ? null
               : var19.world()
                  + ","
                  + RoundFormat.round(var19.x())
                  + ","
                  + RoundFormat.round(var19.y())
                  + ","
                  + RoundFormat.round(var19.z())
                  + ","
                  + RoundFormat.round((double)var19.yaw())
                  + ","
                  + RoundFormat.round((double)var19.pitch())
         );
         MapWall var20 = var3.picker();
         var1.set(
            var4 + "picker",
            var20 == null ? null : var20.world() + "," + var20.x() + "," + var20.y() + "," + var20.z() + "," + var20.face() + "," + var20.size()
         );
      }

      try {
         var1.save(this.file);
      } catch (IOException var11) {
         this.plugin.getLogger().warning("Could not save maps.yml: " + var11.getMessage());
      }
   }

   public GameMap get(String var1) {
      return var1 == null ? null : this.maps.get(var1.toLowerCase(Locale.ROOT));
   }

   public GameMap byWorld(String var1) {
      for (GameMap var3 : this.maps.values()) {
         if (var3.world().equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   public void add(GameMap var1) {
      this.maps.put(var1.id(), var1);
      this.save();
   }

   public boolean remove(String var1) {
      boolean var2 = this.maps.remove(var1.toLowerCase(Locale.ROOT)) != null;
      this.save();
      return var2;
   }

   public List<GameMap> all() {
      return new ArrayList<>(this.maps.values());
   }

   public List<GameMap> supporting(String var1) {
      ArrayList var2 = new ArrayList();

      for (GameMap var4 : this.maps.values()) {
         if (var4.supports(var1)) {
            var2.add(var4);
         }
      }

      return var2;
   }

   public List<String> ids() {
      return new ArrayList<>(this.maps.keySet());
   }
}
